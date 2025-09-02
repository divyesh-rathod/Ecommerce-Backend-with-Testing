package Java.ecom.coding.servicetest;
import java.io.IOException;

import Java.ecom.coding.dto.UpdateProductsDto;
import Java.ecom.coding.dto.AddProductsDto;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.ProductRepo;
import Java.ecom.coding.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService {

   @Autowired
   private ProductRepo productRepo;
   @Autowired
   private UserRepo userRepo;



    public String addProduct(String username, AddProductsDto dto, MultipartFile image) {
        if (!"ADMIN".equals(username)) {
            throw new IllegalArgumentException("Only admin can add products");
        }

        // Generate unique filename
        String originalFilename = StringUtils.cleanPath(image.getOriginalFilename());
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFilename = UUID.randomUUID() + fileExtension;

        // Create uploads directory if missing
        Path uploadPath = Paths.get("uploads").toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);

            // Save file
            Path targetPath = uploadPath.resolve(uniqueFilename);
            Files.copy(image.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save image", ex);
        }

        // Save product with filename only (no path)
        Product product = new Product();
        product.setProductName(dto.getProductName());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setProductImage(uniqueFilename); // Store only filename

        productRepo.save(product);
        return "Product added successfully!";
    }



    public List<Product> getProductsByPriceRange(Double minPrice, Double maxPrice) {
        // Set default values if necessary
        if (minPrice == null) {
            minPrice = 0.0;
        }
        if (maxPrice == null) {
            maxPrice = Double.MAX_VALUE;
        }
        return productRepo.findByPriceBetween(minPrice, maxPrice);
    }

    // New method to delete a product
    public String deleteProduct(String userid, Long productId) {
       // Users user = userRepo.findByEmail(userid);
         if ("ADMIN".equals(userid)) {
             if (!productRepo.existsById(productId)) {
                 throw new IllegalArgumentException("Product with id " + productId + " does not exist");
             }
             productRepo.deleteById(productId);
             return "Product deleted successfully!";
        }
         else {
             throw new IllegalArgumentException("Only admin can delete products");
         }

    }


    public List<Product> listAllProducts() {
            return productRepo.findAll();
    }

    public String updateProduct(String username, Long productId, UpdateProductsDto updateProductDto) {
        if (!"ADMIN".equals(username)) {
            throw new IllegalArgumentException("Only admin can update products");
        }

        Optional<Product> optionalProduct = productRepo.findById(productId);
        if (optionalProduct.isEmpty()) {
            throw new IllegalArgumentException("Product with id " + productId + " does not exist");
        }

        Product product = optionalProduct.get();

        // Update fields if they're provided in the DTO
        if (updateProductDto.getProductName() != null) {
            product.setProductName(updateProductDto.getProductName());
        }
        if (updateProductDto.getPrice() != null) {
            product.setPrice(updateProductDto.getPrice());
        }
        if (updateProductDto.getQuantity() != null) {
            product.setQuantity(updateProductDto.getQuantity());
        }

        // Update image reference if provided
        if (updateProductDto.getProductImage() != null && !updateProductDto.getProductImage().isEmpty()) {
            product.setProductImage(updateProductDto.getProductImage());
        }

        productRepo.save(product);
        return "Product updated successfully!";
    }
}


