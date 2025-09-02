package servicetest;

import Java.ecom.coding.dto.Signupdto;
import Java.ecom.coding.enums.Roles;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserRegistrationTest {

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // Scenario: Successful registration with all valid inputs
    @Test
    public void testUserSignupSuccess() {
        Signupdto signupdto = new Signupdto("John", "Doe", "john.doe@example.com", "1234567890", "password123", Roles.USER);
        when(userRepo.existsByEmail(signupdto.getEmail())).thenReturn(false);
        when(userRepo.save(any(Users.class))).thenReturn(new Users());

        String result = userService.userSignup(signupdto);
        assertEquals("User signed up successfully!", result);
        verify(userRepo, times(1)).save(any(Users.class));
    }

    // Scenario: Registration fails when email is already registered
    @Test
    public void testUserSignupAlreadyRegistered() {
        Signupdto signupdto = new Signupdto("Jane", "Doe", "jane.doe@example.com", "0987654321", "password123", Roles.USER);
        when(userRepo.existsByEmail(signupdto.getEmail())).thenReturn(true);

        String result = userService.userSignup(signupdto);
        assertEquals("Email already registered", result);
        verify(userRepo, never()).save(any(Users.class));
    }

    // Scenario: Registration fails when email is blank
    @Test
    public void testUserSignupBlankEmail() {
        Signupdto signupdto = new Signupdto("John", "Doe", "", "1234567890", "password123", Roles.USER);
        when(userRepo.existsByEmail("")).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> userService.userSignup(signupdto));
        assertEquals("Enter valid input", exception.getMessage());
        verify(userRepo, never()).save(any(Users.class));
    }

    // Scenario: Registration fails when firstName is blank
    @Test
    public void testUserSignupBlankFirstName() {
        Signupdto signupdto = new Signupdto("", "Doe", "john.doe@example.com", "1234567890", "password123", Roles.USER);
        when(userRepo.existsByEmail(signupdto.getEmail())).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> userService.userSignup(signupdto));
        assertEquals("Enter valid input", exception.getMessage());
        verify(userRepo, never()).save(any(Users.class));
    }

    // Scenario: Registration fails when lastName is blank
    @Test
    public void testUserSignupBlankLastName() {
        Signupdto signupdto = new Signupdto("John", "", "john.doe@example.com", "1234567890", "password123", Roles.USER);
        when(userRepo.existsByEmail(signupdto.getEmail())).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> userService.userSignup(signupdto));
        assertEquals("Enter valid input", exception.getMessage());
        verify(userRepo, never()).save(any(Users.class));
    }

    // Scenario: Registration fails when password is blank
    @Test
    public void testUserSignupBlankPassword() {
        Signupdto signupdto = new Signupdto("John", "Doe", "john.doe@example.com", "1234567890", "", Roles.USER);
        when(userRepo.existsByEmail(signupdto.getEmail())).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> userService.userSignup(signupdto));
        assertEquals("Enter valid input", exception.getMessage());
        verify(userRepo, never()).save(any(Users.class));
    }

    // Scenario: Registration fails when phoneNumber is blank
    @Test
    public void testUserSignupBlankPhoneNumber() {
        Signupdto signupdto = new Signupdto("John", "Doe", "john.doe@example.com", "", "password123", Roles.USER);
        when(userRepo.existsByEmail(signupdto.getEmail())).thenReturn(false);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> userService.userSignup(signupdto));
        assertEquals("Enter valid input", exception.getMessage());
        verify(userRepo, never()).save(any(Users.class));
    }
}
