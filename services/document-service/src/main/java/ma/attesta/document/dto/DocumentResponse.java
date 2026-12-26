
package ma.attesta.document.dto;

import lombok.*;

import ma.attesta.document.enums.DocumentType;
import ma.attesta.document.enums.DocumentStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentResponse {

    private Long id;

    private String title;

    private String reference;

    private String description;

    private DocumentType type;

    private DocumentStatus status;

    private Long companyId;

    private Long createdBy;

    private Integer currentVersion;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime finalizedAt;

    private LocalDateTime archivedAt;
}
