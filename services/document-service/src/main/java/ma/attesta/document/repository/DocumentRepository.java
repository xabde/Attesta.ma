
package ma.attesta.document.repository;

import jakarta.persistence.LockModeType;

import ma.attesta.document.entity.Document;
import ma.attesta.document.enums.DocumentStatus;
import ma.attesta.document.enums.DocumentType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository
        extends JpaRepository<Document, Long> {

    List<Document> findByCompanyId(Long companyId);

    Optional<Document> findByIdAndCompanyId(
            Long id,
            Long companyId
    );

    List<Document> findByCompanyIdAndType(
            Long companyId,
            DocumentType type
    );

    List<Document> findByCompanyIdAndStatus(
            Long companyId,
            DocumentStatus status
    );

    boolean existsByCompanyIdAndReference(
            Long companyId,
            String reference
    );

    List<Document> findByCompanyIdAndTitleContainingIgnoreCase(
            Long companyId,
            String title
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Document d WHERE d.id = :id")
    Optional<Document> findByIdForUpdate(
            @Param("id") Long id
    );
}
