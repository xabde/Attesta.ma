
package ma.attesta.company.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import ma.attesta.company.dto.*;
import ma.attesta.company.enums.CompanyStatus;
import ma.attesta.company.service.CompanyService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    // 1. Créer une entreprise
    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(
            @Valid @RequestBody CreateCompanyRequest request,
            @AuthenticationPrincipal AuthUserResponse user
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(companyService.createCompany(
                        request,
                        user.getId()
                ));
    }

    // 2. Consulter mes entreprises
    @GetMapping("/me")
    public ResponseEntity<List<CompanyResponse>> getMyCompanies(
            @AuthenticationPrincipal AuthUserResponse user
    ) {
        return ResponseEntity.ok(
                companyService.getMyCompanies(user.getId())
        );
    }

    // 3. Consulter une entreprise par ID
    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> getCompanyById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUserResponse user
    ) {
        boolean isAdmin = "ADMIN".equals(user.getRole());

        return ResponseEntity.ok(
                companyService.getCompanyById(
                        id,
                        user.getId(),
                        isAdmin
                )
        );
    }

    // 4. Consulter toutes les entreprises (ADMIN)
    @GetMapping
    public ResponseEntity<List<CompanyResponse>> getAllCompanies() {

        return ResponseEntity.ok(
                companyService.getAllCompanies()
        );
    }

    // 5. Filtrer les entreprises par statut (ADMIN)
    @GetMapping("/status/{status}")
    public ResponseEntity<List<CompanyResponse>> getCompaniesByStatus(
            @PathVariable CompanyStatus status
    ) {
        return ResponseEntity.ok(
                companyService.getCompaniesByStatus(status)
        );
    }

    // 6. Modifier une entreprise
    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompanyRequest request,
            @AuthenticationPrincipal AuthUserResponse user
    ) {
        return ResponseEntity.ok(
                companyService.updateCompany(
                        id,
                        request,
                        user.getId()
                )
        );
    }

    // 7. Modifier le statut d'une entreprise (ADMIN)
    @PatchMapping("/{id}/status")
    public ResponseEntity<CompanyResponse> updateCompanyStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompanyStatusRequest request
    ) {
        return ResponseEntity.ok(
                companyService.updateCompanyStatus(id, request)
        );
    }
}
