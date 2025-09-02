package Java.ecom.coding.steps;

import Java.ecom.coding.dto.AddCardDto;
import Java.ecom.coding.model.Card;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.CardRepo;
import Java.ecom.coding.repo.UserRepo;
import Java.ecom.coding.servicetest.CardService;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mockito;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

public class CardManagementStep {

    private CardService cardService;
    private CardRepo cardRepo;
    private UserRepo userRepo;

    private String responseMessage;
    private List<Card> cardList;
    private Exception exception;
    private AddCardDto addCardDto;
    private String userEmail;

    @Before
    public void setup() {
        cardRepo = Mockito.mock(CardRepo.class);
        userRepo = Mockito.mock(UserRepo.class);
        cardService = new CardService();
        // Inject mocks into cardService via reflection
        try {
            java.lang.reflect.Field field1 = CardService.class.getDeclaredField("cardRepo");
            field1.setAccessible(true);
            field1.set(cardService, cardRepo);
            java.lang.reflect.Field field2 = CardService.class.getDeclaredField("userRepo");
            field2.setAccessible(true);
            field2.set(cardService, userRepo);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    // ----- Adding Card Steps -----

    @Given("the card service is provided with valid card details with card name {string}, card number {string}, expiry date {string}, and security code {string} for user {string}")
    public void the_card_service_is_provided_with_valid_card_details(String cardName, String cardNumber, String expiryDate, String securityCode, String email) {
        addCardDto = new AddCardDto();
        addCardDto.setCardName(cardName);
        addCardDto.setCardNumber(cardNumber);
        addCardDto.setExpiryDate(LocalDate.parse(expiryDate));
        addCardDto.setSecurityCode(securityCode);
        userEmail = email;
        // Simulate that if email is "customer@example.com", user exists; otherwise, user is not found.
        if ("customer@example.com".equals(email)) {
            Users user = new Users();
            user.setEmail(email);
            when(userRepo.findByEmail(email)).thenReturn(user);
        } else {
            when(userRepo.findByEmail(email)).thenReturn(null);
        }
    }

    @When("the card service is called to add the card")
    public void the_card_service_is_called_to_add_the_card() {
        try {
            responseMessage = cardService.addCard(userEmail, addCardDto);
        } catch(Exception e) {
            exception = e;
        }
    }

    @Then("the card service should return a success message {string}")
    public void the_card_service_should_return_a_success_message(String expectedMessage) {
        Assertions.assertEquals(expectedMessage, responseMessage);
    }

    @Then("the card service should return an error message {string}")
    public void the_card_service_should_return_an_error_message(String expectedMessage) {
        Assertions.assertNotNull(exception);
        Assertions.assertEquals(expectedMessage, exception.getMessage());
    }

    // ----- Viewing Cards Steps -----

    @Given("cards exist for user email {string}")
    public void cards_exist_for_user_email(String email) {
        userEmail = email;
        Card card = new Card();
        card.setCardId(1L);
        card.setCardName("Visa Platinum");
        // Other fields can be set as needed
        when(cardRepo.findByUser_Email(email)).thenReturn(Arrays.asList(card));
    }

    @Given("no cards exist for user email {string}")
    public void no_cards_exist_for_user_email(String email) {
        userEmail = email;
        when(cardRepo.findByUser_Email(email)).thenReturn(Collections.emptyList());
    }

    @When("the card service is called to retrieve cards for user email {string}")
    public void the_card_service_is_called_to_retrieve_cards_for_user_email(String email) {
        cardList = cardService.getCardsByUserEmail(email);
    }

    @Then("the card service should return a card list with count greater than {int}")
    public void the_card_service_should_return_a_card_list_with_count_greater_than(Integer count) {
        Assertions.assertNotNull(cardList);
        Assertions.assertTrue(cardList.size() > count);
    }

    @Then("the card service should return a card list with count equal to {int}")
    public void the_card_service_should_return_a_card_list_with_count_equal_to(Integer count) {
        Assertions.assertNotNull(cardList);
        Assertions.assertEquals(count.intValue(), cardList.size());
    }
}
