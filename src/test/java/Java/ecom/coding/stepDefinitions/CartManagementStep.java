package Java.ecom.coding.steps;

import Java.ecom.coding.dto.AddToCartDto;
import Java.ecom.coding.dto.CheckoutResponseDto;
import Java.ecom.coding.model.Cart;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.CartRepo;
import Java.ecom.coding.repo.ProductRepo;
import Java.ecom.coding.servicetest.CartService;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Assertions;

import java.util.Arrays;
import java.util.List;

public class CartManagementStep {

    private CartService cartService;
    private CartRepo cartRepo;
    private ProductRepo productRepo;

    private String responseMessage;
    private CheckoutResponseDto checkoutResponse;
    private Exception exception;
    private List<Cart> cartItems;
    private AddToCartDto addToCartDto;
    private Product product;
    private long userId;

    @Before
    public void setup() {
        cartRepo = Mockito.mock(CartRepo.class);
        productRepo = Mockito.mock(ProductRepo.class);
        cartService = new CartService();
        // Inject mocks via reflection
        try {
            java.lang.reflect.Field field1 = CartService.class.getDeclaredField("cartRepo");
            field1.setAccessible(true);
            field1.set(cartService, cartRepo);

            java.lang.reflect.Field field2 = CartService.class.getDeclaredField("productRepo");
            field2.setAccessible(true);
            field2.set(cartService, productRepo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ----- Add to Cart Steps -----

    @Given("a product named {string} exists with price {double} and available quantity {int}")
    public void a_product_named_exists_with_price_and_available_quantity(String productName, Double price, Integer quantity) {
        product = new Product();
        product.setProductName(productName);
        product.setPrice(price);
        product.setQuantity(quantity);
        when(productRepo.findByProductName(productName)).thenReturn(product);
    }

    @Given("no product named {string} exists")
    public void no_product_named_exists(String productName) {
        when(productRepo.findByProductName(productName)).thenReturn(null);
    }

    @Given("the customer with user id {long} wants to add {string} with quantity {int} to the cart")
    public void the_customer_with_user_id_wants_to_add_with_quantity_to_the_cart(Long uid, String productName, Integer quantity) {
        userId = uid;
        addToCartDto = new AddToCartDto();
        addToCartDto.setProductName(productName);
        addToCartDto.setQuantity(quantity);
    }

    @When("the cart service is called to add items to cart")
    public void the_cart_service_is_called_to_add_items_to_cart() {
        try {
            responseMessage = cartService.addItemsToCart(userId, addToCartDto);
        } catch(Exception e) {
            exception = e;
        }
    }

    @Then("the cart service should return a success message {string}")
    public void the_cart_service_should_return_a_success_message(String expectedMessage) {
        Assertions.assertEquals(expectedMessage, responseMessage);
    }

    @Then("the cart service should return a message {string}")
    public void the_cart_service_should_return_a_message(String expectedMessage) {
        if (exception != null) {
            Assertions.assertEquals(expectedMessage, exception.getMessage());
        } else {
            Assertions.assertEquals(expectedMessage, responseMessage);
        }
    }

    // ----- Delete Cart Item Steps -----

    @Given("a cart item with id {long} exists in the cart repository")
    public void a_cart_item_with_id_exists_in_the_cart_repository(Long cartItemId) {
        when(cartRepo.existsById(cartItemId)).thenReturn(true);
    }

    @Given("no cart item with id {long} exists in the cart repository")
    public void no_cart_item_with_id_exists_in_the_cart_repository(Long cartItemId) {
        when(cartRepo.existsById(cartItemId)).thenReturn(false);
    }

    @When("the cart service is called to delete the cart item with id {long}")
    public void the_cart_service_is_called_to_delete_the_cart_item_with_id(Long cartItemId) {
        try {
            responseMessage = cartService.deleteItemFromCart(cartItemId);
        } catch(Exception e) {
            exception = e;
        }
    }

    // ----- Checkout Steps -----

    @Given("the cart repository contains items for user id {long}")
    public void the_cart_repository_contains_items_for_user_id(Long uid) {
        userId = uid;
        Cart cart1 = new Cart();
        cart1.setId(101L);
        cart1.setUserId(uid);
        cart1.setProductName("Product 1");
        cart1.setQuantity(2);
        cart1.setPrice(30.0); // total 60
        Cart cart2 = new Cart();
        cart2.setId(102L);
        cart2.setUserId(uid);
        cart2.setProductName("Product 2");
        cart2.setQuantity(1);
        cart2.setPrice(40.0); // total 40
        List<Cart> items = Arrays.asList(cart1, cart2);
        when(cartRepo.findByUserId(uid)).thenReturn(items);
    }

    @When("the cart service is called to checkout for user id {long}")
    public void the_cart_service_is_called_to_checkout_for_user_id(Long uid) {
        checkoutResponse = cartService.checkout(uid);
    }

    @Then("the cart service should return a checkout response with total price greater than {double}")
    public void the_cart_service_should_return_a_checkout_response_with_total_price_greater_than(Double price) {
        Assertions.assertNotNull(checkoutResponse);
        Assertions.assertTrue(checkoutResponse.getTotalPrice() > price);
    }
}
