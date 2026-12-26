
package ma.attesta.document.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import ma.attesta.document.enums.DocumentType;

@Getter
@Setter
public class CreateDocumentRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "Reference is required")
    @Size(max = 100)
    private String reference;

    @Size(max = 5000)
    private String description;

    @NotNull(message = "Document type is required")
    private DocumentType type;

    @NotNull(message = "Company ID is required")
    @Positive
    private Long companyId;
}
