package ma.attesta.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.attesta.auth.enums.Role;

@Getter
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
}