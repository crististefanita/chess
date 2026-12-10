# Studii de puzzle cu Hard nativ

## Pe scurt

Măsoară adversarul Hard obișnuit pe catalogul public. Fiecare etapă păstrează decizia efectivă, verdictul catalogului și orice intervenție pe traseul de referință. Un benchmark separat verifică matul contra fiecărei apărări legale. [Protocol AI](../../../board/ai-quality.md#control-la-fiecare-schimbare) · [Catalog](../../../board/quest-curation.md)

| Ce urmărești | De unde începi |
|---|---|
| Colectarea din catalogul live | [Înghețare și execuție](#înghețare-și-execuție) |
| Cele două verdicte din Extent | [Publicare și interpretare](#publicare-și-interpretare) |
| Admiterea unei schimbări la duel | [Calificare și pașii următori](#calificare-și-pașii-următori) |
| Verificarea unui plan câștigător | [Auditarea certificatelor planurilor câștigătoare](#auditarea-certificatelor-planurilor-câștigătoare) |

## Înghețare și execuție

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Observarea unei etape
    accDescr: Hard decide înainte să citească soluția. Aceeași dovadă susține două verdicte distincte.
    Position["Poziție înghețată"] -->|rulează| Choice["Decizie Hard"]
    Choice -->|înregistrează| Receipt["Dovezi pe etapă"]
    Receipt -->|validează| Integrity["Integritatea dovezii"]
    Receipt -->|evaluează| Result["Calitate canonică"]
```

<details>
<summary><strong>Legendă — Observarea unei etape</strong></summary>

- Adversarul primește poziția și istoricul. Catalogul își aplică obiectivul după căutare.
- Integritatea verifică originea, lucrul taxat și varianta legală. Calitatea verifică etapele acceptate și exercițiile încheiate.
- După o abatere, etapele ulterioare pe calea din catalog au marcaj de intervenție.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [Colectorul nativ](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/NativeCatalogCollector.java)
- [Verificarea căutării](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardQuestAudit.java)
- [Benchmarkul catalogului](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardPuzzleStudyBenchmarkTest.java)

</details>

Fixează commitul, intrările compilate, catalogul, politicile încărcate și identitatea rulării. Păstrează buildul și rezultatele într-un director extern. Pentru fiecare etapă canonică, reține FEN-ul inițial, prefixul complet și checkpointul. Folosește `StudyFen` pentru contorul sursă și dreptul de captură en passant.

Compară bugete echivalente. Politica adaptivă obișnuită oferă 100.000–200.000 de noduri suplimentare, până la H6, cu o extensie condiționată în finalurile de turn. Pozițiile acoperite de repertoriu au plafonul propriu de 44.000. H3 inițial este în afara contorului suplimentar. Evaluează o probă de buget pe etape ratate în domeniul selecției respective. [Bugetul adaptiv](../../../board/ai-quality.md#buget-adaptiv-în-prim-plan)

## Publicare și interpretare

| Verdict Extent | Ce confirmă |
|---|---|
| Integritate | Recepțiile corespund catalogului, pozițiilor și deciziilor rejucate. |
| Toate rezolvate | Fiecare problemă se încheie pe traseul canonic, fără intervenții. |

Citește separat **primele mutări**, **etapele acceptate** și **exercițiile canonice complete**. Finalizarea canonică acoperă apărarea din catalog. Motorul cu obiectiv declarat și benchmarkul tuturor apărărilor publică propriile rezultate.

<details>
<summary><strong>Publică observațiile native originale</strong></summary>

Transmite directorul extern, commitul producătorului și valorile SHA-256 păstrate independent pentru cele trei fișiere sursă.

```powershell
mvn -pl atf-tests -am test '-Dtest=HardPuzzleStudyBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' `
  "-Dchess.puzzleStudy.output=$study" "-Dchess.puzzleStudy.revision=$producer" `
  "-Dchess.puzzleStudy.nativeSha256=$nativeHash" "-Dchess.puzzleStudy.identitySha256=$identityHash" `
  "-Dchess.puzzleStudy.catalogSha256=$catalogHash" "-Dchess.extent=$study/puzzles.html"
```

Folosește clasa completă pentru ambele verdicte. Pentru unul singur, înlocuiește valoarea `-Dtest` cu selectorul său de mai jos.

```text
HardPuzzleStudyBenchmarkTest#publishesEveryNativeCanonicalStageWithoutInventingCompleteSolutions
HardPuzzleStudyBenchmarkTest#nativeHardMustActuallyCompleteEveryCanonicalExerciseToClaimAllSolved
```

Verificarea de integritate acoperă amprentele, catalogul, ordinea, originea, bugetul, PV-ul legal, contoarele și acceptarea recalculată. Verdictul „Toate rezolvate” cere zero exerciții canonice incomplete.

</details>

La arbitraj, compară interogări Stockfish reci, libere și forțate, la H17/H19 cu același FEN, prefix, binar și opțiuni. Păstrează UCI brut, scorul exact, WDL și PV-ul legal. O ratare a obiectivului de material poate păstra victoria. Confirmă că pierderea WDL apare la ambele orizonturi înainte de a o clasifica drept regresie de joc. [Verificarea recepțiilor pentru poziții compuse](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishFenAuditTest.java)

## Calificare și pașii următori

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Admiterea la măsurarea forței
    accDescr: Controalele preced transferul independent și duelul pereche. Fiecare etapă publică verdictul în Extent.
    Controls["Martori fixați"] -->|păstrează| Transfer["Familii neconsultate"]
    Transfer -->|califică| Duel["Partide pereche"]
    Controls -->|raportează| Report["Extent"]
    Transfer -->|raportează| Report
    Duel -->|raportează| Report
```

<details>
<summary><strong>Legendă — Admiterea la măsurarea forței</strong></summary>

- Martorii păstrează etapele acceptate, apărările la mat și contractele de buget.
- Transferul folosește familii stabilite înainte de evaluare. Rezultatul său decide dacă merită măsurat ΔElo.
- Comparația de forță cere partide cu culorile inversate și rezultate legate de aceeași sursă.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [Martori de turn](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/RookRootReentryTest.java) · [Toate apărările la mat](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeMateDefenseBenchmarkTest.java)
- [Protocolul partidelor pereche](../../hard-ab-elo.md#partide-pereche-și-elo)

</details>

| Întrebare | Dovadă necesară |
|---|---|
| Poate Hard forța matul? | Benchmarkul parcurge fiecare apărare legală și păstrează mutările, adâncimea, nodurile, variantele și rezultatul terminal. |
| S-a îmbunătățit căutarea materială? | Păstrează etapele acceptate și compară prima ratare la un orizont comun. Reține replica adversă liberă și separă ratarea catalogului de pierderea WDL confirmată. |
| Poate candida la duel? | Trec întâi regresiile fixe și transferul independent. Duelul pereche măsoară rezultate efective, incertitudinea și efectul partidelor neterminate. |

<details>
<summary><strong>Rulează benchmarkul cu toate apărările la mat</strong></summary>

```powershell
mvn -pl atf-tests -am test '-Dtest=NativeMateDefenseBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' `
  "-Dchess.extent=$study/native-mates.html"
```

</details>

Pilotul LangGraph de release confruntă planul derivat din Git cu recepțiile JVM originale. Problemele, arbitrajul și duelurile pereche își păstrează dovezile și verdictele proprii. [Revizia consultativă LangGraph](../../../../release-tools/README.md#pilotul-langgraph) · [Domeniul măsurat pentru mat](../../../board/ai-quality.md#readmiterea-calificată-a-rădăcinilor-pentru-mat) · [Lucru deschis](../../../feedback/README.md#pe-scurt)

## Politica încărcată și continuările extinse

| Contract | Ce păstrezi |
|---|---|
| Identitatea politicii | Politica încărcată pentru schimburi la promovare și plafonul adaptiv. O configurare experimentală primește propriul profil de diagnostic. |
| Schimb la promovare | Superioritate exactă în fereastră completă la ambele orizonturi pare încheiate, captură și recaptură legale și câștig material real. Păstrează un martor de întrerupere la un nod cu același plafon și cache. |
| Continuare liberă | Îngheață starturile și limita de semimutări. Urmează mutarea efectivă și replica liberă. Păstrează analizele pereche, paritatea Basic/Advanced, PGN-ul și motivul terminării. |
| Pierdere la arbitraj | La fiecare orizont încheiat, raportează `max(0, E(liber) − E(forțat))` de la același arbitru. Păstrează prima pierdere verificată, cu istoric, apărare și contraexemplu. |

Mecanismul dezactivat trebuie să refacă mutarea, adâncimea, lucrul și PV-ul. YAML-ul contextual pentru studiu stă separat de politica folosită la joc. [Controale de promovare](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PromotionExchangePolicyTest.java) · [Auditul recepțiilor oracolului](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAudit.java)

## Auditarea certificatelor planurilor câștigătoare

- **Decodare și rejucare.** Folosește `HardQuestAudit.read` și `HardQuestAudit.validate(game, analysis)` cu partida completă. O recepție veche poate omite `pawnProof`. O variantă mai lungă decât orizontul obișnuit cere un certificat verificat.
- **Verificarea dovezii.** Leagă `pawnPushPolicy`, amprentele strategiei și istoricului, contorul fără progres, lungimea planului, apărările, cache-ul și vizitele. Lucrul dovezii intră în bugetul deciziei.
- **Cazuri-limită.** Verifică întreruperea, promovarea nesigură, patul, remizele cu pion de turn, istoricul străin și revendicarea la cincizeci de mutări. Măsoară separat conversia până la rezultatul terminal și planul care se termină cu o damă în siguranță.

Păstrează vizibile contorul din FEN și contorul nativ. API-ul pentru partida compusă îl pornește pe cel nativ la zero. Verifică explicit originea înainte de a compara o revendicare de remiză. [Controalele dovezii cu pioni](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PawnPushProofTest.java) · [Auditul înfrângerilor istorice](../hard-status.md#primele-pierderi-confirmate-din-liga-păstrată)

## Calificarea unei schimbări selective de frontieră

1. **Îngheață criteriul de activare.** Selectează din recepțiile reperului, înaintea rezultatelor candidatului și ale oracolului. Exclude suprapunerile de partide sursă, poziții canonice și culori inversate. Păstrează versiunea setului, licența și proiecția exactă a primei mutări.
2. **Măsoară transferul independent.** Păstrează variantele respinse. Separă recuperările WDL mari, diferențele mici și pozițiile încă pierzătoare. O familie inspectată devine martor de regresie. Păstrează căutarea completă a candidatului sau reperul fixat cu rândurile schimbate integral.
3. **Joacă partide pereche după admitere.** Reține PGN-urile originale, deciziile pe mutare și rezultatele. Un studiu de coaching complet cere și indiciile originale dinaintea mutărilor și analiza finală. Un indiciu indisponibil își păstrează eșecul și proveniența. [Admiterea pentru învățare](learning-archive.md)

## Colectare nativă portabilă

Rulează `ro.atf.chess.puzzle.study.NativeCatalogCollector <director extern> <commit producător>` cu classpath-ul fixat al testelor. Folosește o destinație nouă, în afara checkout-ului. Colectorul scrie `identity.json`, `catalog.json` și `native.jsonl` cu amprente. Publicatorul adaugă `qualified-grades.json` și îl verifică la republicare.

| Intrare | Dovadă asociată |
|---|---|
| Identitate | Instantaneele încărcate `nativePolicy`, `promotionExchangePolicy`, `pawnPushPolicy`, `queenReplyPolicy` și `pawnBlockadePolicy` |
| Catalog | Capitole, ID-uri stabile, FEN-uri, linii publicate și obiective |
| Etapă | `nativeQuietPlies` efectiv, FEN-ul și prefixul sursă, analiza, acceptarea și marcajul de intervenție. Recepțiile native au creditele de indiciu goale. |

Păstrează intrările istorice cu producătorul și cititorul compatibil care le-au generat și verificat. Cititorul curent respinge politicile și contoarele native absente sau străine. [Controale de metadate](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/NativeModelAuditTest.java) · [Instantaneul măsurat](../hard-status.md)
