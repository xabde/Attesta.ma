
package ma.attesta.company.service;

import lombok.RequiredArgsConstructor;
import ma.attesta.company.dto.*;
import ma.attesta.company.entity.Company;
import ma.attesta.company.enums.CompanyStatus;
import ma.attesta.company.exception.*;
import ma.attesta.company.repository.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    @Override
    public CompanyResponse createCompany(
            CreateCompanyRequest request,
            Long ownerId
    ) {

        if (companyRepository.existsByIce(request.getIce())) {
            throw new IceAlreadyExistsException("ICE already exists");
        }

        Company company = Company.builder()
                .name(request.getName())
                .ice(request.getIce())
                .taxId(request.getTaxId())
                .tradeRegister(request.getTradeRegister())
                .type(request.getType())
                .address(request.getAddress())
                .city(request.getCity())
                .email(request.getEmail())
                .phone(request.getPhone())
                .website(request.getWebsite())
                .ownerId(ownerId)
                .status(CompanyStatus.PENDING)
                .build();

        return mapToResponse(companyRepository.save(company));
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(
            Long id,
            Long userId,
            boolean isAdmin
    ) {

        Company company = findCompany(id);

        if (!isAdmin && !Objects.equals(company.getOwnerId(), userId)) {
            throw new CompanyAccessDeniedException("Access denied");
        }

        return mapToResponse(company);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> getMyCompanies(Long ownerId) {

        return companyRepository.findByOwnerId(ownerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies() {

        return companyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> getCompaniesByStatus(
            CompanyStatus status
    ) {

        return companyRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CompanyResponse updateCompany(
            Long id,
            UpdateCompanyRequest request,
            Long userId
    ) {

        Company company = findCompany(id);

        if (!Objects.equals(company.getOwnerId(), userId)) {
            throw new CompanyAccessDeniedException("Access denied");
        }

        company.setName(request.getName());
        company.setAddress(request.getAddress());
        company.setCity(request.getCity());
        company.setEmail(request.getEmail());
        company.setPhone(request.getPhone());
        company.setWebsite(request.getWebsite());
        company.setLogoUrl(request.getLogoUrl());

        return mapToResponse(companyRepository.save(company));
    }

    @Override
    public CompanyResponse updateCompanyStatus(
            Long id,
            UpdateCompanyStatusRequest request
    ) {

        Company company = findCompany(id);

        if (request.getStatus() == null) {
            throw new InvalidCompanyStatusException("Invalid company status");
        }

        company.setStatus(request.getStatus());

        return mapToResponse(companyRepository.save(company));
    }

    private Company findCompany(Long id) {

        return companyRepository.findById(id)
                .orElseThrow(() ->
                        new CompanyNotFoundException("Company not found")
                );
    }

    private CompanyResponse mapToResponse(Company company) {

        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .ice(company.getIce())
                .taxId(company.getTaxId())
                .tradeRegister(company.getTradeRegister())
                .type(company.getType())
                .status(company.getStatus())
                .address(company.getAddress())
                .city(company.getCity())
                .email(company.getEmail())
                .phone(company.getPhone())
                .website(company.getWebsite())
                .logoUrl(company.getLogoUrl())
                .ownerId(company.getOwnerId())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }
}
