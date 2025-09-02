package Java.ecom.coding.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AddCardDto {
    private String cardName;
    private String securityCode;  // 3-digit code
    private LocalDate expiryDate; // Expiry date in YYYY-MM-DD format
    private String cardNumber;    // 16-digit card number
}
