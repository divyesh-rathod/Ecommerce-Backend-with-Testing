package Java.ecom.coding.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class UpdateProductsDto {
    private String productName;
    private Double price;
    private Integer quantity;  // representing total units
    private String productImage; // optional image for update
}
