package Java.ecom.coding.servicetest;

import Java.ecom.coding.dto.AddCardDto;
import Java.ecom.coding.model.Card;
import Java.ecom.coding.model.Users;
import Java.ecom.coding.repo.CardRepo;
import Java.ecom.coding.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class CardService {

    @Autowired
    private CardRepo cardRepo;

    @Autowired
    private UserRepo userRepo;

        public String addCard(String userEmail, AddCardDto addCardDto) {
            // Retrieve the user by email
            Users user = userRepo.findByEmail(userEmail);
            if (user == null) {
                throw new IllegalArgumentException("User not found with email: " + userEmail);
            }
    
            // Create a new Card entity
            Card card = new Card();
            card.setUser(user);
            card.setCardName(addCardDto.getCardName());
            card.setSecurityCode(addCardDto.getSecurityCode());
            card.setExpiryDate(addCardDto.getExpiryDate());
            card.setCardNumber(addCardDto.getCardNumber());
    
            // Save the card into the database
            cardRepo.save(card);
    
            return "Card added successfully!";
        }

    public List<Card> getCardsByUserEmail(String userEmail) {
        List<Card> cards = cardRepo.findByUser_Email(userEmail);
        if (cards.isEmpty()) {
            return Collections.emptyList();
        }
        return cards;
    }

}
