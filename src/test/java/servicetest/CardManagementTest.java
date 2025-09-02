package servicetest;

import Java.ecom.coding.dto.AddCardDto;
import Java.ecom.coding.model.Card;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.CardRepo;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.CardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CardManagementTest {

    @Mock
    private CardRepo cardRepo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private CardService cardService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // Happy Path: Successfully add a card
    @Test
    public void testAddCardSuccess() {
        String userEmail = "customer@example.com";
        AddCardDto dto = new AddCardDto();
        dto.setCardName("Visa Platinum");
        dto.setCardNumber("1234567812345678"); // 16-digit
        dto.setExpiryDate(LocalDate.now().plusYears(2));
        dto.setSecurityCode("123"); // 3-digit

        Users user = new Users();
        user.setEmail(userEmail);
        // Simulate that the user exists
        when(userRepo.findByEmail(userEmail)).thenReturn(user);
        // Simulate saving the card returns a card instance
        when(cardRepo.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String result = cardService.addCard(userEmail, dto);
        assertEquals("Card added successfully!", result);
        verify(cardRepo, times(1)).save(any(Card.class));
    }

    // Unhappy Path: User not found
    @Test
    public void testAddCardUserNotFound() {
        String userEmail = "nonexistent@example.com";
        AddCardDto dto = new AddCardDto();
        dto.setCardName("MasterCard");
        dto.setCardNumber("8765432187654321");
        dto.setExpiryDate(LocalDate.now().plusYears(1));
        dto.setSecurityCode("321");

        when(userRepo.findByEmail(userEmail)).thenReturn(null);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            cardService.addCard(userEmail, dto);
        });
        assertEquals("User not found with email: " + userEmail, ex.getMessage());
    }

    // Test retrieving cards for a user – non-empty list
    @Test
    public void testGetCardsByUserEmail_WithCards() {
        String userEmail = "customer@example.com";
        Card card1 = new Card();
        card1.setCardId(1L);
        card1.setCardName("Visa Platinum");
        // (Assume more fields are set as needed)

        when(cardRepo.findByUser_Email(userEmail)).thenReturn(Arrays.asList(card1));

        List<Card> cards = cardService.getCardsByUserEmail(userEmail);
        assertNotNull(cards);
        assertFalse(cards.isEmpty());
        assertEquals(1, cards.size());
    }

    // Test retrieving cards for a user – empty list
    @Test
    public void testGetCardsByUserEmail_NoCards() {
        String userEmail = "newcustomer@example.com";
        when(cardRepo.findByUser_Email(userEmail)).thenReturn(Collections.emptyList());

        List<Card> cards = cardService.getCardsByUserEmail(userEmail);
        assertNotNull(cards);
        assertTrue(cards.isEmpty());
    }
}
