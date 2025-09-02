package  Java.ecom.coding.dto;

import lombok.Data;


import org.springframework.web.multipart.MultipartFile;

@Data
public class AddProductsDto {
    private String productName;
    private double price;
    private Integer quantity;
    private String productImage; // Field for the actual image file
}

