package servicetest;

import Java.ecom.coding.dto.AddProductsDto;
import Java.ecom.coding.dto.UpdateProductsDto;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.ProductRepo;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProductManagementTest {

    @Mock
    private ProductRepo productRepo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ----- Add Product Tests -----

    // Happy path: Admin successfully adds a product
    @Test
    public void testAddProductSuccess() throws IOException {
        String adminUsername = "ADMIN";
        AddProductsDto dto = new AddProductsDto();
        dto.setProductName("Test Product");
        dto.setPrice(100.0);
        dto.setQuantity(10);
        dto.setProductImage("image.jpg");

        byte[] content = "dummy image content".getBytes();
        MultipartFile image = new MockMultipartFile("productImage", "image.jpg", "image/jpeg", content);

        // Simulate saving the product
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String result = productService.addProduct(adminUsername, dto, image);
        assertEquals("Product added successfully!", result);
        verify(productRepo, times(1)).save(any(Product.class));
    }

    // Unhappy path: Non-admin attempts to add a product
    @Test
    public void testAddProductNonAdmin() {
        String nonAdmin = "USER";
        AddProductsDto dto = new AddProductsDto();
        dto.setProductName("Test Product");
        dto.setPrice(100.0);
        dto.setQuantity(10);
        dto.setProductImage("image.jpg");
        MultipartFile image = new MockMultipartFile("productImage", "image.jpg", "image/jpeg", "dummy".getBytes());

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.addProduct(nonAdmin, dto, image);
        });
        assertEquals("Only admin can add products", exception.getMessage());
    }

    // ----- Filter Products Tests -----

    @Test
    public void testGetProductsByPriceRange() {
        Product product1 = new Product();
        product1.setId(1L);
        product1.setProductName("Product 1");
        product1.setPrice(50.0);
        product1.setQuantity(5);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setProductName("Product 2");
        product2.setPrice(150.0);
        product2.setQuantity(15);

        when(productRepo.findByPriceBetween(40.0, 160.0)).thenReturn(Arrays.asList(product1, product2));

        List<Product> products = productService.getProductsByPriceRange(40.0, 160.0);
        assertNotNull(products);
        assertEquals(2, products.size());
    }

    // ----- Delete Product Tests -----

    // Happy path: Admin deletes an existing product
    @Test
    public void testDeleteProductSuccess() {
        String adminUsername = "ADMIN";
        Long productId = 1L;
        when(productRepo.existsById(productId)).thenReturn(true);

        String result = productService.deleteProduct(adminUsername, productId);
        assertEquals("Product deleted successfully!", result);
        verify(productRepo, times(1)).deleteById(productId);
    }

    // Unhappy path: Product does not exist
    @Test
    public void testDeleteProductNonExistent() {
        String adminUsername = "ADMIN";
        Long productId = 1L;
        when(productRepo.existsById(productId)).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.deleteProduct(adminUsername, productId);
        });
        assertEquals("Product with id 1 does not exist", exception.getMessage());
    }

    // Unhappy path: Non-admin attempts deletion
    @Test
    public void testDeleteProductNonAdmin() {
        String nonAdmin = "USER";
        Long productId = 1L;
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.deleteProduct(nonAdmin, productId);
        });
        assertEquals("Only admin can delete products", exception.getMessage());
    }

    // ----- List All Products Test -----

    @Test
    public void testListAllProducts() {
        Product product1 = new Product();
        product1.setId(1L);
        product1.setProductName("Product 1");
        product1.setPrice(50.0);
        product1.setQuantity(5);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setProductName("Product 2");
        product2.setPrice(150.0);
        product2.setQuantity(15);

        when(productRepo.findAll()).thenReturn(Arrays.asList(product1, product2));

        List<Product> products = productService.listAllProducts();
        assertNotNull(products);
        assertEquals(2, products.size());
    }

    // ----- Update Product Tests -----

    // Happy path: Admin successfully updates an existing product
    @Test
    public void testUpdateProductSuccess() {
        String adminUsername = "ADMIN";
        Long productId = 1L;
        Product existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setProductName("Old Name");
        existingProduct.setPrice(100.0);
        existingProduct.setQuantity(10);

        when(productRepo.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProductsDto updateDto = new UpdateProductsDto();
        updateDto.setProductName("New Name");
        updateDto.setPrice(120.0);
        updateDto.setQuantity(15);
        updateDto.setProductImage("newimage.jpg");

        String result = productService.updateProduct(adminUsername, productId, updateDto);
        assertEquals("Product updated successfully!", result);
        assertEquals("New Name", existingProduct.getProductName());
        assertEquals(120.0, existingProduct.getPrice());
        assertEquals(15, existingProduct.getQuantity());
        assertEquals("newimage.jpg", existingProduct.getProductImage());
    }

    // Unhappy path: Update non-existent product
    @Test
    public void testUpdateProductNonExistent() {
        String adminUsername = "ADMIN";
        Long productId = 1L;
        when(productRepo.findById(productId)).thenReturn(Optional.empty());

        UpdateProductsDto updateDto = new UpdateProductsDto();
        updateDto.setProductName("New Name");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.updateProduct(adminUsername, productId, updateDto);
        });
        assertEquals("Product with id 1 does not exist", exception.getMessage());
    }

    // Unhappy path: Non-admin attempts to update product
    @Test
    public void testUpdateProductNonAdmin() {
        String nonAdmin = "USER";
        Long productId = 1L;
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.updateProduct(nonAdmin, productId, new UpdateProductsDto());
        });
        assertEquals("Only admin can update products", exception.getMessage());
    }
}
