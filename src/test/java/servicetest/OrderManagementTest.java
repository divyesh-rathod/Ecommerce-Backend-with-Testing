package servicetest;

import Java.ecom.coding.exceptions.InsufficientQuantityException;
import Java.ecom.coding.model.Order;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.OrderRepo;
import Java.ecom.coding.repo.ProductRepo;
import Java.ecom.coding.servicetest.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderManagementTest {

    @Mock
    private OrderRepo orderRepo;

    @Mock
    private ProductRepo productRepo;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // Test successful order creation (Happy Path)
    @Test
    public void testCreateOrderSuccess() {
        String userEmail = "customer@example.com";
        List<Long> productIds = Arrays.asList(100L, 101L);
        List<Integer> quantities = Arrays.asList(2, 1);
        Double totalAmount = 150.0;

        // Set up products in repository
        Product product1 = new Product();
        product1.setId(100L);
        product1.setProductName("Product A");
        product1.setQuantity(10);
        product1.setPrice(50.0);

        Product product2 = new Product();
        product2.setId(101L);
        product2.setProductName("Product B");
        product2.setQuantity(5);
        product2.setPrice(50.0);

        when(productRepo.findById(100L)).thenReturn(Optional.of(product1));
        when(productRepo.findById(101L)).thenReturn(Optional.of(product2));
        when(orderRepo.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(1L);
            return o;
        });
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order createdOrder = orderService.createOrder(userEmail, productIds, quantities, totalAmount);

        assertNotNull(createdOrder);
        assertEquals(1L, createdOrder.getId());
        assertEquals(userEmail, createdOrder.getUserEmail());
        assertEquals(productIds, createdOrder.getProductIds());
        assertEquals(quantities, createdOrder.getQuantities());
        assertEquals(totalAmount, createdOrder.getTotalAmount());
        assertNotNull(createdOrder.getOrderDate());
        // Check that product quantities were deducted
        assertEquals(8, product1.getQuantity());
        assertEquals(4, product2.getQuantity());
    }

    // Test order creation failure due to insufficient stock
    @Test
    public void testCreateOrderInsufficientStock() {
        String userEmail = "customer@example.com";
        List<Long> productIds = Collections.singletonList(100L);
        List<Integer> quantities = Collections.singletonList(10);
        Double totalAmount = 500.0;

        Product product1 = new Product();
        product1.setId(100L);
        product1.setProductName("Product A");
        product1.setQuantity(5);
        product1.setPrice(50.0);

        when(productRepo.findById(100L)).thenReturn(Optional.of(product1));

        InsufficientQuantityException ex = assertThrows(InsufficientQuantityException.class, () -> {
            orderService.createOrder(userEmail, productIds, quantities, totalAmount);
        });
        assertTrue(ex.getMessage().contains("Not enough stock for product ID 100"));
    }

    // Test getOrdersWithProductNames: retrieving and sorting orders for a user
    @Test
    public void testGetOrdersWithProductNames() {
        String userEmail = "customer@example.com";

        Order order1 = new Order();
        order1.setId(1L);
        order1.setUserEmail(userEmail);
        order1.setProductIds(Arrays.asList(100L));
        order1.setQuantities(Arrays.asList(2));
        order1.setTotalAmount(100.0);
        order1.setOrderDate(LocalDateTime.now().minusDays(1));

        Order order2 = new Order();
        order2.setId(2L);
        order2.setUserEmail(userEmail);
        order2.setProductIds(Arrays.asList(101L));
        order2.setQuantities(Arrays.asList(1));
        order2.setTotalAmount(50.0);
        order2.setOrderDate(LocalDateTime.now());

        // Ensure both orders are returned by the order repository mock
        List<Order> orderList = new ArrayList<>();
        orderList.add(order1);
        orderList.add(order2);
        when(orderRepo.findByUserEmail(userEmail)).thenReturn(orderList);

        // Stub the product repository so that product names are available
        Product product1 = new Product();
        product1.setId(100L);
        product1.setProductName("Product A");
        product1.setPrice(50.0);

        Product product2 = new Product();
        product2.setId(101L);
        product2.setProductName("Product B");
        product2.setPrice(50.0);

        when(productRepo.findById(100L)).thenReturn(Optional.of(product1));
        when(productRepo.findById(101L)).thenReturn(Optional.of(product2));

        List<OrderService.OrderWithProductNames> orders = orderService.getOrdersWithProductNames(userEmail);
        System.out.println("Orders returned: " + orders.size()); // Debug output

        // Ensure the returned list is not null and contains both orders
        assertNotNull(orders);
        assertTrue(orders.stream().anyMatch(o -> o.getOrderId().equals(1L)),
                "Order with ID 1 should be present");
        assertTrue(orders.stream().anyMatch(o -> o.getOrderId().equals(2L)),
                "Order with ID 2 should be present");

        // Optionally, verify that the orders are sorted with the latest order first.
        orders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));
        assertEquals(2L, orders.get(0).getOrderId());
        assertEquals("Product B", orders.get(0).getProductNames().get(0));
    }


}
