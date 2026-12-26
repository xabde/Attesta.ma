
package ma.attesta.company.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import ma.attesta.company.enums.CompanyType;

@Getter
@Setter
public class CreateCompanyRequest {

    @NotBlank
    private String name;

    @Pattern(regexp = "\\d{15}",
            message = "ICE must contain 15 digits")
    private String ice;

    private String taxId;

    private String tradeRegister;

    @NotNull
    private CompanyType type;

    @NotBlank
    private String address;

    @NotBlank
    private String city;

    @NotBlank
    @Email
    private String email;

    private String phone;

    private String website;

    private String logoUrl;
}
