package  Java.ecom.coding.dto;

import Java.ecom.coding.enums.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoledetailsDTO {
    String email;
    Roles role;
}
