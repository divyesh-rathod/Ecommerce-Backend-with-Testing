Feature: Product Management
  This feature covers product management functionalities for both admins and users.

  # Product Creation by Admin
  Scenario: Admin successfully adds a new product
    Given the admin has product details with name "Test Product", price 100.0, quantity 10, and image filename "image.jpg"
    When the admin submits the add product form with image content "dummy image content"
    Then the product system should return a success message "Product added successfully!"

  Scenario: Non-admin attempts to add a product
    Given a non-admin user with username "USER" attempts to add product details with name "Test Product", price 100.0, quantity 10, and image filename "image.jpg"
    When the non-admin submits the add product form with image content "dummy image content"
    Then the product system should return an error message "Only admin can add products"

  # Filtering Products
  Scenario: User filters products within a price range and finds matching products
    Given there are products available in the system
    When the user filters products with minimum price 50.0 and maximum price 150.0
    Then the product system should return a list of products with count greater than 0

  Scenario: User filters products with no matching products
    Given there are products available in the system
    When the user filters products with minimum price 1000.0 and maximum price 2000.0
    Then the product system should return an empty product list

  # Listing All Products
  Scenario: User views all products
    Given there are products available in the system
    When the user requests to list all products
    Then the product system should return a list of products with count greater than 0

  # Deleting a Product by Admin
  Scenario: Admin successfully deletes a product
    Given the admin has a product with id 1 that exists
    When the admin submits a delete product request for product id 1
    Then the product system should return a success message "Product deleted successfully!"

  Scenario: Admin attempts to delete a non-existent product
    Given the admin attempts to delete a product with id 99 that does not exist
    When the admin submits a delete product request for product id 99
    Then the product system should return an error message "Product with id 99 does not exist"

  # Updating a Product by Admin
  Scenario: Admin successfully updates a product
    Given the admin has an existing product with id 1 and current name "Old Product", price 100.0, and quantity 10
    When the admin updates the product with id 1 to have name "Updated Product", price 120.0, and quantity 15
    Then the product system should return a success message "Product updated successfully!"

  Scenario: Admin attempts to update a non-existent product
    Given the admin attempts to update a product with id 99 that does not exist
    When the admin updates the product with id 99 to have name "Updated Product", price 120.0, and quantity 15
    Then the product system should return an error message "Product with id 99 does not exist"

  Scenario: Non-admin attempts to update a product
    Given a non-admin user with username "USER" attempts to update product with id 1
    When the non-admin submits an update request for product id 1
    Then the product system should return an error message "Only admin can update products"
