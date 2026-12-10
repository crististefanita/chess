# Progres Native Hard: pași și decizii

## Pe scurt

Pornește de la criteriul deschis. Reproduce decizia efectivă, testează o schimbare și păstrează cea mai mică dovadă care poate lămuri cauza. [Feedback deschis](../feedback/hard.md) · [Protocolul de măsurare](hard-ab-elo.md) · [Responsabilitatea Stockfish Lite](../feedback/stockfish-web.md)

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

- [HardDocumentationTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardDocumentationTest.java)
- [HardConfirmationCoverageTest](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationCoverageTest.java)
- [HardRagGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardRagGovernanceTest.java)

</details>

## Baza de lucru

Îngheață traseul public live și identifică fiecare braț experimental. Păstrează aceleași starturi, cache și contabilizare a bugetului pentru reper și candidat. Tratează modificarea bugetului ca experiment propriu. [Contractul motorului și al candidaților](../board/hard-candidates.md)

<details>
<summary><strong>Studii anterioare și ce putem reutiliza</strong></summary>

| Studiu | Reutilizare |
|---|---|
| [Calibrarea celor trei profiluri](engine/calibration/current-profile-calibration.md) | Interpretează ancora relativă și scopul rejucării în lotul său fixat. |
| [Copiile continuării](engine/search/hard-continuation-copies.md) · [Curarea catalogului](engine/puzzles/pawn-race.md) | Verifică dacă o linie ratată vine din căutare sau dintr-o țintă de antrenament invalidă. |
| [Corecția selectivă](engine/search/hard-selective-repair.md) | Citește rezultatul pereche împreună cu lucrul suplimentar și limitele transferului. |
| [Reutilizarea cache-ului](engine/search/hard-cache-reuse.md) | Verifică istoricul, limitele tipizate și lucrul taxat în comparația sa dedicată. |
| [Frontiera forțată verificată](engine/search/native-forcing-frontier.md) | Verifică separat prima mutare și continuarea demonstrată. |
| [Variantele candidatului](engine/search/hard-current-variants.md) | Tratează A3 ca experiment pe cheia de căutare cu paritate și cu dovada de viteză incompletă pe poziții dense. |

</details>

## Ordinea de execuție

| Pas | Dovadă de colectat |
|---|---|
| 1 · Repară integritatea auditului | Verifică fixture-ul și amprenta originală. Omite un câmp nou al recepției doar când este nul și păstrează orice valoare nouă observată. Reține aserțiunile Extent înainte și după corecție. |
| 2 · Califică o optimizare exactă | Compară ordinea mutărilor legale, deciziile, PV-urile, adâncimea și lucrul taxat. Alternează ordinea brațelor în JVM-uri noi și încălzite. Include poziții dense și rare. |
| 3 · Reproduce prima abatere de joc | Compară rădăcinile la același orizont. Înregistrează generarea, ordinea, rădăcinile încheiate, limitele, replica și costul. Separă scorul izolat de decizia completă efectivă. |
| 4 · Testează un mecanism general | Adaugă contraexemple apropiate și compară pe familii independente înghețate. Păstrează Basic și Advanced identice când schimbarea privește doar Hard. Măsoară conversia și apărarea până la rezultatul consemnat. |
| 5 · Transformă pierderile verificate în date de studiu | Ține împreună partida sursă și pozițiile echivalente. În YAML păstrează condiția generală, apărarea decisivă, contraexemplul și proveniența oracolului. |
| 6 · Compară forța de joc | După admiterea tactică și transfer, rulează comparația pereche din protocol. Raportează `NOT_MEASURED` dacă eșantionul pe încheiate este insuficient. |

Când un control tactic eșuează, duelul cu acel candidat legal rămâne diagnostic. După trei variante nereușite ale aceluiași mecanism, revizuiește dovezile sau alege altă familie de pierderi confirmate. [Procedura de reproducere și arbitraj](native-diagnostics.md)

## Cele două direcții după A3

| Direcție | Întrebare | Calificare |
|---|---|---|
| Viteză | Unde consumă timp sau alocă memorie decizia efectivă? | Verificare independentă a legalității, decizie și lucru identice, măsurători CPU și timp real repetabile |
| Forță | Ce replică legală sau valoare schimbă decizia? | Limite tipizate și linii legale, transfer independent, conversie și ΔElo pereche cu incertitudine |

Identifică fiecare braț și păstrează reperul comun. Verifică orice combinație ca braț separat.

## Antrenorul și jurnalul de învățare

Stockfish Lite furnizează analiza calculată. Adversarul Native răspunde de mutarea jucată. Păstrează ambele la același checkpoint legal când studiul cere analiza completă. [Acceptarea analizei](../feedback/stockfish-web.md)

- **Înaintea fiecărei mutări.** Reține actorul, decizia și observațiile originale pentru ambele culori, cu istoricul complet și identitatea furnizorului.
- **După partidă.** Păstrează analiza finală completă. Arbitrul offline poate compara independent rădăcina liberă și pe cea jucată la un orizont comun. Înregistrează separat lucrul întrerupt sau lipsă.
- **Pentru poziții compuse.** Salvează FEN-ul inițial și prefixul de mutări. Reconstruiește poziția, inclusiv contoarele și istoricul de repetiție aplicabil, înainte de a asocia faza oracolului.
- **La admiterea pentru învățare.** Rejoacă sursa, mutările și observațiile față de recepție. Păstrează apărările alternative și limitele dovezii. [Arhiva de învățare](engine/puzzles/learning-archive.md)

## Feedback și dovezi curate

Păstrează criteriile deschise în feedback și mecanismele durabile în ghidul sau fixture-ul executabil care le deține. Consemnează verdictul unei variante respinse împreună cu dovada sa. Închide un criteriu după ce verificările legate de sursă au trecut.

Sub directorul extern `SAH_STUDY_ROOT`, păstrează indexul studiului, Extent cu aserțiunile originale și PGN-ul sau jurnalul necesar rejucării. Păstrează separat un log care aduce dovezi suplimentare. La import, consemnează identitatea rulării originale.
