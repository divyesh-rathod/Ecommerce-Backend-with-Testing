package servicetest;

import Java.ecom.coding.dto.Logindto;
import Java.ecom.coding.dto.RoledetailsDTO;
import Java.ecom.coding.dto.UpdateUserProfileDto;
import Java.ecom.coding.dto.UserResponseDTO;
import Java.ecom.coding.enums.Roles;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserLoginTest {

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // --- Existing login tests ---

    // Scenario: Successful login (happy path)
    @Test
    public void testLoginSuccess() {
        Logindto logindto = new Logindto("john.doe@example.com", "password123");
        Users user = new Users();
        user.setEmail("john.doe@example.com");
        user.setPassword("password123");
        user.setBlocked(false);

        when(userRepo.findByEmail("john.doe@example.com")).thenReturn(user);

        ResponseEntity<String> response = userService.login(logindto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("User login successfully", response.getBody());
    }

    // Scenario: Blank email returns BAD_REQUEST
    @Test
    public void testLoginBlankEmail() {
        Logindto logindto = new Logindto("", "password123");
        ResponseEntity<String> response = userService.login(logindto);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Enter valid credentials", response.getBody());
    }

    // Scenario: Blank password returns BAD_REQUEST
    @Test
    public void testLoginBlankPassword() {
        Logindto logindto = new Logindto("john.doe@example.com", "");
        ResponseEntity<String> response = userService.login(logindto);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Enter valid credentials", response.getBody());
    }

    // Scenario: Non-existent user
    @Test
    public void testLoginUserNotFound() {
        Logindto logindto = new Logindto("unknown@example.com", "password123");
        when(userRepo.findByEmail("unknown@example.com")).thenReturn(null);

        ResponseEntity<String> response = userService.login(logindto);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", response.getBody());
    }

    // Scenario: Blocked user
    @Test
    public void testLoginBlockedUser() {
        Logindto logindto = new Logindto("blocked@example.com", "password123");
        Users user = new Users();
        user.setEmail("blocked@example.com");
        user.setPassword("password123");
        user.setBlocked(true);

        when(userRepo.findByEmail("blocked@example.com")).thenReturn(user);

        ResponseEntity<String> response = userService.login(logindto);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Your account has been suspended. Please contact admin for assistance.", response.getBody());
    }

    // Scenario: Wrong password (bad credentials)
    @Test
    public void testLoginBadCredentials() {
        Logindto logindto = new Logindto("john.doe@example.com", "wrongpassword");
        Users user = new Users();
        user.setEmail("john.doe@example.com");
        user.setPassword("password123"); // Correct password
        user.setBlocked(false);

        when(userRepo.findByEmail("john.doe@example.com")).thenReturn(user);

        ResponseEntity<String> response = userService.login(logindto);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Bad credentials", response.getBody());
    }

    // --- Additional tests to increase coverage ---

    // Test updateRoles - Successful update when changing role
    @Test
    public void testUpdateRolesSuccess() {
        // Use ADMIN for both the DTO and the user to trigger the same role check branch.
        RoledetailsDTO dto = new RoledetailsDTO();
        dto.setEmail("user@example.com");
        dto.setRole(Roles.ADMIN);

        Users user = new Users();
        user.setEmail("user@example.com");
        user.setRole(Roles.USER);

        when(userRepo.findByEmail("user@example.com")).thenReturn(user);

        String result = userService.updateRoles(dto);
        assertEquals("Role updated successfully for user :user@example.com", result);
        assertEquals(Roles.ADMIN, user.getRole());
    }

    // Test updateRoles - Unhappy: Same role exists
    @Test
    public void testUpdateRolesSameRole() {
        RoledetailsDTO dto = new RoledetailsDTO();
        dto.setEmail("user@example.com");
        dto.setRole(Roles.ADMIN);

        Users user = new Users();
        user.setEmail("user@example.com");
        user.setRole(Roles.ADMIN);

        when(userRepo.findByEmail("user@example.com")).thenReturn(user);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.updateRoles(dto);
        });
        assertEquals("Same role exist, choose a different role", ex.getMessage());
    }

    // Test updateUserProfile - Successful update
    @Test
    public void testUpdateUserProfileSuccess() {
        String email = "user@example.com";
        UpdateUserProfileDto updateDto = new UpdateUserProfileDto();
        updateDto.setFirstName("NewFirst");
        updateDto.setLastName("NewLast");
        updateDto.setPhoneNumber("1234567890");

        Users user = new Users();
        user.setEmail(email);
        user.setFirstName("OldFirst");
        user.setLastName("OldLast");
        user.setPhoneNumber("0987654321");

        when(userRepo.findByEmail(email)).thenReturn(user);
        when(userRepo.save(user)).thenReturn(user);

        String result = userService.updateUserProfile(email, updateDto);
        assertEquals("User profile updated successfully!", result);
        assertEquals("NewFirst", user.getFirstName());
        assertEquals("NewLast", user.getLastName());
        assertEquals("1234567890", user.getPhoneNumber());
    }

    // Test updateUserProfile - Unhappy: User not found
    @Test
    public void testUpdateUserProfileUserNotFound() {
        String email = "unknown@example.com";
        UpdateUserProfileDto updateDto = new UpdateUserProfileDto();
        updateDto.setFirstName("NewFirst");

        when(userRepo.findByEmail(email)).thenReturn(null);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.updateUserProfile(email, updateDto);
        });
        assertEquals("User not found with email: " + email, ex.getMessage());
    }

    // Test getAllUsers - Successful retrieval (admin request)
    @Test
    public void testGetAllUsersSuccess() {
        Users admin = new Users();
        admin.setId(1L);
        admin.setEmail("admin@example.com");
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setPhoneNumber("1112223333");
        admin.setRole(Roles.ADMIN);
        admin.setBlocked(false);

        when(userRepo.findAll()).thenReturn(Arrays.asList(admin));
        List<UserResponseDTO> users = userService.getAllUsers("admin");
        assertNotNull(users);
        assertEquals(1, users.size());
        assertEquals("admin@example.com", users.get(0).getEmail());
    }

    // Test getAllUsers - Unhappy: non-admin request
    @Test
    public void testGetAllUsersNonAdmin() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.getAllUsers("user");
        });
        assertEquals("Only admin can view all users", ex.getMessage());
    }

    // Test toggleBlockStatus - Successful toggle
    @Test
    public void testToggleBlockStatusSuccess() {
        Users user = new Users();
        user.setId(1L);
        user.setBlocked(false);

        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(userRepo.save(user)).thenReturn(user);

        String result = userService.toggleBlockStatus(1L);
        assertEquals("User 1 is now blocked", result);
        assertTrue(user.isBlocked());
    }

    // Test toggleBlockStatus - Unhappy: User not found
    @Test
    public void testToggleBlockStatusUserNotFound() {
        when(userRepo.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.toggleBlockStatus(1L);
        });
        assertEquals("User not found with id: 1", ex.getMessage());
    }
}

