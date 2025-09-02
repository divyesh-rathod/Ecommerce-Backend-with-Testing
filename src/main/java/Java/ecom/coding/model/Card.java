package Java.ecom.coding.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "CARD")
@Data
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_id")
    private Long cardId;

    // Foreign key reference to Users entity
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(name = "card_name", nullable = false)
    private String cardName;

    // Security code as a String with fixed length of 3 digits
    @Column(name = "security_code", nullable = false, length = 3)
    private String securityCode;

    // Expiry date stored as a LocalDate (format: YYYY-MM-DD)
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    // Card number as a String with fixed length of 16 digits
    @Column(name = "card_number", nullable = false, unique = true, length = 16)
    private String cardNumber;
}
