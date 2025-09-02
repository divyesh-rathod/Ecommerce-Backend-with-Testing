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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ProductServiceTest {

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

    // ----- addProduct Tests -----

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

        // When saving, return the product instance (simulate a save)
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String result = productService.addProduct(adminUsername, dto, image);
        assertEquals("Product added successfully!", result);
        verify(productRepo, times(1)).save(any(Product.class));
    }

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

    // ----- getProductsByPriceRange Tests -----

    @Test
    public void testGetProductsByPriceRangeReturnsProducts() {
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

        when(productRepo.findByPriceBetween(40.0, 160.0)).thenReturn(Arrays.asList(p1, p2));

        List<Product> products = productService.getProductsByPriceRange(40.0, 160.0);
        assertNotNull(products);
        assertEquals(2, products.size());
    }

    @Test
    public void testGetProductsByPriceRangeEmpty() {
        when(productRepo.findByPriceBetween(any(Double.class), any(Double.class))).thenReturn(Collections.emptyList());
        List<Product> products = productService.getProductsByPriceRange(1000.0, 2000.0);
        assertNotNull(products);
        assertTrue(products.isEmpty());
    }

    // ----- deleteProduct Tests -----

    @Test
    public void testDeleteProductSuccess() {
        String adminUsername = "ADMIN";
        Long productId = 1L;
        when(productRepo.existsById(productId)).thenReturn(true);

        String result = productService.deleteProduct(adminUsername, productId);
        assertEquals("Product deleted successfully!", result);
        verify(productRepo, times(1)).deleteById(productId);
    }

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

    @Test
    public void testDeleteProductNonAdmin() {
        String nonAdmin = "USER";
        Long productId = 1L;
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.deleteProduct(nonAdmin, productId);
        });
        assertEquals("Only admin can delete products", exception.getMessage());
    }

    // ----- listAllProducts Test -----

    @Test
    public void testListAllProducts() {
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

        when(productRepo.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<Product> products = productService.listAllProducts();
        assertNotNull(products);
        assertEquals(2, products.size());
    }

    // ----- updateProduct Tests -----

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
