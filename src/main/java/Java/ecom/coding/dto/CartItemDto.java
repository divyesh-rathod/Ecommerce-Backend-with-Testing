package Java.ecom.coding.dto;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CartItemDto {
    private Long cartItemId;
    private String productName;
    private Integer quantity;
    private Double price; // total price for this item (unit price * quantity)
}