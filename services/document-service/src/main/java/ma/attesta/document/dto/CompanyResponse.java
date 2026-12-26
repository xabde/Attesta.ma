
package ma.attesta.document.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse {

    private Long id;

    private String name;

    private String ice;

    private String type;

    private String status;

    private Long ownerId;
}
