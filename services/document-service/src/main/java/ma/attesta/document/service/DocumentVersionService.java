
package ma.attesta.document.service;

import ma.attesta.document.dto.DocumentVersionResponse;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentVersionService {

    DocumentVersionResponse uploadVersion(
            Long documentId,
            MultipartFile file,
            Long userId,
            String token
    );

    List<DocumentVersionResponse> getVersions(
            Long documentId,
            String token
    );

    DocumentVersionResponse getVersion(
            Long documentId,
            Integer versionNumber,
            String token
    );

    DocumentVersionResponse getLatestVersion(
            Long documentId,
            String token
    );

    Resource downloadVersion(
            Long documentId,
            Integer versionNumber,
            String token
    );

    Resource downloadLatestVersion(
            Long documentId,
            String token
    );

}

