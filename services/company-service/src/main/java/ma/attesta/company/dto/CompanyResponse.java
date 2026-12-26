
package ma.attesta.company.dto;
import lombok.Builder;
import lombok.Getter;
import lombok.AllArgsConstructor;
import ma.attesta.company.enums.CompanyType;
import ma.attesta.company.enums.CompanyStatus;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Builder
public class CompanyResponse {

    private Long id;
    private String name;
    private String ice;
    private String taxId;
    private String tradeRegister;
    private CompanyType type;
    private CompanyStatus status;
    private String address;
    private String city;
    private String email;
    private String phone;
    private String website;
    private String logoUrl;
    private Long ownerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
