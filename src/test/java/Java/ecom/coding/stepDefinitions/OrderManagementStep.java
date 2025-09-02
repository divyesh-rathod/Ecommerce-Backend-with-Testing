package Java.ecom.coding.steps;

import Java.ecom.coding.model.Order;
import Java.ecom.coding.model.Product;
import Java.ecom.coding.repo.OrderRepo;
import Java.ecom.coding.repo.ProductRepo;
import Java.ecom.coding.servicetest.OrderService;
import Java.ecom.coding.servicetest.OrderService.OrderWithProductNames;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mockito;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class OrderManagementStep {

    private OrderService orderService;
    private OrderRepo orderRepo;
    private ProductRepo productRepo;

    private Order createdOrder;
    private List<OrderWithProductNames> ordersWithNames;
    private Exception exception;

    // For order creation details
    private String userEmail;
    private List<Long> productIds;
    private List<Integer> quantities;
    private Double totalAmount;

    @Before
    public void setup() {
        orderRepo = Mockito.mock(OrderRepo.class);
        productRepo = Mockito.mock(ProductRepo.class);
        orderService = new OrderService();
        // Inject mocks into orderService via reflection
        try {
            java.lang.reflect.Field field1 = OrderService.class.getDeclaredField("orderRepository");
            field1.setAccessible(true);
            field1.set(orderService, orderRepo);
            java.lang.reflect.Field field2 = OrderService.class.getDeclaredField("productRepo");
            field2.setAccessible(true);
            field2.set(orderService, productRepo);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    // ----- Viewing Past Orders Steps -----

    @Given("orders exist for user email {string}")
    public void orders_exist_for_user_email(String email) {
        userEmail = email;
        Order order1 = new Order();
        order1.setId(1L);
        order1.setUserEmail(email);
        order1.setProductIds(Arrays.asList(100L));
        order1.setQuantities(Arrays.asList(2));
        order1.setTotalAmount(100.0);
        order1.setOrderDate(LocalDateTime.now().minusDays(1));

        Order order2 = new Order();
        order2.setId(2L);
        order2.setUserEmail(email);
        order2.setProductIds(Arrays.asList(101L));
        order2.setQuantities(Arrays.asList(1));
        order2.setTotalAmount(50.0);
        order2.setOrderDate(LocalDateTime.now());

        when(orderRepo.findByUserEmail(email)).thenReturn(Arrays.asList(order1, order2));

        // For product names retrieval:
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
    }

    @Given("no orders exist for user email {string}")
    public void no_orders_exist_for_user_email(String email) {
        userEmail = email;
        when(orderRepo.findByUserEmail(email)).thenReturn(Collections.emptyList());
    }

    @When("the order service is called to get orders with product names for user email {string}")
    public void the_order_service_is_called_to_get_orders_with_product_names_for_user_email(String email) {
        ordersWithNames = orderService.getOrdersWithProductNames(email);
    }

    @Then("the order service should return an order list with count greater than {int}")
    public void the_order_service_should_return_an_order_list_with_count_greater_than(Integer count) {
        Assertions.assertNotNull(ordersWithNames);
        Assertions.assertTrue(ordersWithNames.size() > count);
    }

    @Then("the order service should return an order list with count equal to {int}")
    public void the_order_service_should_return_an_order_list_with_count_equal_to(Integer count) {
        Assertions.assertNotNull(ordersWithNames);
        Assertions.assertEquals(count.intValue(), ordersWithNames.size());
    }

    // ----- Placing an Order Steps -----

    @Given("the following order creation details:")
    public void the_following_order_creation_details(io.cucumber.datatable.DataTable dataTable) {
        // Assume the table has columns: userEmail, productIds, quantities, totalAmount
        Map<String, String> data = dataTable.asMaps().get(0);
        userEmail = data.get("userEmail");
        productIds = Arrays.stream(data.get("productIds").split(","))
                .map(String::trim)
                .map(Long::parseLong)
                .collect(Collectors.toList());
        quantities = Arrays.stream(data.get("quantities").split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        totalAmount = Double.parseDouble(data.get("totalAmount"));
    }

    @Given("products exist with sufficient stock for these product IDs")
    public void products_exist_with_sufficient_stock_for_these_product_ids() {
        for (Long productId : productIds) {
            Product product = new Product();
            product.setId(productId);
            product.setProductName("Product " + productId);
            product.setQuantity(10);  // Sufficient stock
            product.setPrice(50.0);
            when(productRepo.findById(productId)).thenReturn(Optional.of(product));
            when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        }
        when(orderRepo.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(1L);
            return o;
        });
    }

    @When("the order service is called to create an order with these details")
    public void the_order_service_is_called_to_create_an_order_with_these_details() {
        try {
            createdOrder = orderService.createOrder(userEmail, productIds, quantities, totalAmount);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Then("the order service should return an order with user email {string}")
    public void the_order_service_should_return_an_order_with_user_email(String expectedEmail) {
        Assertions.assertNotNull(createdOrder);
        Assertions.assertEquals(expectedEmail, createdOrder.getUserEmail());
    }

    @Then("the order service should return an error message specifically {string}")
    public void the_order_service_should_return_an_error_message_specifically(String expectedMessage) {
        Assertions.assertNotNull(exception);
        Assertions.assertTrue(exception.getMessage().contains(expectedMessage));
    }

    // ----- Insufficient Stock Step -----

    @Given("the product with id {int} exists with insufficient stock")
    public void the_product_with_id_exists_with_insufficient_stock(Integer int1) {
        // Create a product with insufficient stock (for example, quantity 5)
        Product product = new Product();
        product.setId(int1.longValue());
        product.setProductName("Product " + int1);
        product.setQuantity(5);  // Insufficient if requested quantity > 5
        product.setPrice(50.0);
        when(productRepo.findById(int1.longValue())).thenReturn(Optional.of(product));
    }
}
