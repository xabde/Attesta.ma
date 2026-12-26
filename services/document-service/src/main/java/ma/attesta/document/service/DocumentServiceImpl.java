
package ma.attesta.document.service;

import lombok.RequiredArgsConstructor;

import ma.attesta.document.client.CompanyServiceClient;
import ma.attesta.document.dto.*;
import ma.attesta.document.entity.Document;
import ma.attesta.document.enums.DocumentStatus;
import ma.attesta.document.enums.DocumentType;
import ma.attesta.document.exception.*;
import ma.attesta.document.repository.DocumentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final CompanyServiceClient companyServiceClient;

    // CREATE DOCUMENT

    @Override
    public DocumentResponse createDocument(
            CreateDocumentRequest request,
            Long userId,
            String token) {

        verifyActiveCompany(request.getCompanyId(), token);

        if (documentRepository.existsByCompanyIdAndReference(
                request.getCompanyId(),
                request.getReference())) {

            throw new ReferenceAlreadyExistsException(
                    "Document reference already exists"
            );
        }

        Document document = Document.builder()
                .title(request.getTitle())
                .reference(request.getReference())
                .description(request.getDescription())
                .type(request.getType())
                .companyId(request.getCompanyId())
                .createdBy(userId)
                .status(DocumentStatus.DRAFT)
                .currentVersion(0)
                .build();

        return mapToResponse(documentRepository.save(document));
    }

    // GET DOCUMENT BY ID

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(
            Long id,
            String token) {

        Document document = documentRepository
                .findByIdForUpdate(id)
                .orElseThrow(() ->
                        new DocumentNotFoundException(
                                "Document not found"
                        )
                );

        verifyCompanyAccess(document.getCompanyId(), token);

        return mapToResponse(document);
    }

    // GET DOCUMENTS BY COMPANY

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByCompany(
            Long companyId,
            String token) {

        verifyCompanyAccess(companyId, token);

        return documentRepository.findByCompanyId(companyId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // FILTER BY TYPE

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByType(
            Long companyId,
            DocumentType type,
            String token) {

        verifyCompanyAccess(companyId, token);

        return documentRepository
                .findByCompanyIdAndType(companyId, type)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // FILTER BY STATUS

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByStatus(
            Long companyId,
            DocumentStatus status,
            String token) {

        verifyCompanyAccess(companyId, token);

        return documentRepository
                .findByCompanyIdAndStatus(companyId, status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // SEARCH DOCUMENTS

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> searchDocuments(
            Long companyId,
            String title,
            String token) {

        verifyCompanyAccess(companyId, token);

        return documentRepository
                .findByCompanyIdAndTitleContainingIgnoreCase(
                        companyId,
                        title
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE DOCUMENT

    @Override
    public DocumentResponse updateDocument(
            Long id,
            UpdateDocumentRequest request,
            String token) {

        Document document = findDocument(id);

        verifyActiveCompany(document.getCompanyId(), token);

        if (document.getStatus() != DocumentStatus.DRAFT) {

            throw new InvalidDocumentStatusException(
                    "Only draft documents can be modified"
            );
        }

        document.setTitle(request.getTitle());
        document.setDescription(request.getDescription());

        return mapToResponse(documentRepository.save(document));
    }

    // UPDATE DOCUMENT STATUS

    @Override
    public DocumentResponse updateDocumentStatus(
            Long id,
            UpdateDocumentStatusRequest request,
            String token) {

        Document document = findDocument(id);

        verifyActiveCompany(document.getCompanyId(), token);

        DocumentStatus currentStatus = document.getStatus();
        DocumentStatus newStatus = request.getStatus();

        if (newStatus == null) {
            throw new InvalidDocumentStatusException(
                    "Document status is required"
            );
        }

        if (newStatus == DocumentStatus.SIGNED) {

            throw new InvalidDocumentStatusException(
                    "Document must be electronically signed"
            );
        }

        if (currentStatus == DocumentStatus.DRAFT
                && newStatus == DocumentStatus.FINALIZED) {

            if (document.getCurrentVersion() == null
                    || document.getCurrentVersion() < 1) {

                throw new InvalidDocumentStatusException(
                        "Document must contain at least one file version"
                );
            }

            document.setFinalizedAt(LocalDateTime.now());

        } else if (
                (currentStatus == DocumentStatus.FINALIZED
                        || currentStatus == DocumentStatus.SIGNED)
                        && newStatus == DocumentStatus.ARCHIVED) {

            document.setArchivedAt(LocalDateTime.now());

        } else {

            throw new InvalidDocumentStatusException(
                    "Invalid document status transition"
            );
        }

        document.setStatus(newStatus);

        return mapToResponse(documentRepository.save(document));
    }

    // FIND DOCUMENT

    private Document findDocument(Long id) {

        return documentRepository.findById(id)
                .orElseThrow(() ->
                        new DocumentNotFoundException(
                                "Document not found"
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

    // VERIFY ACTIVE COMPANY

    private void verifyActiveCompany(
            Long companyId,
            String token) {

        CompanyResponse company =
                verifyCompanyAccess(companyId, token);

        if (!"ACTIVE".equals(company.getStatus())) {

            throw new DocumentAccessDeniedException(
                    "Company is not active"
            );
        }
    }

    // ENTITY TO DTO

    private DocumentResponse mapToResponse(Document document) {

        return DocumentResponse.builder()
                .id(document.getId())
                .title(document.getTitle())
                .reference(document.getReference())
                .description(document.getDescription())
                .type(document.getType())
                .status(document.getStatus())
                .companyId(document.getCompanyId())
                .createdBy(document.getCreatedBy())
                .currentVersion(document.getCurrentVersion())
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .finalizedAt(document.getFinalizedAt())
                .archivedAt(document.getArchivedAt())
                .build();
    }
}
