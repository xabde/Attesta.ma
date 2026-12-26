
package ma.attesta.document.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import ma.attesta.document.enums.DocumentStatus;

@Getter
@Setter
public class UpdateDocumentStatusRequest {

    @NotNull(message = "Document status is required")
    private DocumentStatus status;
}
