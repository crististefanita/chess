# Progres Native Hard: pași și decizii

## Pe scurt

Pornește de la criteriul deschis. Reproduce decizia efectivă, testează o schimbare și păstrează cea mai mică dovadă care poate lămuri cauza. [Feedback deschis](../../../feedback/hard.md) · [Protocolul de măsurare](../../hard-ab-elo.md) · [Responsabilitatea Stockfish Lite](../../../feedback/stockfish-web.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alege experimentul minim care răspunde la întrebare
    accDescr: După reproducerea deciziei, verifică separat viteza unei optimizări exacte și forța unei schimbări de comportament.
    A["Prioritate curentă"] -->|reproduce| B["Decizie reprodusă"]
    B -->|profilează| C["Optimizare exactă"]
    B -->|izolează| D["Ipoteză de forță"]
    C -->|verifică| E["Paritate și cost"]
    D -->|califică| F["Transfer și partide"]
    E -->|publică| G["Dovezi și verdict"]
    F -->|publică| G
```

<details>
<summary><strong>Legendă — Alege experimentul minim care răspunde la întrebare</strong></summary>

- Reproduce decizia live și prima abatere relevantă înainte de a alege o schimbare.
- O optimizare exactă cere paritate și reducere reproductibilă a costului. O schimbare de comportament cere transfer și dovezi din partide.
- Închide din feedback doar criteriul demonstrat de recepția legată de sursă.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [HardDocumentationTest](../../../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardDocumentationTest.java)
- [HardConfirmationCoverageTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationCoverageTest.java)
- [HardRagGovernanceTest](../../../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardRagGovernanceTest.java)

</details>

## Baza de lucru

Îngheață traseul public live și identifică fiecare braț experimental. Păstrează aceleași starturi, cache și contabilizare a bugetului pentru reper și candidat. Tratează modificarea bugetului ca experiment propriu. [Contractul motorului și al candidaților](../../../board/hard-candidates.md)

| Ce verifici | Referință |
|---|---|
| Bugetul și reperul comparației | [Protocolul partidelor pe perechi](../../hard-ab-elo.md) |
| Replica de după linia afișată | [Verificarea la limita căutării](native-forcing-frontier.md) |
| Obiectivul din catalog | [Curarea puzzle-urilor și martori](../puzzles/pawn-race.md) |
| Economia prin reutilizare | [Reutilizarea cache-ului](hard-cache-reuse.md) |

## Ordinea de execuție

| Pas | Dovadă de colectat |
|---|---|
| 1 · Verifică integritatea auditului | Verifică fixture-ul și amprenta originală. Omite un câmp nou al recepției doar când este nul și păstrează orice valoare nouă observată. Reține aserțiunile Extent înainte și după corecție. |
| 2 · Califică o optimizare exactă | Compară ordinea mutărilor legale, deciziile, PV-urile, adâncimea și lucrul taxat. Alternează ordinea brațelor în JVM-uri noi și încălzite. Include poziții dense și rare. |
| 3 · Reproduce prima abatere de joc | Compară rădăcinile la același orizont. Înregistrează generarea, ordinea, rădăcinile încheiate, limitele, replica și costul. Separă scorul izolat de decizia completă efectivă. |
| 4 · Testează un mecanism general | Adaugă contraexemple apropiate și compară pe familii independente înghețate. Păstrează Basic și Advanced identice când schimbarea privește doar Hard. Măsoară conversia și apărarea până la rezultatul consemnat. |
| 5 · Transformă pierderile verificate în date de studiu | Ține împreună partida sursă și pozițiile echivalente. În YAML păstrează condiția generală, apărarea decisivă, contraexemplul și proveniența oracolului. |
| 6 · Compară forța de joc | După admiterea tactică și transfer, rulează comparația pereche din protocol. Raportează `NOT_MEASURED` dacă eșantionul pe încheiate este insuficient. |

Dacă o verificare tactică eșuează, revino la decizia inițială și la contraexemple înaintea unei noi campanii pe perechi. [Procedura de reproducere și arbitraj](../../native-diagnostics.md)

## Verificări repetabile

| Direcție | Întrebare | Calificare |
|---|---|---|
| Viteză | Unde consumă timp sau alocă memorie decizia efectivă? | Verificare independentă a legalității, decizie și lucru identice, măsurători CPU și timp real repetabile |
| Forță | Ce replică legală sau valoare schimbă decizia? | Limite tipizate și linii legale, transfer independent, conversie și ΔElo pereche cu incertitudine |

Identifică fiecare braț și păstrează reperul comun. Verifică orice combinație ca braț separat.

## Antrenorul și jurnalul de învățare

Stockfish Lite furnizează analiza calculată. Adversarul Native răspunde de mutarea jucată. Păstrează ambele la același checkpoint legal când studiul cere analiza completă. [Acceptarea analizei](../../../feedback/stockfish-web.md)

- **Înaintea fiecărei mutări.** Reține actorul, decizia și observațiile originale pentru ambele culori, cu istoricul complet și identitatea furnizorului.
- **După partidă.** Păstrează analiza finală completă. Arbitrul offline poate compara independent rădăcina liberă și pe cea jucată la un orizont comun. Înregistrează separat lucrul întrerupt sau lipsă.
- **Pentru poziții compuse.** Salvează FEN-ul inițial și prefixul de mutări. Reconstruiește poziția, inclusiv contoarele și istoricul de repetiție aplicabil, înainte de a asocia faza oracolului.
- **La admiterea pentru învățare.** Rejoacă sursa, mutările și observațiile față de recepție. Păstrează apărările alternative și limitele dovezii. [Arhiva de învățare](../puzzles/learning-archive.md)

## Feedback și dovezi curate

Păstrează criteriul deschis împreună cu verificarea sa executabilă. Publică dovezile care susțin un reper de referință, confirmă o regresie live sau califică schimbarea propusă. Păstrează patch-urile și recepțiile originale ale celorlalte încercări în arhiva externă de lucru. [Ciclul documentației și al dovezilor](../../documentation-lifecycle.md#stocarea-dovezilor-și-căile-arhivate)
