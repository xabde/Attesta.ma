
package ma.attesta.document.service;

import lombok.RequiredArgsConstructor;

import ma.attesta.document.client.CompanyServiceClient;
import ma.attesta.document.dto.CompanyResponse;
import ma.attesta.document.dto.DocumentVersionResponse;
import ma.attesta.document.entity.Document;
import ma.attesta.document.entity.DocumentVersion;
import ma.attesta.document.enums.DocumentStatus;
import ma.attesta.document.exception.*;
import ma.attesta.document.repository.DocumentRepository;
import ma.attesta.document.repository.DocumentVersionRepository;
import ma.attesta.document.storage.FileStorageService;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DocumentVersionServiceImpl
        implements DocumentVersionService {

    private final DocumentRepository documentRepository;

    private final DocumentVersionRepository versionRepository;

    private final FileStorageService fileStorageService;

    private final CompanyServiceClient companyServiceClient;

    // UPLOAD VERSION

    @Override
    public DocumentVersionResponse uploadVersion(
            Long documentId,
            MultipartFile file,
            Long userId,
            String token) {

        Document document = documentRepository
                .findByIdForUpdate(documentId)
                .orElseThrow(() ->
                        new DocumentNotFoundException(
                                "Document not found"
                        )
                );

        CompanyResponse company = verifyCompanyAccess(
                document.getCompanyId(),
                token
        );

        if (!"ACTIVE".equals(company.getStatus())) {

            throw new DocumentAccessDeniedException(
                    "Company is not active"
            );
        }

        if (document.getStatus() != DocumentStatus.DRAFT) {

            throw new InvalidDocumentStatusException(
                    "Only draft documents can receive new versions"
            );
        }

        String checksum =
                fileStorageService.calculateChecksum(file);

        int nextVersion = document.getCurrentVersion() + 1;

        String fileName = file.getOriginalFilename()
                .replace('\\', '/');

        fileName = fileName.substring(
                fileName.lastIndexOf('/') + 1
        );

        if (fileName.isBlank()
                || fileName.length() > 255
                || fileName.chars().anyMatch(
                Character::isISOControl)) {

            throw new InvalidFileException(
                    "Invalid file name"
            );
        }

        String filePath = fileStorageService.storeFile(
                file,
                document.getCompanyId(),
                document.getId(),
                nextVersion
        );

        registerRollbackCleanup(filePath);

        DocumentVersion version = DocumentVersion.builder()
                .document(document)
                .versionNumber(nextVersion)
                .fileName(fileName)
                .filePath(filePath)
                .fileSize(file.getSize())
                .mimeType("application/octet-stream")
                .checksum(checksum)
                .createdBy(userId)
                .build();

        DocumentVersion savedVersion =
                versionRepository.saveAndFlush(version);

        document.setCurrentVersion(nextVersion);

        documentRepository.saveAndFlush(document);

        return mapToResponse(savedVersion);
    }

    // GET ALL VERSIONS

    @Override
    @Transactional(readOnly = true)
    public List<DocumentVersionResponse> getVersions(
            Long documentId,
            String token) {

        Document document = findDocument(documentId);

        verifyCompanyAccess(
                document.getCompanyId(),
                token
        );

        return versionRepository
                .findByDocument_IdOrderByVersionNumberDesc(
                        documentId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET SPECIFIC VERSION

    @Override
    @Transactional(readOnly = true)
    public DocumentVersionResponse getVersion(
            Long documentId,
            Integer versionNumber,
            String token) {

        Document document = findDocument(documentId);

        verifyCompanyAccess(
                document.getCompanyId(),
                token
        );

        return mapToResponse(
                findVersion(documentId, versionNumber)
        );
    }

    // GET LATEST VERSION

    @Override
    @Transactional(readOnly = true)
    public DocumentVersionResponse getLatestVersion(
            Long documentId,
            String token) {

        Document document = findDocument(documentId);

        verifyCompanyAccess(
                document.getCompanyId(),
                token
        );

        return mapToResponse(
                findLatestVersion(documentId)
        );
    }

    // DOWNLOAD SPECIFIC VERSION

    @Override
    @Transactional(readOnly = true)
    public Resource downloadVersion(
            Long documentId,
            Integer versionNumber,
            String token) {

        Document document = findDocument(documentId);

        verifyCompanyAccess(
                document.getCompanyId(),
                token
        );

        DocumentVersion version =
                findVersion(documentId, versionNumber);

        return loadVerifiedFile(version);
    }

    // DOWNLOAD LATEST VERSION

    @Override
    @Transactional(readOnly = true)
    public Resource downloadLatestVersion(
            Long documentId,
            String token) {

        Document document = findDocument(documentId);

        verifyCompanyAccess(
                document.getCompanyId(),
                token
        );

        DocumentVersion version =
                findLatestVersion(documentId);

        return loadVerifiedFile(version);
    }

    // FIND DOCUMENT

    private Document findDocument(Long documentId) {

        return documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new DocumentNotFoundException(
                                "Document not found"
                        )
                );
    }

    // FIND VERSION

    private DocumentVersion findVersion(
            Long documentId,
            Integer versionNumber) {

        return versionRepository
                .findByDocument_IdAndVersionNumber(
                        documentId,
                        versionNumber
                )
                .orElseThrow(() ->
                        new DocumentVersionNotFoundException(
                                "Document version not found"
                        )
                );
    }

    // FIND LATEST VERSION

    private DocumentVersion findLatestVersion(
            Long documentId) {

        return versionRepository
                .findFirstByDocument_IdOrderByVersionNumberDesc(
                        documentId
                )
                .orElseThrow(() ->
                        new DocumentVersionNotFoundException(
                                "Document has no file version"
                        )
                );
    }

    // VERIFY COMPANY ACCESS

    private CompanyResponse verifyCompanyAccess(
            Long companyId,
            String token) {

        CompanyResponse company =
                companyServiceClient.getCompanyById(
                        companyId,
                        token
                );

        if (company == null
                || !companyId.equals(company.getId())) {

            throw new DocumentAccessDeniedException(
                    "Company access denied"
            );
        }

        return company;
    }

    // VERIFY FILE INTEGRITY

    private Resource loadVerifiedFile(
            DocumentVersion version) {

        Resource resource = fileStorageService.loadFile(
                version.getFilePath()
        );

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            try (InputStream inputStream =
                         resource.getInputStream()) {

                byte[] buffer = new byte[8192];

                int bytesRead;

                while ((bytesRead =
                        inputStream.read(buffer)) != -1) {

                    digest.update(buffer, 0, bytesRead);
                }
            }

            String actualChecksum = HexFormat.of()
                    .formatHex(digest.digest());

            if (!actualChecksum.equals(
                    version.getChecksum())) {

                throw new FileStorageException(
                        "File integrity verification failed"
                );
            }

            return resource;

        } catch (IOException | NoSuchAlgorithmException ex) {

            throw new FileStorageException(
                    "Could not verify file integrity",
                    ex
            );
        }
    }

    // CLEANUP ON TRANSACTION ROLLBACK

    private void registerRollbackCleanup(String filePath) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCompletion(int status) {

                                if (status == STATUS_ROLLED_BACK) {

                                    fileStorageService.deleteFile(
                                            filePath
                                    );
                                }
                            }
                        }
                );
    }

    // ENTITY TO DTO

    private DocumentVersionResponse mapToResponse(
            DocumentVersion version) {

        return DocumentVersionResponse.builder()
                .id(version.getId())
                .documentId(version.getDocument().getId())
                .versionNumber(version.getVersionNumber())
                .fileName(version.getFileName())
                .fileSize(version.getFileSize())
                .mimeType(version.getMimeType())
                .checksum(version.getChecksum())
                .createdBy(version.getCreatedBy())
                .createdAt(version.getCreatedAt())
                .build();
    }
}
