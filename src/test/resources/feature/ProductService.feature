Feature: Product Service
  This feature validates the core business logic for product operations via the service layer.

  # Adding Products
  Scenario: Admin successfully adds a product via product service
    Given the product service is provided with admin product details with name "Service Product", price 200.0, quantity 20, and image filename "service.jpg"
    When the product service is called with image content "service image content" for adding product
    Then the product service should return a success message specifically "Product added successfully!"

  Scenario: Non-admin attempts to add a product via product service
    Given the product service is provided with non-admin product details with username "USER", name "Service Product", price 200.0, quantity 20, and image filename "service.jpg"
    When the product service is called with image content "service image content" for adding product
    Then the product service should return an error message specifically "Only admin can add products"

  # Filtering Products
  Scenario: Retrieving products within a price range via product service returns matching products
    Given the product service repository contains products
    When the product service is called to get products by price range with minimum price 40.0 and maximum price 160.0
    Then the product service should return a product list with count greater than 0

  Scenario: Retrieving products within a price range via product service returns no products
    Given the product service repository contains products
    When the product service is called to get products by price range with minimum price 1000.0 and maximum price 2000.0
    Then the product service should return an empty product list

  # Listing Products
  Scenario: Listing all products via product service
    Given the product service repository contains products
    When the product service is called to list all products
    Then the product service should return a product list with count greater than 0

  # Deleting Products
  Scenario: Admin successfully deletes a product via product service
    Given the product service repository has a product with id 1
    When the product service is called to delete product with id 1 by admin
    Then the product service should return a success message specifically "Product deleted successfully!"

  Scenario: Admin attempts to delete a non-existent product via product service
    Given the product service repository does not have a product with id 99
    When the product service is called to delete product with id 99 by admin
    Then the product service should return an error message specifically "Product with id 99 does not exist"

  # Updating Products
  Scenario: Admin successfully updates a product via product service
    Given the product service repository has an existing product with id 1 and current name "Old Service Product", price 150.0, and quantity 10
    When the product service is called to update product with id 1 with new name "Updated Service Product", price 170.0, and quantity 12
    Then the product service should return a success message specifically "Product updated successfully!"

  Scenario: Admin attempts to update a non-existent product via product service
    Given the product service repository does not have a product with id 99 for update
    When the product service is called to update product with id 99 with new name "Updated Service Product", price 170.0, and quantity 12
    Then the product service should return an error message specifically "Product with id 99 does not exist"

  Scenario: Non-admin attempts to update a product via product service
    Given the product service is provided with a non-admin update request for product with id 1 and username "USER"
    When the product service is called to update product with id 1 with new name "Updated Service Product", price 170.0, and quantity 12
    Then the product service should return an error message specifically "Only admin can update products"
