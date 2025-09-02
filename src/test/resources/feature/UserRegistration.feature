Feature: User Registration
  As a User, I want to register an account so that I can create my profile and start shopping

  # Successful Registration Scenario
  Scenario: Successful registration
    Given the user has valid registration details with firstName "John", lastName "Doe", email "john.doe@example.com", phoneNumber "1234567890", password "password123", and role "USER"
    When the user submits the registration form
    Then the system should return a success message "User signed up successfully!"

  # Duplicate Email Scenario
  Scenario: Registration with already registered email
    Given the user has registration details with firstName "Jane", lastName "Doe", email "jane.doe@example.com", phoneNumber "0987654321", password "password123", and role "USER"
    And the email "jane.doe@example.com" is already registered
    When the user submits the registration form
    Then the system should return a message "Email already registered"

  # Registration with Missing/Blank Fields Scenario (using Scenario Outline)
  Scenario Outline: Registration with missing required field
    Given the user has registration details with firstName "<firstName>", lastName "<lastName>", email "<email>", phoneNumber "<phoneNumber>", password "<password>", and role "USER"
    When the user submits the registration form
    Then the system should throw an error "Enter valid input"

    Examples:
      | firstName | lastName | email                   | phoneNumber  | password    |
      |           | Doe      | john.doe@example.com    | 1234567890   | password123 |
      | John      |          | john.doe@example.com    | 1234567890   | password123 |
      | John      | Doe      |                         | 1234567890   | password123 |
      | John      | Doe      | john.doe@example.com    |             | password123 |
      | John      | Doe      | john.doe@example.com    | 1234567890   |             |
