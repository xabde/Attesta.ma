
package ma.attesta.document.controller;

import lombok.RequiredArgsConstructor;

import ma.attesta.document.dto.AuthUserResponse;
import ma.attesta.document.dto.DocumentVersionResponse;
import ma.attesta.document.service.DocumentVersionService;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/documents/{documentId}/versions")
@RequiredArgsConstructor
public class DocumentVersionController {

    private final DocumentVersionService documentVersionService;

    // UPLOAD NEW VERSION

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentVersionResponse> uploadVersion(
            @PathVariable Long documentId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal AuthUserResponse user,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        DocumentVersionResponse response =
                documentVersionService.uploadVersion(
                        documentId,
                        file,
                        user.getId(),
                        token
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL VERSIONS

    @GetMapping
    public ResponseEntity<List<DocumentVersionResponse>> getVersions(
            @PathVariable Long documentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentVersionService.getVersions(
                        documentId,
                        token
                )
        );
    }

    // GET SPECIFIC VERSION

    @GetMapping("/{versionNumber}")
    public ResponseEntity<DocumentVersionResponse> getVersion(
            @PathVariable Long documentId,
            @PathVariable Integer versionNumber,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentVersionService.getVersion(
                        documentId,
                        versionNumber,
                        token
                )
        );
    }

    // GET LATEST VERSION

    @GetMapping("/latest")
    public ResponseEntity<DocumentVersionResponse> getLatestVersion(
            @PathVariable Long documentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        return ResponseEntity.ok(
                documentVersionService.getLatestVersion(
                        documentId,
                        token
                )
        );
    }

    // DOWNLOAD SPECIFIC VERSION

    @GetMapping("/{versionNumber}/download")
    public ResponseEntity<Resource> downloadVersion(
            @PathVariable Long documentId,
            @PathVariable Integer versionNumber,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        DocumentVersionResponse version =
                documentVersionService.getVersion(
                        documentId,
                        versionNumber,
                        token
                );

        Resource resource =
                documentVersionService.downloadVersion(
                        documentId,
                        versionNumber,
                        token
                );

        return buildDownloadResponse(resource, version);
    }

    // DOWNLOAD LATEST VERSION

    @GetMapping("/latest/download")
    public ResponseEntity<Resource> downloadLatestVersion(
            @PathVariable Long documentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        DocumentVersionResponse version =
                documentVersionService.getLatestVersion(
                        documentId,
                        token
                );

        Resource resource =
                documentVersionService.downloadVersion(
                        documentId,
                        version.getVersionNumber(),
                        token
                );

        return buildDownloadResponse(resource, version);
    }

    // BUILD DOWNLOAD RESPONSE

    private ResponseEntity<Resource> buildDownloadResponse(
            Resource resource,
            DocumentVersionResponse version) {

        String contentDisposition = ContentDisposition
                .attachment()
                .filename(
                        version.getFileName(),
                        StandardCharsets.UTF_8
                )
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(version.getFileSize())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition
                )
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(resource);
    }
}
