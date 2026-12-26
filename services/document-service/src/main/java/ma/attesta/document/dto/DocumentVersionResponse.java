
package ma.attesta.document.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentVersionResponse {

    private Long id;

    private Long documentId;

    private Integer versionNumber;

    private String fileName;

    private Long fileSize;

    private String mimeType;

    private String checksum;

    private Long createdBy;

    private LocalDateTime createdAt;
}
