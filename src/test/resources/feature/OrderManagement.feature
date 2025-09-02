Feature: Order Management
  This feature allows customers to view their past orders and place an order based on their cart contents.

  # Viewing Past Orders
  Scenario: Customer views past orders successfully
    Given orders exist for user email "customer@example.com"
    When the order service is called to get orders with product names for user email "customer@example.com"
    Then the order service should return an order list with count greater than 0

  Scenario: Customer views past orders when no orders exist
    Given no orders exist for user email "newcustomer@example.com"
    When the order service is called to get orders with product names for user email "newcustomer@example.com"
    Then the order service should return an order list with count equal to 0

  # Placing an Order
  Scenario: Customer successfully places an order based on cart contents
    Given the following order creation details:
      | userEmail             | productIds | quantities | totalAmount |
      | customer@example.com  | 100        | 2          | 150.0       |
    And products exist with sufficient stock for these product IDs
    When the order service is called to create an order with these details
    Then the order service should return an order with user email "customer@example.com"

  Scenario: Order placement fails due to insufficient stock
    Given the following order creation details:
      | userEmail             | productIds | quantities | totalAmount |
      | customer@example.com  | 100        | 10         | 500.0       |
    And the product with id 100 exists with insufficient stock
    When the order service is called to create an order with these details
    Then the order service should return an error message specifically "Not enough stock for product ID 100"
