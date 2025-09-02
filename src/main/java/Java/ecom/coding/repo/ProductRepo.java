package  Java.ecom.coding.repo;
import Java.ecom.coding.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepo extends JpaRepository<Product,Long> {
    Product findByProductName(String productName);
    Optional<Product> findById(Long id);
    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);
}
