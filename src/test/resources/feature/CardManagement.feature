Feature: Card Management
  As a customer, I want to do payment with Card so that I can quickly checkout my order.

  # Adding a Card
  Scenario: Successfully adding a card
    Given the card service is provided with valid card details with card name "Visa Platinum", card number "1234567812345678", expiry date "2030-12-31", and security code "123" for user "customer@example.com"
    When the card service is called to add the card
    Then the card service should return a success message "Card added successfully!"

  Scenario: Failing to add a card because user not found
    Given the card service is provided with valid card details with card name "MasterCard", card number "8765432187654321", expiry date "2028-06-30", and security code "321" for user "nonexistent@example.com"
    When the card service is called to add the card
    Then the card service should return an error message "User not found with email: nonexistent@example.com"

  # Viewing Cards
  Scenario: Retrieving saved cards for a customer
    Given cards exist for user email "customer@example.com"
    When the card service is called to retrieve cards for user email "customer@example.com"
    Then the card service should return a card list with count greater than 0

  Scenario: Retrieving cards for a customer with no saved cards
    Given no cards exist for user email "newcustomer@example.com"
    When the card service is called to retrieve cards for user email "newcustomer@example.com"
    Then the card service should return a card list with count equal to 0
