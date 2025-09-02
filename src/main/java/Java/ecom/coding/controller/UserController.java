package Java.ecom.coding.controller;

import Java.ecom.coding.dto.Logindto;

import Java.ecom.coding.dto.Signupdto;
import Java.ecom.coding.dto.UserResponseDTO;
import Java.ecom.coding.servicetest.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {
    @Autowired
    private UserService userService;
    // API endpoint for user signup
    @PostMapping("/signup")
    public String signup(@RequestBody Signupdto signupdto) {
        return userService.userSignup(signupdto);
    }

    // API endpoint for user login
    @PostMapping("/user/login")
    public ResponseEntity<String> login(@RequestBody Logindto logindto) {
        return userService.login(logindto);
    }

    // API endpoint to check server status (ping)
    @GetMapping("api")
    public String ping() {
        return "server is running";
    }

    // API endpoint to retrieve all users based on username filter
    @GetMapping("users/{username}")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers(@PathVariable String username) {
        List<UserResponseDTO> users = userService.getAllUsers(username);
        return ResponseEntity.ok(users);
    }

    // API endpoint to toggle the block status of a user
    @PutMapping("/toggle-block/{userId}")
    public ResponseEntity<String> toggleUserBlockStatus(@PathVariable Long userId) {
        String result = userService.toggleBlockStatus(userId);
        return ResponseEntity.ok(result);
    }

}
