Feature: Admin Login
  As an admin, I want to log in securely so that I can access administrative functionalities

  Scenario: Successful admin login
    Given the admin has login details with email "admin@example.com" and password "adminpass"
    And an admin with email "admin@example.com" exists with password "adminpass" and is not blocked
    When the admin submits the login form
    Then the admin system should return a success message "User login successfully" with status code 200

  Scenario: Admin login with blank email
    Given the admin has login details with email "" and password "adminpass"
    When the admin submits the login form
    Then the admin system should return an error message "Enter valid credentials" with status code 400

  Scenario: Admin login with blank password
    Given the admin has login details with email "admin@example.com" and password ""
    When the admin submits the login form
    Then the admin system should return an error message "Enter valid credentials" with status code 400

  Scenario: Admin login with non-existent email
    Given the admin has login details with email "nonexistent@example.com" and password "adminpass"
    And no admin exists with email "nonexistent@example.com"
    When the admin submits the login form
    Then the admin system should return an error message "User not found" with status code 404

  Scenario: Admin login with blocked account
    Given the admin has login details with email "admin@example.com" and password "adminpass"
    And an admin with email "admin@example.com" exists with password "adminpass" and is blocked
    When the admin submits the login form
    Then the admin system should return an error message "Your account has been suspended. Please contact admin for assistance." with status code 403

  Scenario: Admin login with wrong password
    Given the admin has login details with email "admin@example.com" and password "wrongpass"
    And an admin with email "admin@example.com" exists with password "adminpass" and is not blocked
    When the admin submits the login form
    Then the admin system should return an error message "Bad credentials" with status code 401
