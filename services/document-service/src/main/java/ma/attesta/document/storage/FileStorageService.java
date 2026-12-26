
package ma.attesta.document.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String storeFile(
            MultipartFile file,
            Long companyId,
            Long documentId,
            Integer versionNumber
    );

    Resource loadFile(String filePath);

    void deleteFile(String filePath);

    String calculateChecksum(MultipartFile file);
}
