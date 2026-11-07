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
AI
## Motivering: 
Testar kravet att ett låst kort ska nekas, kontrollerar returvärdet false samt ID på kortet
Testar ett olåst kort som ska accepteras, kontrollerar returvärdet true samt ID på kortet

## 3. Granskade AI-tester

## 4. Reflektion