package Java.ecom.coding.servicetest;

import Java.ecom.coding.dto.*;

import Java.ecom.coding.enums.Roles;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    private UserRepo userRepo;


    public String userSignup(Signupdto signupdto) {
        if (userRepo.existsByEmail(signupdto.getEmail())) {
            return "Email already registered";
        }
        if (signupdto.getEmail().isBlank() ||
                signupdto.getFirstName().isBlank() ||
                signupdto.getLastName().isBlank() ||
                signupdto.getPassword().isBlank() ||
                signupdto.getRole().isBlank() ||
                signupdto.getPhoneNumber().isBlank()) {
            throw new IllegalArgumentException("Enter valid input");
        }

        Users user = new Users();
        user.setEmail(signupdto.getEmail());
        user.setFirstName(signupdto.getFirstName());
        user.setLastName(signupdto.getLastName());
        user.setPhoneNumber(signupdto.getPhoneNumber());
        user.setRole(signupdto.getRole());
        user.setPassword(signupdto.getPassword());



        userRepo.save(user);
        return "User signed up successfully!";
    }


    public ResponseEntity<String> login(Logindto logindto) {
        // Check for empty credentials first
        if (logindto.getEmail().isBlank() || logindto.getPassword().isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Enter valid credentials");
        }

        // Find user by email
        Users user = userRepo.findByEmail(logindto.getEmail());
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        // Check if user is blocked
        if (user.isBlocked()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Your account has been suspended. Please contact admin for assistance.");
        }

        // Verify credentials
        if (user.getEmail().equals(logindto.getEmail()) &&
                user.getPassword().equals(logindto.getPassword())) {
            return ResponseEntity.ok("User login successfully");
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Bad credentials");
    }



    public String updateRoles(RoledetailsDTO roledetailsDTO) {
        if(roledetailsDTO.getRole().equals(Roles.ADMIN)) {
            if (roledetailsDTO.getRole().isBlank() || roledetailsDTO.getEmail().isBlank()) {
                throw new IllegalArgumentException("Enter valid details");
            }
            Users user = userRepo.findByEmail(roledetailsDTO.getEmail());
            if (user == null) {
                throw new IllegalArgumentException("User not found");
            }
            if (user.getRole().equals(Roles.USER) || user.getRole().equals(Roles.ADMIN)) {
                if (user.getRole().equals(roledetailsDTO.getRole())) {
                    throw new IllegalArgumentException("Same role exist, choose a different role");
                }
                user.setRole(roledetailsDTO.getRole());
                userRepo.save(user);
                return "Role updated successfully for user :" + roledetailsDTO.getEmail();
            }
            throw new IllegalArgumentException("Error");
        }
        else {
            throw new IllegalArgumentException("Not Authorised");
        }
    }
    public String updateUserProfile(String email, UpdateUserProfileDto updateUserProfileDto) {
        // Retrieve user by email
        Users user = userRepo.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("User not found with email: " + email);
        }

        // Update fields only if non-null and non-blank
        if (updateUserProfileDto.getFirstName() != null && !updateUserProfileDto.getFirstName().isBlank()) {
            user.setFirstName(updateUserProfileDto.getFirstName());
        }
        if (updateUserProfileDto.getLastName() != null && !updateUserProfileDto.getLastName().isBlank()) {
            user.setLastName(updateUserProfileDto.getLastName());
        }
        if (updateUserProfileDto.getPhoneNumber() != null && !updateUserProfileDto.getPhoneNumber().isBlank()) {
            user.setPhoneNumber(updateUserProfileDto.getPhoneNumber());
        }


        userRepo.save(user);
        return "User profile updated successfully!";
    }

    public List<UserResponseDTO> getAllUsers(String username) {
        // Hardcoded admin check
        if (!"admin".equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Only admin can view all users");
        }

        return userRepo.findAll().stream()
                .map(user -> {
                    UserResponseDTO dto = new UserResponseDTO();
                    dto.setId(user.getId());
                    dto.setFirstName(user.getFirstName());
                    dto.setLastName(user.getLastName());
                    dto.setEmail(user.getEmail());
                    dto.setPhoneNumber(user.getPhoneNumber());
                    dto.setRole(user.getRole());
                    dto.setBlocked(user.isBlocked());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public String toggleBlockStatus(Long userId) {
        Users user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        // Toggle the isBlocked status (XOR-like operation)
        user.setBlocked(!user.isBlocked());

        userRepo.save(user);

        return "User " + userId + " is now " + (user.isBlocked() ? "blocked" : "unblocked");
    }

}
