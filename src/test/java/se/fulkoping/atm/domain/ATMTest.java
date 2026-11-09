package se.fulkoping.atm.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.fulkoping.atm.port.Bank;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ATMTest {

    @Mock
    private Bank bank;

    private ATM atm;

    @BeforeEach
    void setUp() {
        atm = new ATM(bank);
    }

    //Test 1
    @Test //Test
    @DisplayName("Returns false when card is locked")//Name for test
    void insertCard_returnsFalseWhenCardIsLocked() {
        String cardId = "card-123"; //Serie nr for card
        when(bank.isCardLocked(cardId)).thenReturn(true); //Mockito, if card is locked, return true

        boolean result = atm.insertCard(cardId);

        assertFalse(result);
        verify(bank).isCardLocked(cardId); //Checks if card was locked
    }

    @Test
    @DisplayName("Returns true when card is not locked")
    void insertCard_returnsTrueWhenCardIsNotLocked() {
        String cardId = "card-456";
        when(bank.isCardLocked(cardId)).thenReturn(false);//Mockito, if card is locked, return false (card is not locked)

        boolean result = atm.insertCard(cardId); //inserting card

        assertTrue(result); //card is not locked
        verify(bank).isCardLocked(cardId);
    }

    //Test 2
    @Test
    @DisplayName("Logs in and resets failed attempts when the PIN is correct")
    void enterPin_logsInAndResetsFailedAttemptsWhenPinIsCorrect() {
        String cardId = "card-789";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Mockito, card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(true); //Mockito, card pin is correct

        atm.insertCard(cardId); //inserting card
        boolean result = atm.enterPin(pin); //Enter pin for card, saves in variable result

        assertTrue(result); //PIN should be correct
        assertTrue(atm.isLoggedIn());
        verify(bank).isCardLocked(cardId);
        verify(bank).verifyPin(cardId, pin);
        verify(bank).resetFailedAttempts(cardId);
    }

    @Test
    @DisplayName("Registrerar första felaktiga PIN-försöket")
    void enterPin_recordsFirstFailedPinAttempt() {
        // Arrange
        String cardId = "card-101";
        String pin = "0000";
        when(bank.isCardLocked(cardId)).thenReturn(false);
        when(bank.verifyPin(cardId, pin)).thenReturn(false);
        lenient().when(bank.getFailedAttempts(cardId)).thenReturn(0);

        // Act
        boolean cardInserted = atm.insertCard(cardId);
        boolean result = atm.enterPin(pin);

        // Assert
        assertTrue(cardInserted);
        assertFalse(result);
        assertFalse(atm.isLoggedIn());
        verify(bank).isCardLocked(cardId);
        verify(bank).verifyPin(cardId, pin);
        verify(bank).getFailedAttempts(cardId);
        verify(bank).incrementFailedAttempts(cardId);
    }
}
