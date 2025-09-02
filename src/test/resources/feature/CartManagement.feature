Feature: Cart Management
  As a customer, I want to add products to my cart so that I can compile items I intend to purchase.

  # Adding Products to Cart
  Scenario: Successfully adding a product to the cart
    Given a product named "Test Product" exists with price 50.0 and available quantity 5
    And the customer with user id 1 wants to add "Test Product" with quantity 2 to the cart
    When the cart service is called to add items to cart
    Then the cart service should return a success message "Item added to cart successfully!"

  Scenario: Adding a non-existent product to the cart
    Given no product named "NonExistent Product" exists
    And the customer with user id 1 wants to add "NonExistent Product" with quantity 1 to the cart
    When the cart service is called to add items to cart
    Then the cart service should return a message "Product not found!"

  Scenario: Adding a product with insufficient stock to the cart
    Given a product named "Test Product" exists with price 50.0 and available quantity 3
    And the customer with user id 1 wants to add "Test Product" with quantity 5 to the cart
    When the cart service is called to add items to cart
    Then the cart service should return a message "Insufficient stock available!"

  Scenario: Adding a product with exactly matching stock (edge case)
    Given a product named "Exact Stock Product" exists with price 20.0 and available quantity 5
    And the customer with user id 1 wants to add "Exact Stock Product" with quantity 5 to the cart
    When the cart service is called to add items to cart
    Then the cart service should return a message "Not able to add product"

  # Deleting Items from Cart
  Scenario: Successfully deleting a cart item
    Given a cart item with id 10 exists in the cart repository
    When the cart service is called to delete the cart item with id 10
    Then the cart service should return a message "Cart item deleted successfully!"

  Scenario: Deleting a non-existent cart item
    Given no cart item with id 10 exists in the cart repository
    When the cart service is called to delete the cart item with id 10
    Then the cart service should return a message "Cart item not found"

  # Checkout
  Scenario: Checking out the cart successfully
    Given the cart repository contains items for user id 1
    When the cart service is called to checkout for user id 1
    Then the cart service should return a checkout response with total price greater than 0
