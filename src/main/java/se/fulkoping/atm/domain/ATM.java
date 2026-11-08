package se.fulkoping.atm.domain;

import se.fulkoping.atm.port.Bank;

/**
 * Uttagsautomaten. Implementera metoderna testdrivet – skriv ett test som failar först.
 */
public class ATM {
    private final Bank bank;
    private String cardId;
    private boolean loggedIn;

    public ATM(Bank bank) {
        this.bank = bank;
    }

    public boolean insertCard(String cardId) {
        if (bank.isCardLocked(cardId)) {
            this.cardId = null;
            loggedIn = false;
            return false;
        }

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

        return false; //If pin is not correct then boolean returns false
    }

    public int getRemainingAttempts() {
        throw new UnsupportedOperationException("Inte implementerad");
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public int checkBalance() {
        throw new UnsupportedOperationException("Inte implementerad");
    }

    public void deposit(int amount) {
        throw new UnsupportedOperationException("Inte implementerad");
    }

    public boolean withdraw(int amount) {
        throw new UnsupportedOperationException("Inte implementerad");
    }

    public void ejectCard() {
        throw new UnsupportedOperationException("Inte implementerad");
    }

    public String getBankName() {
        throw new UnsupportedOperationException("Inte implementerad");
    }
}
