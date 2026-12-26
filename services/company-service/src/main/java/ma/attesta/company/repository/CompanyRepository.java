
package ma.attesta.company.repository;

import ma.attesta.company.entity.Company;
import ma.attesta.company.enums.CompanyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByIce(String ice);

    boolean existsByIce(String ice);

    List<Company> findByOwnerId(Long ownerId);

    List<Company> findByStatus(CompanyStatus status);
}
