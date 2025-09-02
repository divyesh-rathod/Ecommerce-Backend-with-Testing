package Java.ecom.coding.dto;

import Java.ecom.coding.enums.Roles;
import lombok.Data;

@Data
public class UserResponseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Roles role;
    private boolean blocked;
}
