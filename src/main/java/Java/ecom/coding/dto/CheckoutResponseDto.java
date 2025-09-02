package Java.ecom.coding.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CheckoutResponseDto {
    private List<CartItemDto> items;
    private Double totalPrice;
}
