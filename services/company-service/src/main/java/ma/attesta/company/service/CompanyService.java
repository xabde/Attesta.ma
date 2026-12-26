
package ma.attesta.company.service;

import ma.attesta.company.dto.CompanyResponse;
import ma.attesta.company.dto.CreateCompanyRequest;
import ma.attesta.company.dto.UpdateCompanyRequest;
import ma.attesta.company.dto.UpdateCompanyStatusRequest;
import ma.attesta.company.enums.CompanyStatus;

import java.util.List;

public interface CompanyService {

    CompanyResponse createCompany(
            CreateCompanyRequest request,
            Long ownerId
    );

    CompanyResponse getCompanyById(
            Long id,
            Long userId,
            boolean isAdmin
    );

    List<CompanyResponse> getMyCompanies(Long ownerId);

    List<CompanyResponse> getAllCompanies();

    List<CompanyResponse> getCompaniesByStatus(
            CompanyStatus status
    );

    CompanyResponse updateCompany(
            Long id,
            UpdateCompanyRequest request,
            Long userId
    );

    CompanyResponse updateCompanyStatus(
            Long id,
            UpdateCompanyStatusRequest request
    );
}
