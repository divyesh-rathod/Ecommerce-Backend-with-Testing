//package Java.ecom.coding;
//
//import Java.ecom.coding.dto.Signupdto;
//import Java.ecom.coding.enums.Roles;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//public class UserIntegrationTest extends SpringIntegrationTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    // ObjectMapper converts Java objects to JSON
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    // Happy case: valid signup should return a success response
//    @Test
//    public void testUserSignupSuccess() throws Exception {
//        Signupdto signupdto = new Signupdto();
//        signupdto.setFirstName("John");
//        signupdto.setLastName("Doe");
//        signupdto.setEmail("johndoe@example.com");
//        signupdto.setPhoneNumber("1234567890");
//        signupdto.setPassword("StrongPassword123");
//        signupdto.setRole(Roles.USER);
//
//        mockMvc.perform(post("/api/auth/signup")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(signupdto)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.message").value("User Account Created successfully"))
//                .andExpect(jsonPath("$.role").value("USER"));
//    }
//
//    // Unhappy case: signup should fail when the email is empty
//    @Test
//    public void testUserSignupFailureEmptyEmail() throws Exception {
//        Signupdto signupdto = new Signupdto();
//        signupdto.setFirstName("John");
//        signupdto.setLastName("Doe");
//        signupdto.setEmail(""); // empty email
//        signupdto.setPhoneNumber("1234567890");
//        signupdto.setPassword("StrongPassword123");
//        signupdto.setRole(Roles.USER);
//
//        mockMvc.perform(post("/api/auth/signup")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(signupdto)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.error").value("Email cannot be empty"));
//    }
//}
