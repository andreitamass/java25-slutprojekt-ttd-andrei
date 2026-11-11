# AI-rapport

## 1. Verktyg och regler
Jag använder Codex OpenAI i Intelji som AI agent och ChatGPT.
Codex har använts för att generera förslag på enhetstester och kod.
ChatGPT har använts för att förklara TDD, Mockito och diskutera testfall.
Jag granskar AI förslagen innan godkänning själv och kör testerna i Intelji.

Framöver använder jag reglerna i CODEX.md för att styra AI agentens arbete.

## 2. Testlistan

| Testfall | Källa | Motivering                                                                                                                                                   |
|---|-------|--------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `insertCard_returnsFalseWhenCardIsLocked()` | AI    | Testar kravet att ett låst kort ska nekas, kontrollerar returvärdet `false` samt ID på kortet.                                                               |
| `insertCard_returnsTrueWhenCardIsNotLocked` | AI    | Testar ett olåst kort som ska accepteras, kontrollerar returvärdet `true` samt ID på kortet.                                                                 |
| `enterPin_logsInAndResetsFailedAttemptsWhenPinIsCorrect` | AI    | Testet kontrollerar kort-ID och PIN-ID, samt att räknaren nollställs vid rätt inmatning.                                                                     |
| `enterPin_recordsFirstFailedPinAttempt` | Jag   | Testet returnerade bara `false` vid felaktig PIN, vilket stoppade testet. Jag implementerade kod för att öka räknaren för antal felaktiga försök hos banken. |
| `enterPin_recordsSecondFailedPinAttempt` | Jag   | Testet passade direkt och bröt mot RED → GREEN-cykeln på grund av en implementerad metod i `ATM.java` som hanterar båda testfallen.                          |
| `enterPin_locksCardOnThirdFailedPinAttempt` | AI    | Testet kontrollerar att kortet låser sig efter att användaren gjort två tidigare försök.                                                                     |
| `checkBalance_returnsBalanceForLoggedInUser` | AI    | Testet kontrollerar att en användare kan kontrollera sitt saldo när användaren är inloggad.                                                                  |
| `checkBalance_throwsWhenUserIsNotLoggedIn` | AI    | Testet kontrollerar att en användare inte kan kontrollera saldot om hen inte är inloggad.                                                                    |
| `deposit_sendsAmountToBankForLoggedInUser` | AI    | Testet kontrollerar att en användare är inloggad för att kunna sätta in pengar, samt att beloppet inte kan vara under 0.                                     |
| `withdraw_sendsAmountToBankForLoggedInUser` | AI    | Testet kontrollerar att en användare kan göra ett uttag om där är tillräckligt med pengar.                                                                   |
| `withdraw_returnsFalseWhenBalanceIsInsufficient` | Jag   | Testet kontrollerar att en användare inte kan göra ett uttag om där inte är tillräckligt med pengar.                                                         |
| `withdraw_throwsForZeroAndNegativeAmounts` | AI    | Testet kontrollerar att en användare inte kan göra ett uttag på 0 SEK eller mindre (negativa tal).                                                           |
| `ejectCard_logsOutUser` | AI    | Testet kontrollerar att en användare loggas ut när man tar ut kortet, och att kortet inte sparas hos ATM.                                                    |
| `getRemainingAttempts_returnsThreeWhenThereAreNoFailedAttempts` | AI    | Testet kontrollerar att räknaren tas bort med 1 för varje felaktigt försök användaren gör när dem försöker logga in.                                         |
| `getRemainingAttempts_returnsTwoAfterOneFailedAttempt` | Jag   | Testet kontrollerar att räknaren har med att användaren har 1 felaktigt förösk och 2 försök kvar                                                             |
| `getRemainingAttempts_returnsOneAfterTwoFailedAttempt` | Jag   | Testet kontrollerar att räknaren har med att användaren har 2 felaktigt förösk och 1 försök kvar                                                             |
| `enterPin_getsRemainingAttemptsAfterFirstFailedAttempt` | AI    | Testar PIN flödet                                                                                                                                            |
| `deposit_throwsWhenUserIsNotLoggedIn` | AI    | Testar så att användaren inte kan göra en insättning om användaren inte är inloggad                                                                          |
| `withdraw_throwsWhenUserIsNotLoggedIn` | AI    | Testar så att användaren inte kan göra ett uttag om användaren inte är inloggad                                                                              |
| `getBankName_returnsNameFromBankIdentity` | AI    | Testet kontrollerar att ATM hämtar och returnerar rätt banknamn från BankIdentity.                                                                             |

## 3. Granskade AI-tester

## 4. Reflektion
Följde inte struktur, exempel getRemainingPIn och enterPin_getsRemainingAttemptsAfterFirstFailedAttempt
Rörigt
