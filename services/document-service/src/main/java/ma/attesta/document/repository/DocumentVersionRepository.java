
package ma.attesta.document.repository;

import ma.attesta.document.entity.DocumentVersion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentVersionRepository
        extends JpaRepository<DocumentVersion, Long> {

    List<DocumentVersion> findByDocument_IdOrderByVersionNumberDesc(
            Long documentId
    );

    Optional<DocumentVersion> findByDocument_IdAndVersionNumber(
            Long documentId, Integer versionNumber
    );

    Optional<DocumentVersion> findFirstByDocument_IdOrderByVersionNumberDesc(
            Long documentId
    );

    long countByDocument_Id(Long documentId);
}
