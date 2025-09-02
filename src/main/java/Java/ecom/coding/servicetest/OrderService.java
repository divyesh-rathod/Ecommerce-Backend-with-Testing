package Java.ecom.coding.servicetest;

import Java.ecom.coding.exceptions.InsufficientQuantityException;
import Java.ecom.coding.model.Order;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.OrderRepo;
import Java.ecom.coding.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    // Inject the order repository for persisting orders
    @Autowired
    private OrderRepo orderRepository;

    // Inject the product repository for product operations
    @Autowired
    private ProductRepo productRepo;

    // Create a new order for the given user if all products have sufficient quantity
    @Transactional
    public Order createOrder(String userEmail, List<Long> productIds, List<Integer> quantities, Double totalAmount) {
        // Validate product quantities before processing the order
        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            int orderedQty = quantities.get(i);

            // Retrieve the product by its ID
            Optional<Product> productOpt = productRepo.findById(productId);
            if (productOpt.isEmpty()) {
                // Throw an exception if the product does not exist
                throw new InsufficientQuantityException("Product not found with ID: " + productId);
            }

            Product product = productOpt.get();
            // Check if the available quantity is less than the ordered quantity
            if (product.getQuantity() < orderedQty) {
                throw new InsufficientQuantityException(
                        "Not enough stock for product ID " + productId +
                                " (Available: " + product.getQuantity() +
                                ", Requested: " + orderedQty + ")"
                );
            }
        }

        // Deduct the ordered quantity from each product (only proceed if all are available)
        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            int orderedQty = quantities.get(i);

            // Retrieve the product again and deduct the ordered quantity
            Product product = productRepo.findById(productId).get();
            product.setQuantity(product.getQuantity() - orderedQty);
            productRepo.save(product);
        }

        // Create a new Order and set its properties
        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setProductIds(productIds);
        order.setQuantities(quantities);
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now());

        // Save the order and return the persisted order object
        return orderRepository.save(order);
    }

    // Retrieve all orders made by a user identified by their email
    public List<Order> getOrdersByUserEmail(String userEmail) {
        return orderRepository.findByUserEmail(userEmail);
    }

    // Get orders along with the corresponding product names and prices
    public List<OrderWithProductNames> getOrdersWithProductNames(String userEmail) {
        // Retrieve orders for the provided user email
        List<Order> orders = orderRepository.findByUserEmail(userEmail);

        // Map each order to its extended DTO containing product names and prices
        return orders.stream().map(order -> {
            List<String> productNames = new ArrayList<>();
            List<Double> productPrices = new ArrayList<>();

            // Loop through each product in the order to retrieve name and price
            for (int i = 0; i < order.getProductIds().size(); i++) {
                Long productId = order.getProductIds().get(i);
                Optional<Product> productOpt = productRepo.findById(productId);

                if (productOpt.isPresent()) {
                    Product product = productOpt.get();
                    productNames.add(product.getProductName());
                    productPrices.add(product.getPrice());
                } else {
                    // Handle case where product is not available
                    productNames.add("Product not available");
                    productPrices.add(0.0);
                }
            }

            // Create and return the OrderWithProductNames DTO with details
            return new OrderWithProductNames(
                    order.getId(),
                    productNames,
                    productPrices,  // Include product prices as part of the response
                    order.getQuantities(),
                    order.getTotalAmount(),
                    order.getOrderDate()
            );
        }).collect(Collectors.toList());
    }

    // DTO for order details along with product names and prices
    public static class OrderWithProductNames {
        private Long orderId;
        private List<String> productNames;
        private List<Double> productPrices;  // Field for product prices
        private List<Integer> quantities;
        private Double totalAmount;
        private LocalDateTime orderDate;

        // Constructor to initialize all fields
        public OrderWithProductNames(Long orderId,
                                     List<String> productNames,
                                     List<Double> productPrices,
                                     List<Integer> quantities,
                                     Double totalAmount,
                                     LocalDateTime orderDate) {
            this.orderId = orderId;
            this.productNames = productNames;
            this.productPrices = productPrices;
            this.quantities = quantities;
            this.totalAmount = totalAmount;
            this.orderDate = orderDate;
        }

        // Getters for all DTO fields
        public Long getOrderId() { return orderId; }
        public List<String> getProductNames() { return productNames; }
        public List<Double> getProductPrices() { return productPrices; }
        public List<Integer> getQuantities() { return quantities; }
        public Double getTotalAmount() { return totalAmount; }
        public LocalDateTime getOrderDate() { return orderDate; }
    }
}


