Feature: User Login
  As a User, I want to login to my account so that I can access personalized features

  Scenario: Successful login
    Given the user has login details with email "john.doe@example.com" and password "password123"
    And a user with email "john.doe@example.com" exists with password "password123" and is not blocked
    When the user submits the login form
    Then the system should return a success message "User login successfully" with status code 200

  Scenario: Login with blank email
    Given the user has login details with email "" and password "password123"
    When the user submits the login form
    Then the system should return an error message "Enter valid credentials" with status code 400

  Scenario: Login with blank password
    Given the user has login details with email "john.doe@example.com" and password ""
    When the user submits the login form
    Then the system should return an error message "Enter valid credentials" with status code 400

  Scenario: Login for non-existent user
    Given the user has login details with email "unknown@example.com" and password "password123"
    And no user exists with email "unknown@example.com"
    When the user submits the login form
    Then the system should return an error message "User not found" with status code 404

  Scenario: Login for blocked user
    Given the user has login details with email "blocked@example.com" and password "password123"
    And a user with email "blocked@example.com" exists with password "password123" and is blocked
    When the user submits the login form
    Then the system should return an error message "Your account has been suspended. Please contact admin for assistance." with status code 403

  Scenario: Login with invalid credentials
    Given the user has login details with email "john.doe@example.com" and password "wrongpassword"
    And a user with email "john.doe@example.com" exists with password "password123" and is not blocked
    When the user submits the login form
    Then the system should return an error message "Bad credentials" with status code 401
