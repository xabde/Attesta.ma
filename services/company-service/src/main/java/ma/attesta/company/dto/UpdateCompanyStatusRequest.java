
package ma.attesta.company.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import ma.attesta.company.enums.CompanyStatus;

@Getter
@Setter
public class UpdateCompanyStatusRequest {

    @NotNull
    private CompanyStatus status;
}
