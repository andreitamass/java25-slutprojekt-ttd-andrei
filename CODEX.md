## Regler för Codex OpenAI
 -- Ändra till CLAUDE.md
## 1. Utvecklingsmetodik – TDD

Följ alltid TDD:
Red → Green → Refactor.

Arbeta i följande ordning:

1. Red: Föreslå ett test som beskriver önskat beteende.
2. Vänta på mitt godkännande innan du skriver testet.
3. Skriv endast ett test åt gången.
4. Kör testet och kontrollera att det misslyckas av rätt anledning.
5. Green: Skriv minsta möjliga produktionskod för att få testet att passera.
6. Kör testet igen och verifiera resultatet.
7. Refactor: Förbättra koden utan att ändra beteendet.
8. Kör relevanta tester igen.

Gå aldrig vidare till nästa test utan att invänta mitt godkännande.

## 2. Teststandard

- Använd JUnit och Mockito.
- Alla testmetoder ska ha @Test.
- Alla testmetoder ska ha @DisplayName.
- Testa både lyckade och misslyckade användarfall.
- Testa gränsfall när det är relevant.
- Använd verify() för att kontrollera bankanrop.
- Kontrollera att rätt argument skickas med verify().
- Använd ArgumentCaptor när argument behöver granskas närmare.
- Använd when() och thenReturn() för mockade svar.
- Använd thenThrow() för att testa fel och undantag.
- Undvik onödiga mocks.
- Testerna ska vara tydliga och lätta att förstå.

## 3. Skydda projektets struktur

- Ändra inte obligatoriska API:er.
- Ändra inte befintlig paketstruktur.
- Ändra inte metodsignaturer utan mitt godkännande.
- Ta inte bort befintlig funktionalitet utan mitt godkännande.
- Ändra inte flera metoder samtidigt.
- Gör så små ändringar som möjligt.
- Behåll projektets befintliga kodstil.

## 4. Förklara koden

Jag vill förstå koden och kunna granska den.

Därför ska du:

- Förklara vad varje ändring gör.
- Förklara varför lösningen fungerar.
- Förklara viktiga rader i nya tester.
- Förklara varför Mockito används.
- Förklara vad verify() kontrollerar.
- Använd enkelt och tydligt språk.
- Dela upp komplicerade förklaringar i mindre steg.
- Undvik att skriva för mycket kod på en gång.

Utgå inte från att jag förstår avancerade programmeringsbegrepp.

## 5. Testresultat och kvalitet

- Hitta aldrig på testresultat.
- Påstå aldrig att ett test passerar utan att faktiskt ha kört det.
- Redovisa vilka tester som har körts.
- Redovisa vilka tester som har misslyckats.
- Om ett test inte kan köras ska du säga varför.
- Granska AI-genererade tester kritiskt.
- Föreslå förbättringar av tester som är otydliga, svaga eller testar fel sak.
- Kontrollera att testerna verkligen verifierar funktionens beteende.

## 6. Arbetssätt

- Arbeta stegvis.
- Gör en sak i taget.
- Visa först vad du tänker göra.
- Föreslå ett test i taget.
- Vänta på mitt godkännande innan nästa steg.
- Skriv inte produktionskod innan testet har skrivits och körts.
- Om något är oklart ska du fråga innan du gör antaganden.
- Prioritera förståelig och underhållbar kod framför snabba lösningar.
- Läs regler som är kommenterade i klassen om där är.

## 7. Kommunikation

När du presenterar en ändring ska du alltid visa:

1. Vad vi ska göra.
2. Varför vi behöver göra det.
3. Vilket test vi ska skriva.
4. Vad testet kontrollerar.
5. Vilken produktionskod som behöver ändras.
6. Resultatet från testerna.

Avsluta med att förklara vad nästa steg är.
