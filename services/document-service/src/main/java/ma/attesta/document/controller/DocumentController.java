
package ma.attesta.document.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import ma.attesta.document.dto.AuthUserResponse;
import ma.attesta.document.dto.CreateDocumentRequest;
import ma.attesta.document.dto.DocumentResponse;
import ma.attesta.document.dto.UpdateDocumentRequest;
import ma.attesta.document.dto.UpdateDocumentStatusRequest;
import ma.attesta.document.enums.DocumentStatus;
import ma.attesta.document.enums.DocumentType;
import ma.attesta.document.service.DocumentService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    // CREATE DOCUMENT

    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            @Valid @RequestBody CreateDocumentRequest request,
            @AuthenticationPrincipal AuthUserResponse user,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        DocumentResponse response = documentService.createDocument(
                request,
                user.getId(),
                token
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET DOCUMENT BY ID

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocumentById(
            @PathVariable Long id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentService.getDocumentById(id, token)
        );
    }

    // GET DOCUMENTS BY COMPANY

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByCompany(
            @PathVariable Long companyId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentService.getDocumentsByCompany(
                        companyId,
                        token
                )
        );
    }

    // GET DOCUMENTS BY TYPE

    @GetMapping("/company/{companyId}/type/{type}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByType(
            @PathVariable Long companyId,
            @PathVariable DocumentType type,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentService.getDocumentsByType(
                        companyId,
                        type,
                        token
                )
        );
    }

    // GET DOCUMENTS BY STATUS

    @GetMapping("/company/{companyId}/status/{status}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByStatus(
            @PathVariable Long companyId,
            @PathVariable DocumentStatus status,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentService.getDocumentsByStatus(
                        companyId,
                        status,
                        token
                )
        );
    }

    // SEARCH DOCUMENTS

    @GetMapping("/company/{companyId}/search")
    public ResponseEntity<List<DocumentResponse>> searchDocuments(
            @PathVariable Long companyId,
            @RequestParam String title,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentService.searchDocuments(
                        companyId,
                        title,
                        token
                )
        );
    }

    // UPDATE DOCUMENT

    @PutMapping("/{id}")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDocumentRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentService.updateDocument(
                        id,
                        request,
                        token
                )
        );
    }

    // UPDATE DOCUMENT STATUS

    @PatchMapping("/{id}/status")
    public ResponseEntity<DocumentResponse> updateDocumentStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDocumentStatusRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentService.updateDocumentStatus(
                        id,
                        request,
                        token
                )
        );
    }
}
