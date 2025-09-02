package Java.ecom.coding.steps;

import Java.ecom.coding.dto.Logindto;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.UserService;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserLoginStep {

    private Logindto logindto;
    private ResponseEntity<String> response;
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

    @Given("the user has login details with email {string} and password {string}")
    public void the_user_has_login_details(String email, String password) {
        logindto = new Logindto(email, password);
    }

    @Given("a user with email {string} exists with password {string} and is not blocked")
    public void user_exists_not_blocked(String email, String password) {
        Users user = new Users();
        user.setEmail(email);
        user.setPassword(password);
        user.setBlocked(false);
        when(userRepo.findByEmail(email)).thenReturn(user);
    }

    @Given("no user exists with email {string}")
    public void no_user_exists(String email) {
        when(userRepo.findByEmail(email)).thenReturn(null);
    }

    @Given("a user with email {string} exists with password {string} and is blocked")
    public void user_exists_blocked(String email, String password) {
        Users user = new Users();
        user.setEmail(email);
        user.setPassword(password);
        user.setBlocked(true);
        when(userRepo.findByEmail(email)).thenReturn(user);
    }

    @When("the user submits the login form")
    public void the_user_submits_the_login_form() {
        response = userService.login(logindto);
    }

    @Then("the system should return a success message {string} with status code {int}")
    public void verify_success_message(String expectedMessage, Integer expectedStatus) {
        assertEquals(HttpStatus.valueOf(expectedStatus), response.getStatusCode());
        assertEquals(expectedMessage, response.getBody());
    }

    @Then("the system should return an error message {string} with status code {int}")
    public void verify_error_message(String expectedMessage, Integer expectedStatus) {
        assertEquals(HttpStatus.valueOf(expectedStatus), response.getStatusCode());
        assertEquals(expectedMessage, response.getBody());
    }
}
