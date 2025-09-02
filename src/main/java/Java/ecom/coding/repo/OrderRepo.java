
package Java.ecom.coding.repo;

import Java.ecom.coding.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepo extends JpaRepository<Order, Long> {
    List<Order> findByUserEmail(String userEmail);

}