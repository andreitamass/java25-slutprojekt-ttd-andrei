# AI-rapport

## 1. Verktyg och regler
Jag använder Codex OpenAI i Intelji som AI agent och ChatGPT.
Codex har använts för att generera förslag på enhetstester och kod.
ChatGPT har använts för att förklara TDD, Mockito och diskutera testfall.
Jag granskar AI förslagen innan godkänning själv och kör testerna i Intelji.

Framöver använder jag reglerna i CODEX.md för att styra AI agentens arbete.

## 2. Testlistan

## Testfall: 
void insertCard_returnsFalseWhenCardIsLocked()
insertCard_returnsTrueWhenCardIsNotLocked
## Källa:
AI
## Motivering: 
Testar kravet att ett låst kort ska nekas, kontrollerar returvärdet false samt ID på kortet
Testar ett olåst kort som ska accepteras, kontrollerar returvärdet true samt ID på kortet

## Testfall: 
enterPin_logsInAndResetsFailedAttemptsWhenPinIsCorrect
## Källa
AI
## Motivering
Testet kontrollerar kort ID och PIN ID, samt att räknaren nollställs vid rätt inmatning

## Testfall:
enterPin_recordsFirstFailedPinAttempt
## Källa
Jag
## Motivering
Testet returnerade bara false vid felaktig PIN, vilket stoppade testet, implementerat kod för att öka räknaren
för antal felaktig försök hos banken

## Testfall:
enterPin_recordsSecondFailedPinAttempt
## Källa
Jag
## Motivering
Testet passade direkt och bröt mot RED -> GREEN cycle på grund av implementerad metod i ATM.java som hanterar båda
test cases

## Testfall:
enterPin_locksCardOnThirdFailedPinAttempt
## Källa
AI
## Motivering
Testet kontrollerar nu att kortet låser sig efter att användaren gjort 2 tidigare försök

## Testfall:
checkBalance_returnsBalanceForLoggedInUser
## Källa
AI
## Motivering
Testet kontrollerar att en användare kan kontrollera sitt saldo när användaren är inloggad

## Testfall:
checkBalance_throwsWhenUserIsNotLoggedIn
## Källa
AI
## Motivering
Testet kontrollerar så att en användare inte kan kontrollera saldot om dem inte är inloggade

## Testfall:
deposit_sendsAmountToBankForLoggedInUser
## Källa
AI
## Motivering
Testet kontrollerar att en användare är inloggad för att kunna sätta in pengar, samt att det inte kan vara under 0

## 3. Granskade AI-tester

## 4. Reflektion