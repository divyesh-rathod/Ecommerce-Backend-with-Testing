package Java.ecom.coding.dto;

import Java.ecom.coding.enums.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserProfileDto {
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String password;
}
