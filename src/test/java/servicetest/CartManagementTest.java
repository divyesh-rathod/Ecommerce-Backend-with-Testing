package servicetest;

import Java.ecom.coding.dto.AddToCartDto;
import Java.ecom.coding.dto.CheckoutResponseDto;
import Java.ecom.coding.model.Cart;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.CartRepo;
import Java.ecom.coding.repo.ProductRepo;
import Java.ecom.coding.servicetest.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CartManagementTest {

    @Mock
    private CartRepo cartRepo;

    @Mock
    private ProductRepo productRepo;

    @InjectMocks
    private CartService cartService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // Test addItemsToCart - Happy Path
    @Test
    public void testAddItemsToCart_Success() {
        long userId = 1L;
        AddToCartDto dto = new AddToCartDto();
        dto.setProductName("Test Product");
        dto.setQuantity(2);

        // Product exists and has sufficient stock (> 2)
        Product product = new Product();
        product.setId(100L);
        product.setProductName("Test Product");
        product.setQuantity(5);
        product.setPrice(50.0);

        when(productRepo.findByProductName("Test Product")).thenReturn(product);
        // Simulate saving cart entry and product update
        when(cartRepo.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String result = cartService.addItemsToCart(userId, dto);
        assertEquals("Item added to cart successfully!", result);
        assertEquals(3, product.getQuantity());
    }

    // Test addItemsToCart - Product Not Found
    @Test
    public void testAddItemsToCart_ProductNotFound() {
        long userId = 1L;
        AddToCartDto dto = new AddToCartDto();
        dto.setProductName("NonExistent Product");
        dto.setQuantity(1);

        when(productRepo.findByProductName("NonExistent Product")).thenReturn(null);

        String result = cartService.addItemsToCart(userId, dto);
        assertEquals("Product not found!", result);
    }

    // Test addItemsToCart - Insufficient Stock
    @Test
    public void testAddItemsToCart_InsufficientStock() {
        long userId = 1L;
        AddToCartDto dto = new AddToCartDto();
        dto.setProductName("Test Product");
        dto.setQuantity(10);

        Product product = new Product();
        product.setId(100L);
        product.setProductName("Test Product");
        product.setQuantity(5);
        product.setPrice(50.0);

        when(productRepo.findByProductName("Test Product")).thenReturn(product);

        String result = cartService.addItemsToCart(userId, dto);
        assertEquals("Insufficient stock available!", result);
    }

    // Test addItemsToCart - Equal Stock (throws exception)
    @Test
    public void testAddItemsToCart_EqualStockThrowsException() {
        long userId = 1L;
        AddToCartDto dto = new AddToCartDto();
        dto.setProductName("Test Product");
        dto.setQuantity(5);

        Product product = new Product();
        product.setId(100L);
        product.setProductName("Test Product");
        product.setQuantity(5);
        product.setPrice(50.0);

        when(productRepo.findByProductName("Test Product")).thenReturn(product);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            cartService.addItemsToCart(userId, dto);
        });
        assertEquals("Not able to add product", ex.getMessage());
    }

    // Test deleteItemFromCart - Success
    @Test
    public void testDeleteItemFromCart_Success() {
        Long cartItemId = 10L;
        when(cartRepo.existsById(cartItemId)).thenReturn(true);

        String result = cartService.deleteItemFromCart(cartItemId);
        assertEquals("Cart item deleted successfully!", result);
        verify(cartRepo, times(1)).deleteById(cartItemId);
    }

    // Test deleteItemFromCart - Not Found
    @Test
    public void testDeleteItemFromCart_NotFound() {
        Long cartItemId = 10L;
        when(cartRepo.existsById(cartItemId)).thenReturn(false);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            cartService.deleteItemFromCart(cartItemId);
        });
        assertEquals("Cart item not found", ex.getMessage());
    }

    // Test checkout - Happy Path
    @Test
    public void testCheckout_Success() {
        long userId = 1L;
        Cart cart1 = new Cart();
        cart1.setId(101L);
        cart1.setUserId(userId);
        cart1.setProductName("Product 1");
        cart1.setQuantity(2);
        cart1.setPrice(60.0);  // total 60

        Cart cart2 = new Cart();
        cart2.setId(102L);
        cart2.setUserId(userId);
        cart2.setProductName("Product 2");
        cart2.setQuantity(1);
        cart2.setPrice(40.0);  // total 40

        when(cartRepo.findByUserId(userId)).thenReturn(Arrays.asList(cart1, cart2));

        CheckoutResponseDto response = cartService.checkout(userId);
        assertNotNull(response);
        assertEquals(100.0, response.getTotalPrice());
        assertEquals(2, response.getItems().size());
    }

}
