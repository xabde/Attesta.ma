
package ma.attesta.document.service;

import ma.attesta.document.dto.*;
import ma.attesta.document.enums.DocumentType;
import ma.attesta.document.enums.DocumentStatus;

import java.util.List;

public interface DocumentService {

    DocumentResponse createDocument(
            CreateDocumentRequest request,
            Long userId,
            String token
    );

    DocumentResponse getDocumentById(
            Long id,
            String token
    );

    List<DocumentResponse> getDocumentsByCompany(
            Long companyId,
            String token
    );

    List<DocumentResponse> getDocumentsByType(
            Long companyId,
            DocumentType type,
            String token
    );

    List<DocumentResponse> getDocumentsByStatus(
            Long companyId,
            DocumentStatus status,
            String token
    );

    List<DocumentResponse> searchDocuments(
            Long companyId,
            String title,
            String token
    );

    DocumentResponse updateDocument(
            Long id,
            UpdateDocumentRequest request,
            String token
    );

    DocumentResponse updateDocumentStatus(
            Long id,
            UpdateDocumentStatusRequest request,
            String token
    );
}
