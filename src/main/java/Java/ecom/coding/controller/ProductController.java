package Java.ecom.coding.controller;

import Java.ecom.coding.dto.AddProductsDto;

import Java.ecom.coding.dto.UpdateProductsDto;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.servicetest.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class ProductController {
    @Autowired
    public ProductService productService;
    @PostMapping(value = "/addProducts/{username}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String addProducts(
            @PathVariable String username,
            @RequestPart("addProductsDTO") AddProductsDto dto,
            @RequestPart("productImage") MultipartFile image) {

        return productService.addProduct(username, dto, image);
    }
    // New endpoint for filtering products by price
    @GetMapping("/products/filter")
    public List<Product> filterProductsByPrice(
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        return productService.getProductsByPriceRange(minPrice, maxPrice);
    }

    // New endpoint for deleting a product
    @DeleteMapping("/products/{productId}/{username}")
    public String deleteProduct(@PathVariable Long productId, @PathVariable String username) {
        return productService.deleteProduct(username, productId);
    }

    // New endpoint to list all products for both admin and user
        @GetMapping("/products")
    public List<Product> listAllProducts() {
        return productService.listAllProducts();
    }

    // New endpoint for updating a product
    // URL: PUT /products/update/{username}/{productId}
    @PutMapping("/products/update/{username}/{productId}")
    public String updateProduct(@PathVariable String username, @PathVariable Long productId,
                                @RequestBody UpdateProductsDto updateProductDto) {
        return productService.updateProduct(username, productId, updateProductDto);
    }
}
