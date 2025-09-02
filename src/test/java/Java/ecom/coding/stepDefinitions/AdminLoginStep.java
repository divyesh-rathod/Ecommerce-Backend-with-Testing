package Java.ecom.coding.steps;

import Java.ecom.coding.dto.Logindto;
import Java.ecom.coding.enums.Roles;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.UserService;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AdminLoginStep {

    private Logindto logindto;
    private ResponseEntity<String> response;
    private UserRepo userRepo;
    private UserService userService;

    @Before
    public void setup() {
        userRepo = Mockito.mock(UserRepo.class);
        userService = new UserService();
        // Inject the mocked userRepo into userService via reflection
        try {
            java.lang.reflect.Field field = UserService.class.getDeclaredField("userRepo");
            field.setAccessible(true);
            field.set(userService, userRepo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Given("the admin has login details with email {string} and password {string}")
    public void the_admin_has_login_details(String email, String password) {
        logindto = new Logindto(email, password);
    }

    @Given("an admin with email {string} exists with password {string} and is not blocked")
    public void admin_exists_not_blocked(String email, String password) {
        Users admin = new Users();
        admin.setEmail(email);
        admin.setPassword(password);
        admin.setBlocked(false);
        admin.setRole(Roles.ADMIN);
        when(userRepo.findByEmail(email)).thenReturn(admin);
    }

    @Given("no admin exists with email {string}")
    public void no_admin_exists(String email) {
        when(userRepo.findByEmail(email)).thenReturn(null);
    }

    @Given("an admin with email {string} exists with password {string} and is blocked")
    public void admin_exists_blocked(String email, String password) {
        Users admin = new Users();
        admin.setEmail(email);
        admin.setPassword(password);
        admin.setBlocked(true);
        admin.setRole(Roles.ADMIN);
        when(userRepo.findByEmail(email)).thenReturn(admin);
    }

    @When("the admin submits the login form")
    public void the_admin_submits_the_login_form() {
        response = userService.login(logindto);
    }

    @Then("the admin system should return a success message {string} with status code {int}")
    public void verify_admin_success_message(String expectedMessage, Integer expectedStatus) {
        assertEquals(HttpStatus.valueOf(expectedStatus), response.getStatusCode());
        assertEquals(expectedMessage, response.getBody());
    }

    @Then("the admin system should return an error message {string} with status code {int}")
    public void verify_admin_error_message(String expectedMessage, Integer expectedStatus) {
        assertEquals(HttpStatus.valueOf(expectedStatus), response.getStatusCode());
        assertEquals(expectedMessage, response.getBody());
    }
}
