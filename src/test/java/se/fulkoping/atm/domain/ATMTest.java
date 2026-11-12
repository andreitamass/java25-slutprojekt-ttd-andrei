package se.fulkoping.atm.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import se.fulkoping.atm.port.Bank;
import se.fulkoping.atm.port.BankIdentity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.inOrder;

@ExtendWith(MockitoExtension.class)
class ATMTest {

    @Mock
    private Bank bank;

    private ATM atm;

    @BeforeEach
    void setUp() {
        atm = new ATM(bank);
    }

    //JaCoCo - purpose of JaCoCo is to measure how much of java code runs by automated test
    //PIT - PIT tests the quality and effectiveness of your tests

    //Test 1 Controlls if card is locked, bank does not accept card
    @Test //Test
    @DisplayName("Returns false when card is locked")//Name for test
    void insertCard_returnsFalseWhenCardIsLocked() {
        String cardId = "card-123"; //Serie nr for card
        when(bank.isCardLocked(cardId)).thenReturn(true); //Mockito, if card is locked, return true

        boolean result = atm.insertCard(cardId);

        assertFalse(result);
        verify(bank).isCardLocked(cardId); //Checks if card was locked
    }

    //Controlls if card is not locked, bank accepts card
    @Test
    @DisplayName("Returns true when card is not locked")
    void insertCard_returnsTrueWhenCardIsNotLocked() {
        String cardId = "card-456";
        when(bank.isCardLocked(cardId)).thenReturn(false);//Mockito, if card is locked, return false (card is not locked)

        boolean result = atm.insertCard(cardId); //inserting card

        assertTrue(result); //card is not locked
        verify(bank).isCardLocked(cardId);
    }

    //Test 2 User logs in and the attempts counter resets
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

    //User inserts wrong PIN first time, while counter is still on 0
    @Test
    @DisplayName("Register first wrong PIN")
    void enterPin_recordsFirstFailedPinAttempt() {

        String cardId = "card-101";
        String pin = "0000";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Mockito, card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(false); //Mockito, telling mockito that pin is wrong
        when(bank.getFailedAttempts(cardId)).thenReturn(0); //Mockito, there are 0 attempts first time

        boolean cardInserted = atm.insertCard(cardId); //insert card
        boolean result = atm.enterPin(pin); //enter pin

        assertTrue(cardInserted); //Card is inserted, true
        assertFalse(result); //PIN is wrong
        assertFalse(atm.isLoggedIn()); //User should not be logged in
        verify(bank).isCardLocked(cardId);
        verify(bank).verifyPin(cardId, pin);
        verify(bank, times(2)).getFailedAttempts(cardId); //ATM now calculates how many tries remains
        verify(bank).incrementFailedAttempts(cardId);
        verify(bank, never()).lockCard(cardId);
    }

    //Tests that enterPin retrieves the remaining attempts after a failed PIN attempt
    @Test
    @DisplayName("Gets remaining attempts after recording a failed PIN attempt")
    void enterPin_getsRemainingAttemptsAfterFirstFailedAttempt() {
        String cardId = "card-1300";
        String pin = "wrong-pin";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(false); //PIN is incorrect
        when(bank.getFailedAttempts(cardId)).thenReturn(0); //0 previous tries

        boolean cardInserted = atm.insertCard(cardId); //Inserted cad
        boolean result = atm.enterPin(pin); //User has input wrong PIN

        assertTrue(cardInserted);
        assertFalse(result);
        assertFalse(atm.isLoggedIn());

        InOrder inOrder = inOrder(bank); //Checks order how ATM contacts bank, checks ATM gets remaining attempts, then registers it and gets it again
        inOrder.verify(bank).verifyPin(cardId, pin); //Bank checks PIN
        inOrder.verify(bank).getFailedAttempts(cardId); //Bank gets previous attempts
        inOrder.verify(bank).incrementFailedAttempts(cardId); //Bank registers previous wrong attempt
        inOrder.verify(bank).getFailedAttempts(cardId); //Bank gets previous attempts again to calculate how many remain
    }

    //User inserts wrong PIN the second time, now with a previous failed attempt on counter
    @Test
    @DisplayName("Register second wrong PIN")
    void enterPin_recordsSecondFailedPinAttempt() {

        String cardId = "card-202";
        String pin = "0000";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Mockito, card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(false); //Mockito, telling mockito that pin is wrong
        when(bank.getFailedAttempts(cardId)).thenReturn(1); //Mockito, there is 1 attempt before

        boolean cardInserted = atm.insertCard(cardId); //insert card
        boolean result = atm.enterPin(pin); //enter pin

        assertTrue(cardInserted); //Card is inserted, true
        assertFalse(result); //PIN is wrong
        assertFalse(atm.isLoggedIn()); //User should not be logged in
        verify(bank).isCardLocked(cardId);
        verify(bank).verifyPin(cardId, pin);
        verify(bank, times(2)).getFailedAttempts(cardId); //ATM now calculates how many tries remains
        verify(bank).incrementFailedAttempts(cardId);
        verify(bank, never()).lockCard(cardId);
    }

    //User inserts PIN the third time, now locking the card
    @Test
    @DisplayName("Register third wrong PIN, Locks the card on the third wrong PIN")
    void enterPin_locksCardOnThirdFailedPinAttempt() {
        String cardId = "card-303";
        String pin = "0000";
        when(bank.isCardLocked(cardId)).thenReturn(false);
        when(bank.verifyPin(cardId, pin)).thenReturn(false);
        when(bank.getFailedAttempts(cardId)).thenReturn(2); //Mockito, there are already 2 wrong attempts before this

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        boolean result = atm.enterPin(pin); //Entering PIN

        assertTrue(cardInserted); //Card is inserted
        assertFalse(result); //PIN wrong
        assertFalse(atm.isLoggedIn()); //User not logged in
        verify(bank).isCardLocked(cardId);
        verify(bank).verifyPin(cardId, pin);
        verify(bank).getFailedAttempts(cardId);
        verify(bank).lockCard(cardId);
        verify(bank, never()).incrementFailedAttempts(cardId); //The counter should not add anymore after this, the card gets locked
    }

    //Test 3 user that is loggedin can check balance
    @Test
    @DisplayName("Returns the loggedin users balance from the bank")
    void checkBalance_returnsBalanceForLoggedInUser() {
        String cardId = "card-500";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(true); //PIN is correct
        when(bank.getBalance(cardId)).thenReturn(5000); //Balance is 5000

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        boolean pinAccepted = atm.enterPin(pin); //Inserting PIN which is correct
        int balance = atm.checkBalance(); //Checks balance

        assertTrue(cardInserted); //Card inserted
        assertTrue(pinAccepted); //PIN is correct
        assertTrue(atm.isLoggedIn()); //User is logged in (user must be logged in to check balance)
        assertEquals(5000, balance); //Balance is 5000
        verify(bank).isCardLocked(cardId);
        verify(bank).verifyPin(cardId, pin);
        verify(bank).getBalance(cardId);
    }

    //User should not be able to check balance without being logged in
    @Test
    @DisplayName("Throws an exception when checking balance while not logged in")
    void checkBalance_throwsWhenUserIsNotLoggedIn() {
        assertFalse(atm.isLoggedIn()); //Checks that user is not logged in

        assertThrows(IllegalStateException.class, () -> atm.checkBalance()); //Checks that a exception is thrown if user not logged in
        verifyNoInteractions(bank); //Checks that ATM does not contact bank
    }

    //Test 4
    @Test
    @DisplayName("Deposits the amount to the bank for the loggedin user")
    void deposit_sendsAmountToBankForLoggedInUser() {
        String cardId = "card-500";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(true); //PIN is correct

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        boolean pinAccepted = atm.enterPin(pin); //Entering PIN
        atm.deposit(500); //Amount depositing in account

        assertTrue(cardInserted);
        assertTrue(pinAccepted);
        assertTrue(atm.isLoggedIn());
        verify(bank, times(1)).deposit(cardId, 500); //verifying that bank only deposits 500 once
    }

    //User cannot deposit money if they are not logged in
    @Test
    @DisplayName("Throws an exception when depositing while not logged in")
    void deposit_throwsWhenUserIsNotLoggedIn() {
        assertThrows(IllegalStateException.class, () -> atm.deposit(500)); //No card inserted and no user logged in, should throw exception
        verify(bank, never()).deposit(anyString(), anyInt()); //Verifying that bank does not get contacted
    }

    @Test
    @DisplayName("Rejects zero and negative deposit amounts")
    void deposit_throwsForZeroAndNegativeAmounts() {
        String cardId = "card-600";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false);
        when(bank.verifyPin(cardId, pin)).thenReturn(true);
        atm.insertCard(cardId);
        atm.enterPin(pin);

        assertThrows(IllegalArgumentException.class, () -> atm.deposit(0)); //Exception
        assertThrows(IllegalArgumentException.class, () -> atm.deposit(-100));

        verify(bank, never()).deposit(cardId, 0); //Stops bank before depositing
        verify(bank, never()).deposit(cardId, -100);
    }
    //Test 5
    //Withdraw with sufficient balance
    @Test
    @DisplayName("Withdraws the amount from the bank for the loggedin user")
    void withdraw_sendsAmountToBankForLoggedInUser() {
        String cardId = "card-700";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(true); //PIN is correct
        when(bank.getBalance(cardId)).thenReturn(5000); //Balance is 5000

        boolean cardInserted = atm.insertCard(cardId); //Inserted card
        boolean pinAccepted = atm.enterPin(pin); //Entering PIN
        boolean result = atm.withdraw(1000); //Withdrawing 1000

        assertTrue(cardInserted); //Expected true
        assertTrue(pinAccepted);
        assertTrue(atm.isLoggedIn());
        assertTrue(result);
        verify(bank, times(1)).withdraw(cardId, 1000); //To be withdrawn once
    }

    //User cannot withdraw monet if they are not logged in
    @Test
    @DisplayName("Throws an exception when withdrawing while not logged in")
    void withdraw_throwsWhenUserIsNotLoggedIn() {
        assertThrows(IllegalStateException.class, () -> atm.withdraw(500)); //No card inserted and no user logged in, should throw exception

        verify(bank, never()).getBalance(anyString()); //Bank never checks balance
        verify(bank, never()).withdraw(anyString(), anyInt()); //Bank does not withdraw
    }

    //Withdraw with unsufficient balance
    @Test
    @DisplayName("Returns false when the balance is insufficient")
    void withdraw_returnsFalseWhenBalanceIsInsufficient() {
        String cardId = "card-800";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(true); //PIN is correct
        when(bank.getBalance(cardId)).thenReturn(5000); //Balance is 5000

        boolean cardInserted = atm.insertCard(cardId); //Inserted card
        boolean pinAccepted = atm.enterPin(pin); //Entering PIN
        boolean result = atm.withdraw(6000); //Withdrawing 6000

        assertTrue(cardInserted);
        assertTrue(pinAccepted);
        assertTrue(atm.isLoggedIn());
        assertFalse(result); //Should be false because user has insufficient balance
        verify(bank).getBalance(cardId);
        verify(bank, never()).withdraw(cardId, 6000);
    }

    //Invalid Withdraw
    @Test
    @DisplayName("Rejects zero and negative withdrawal amounts")
    void withdraw_throwsForZeroAndNegativeAmounts() {
        String cardId = "card-900";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(true); //PIN is correct

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        boolean pinAccepted = atm.enterPin(pin); //PIN accepted

        assertTrue(cardInserted);
        assertTrue(pinAccepted);
        assertTrue(atm.isLoggedIn());
        assertThrows(IllegalArgumentException.class, () -> atm.withdraw(0)); //Checks that 0 is invalid
        assertThrows(IllegalArgumentException.class, () -> atm.withdraw(-100)); //Checks that negative numbers are invalid

        verify(bank, never()).withdraw(cardId, 0); //Verify that no invalid numbers get sent to bank
        verify(bank, never()).withdraw(cardId, -100);
    }
    //Test 5
    @Test
    @DisplayName("Logs out the user when the card is ejected")
    void ejectCard_logsOutUser() {
        String cardId = "card-1000";
        String pin = "1234";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.verifyPin(cardId, pin)).thenReturn(true); //PIN is correct

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        boolean pinAccepted = atm.enterPin(pin); //PIN accepted

        assertTrue(cardInserted);
        assertTrue(pinAccepted);
        assertTrue(atm.isLoggedIn()); //User needs to be logged in before we can eject the card

        atm.ejectCard(); //ejecting the card

        assertFalse(atm.isLoggedIn()); //controls that user is no longer logged in
    }

    //Tests getRemainingAttempts when there are zero failed PIN attempts
    @Test
    @DisplayName("Returns three remaining attempts when there are no failed attempts")
    void getRemainingAttempts_returnsThreeWhenThereAreNoFailedAttempts() {
        String cardId = "card-1100";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.getFailedAttempts(cardId)).thenReturn(0); //0 previous wrong attempts

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        int remainingAttempts = atm.getRemainingAttempts(); //Asking ATM how many attempts remains

        assertTrue(cardInserted);
        assertEquals(3, remainingAttempts); //Expected to be 3 tries left
        verify(bank).getFailedAttempts(cardId); //Verifying that ATM asked bank
    }

    //Tests getRemainingAttempts when there has been 1 failed PIN attempt
    @Test
    @DisplayName("Returns two remaining attempts after one failed attempt")
    void getRemainingAttempts_returnsTwoAfterOneFailedAttempt() {
        String cardId = "card-1200";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.getFailedAttempts(cardId)).thenReturn(1); //1 previous wrong attempts

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        int remainingAttempts = atm.getRemainingAttempts(); //Asking ATM how many attempts remains

        assertTrue(cardInserted);
        assertEquals(2, remainingAttempts); //Expected to be 2 tries left
        verify(bank).getFailedAttempts(cardId); //Verifying that ATM asked bank
    }

    // Tests getRemainingAttempts when there has been 2 failed PIN attempts
    @Test
    @DisplayName("Returns one remaining attempts after two failed attempts")
    void getRemainingAttempts_returnsOneAfterTwoFailedAttempt() {
        String cardId = "card-1300";
        when(bank.isCardLocked(cardId)).thenReturn(false); //Card is not locked
        when(bank.getFailedAttempts(cardId)).thenReturn(2); //2 previous wrong attempts

        boolean cardInserted = atm.insertCard(cardId); //Inserting card
        int remainingAttempts = atm.getRemainingAttempts(); //Asking ATM how many attempts remains

        assertTrue(cardInserted);
        assertEquals(1, remainingAttempts); //Expected to be 1 tries left
        verify(bank).getFailedAttempts(cardId); //Verifying that ATM asked bank
    }

    //Test 8
    @Test
    @DisplayName("Returns the bank name from BankIdentity")
    void getBankName_returnsNameFromBankIdentity() {
        try (MockedStatic<BankIdentity> bankIdentity = mockStatic(BankIdentity.class)) { //Mocking BankIdentity because it is a static method, try ends static method when test is done
            bankIdentity.when(BankIdentity::getBankName).thenReturn("Fulköpingsbanken"); //Mock to do: return "Fulköpingsbanken" when BankIdentity.getBankName runs

            String bankName = atm.getBankName(); //Runs getBankName and saves in variable bankName

            assertEquals("Fulköpingsbanken", bankName); //Expected result: "Fulköpingsbanken"
        }
    }

}
