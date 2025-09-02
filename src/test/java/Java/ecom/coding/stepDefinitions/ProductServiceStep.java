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

public class ProductServiceStep {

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

    // For update scenarios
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
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    // ----- Add Product Steps -----

    @Given("the product service is provided with admin product details with name {string}, price {double}, quantity {int}, and image filename {string}")
    public void the_product_service_is_provided_with_admin_product_details(String name, Double price, Integer quantity, String imageFilename) {
        addProductsDto = new AddProductsDto();
        addProductsDto.setProductName(name);
        addProductsDto.setPrice(price);
        addProductsDto.setQuantity(quantity);
        addProductsDto.setProductImage(imageFilename);
        username = "ADMIN";
    }

    @Given("the product service is provided with non-admin product details with username {string}, name {string}, price {double}, quantity {int}, and image filename {string}")
    public void the_product_service_is_provided_with_non_admin_product_details(String user, String name, Double price, Integer quantity, String imageFilename) {
        addProductsDto = new AddProductsDto();
        addProductsDto.setProductName(name);
        addProductsDto.setPrice(price);
        addProductsDto.setQuantity(quantity);
        addProductsDto.setProductImage(imageFilename);
        username = user;
    }

    @When("the product service is called with image content {string} for adding product")
    public void the_product_service_is_called_with_image_content_for_adding_product(String imageContent) {
        multipartFile = new MockMultipartFile("productImage", addProductsDto.getProductImage(), "image/jpeg", imageContent.getBytes(StandardCharsets.UTF_8));
        try {
            responseMessage = productService.addProduct(username, addProductsDto, multipartFile);
        } catch(Exception e) {
            exception = e;
        }
    }

    // ----- Filtering Products Steps -----

    @Given("the product service repository contains products")
    public void the_product_service_repository_contains_products() {
        Product p1 = new Product();
        p1.setId(1L);
        p1.setProductName("Service Product 1");
        p1.setPrice(50.0);
        p1.setQuantity(5);

        Product p2 = new Product();
        p2.setId(2L);
        p2.setProductName("Service Product 2");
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

    @When("the product service is called to get products by price range with minimum price {double} and maximum price {double}")
    public void the_product_service_is_called_to_get_products_by_price_range(Double minPrice, Double maxPrice) {
        productList = productService.getProductsByPriceRange(minPrice, maxPrice);
    }

    @Then("the product service should return a product list with count greater than {int}")
    public void the_product_service_should_return_a_product_list_with_count_greater_than(Integer count) {
        assertNotNull(productList);
        assertTrue(productList.size() > count);
    }

    @Then("the product service should return an empty product list")
    public void the_product_service_should_return_an_empty_product_list() {
        assertNotNull(productList);
        assertEquals(0, productList.size());
    }

    // ----- List All Products Steps -----

    @When("the product service is called to list all products")
    public void the_product_service_is_called_to_list_all_products() {
        productList = productService.listAllProducts();
    }

    // ----- Delete Product Steps -----

    @Given("the product service repository has a product with id {long}")
    public void the_product_service_repository_has_a_product_with_id(Long productId) {
        when(productRepo.existsById(productId)).thenReturn(true);
    }

    @Given("the product service repository does not have a product with id {long}")
    public void the_product_service_repository_does_not_have_a_product_with_id(Long productId) {
        when(productRepo.existsById(productId)).thenReturn(false);
    }

    @When("the product service is called to delete product with id {long} by admin")
    public void the_product_service_is_called_to_delete_product_with_id_by_admin(Long productId) {
        try {
            responseMessage = productService.deleteProduct("ADMIN", productId);
        } catch(Exception e) {
            exception = e;
        }
    }

    // ----- Update Product Steps -----

    @Given("the product service repository has an existing product with id {long} and current name {string}, price {double}, and quantity {int}")
    public void the_product_service_repository_has_an_existing_product_with_id_and_current_details(Long productId, String name, Double price, Integer quantity) {
        product = new Product();
        product.setId(productId);
        product.setProductName(name);
        product.setPrice(price);
        product.setQuantity(quantity);
        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        username = "ADMIN";
    }

    @Given("the product service repository does not have a product with id {long} for update")
    public void the_product_service_repository_does_not_have_a_product_with_id_for_update(Long productId) {
        when(productRepo.findById(productId)).thenReturn(Optional.empty());
        username = "ADMIN";
    }

    @When("the product service is called to update product with id {long} with new name {string}, price {double}, and quantity {int}")
    public void the_product_service_is_called_to_update_product_with_id_with_new_details(Long productId, String newName, Double newPrice, Integer newQuantity) {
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

    @Given("the product service is provided with a non-admin update request for product with id {long} and username {string}")
    public void the_product_service_is_provided_with_a_non_admin_update_request_for_product_with_id_and_username(Long productId, String user) {
        username = user;
    }

    // ----- New Then Steps for Success and Error Messages -----

    @Then("the product service should return a success message specifically {string}")
    public void the_product_service_should_return_a_success_message_specifically(String expectedMessage) {
        assertEquals(expectedMessage, responseMessage);
    }

    @Then("the product service should return an error message specifically {string}")
    public void the_product_service_should_return_an_error_message_specifically(String expectedMessage) {
        assertNotNull(exception);
        assertEquals(expectedMessage, exception.getMessage());
    }
}
