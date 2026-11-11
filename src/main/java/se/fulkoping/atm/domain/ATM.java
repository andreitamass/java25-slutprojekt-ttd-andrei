package se.fulkoping.atm.domain;

import se.fulkoping.atm.port.Bank;
import se.fulkoping.atm.port.BankIdentity;

/**
 * Uttagsautomaten. Implementera metoderna testdrivet – skriv ett test som failar först.
 */
public class ATM {
    private final Bank bank;
    private String cardId; //ID for card that was inserted
    private boolean loggedIn; //checks if user is logged in

    public ATM(Bank bank) { //Constructor
        this.bank = bank;
    }

    public boolean insertCard(String cardId) { //Method that returns true or false incase card is valid
        if (bank.isCardLocked(cardId)) { //If card is blocked, then cardid is null, return false
            this.cardId = null;
            loggedIn = false;
            return false;
        }
        //If card is not blocked, save cardid, user not logged in yet, must input PIN
        this.cardId = cardId;
        loggedIn = false;
        return true;
    }

    public boolean enterPin(String pin) { //enterPin variable, returns boolean
        if (bank.verifyPin(cardId, pin)) { //Checks if PIN is correct for this card, if it is then loggedIn = true --
            loggedIn = true;
            bank.resetFailedAttempts(cardId); //-- And attempts reset to 0
            return true;
        }

        //Gets previous wrong attempts
        int failedAttempts = bank.getFailedAttempts(cardId);

        //If user has done two failed attempts before we lock the card, if not add to counter
        if (failedAttempts >= 2) {
            //Lock the card after the third attempt
            bank.lockCard(cardId);

        } else {

            //Adds to failed attempt counter by one
            bank.incrementFailedAttempts(cardId);

            // Gets the number of remaining attempts
            getRemainingAttempts();

        }
        //removed logged in = false, not needed due to loggedin = true in enterPin method, if PIN wrong then loggedin never runs

        return false;
    }

    public int getRemainingAttempts() {
        int failedAttempts = bank.getFailedAttempts(cardId); //failedAttempts variable with amount of failed attempts
        return 3 - failedAttempts; //Removing 1 from each wrong try
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public int checkBalance() {

        // Checks that user is logged in
        if (!loggedIn) { //if user is not logged in throw IllegalStateException
            throw new IllegalStateException("User is not logged in");
        }

        // Get balance for card that was inserted
        return bank.getBalance(cardId);
    }

    public void deposit(int amount) {
        // Checks that user is logged in
        if (!loggedIn) { //if user is not logged in throw IllegalStateException
            throw new IllegalStateException("User is not logged in");
        }

        //If user tries to deposit 0 or negative balance throw IllegalStateException
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        //The bank deposits on the correct card, the amount in variable amount
        bank.deposit(cardId, amount);
    }

    public boolean withdraw(int amount) {
        //Checks that user is logged in
        if (!loggedIn) {
            throw new IllegalStateException("User is not logged in");
        }

        //A withdrawal amount must be greater than zero
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        //Check whether the balance is sufficient before contacting the bank to withdraw
        if (bank.getBalance(cardId) < amount) {
            return false;
        }
        //Withdraw
        bank.withdraw(cardId, amount);
        return true;
    }

    public void ejectCard() {
        loggedIn = false; //Logs out user
        cardId = null; //Card no longer in ATM, no cardId left
    }

    public String getBankName() {
        return BankIdentity.getBankName(); //returns bank name
    }
}
