package se.fulkoping.atm.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.fulkoping.atm.port.Bank;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ATMTest {

    @Mock
    private Bank bank;

    private ATM atm;

    @BeforeEach
    void setUp() {
        atm = new ATM(bank);
    }

    // Skriv ditt första test här – Red, Green, Refactor!
    //Kort in – När användaren matar in sitt kort används kortets serienummer ( cardId ) för att identifiera
    //användaren. Om kortet är låst ( isCardLocked ) får användaren ett meddelande och blir inte inloggad
    //– insertCard returnerar false .

    @Test //Test
    @DisplayName("Returnerar false när kortet är låst")//Name for test
    void insertCard_returnsFalseWhenCardIsLocked() {
        String cardId = "kort-123"; //Serie nr for card
        when(bank.isCardLocked(cardId)).thenReturn(true); //Mockito, if card is locked, return true

        boolean result = atm.insertCard(cardId);

        assertFalse(result);
        verify(bank).isCardLocked(cardId); //Checks if card was locked
    }



}
