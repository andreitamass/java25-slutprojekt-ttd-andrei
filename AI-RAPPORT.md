# AI-rapport

## 1. Verktyg och regler
Jag använder Codex OpenAI i Intelji som AI agent och ChatGPT.
Codex har använts för att generera förslag på enhetstester och kod.
ChatGPT har använts för att förklara TDD, Mockito och diskutera testfall.
Jag granskar AI förslagen innan godkänning själv och kör testerna i Intelji.

Framöver använder jag reglerna i CODEX.md för att styra AI agentens arbete.

## 2. Testlistan

| Testfall                                                        | Källa | Motivering                                                                                                               |
|-----------------------------------------------------------------|-------|--------------------------------------------------------------------------------------------------------------------------|
| `insertCard_returnsFalseWhenCardIsLocked()`                     | AI    | Behåll Testar att ett låst kort nekas och att resultatet blir `false`.                                                   | 
| `insertCard_returnsTrueWhenCardIsNotLocked`                     | AI    | Behåll Testar att ett olåst kort accepteras och att resultatet blir `true`.                                              |
| `enterPin_logsInAndResetsFailedAttemptsWhenPinIsCorrect`        | AI    | Behåll Kontrollerar inloggning med rätt PIN och att banken nollställer räknaren.                                         |  
| `enterPin_recordsFirstFailedPinAttempt`                         | Jag   | Behåll Kontrollerar att fel PIN inte loggar in användaren och att försöket registreras.                                  |
| `enterPin_recordsSecondFailedPinAttempt`                        | Jag   | Behåll Kontrollerar att ett andra felaktigt försök registreras och att kortet inte låses ännu.                           |
| `enterPin_locksCardOnThirdFailedPinAttempt`                     | AI    | Testet kontrollerar att kortet låser sig efter att användaren gjort två tidigare försök.                                 |
| `checkBalance_returnsBalanceForLoggedInUser`                    | AI    | Testet kontrollerar att en användare kan kontrollera sitt saldo när användaren är inloggad.                              |
| `checkBalance_throwsWhenUserIsNotLoggedIn`                      | AI    | Testet kontrollerar att en användare inte kan kontrollera saldot om hen inte är inloggad.                                |
| `deposit_sendsAmountToBankForLoggedInUser`                      | AI    | Testet kontrollerar att en användare är inloggad för att kunna sätta in pengar, samt att beloppet inte kan vara under 0. |
| `withdraw_sendsAmountToBankForLoggedInUser`                     | AI    | Testet kontrollerar att en användare kan göra ett uttag om där är tillräckligt med pengar.                               |
| `withdraw_returnsFalseWhenBalanceIsInsufficient`                | Jag   | Testet kontrollerar att en användare inte kan göra ett uttag om där inte är tillräckligt med pengar.                     |
| `withdraw_throwsForZeroAndNegativeAmounts`                      | AI    | Testet kontrollerar att en användare inte kan göra ett uttag på 0 SEK eller mindre (negativa tal).                       |
| `ejectCard_logsOutUser`                                         | AI    | Testet kontrollerar att en användare loggas ut när man tar ut kortet, och att kortet inte sparas hos ATM.                |
| `getRemainingAttempts_returnsThreeWhenThereAreNoFailedAttempts` | AI    | Testet kontrollerar att räknaren tas bort med 1 för varje felaktigt försök användaren gör när dem försöker logga in.     |
| `getRemainingAttempts_returnsTwoAfterOneFailedAttempt`          | Jag   | Testet kontrollerar att räknaren har med att användaren har 1 felaktigt förösk och 2 försök kvar                         |
| `getRemainingAttempts_returnsOneAfterTwoFailedAttempt`          | Jag   | Testet kontrollerar att räknaren har med att användaren har 2 felaktigt förösk och 1 försök kvar                         |
| `enterPin_getsRemainingAttemptsAfterFirstFailedAttempt`         | AI    | Testar PIN flödet                                                                                                        |
| `deposit_throwsWhenUserIsNotLoggedIn`                           | AI    | Testar så att användaren inte kan göra en insättning om användaren inte är inloggad                                      |
| `withdraw_throwsWhenUserIsNotLoggedIn`                          | AI    | Testar så att användaren inte kan göra ett uttag om användaren inte är inloggad                                          |
| `getBankName_returnsNameFromBankIdentity`                       | AI    | Testet kontrollerar att ATM hämtar och returnerar rätt banknamn från BankIdentity.                                       |

## 3. Granskade AI-tester

------------------------------------------------------------------------------------------------------------------------

Test 1.

Test före:

@Test
@DisplayName("Gets remaining attempts after first failed PIN")
void enterPin_getsRemainingAttemptsAfterFirstFailedAttempt() {
when(bank.verifyPin(cardId, wrongPin)).thenReturn(false);
when(bank.getFailedAttempts(cardId)).thenReturn(0, 1);

    atm.insertCard(cardId);
    atm.enterPin(wrongPin);

    InOrder inOrder = inOrder(bank);
    inOrder.verify(bank).verifyPin(cardId, wrongPin);
    inOrder.verify(bank).getFailedAttempts(cardId);
    inOrder.verify(bank).incrementFailedAttempts(cardId);
    inOrder.verify(bank).getFailedAttempts(cardId);
}

Testet verifierade ordningen på bankanropning, men kontrollerade inte hur många antal försök användaren hade kvar

Det som las till:

ssertEquals(2, atm.getRemainingAttempts());

Nu kontrolleras att användaren har två förösk kvar efter första mysslyckade försöket.

------------------------------------------------------------------------------------------------------------------------

Test 2.

withdraw_returnsFalseWhenBalanceIsInsufficient

AI skapade ett test där en användare försöker ta ut pengar när dem inte har tillräckligt i saldot

AI la inte till någon metod för att kontrollera om använderna är fortfarande inloggad ifall där inte är tillräckligt med pengar.

Det som las till: assertTrue(atm.isLoggedIn());

------------------------------------------------------------------------------------------------------------------------

Test 3.

enterPin_recordsFirstFailedPinAttempt

AI skapde ett test som simulerar vad som händer när en användare skriver fel PIN första gången

AI missade att lägga till en verifiering som kontrollerar att kortet inte låser sig, vilket finns på metoden för andra försöket

Det som jag la till: verify(bank, never()).lockCard(cardId);

------------------------------------------------------------------------------------------------------------------------

## 4. Reflektion

Det som var bra med AI stöd i arbetet var att det sparade mycket tid vid skapning av testerna, vilket gjorde att jag kunde 
lägga fokus på andra viktiga delar. Det var även effektivt att kunna få testerna förklarade till sig när dem skapades direkt,
då kunde jag gå igenom varje rad och faktiskt veta samt lära mig vad saker och ting göra, det gäller även kod rader som man
aldrig använt förut, så man lärde sig samtidigt som man tog en ny roll och dokumenterade mer än att faktiskt skapa testerna.

Det som var mindre bra var att när man kom längre in på projektet så kunde AI agenten skapa tester som egentligen skulle skapas
tidigare, men eftersom det kom sent så blev dem placerade bland gammal kod vilket gjorde det förvirrande för att förstå flödet,
som exempel: getRemainingPIn och enterPin_getsRemainingAttemptsAfterFirstFailedAttempt.
I efterhand förstår jag att det blev så för att i ett ritkigt projekt så ska flödet ske på det sättet, vad om hade kunnat göras bättre
är om man förklarade fö AI agenten i förhand hur hela flödet ska vara och kanske använde sig av scenario, istället för förklara
vilket test som ska skapas

För tester med Mock

Mocken är motiverad då vi tester ATM utan en riktigt bank, vi tester även ATM beteende genom att bara testa ATM, för att se
hur det fungerar. Rätt saker verifieras även då vi använder specifika händelser för att se vad som sker i ATM, så som uttag eller insättning.
Vi kollar också specifika kort, då vi skapar kort med ID för att kontrollera just dem istället för any()

## 5. PIT-jämförelse