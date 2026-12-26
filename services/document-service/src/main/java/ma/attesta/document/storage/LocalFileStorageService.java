
package ma.attesta.document.storage;

import jakarta.annotation.PostConstruct;

import ma.attesta.document.exception.FileStorageException;
import ma.attesta.document.exception.InvalidFileException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService {

    private final Path rootLocation;

    private static final long MAX_FILE_SIZE =
            20L * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf",
            "docx",
            "xlsx",
            "png",
            "jpg",
            "jpeg"
    );

    public LocalFileStorageService(
            @Value("${app.storage.location}") String location) {

        this.rootLocation = Paths.get(location)
                .toAbsolutePath()
                .normalize();
    }

    // INITIALIZE STORAGE

    @PostConstruct
    public void init() {

        try {

            Files.createDirectories(rootLocation);

        } catch (IOException ex) {

            throw new FileStorageException(
                    "Could not initialize file storage",
                    ex
            );
        }
    }

    // STORE FILE

    @Override
    public String storeFile(
            MultipartFile file,
            Long companyId,
            Long documentId,
            Integer versionNumber) {

        validateFile(file);

        if (companyId == null || companyId <= 0
                || documentId == null || documentId <= 0
                || versionNumber == null || versionNumber <= 0) {

            throw new InvalidFileException(
                    "Invalid storage identifiers"
            );
        }

        String extension = getExtension(
                file.getOriginalFilename()
        );

        String storedFileName =
                UUID.randomUUID() + "." + extension;

        Path relativePath = Paths.get(
                "company-" + companyId,
                "document-" + documentId,
                "v" + versionNumber,
                storedFileName
        );

        Path destination = resolveSafePath(
                relativePath.toString()
        );

        try {

            Files.createDirectories(destination.getParent());

            try (InputStream inputStream = file.getInputStream()) {

                Files.copy(inputStream, destination);
            }

            return relativePath.toString()
                    .replace('\\', '/');

        } catch (IOException ex) {

            try {
                Files.deleteIfExists(destination);
            } catch (IOException cleanupError) {
                ex.addSuppressed(cleanupError);
            }

            throw new FileStorageException(
                    "Could not store file",
                    ex
            );
        }
    }

    // LOAD FILE

    @Override
    public Resource loadFile(String filePath) {

        Path path = resolveSafePath(filePath);

        try {

            Resource resource =
                    new UrlResource(path.toUri());

            if (!Files.isRegularFile(path)
                    || !resource.isReadable()) {

                throw new FileStorageException(
                        "Stored file is missing or unreadable"
                );
            }

            return resource;

        } catch (IOException ex) {

            throw new FileStorageException(
                    "Could not load file",
                    ex
            );
        }
    }

    // DELETE FILE

    @Override
    public void deleteFile(String filePath) {

        Path path = resolveSafePath(filePath);

        try {

            Files.deleteIfExists(path);

        } catch (IOException ex) {

            throw new FileStorageException(
                    "Could not delete file",
                    ex
            );
        }
    }

    // SHA-256 CHECKSUM

    @Override
    public String calculateChecksum(MultipartFile file) {

        validateFile(file);

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            try (InputStream inputStream = file.getInputStream()) {

                byte[] buffer = new byte[8192];

                int bytesRead;

                while ((bytesRead =
                        inputStream.read(buffer)) != -1) {

                    digest.update(buffer, 0, bytesRead);
                }
            }

            return HexFormat.of()
                    .formatHex(digest.digest());

        } catch (IOException | NoSuchAlgorithmException ex) {

            throw new FileStorageException(
                    "Could not calculate file checksum",
                    ex
            );
        }
    }

    // VALIDATE FILE

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new InvalidFileException(
                    "File must not be empty"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new InvalidFileException(
                    "File size must not exceed 20 MB"
            );
        }

        String extension = getExtension(
                file.getOriginalFilename()
        );

        if (!ALLOWED_EXTENSIONS.contains(extension)) {

            throw new InvalidFileException(
                    "File type is not allowed"
            );
        }
    }

    // GET FILE EXTENSION

    private String getExtension(String fileName) {

        if (fileName == null || fileName.isBlank()) {

            throw new InvalidFileException(
                    "Invalid file name"
            );
        }

        int lastDot = fileName.lastIndexOf('.');

        if (lastDot <= 0
                || lastDot == fileName.length() - 1) {

            throw new InvalidFileException(
                    "File extension is required"
            );
        }

        return fileName.substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);
    }

    // PROTECT AGAINST PATH TRAVERSAL

    private Path resolveSafePath(String filePath) {

        if (filePath == null || filePath.isBlank()) {

            throw new InvalidFileException(
                    "Invalid file path"
            );
        }

        Path relativePath = Paths.get(filePath);

        if (relativePath.isAbsolute()) {

            throw new InvalidFileException(
                    "Absolute file paths are not allowed"
            );
        }

        Path resolvedPath = rootLocation
                .resolve(relativePath)
                .normalize();

        if (!resolvedPath.startsWith(rootLocation)
                || resolvedPath.equals(rootLocation)) {

            throw new InvalidFileException(
                    "Invalid storage path"
            );
        }

        Path current = rootLocation;

        for (Path part : rootLocation.relativize(resolvedPath)) {

            current = current.resolve(part);

            if (Files.isSymbolicLink(current)) {

                throw new InvalidFileException(
                        "Symbolic links are not allowed"
                );
            }
        }

        return resolvedPath;
    }
}
