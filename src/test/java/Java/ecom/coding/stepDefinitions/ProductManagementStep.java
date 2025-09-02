package Java.ecom.coding.steps;

import Java.ecom.coding.dto.AddProductsDto;
import Java.ecom.coding.dto.UpdateProductsDto;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.ProductRepo;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.ProductService;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ProductManagementStep {

    private ProductService productService;
    private ProductRepo productRepo;
    private UserRepo userRepo;

    private String responseMessage;
    private List<Product> productList;
    private Exception exception;

    private AddProductsDto addProductsDto;
    private UpdateProductsDto updateProductsDto;
    private MultipartFile multipartFile;
    private String username;

    // Declare product field for update scenarios
    private Product product;

    @Before
    public void setup() {
        productRepo = Mockito.mock(ProductRepo.class);
        userRepo = Mockito.mock(UserRepo.class);
        productService = new ProductService();
        // Inject mocks into productService via reflection
        try {
            java.lang.reflect.Field field1 = ProductService.class.getDeclaredField("productRepo");
            field1.setAccessible(true);
            field1.set(productService, productRepo);

            java.lang.reflect.Field field2 = ProductService.class.getDeclaredField("userRepo");
            field2.setAccessible(true);
            field2.set(productService, userRepo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ----- Add Product Steps -----

    @Given("the admin has product details with name {string}, price {double}, quantity {int}, and image filename {string}")
    public void the_admin_has_product_details(String name, Double price, Integer quantity, String imageFilename) {
        addProductsDto = new AddProductsDto();
        addProductsDto.setProductName(name);
        addProductsDto.setPrice(price);
        addProductsDto.setQuantity(quantity);
        addProductsDto.setProductImage(imageFilename);
        username = "ADMIN";
    }

    @Given("a non-admin user with username {string} attempts to add product details with name {string}, price {double}, quantity {int}, and image filename {string}")
    public void non_admin_attempts_to_add_product_details(String user, String name, Double price, Integer quantity, String imageFilename) {
        addProductsDto = new AddProductsDto();
        addProductsDto.setProductName(name);
        addProductsDto.setPrice(price);
        addProductsDto.setQuantity(quantity);
        addProductsDto.setProductImage(imageFilename);
        username = user;
    }

    // Step for admin submission (already defined)
    @When("the admin submits the add product form with image content {string}")
    public void the_admin_submits_the_add_product_form(String imageContent) {
        multipartFile = new MockMultipartFile("productImage", addProductsDto.getProductImage(), "image/jpeg", imageContent.getBytes(StandardCharsets.UTF_8));
        try {
            responseMessage = productService.addProduct(username, addProductsDto, multipartFile);
        } catch(Exception e) {
            exception = e;
        }
    }

    // New step for non-admin submission
    @When("the non-admin submits the add product form with image content {string}")
    public void the_non_admin_submits_the_add_product_form_with_image_content(String imageContent) {
        // This is similar to the admin step, but username is set to a non-admin value.
        multipartFile = new MockMultipartFile("productImage", addProductsDto.getProductImage(), "image/jpeg", imageContent.getBytes(StandardCharsets.UTF_8));
        try {
            responseMessage = productService.addProduct(username, addProductsDto, multipartFile);
        } catch(Exception e) {
            exception = e;
        }
    }

    @Then("the product system should return a success message {string}")
    public void the_product_system_should_return_a_success_message(String expectedMessage) {
        assertEquals(expectedMessage, responseMessage);
    }

    @Then("the product system should return an error message {string}")
    public void the_product_system_should_return_an_error_message(String expectedMessage) {
        assertNotNull(exception);
        assertEquals(expectedMessage, exception.getMessage());
    }

    // ----- Filtering and Listing Products Steps -----

    @Given("there are products available in the system")
    public void there_are_products_available_in_the_system() {
        Product p1 = new Product();
        p1.setId(1L);
        p1.setProductName("Product 1");
        p1.setPrice(50.0);
        p1.setQuantity(5);

        Product p2 = new Product();
        p2.setId(2L);
        p2.setProductName("Product 2");
        p2.setPrice(150.0);
        p2.setQuantity(15);

        when(productRepo.findByPriceBetween(any(Double.class), any(Double.class))).thenAnswer(invocation -> {
            Double min = invocation.getArgument(0);
            Double max = invocation.getArgument(1);
            List<Product> list = new ArrayList<>();
            if (p1.getPrice() >= min && p1.getPrice() <= max) list.add(p1);
            if (p2.getPrice() >= min && p2.getPrice() <= max) list.add(p2);
            return list;
        });

        when(productRepo.findAll()).thenReturn(Arrays.asList(p1, p2));
    }

    @When("the user filters products with minimum price {double} and maximum price {double}")
    public void the_user_filters_products_with_minimum_price_and_maximum_price(Double minPrice, Double maxPrice) {
        productList = productService.getProductsByPriceRange(minPrice, maxPrice);
    }

    @Then("the product system should return a list of products with count greater than {int}")
    public void the_product_system_should_return_a_list_of_products_with_count_greater_than(Integer count) {
        assertNotNull(productList);
        assertTrue(productList.size() > count);
    }

    @Then("the product system should return an empty product list")
    public void the_product_system_should_return_an_empty_product_list() {
        assertNotNull(productList);
        assertEquals(0, productList.size());
    }

    @When("the user requests to list all products")
    public void the_user_requests_to_list_all_products() {
        productList = productService.listAllProducts();
    }

    // ----- Delete Product Steps -----

    @Given("the admin has a product with id {long} that exists")
    public void the_admin_has_a_product_with_id_that_exists(Long productId) {
        when(productRepo.existsById(productId)).thenReturn(true);
    }

    @Given("the admin attempts to delete a product with id {long} that does not exist")
    public void the_admin_attempts_to_delete_a_product_with_id_that_does_not_exist(Long productId) {
        when(productRepo.existsById(productId)).thenReturn(false);
    }

    @When("the admin submits a delete product request for product id {long}")
    public void the_admin_submits_a_delete_product_request_for_product_id(Long productId) {
        try {
            responseMessage = productService.deleteProduct("ADMIN", productId);
        } catch(Exception e) {
            exception = e;
        }
    }

    // ----- Update Product Steps -----

    @Given("the admin has an existing product with id {long} and current name {string}, price {double}, and quantity {int}")
    public void the_admin_has_an_existing_product_with_id_and_current_details(Long productId, String name, Double price, Integer quantity) {
        product = new Product();
        product.setId(productId);
        product.setProductName(name);
        product.setPrice(price);
        product.setQuantity(quantity);
        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        username = "ADMIN";
    }

    @When("the admin updates the product with id {long} to have name {string}, price {double}, and quantity {int}")
    public void the_admin_updates_the_product_with_id_to_have_new_details(Long productId, String newName, Double newPrice, Integer newQuantity) {
        updateProductsDto = new UpdateProductsDto();
        updateProductsDto.setProductName(newName);
        updateProductsDto.setPrice(newPrice);
        updateProductsDto.setQuantity(newQuantity);
        try {
            responseMessage = productService.updateProduct(username, productId, updateProductsDto);
        } catch(Exception e) {
            exception = e;
        }
    }

    // New step for non-admin update attempt
    @When("the non-admin submits an update request for product id {int}")
    public void the_non_admin_submits_an_update_request_for_product_id(Integer productId) {
        try {
            responseMessage = productService.updateProduct(username, productId.longValue(), updateProductsDto);
        } catch(Exception e) {
            exception = e;
        }
    }

    @Given("the admin attempts to update a product with id {long} that does not exist")
    public void the_admin_attempts_to_update_a_product_with_id_that_does_not_exist(Long productId) {
        when(productRepo.findById(productId)).thenReturn(Optional.empty());
        username = "ADMIN";
    }

    @Given("a non-admin user with username {string} attempts to update product with id {long}")
    public void a_non_admin_user_attempts_to_update_product_with_id(String user, Long productId) {
        username = user;
    }
}
