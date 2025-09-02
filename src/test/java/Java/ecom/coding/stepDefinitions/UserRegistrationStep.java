package Java.ecom.coding.steps;

import Java.ecom.coding.dto.Signupdto;
import Java.ecom.coding.enums.Roles;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.UserService;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;

import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserRegistrationStep {

    private Signupdto signupdto;
    private String response;
    private Exception exception;
    private UserRepo userRepo;
    private UserService userService;

    @Before
    public void setup() {
        userRepo = Mockito.mock(UserRepo.class);
        userService = new UserService();
        // Inject the mocked userRepo into userService using reflection
        try {
            java.lang.reflect.Field field = UserService.class.getDeclaredField("userRepo");
            field.setAccessible(true);
            field.set(userService, userRepo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Given("the user has valid registration details with firstName {string}, lastName {string}, email {string}, phoneNumber {string}, password {string}, and role {string}")
    public void the_user_has_valid_registration_details(String firstName, String lastName, String email, String phoneNumber, String password, String role) {
        signupdto = new Signupdto(firstName, lastName, email, phoneNumber, password, Roles.valueOf(role));
    }

    @Given("the user has registration details with firstName {string}, lastName {string}, email {string}, phoneNumber {string}, password {string}, and role {string}")
    public void the_user_has_registration_details(String firstName, String lastName, String email, String phoneNumber, String password, String role) {
        signupdto = new Signupdto(firstName, lastName, email, phoneNumber, password, Roles.valueOf(role));
    }

    @Given("the email {string} is already registered")
    public void the_email_is_already_registered(String email) {
        // Configure the mock to simulate that this email is already registered
        when(userRepo.existsByEmail(email)).thenReturn(true);
    }

    @When("the user submits the registration form")
    public void the_user_submits_the_registration_form() {
        try {
            // If not already registered, ensure the repository returns false and simulate saving
            if (!userRepo.existsByEmail(signupdto.getEmail())) {
                when(userRepo.existsByEmail(signupdto.getEmail())).thenReturn(false);
                when(userRepo.save(any(Users.class))).thenReturn(new Users());
            }
            response = userService.userSignup(signupdto);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Then("the system should return a success message {string}")
    public void the_system_should_return_a_success_message(String expectedMessage) {
        assertEquals(expectedMessage, response);
    }

    @Then("the system should return a message {string}")
    public void the_system_should_return_a_message(String expectedMessage) {
        assertEquals(expectedMessage, response);
    }

    @Then("the system should throw an error {string}")
    public void the_system_should_throw_an_error(String expectedError) {
        assertNotNull(exception);
        assertEquals(expectedError, exception.getMessage());
    }
}
