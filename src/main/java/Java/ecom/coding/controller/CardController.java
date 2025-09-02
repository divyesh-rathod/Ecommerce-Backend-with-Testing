package Java.ecom.coding.controller;


import Java.ecom.coding.dto.AddCardDto;
import Java.ecom.coding.model.Card;
import Java.ecom.coding.servicetest.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController

public class CardController {

    @Autowired
    private CardService cardService;

    // Endpoint for adding a card. For example:
    // POST /cards/add/user@example.com with JSON body containing card details.
    @PostMapping("/card/add/{userEmail}")
    public String addCard(@PathVariable String userEmail, @RequestBody AddCardDto addCardDto) {
        return cardService.addCard(userEmail, addCardDto);
    }

    @GetMapping("/card/{userEmail}")
    public List<Card> getCardsByUserEmail(@PathVariable String userEmail) {
        return cardService.getCardsByUserEmail(userEmail);
    }
}
