package Java.ecom.coding.controller;

import Java.ecom.coding.exceptions.InsufficientQuantityException;
import Java.ecom.coding.model.Order;
import Java.ecom.coding.servicetest.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // API to create a new order
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            Order savedOrder = orderService.createOrder(
                    request.getUserEmail(),
                    request.getProductIds(),
                    request.getQuantities(),
                    request.getTotalAmount()
            );
            return ResponseEntity.ok(savedOrder);
        } catch (InsufficientQuantityException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Could not place order: " + e.getMessage())
            );
        }
    }

    // API to get orders for a user sorted by date descending (newest first)
    @GetMapping("/{userEmail}")
    public ResponseEntity<List<OrderService.OrderWithProductNames>> getUserOrders(
            @PathVariable String userEmail) {

        List<OrderService.OrderWithProductNames> orders = orderService.getOrdersWithProductNames(userEmail);

        // Sort by date descending (newest first)
        orders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));

        return ResponseEntity.ok(orders);
    }

    // DTO for order creation request
    public static class OrderRequest {
        private String userEmail;
        private List<Long> productIds;
        private List<Integer> quantities;
        private Double totalAmount;

        // Getters and setters
        public String getUserEmail() { return userEmail; }
        public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
        public List<Long> getProductIds() { return productIds; }
        public void setProductIds(List<Long> productIds) { this.productIds = productIds; }
        public List<Integer> getQuantities() { return quantities; }
        public void setQuantities(List<Integer> quantities) { this.quantities = quantities; }
        public Double getTotalAmount() { return totalAmount; }
        public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
    }
}





