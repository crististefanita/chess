# Auditul indiciilor native cu Stockfish

## Pe scurt

Aceeași poziție poate produce o mutare jucată, o mutare sugerată și o evaluare. Studiul înregistrează separat fiecare răspuns, apoi folosește un al doilea motor pentru a le compara calitatea.

```mermaid
flowchart LR
    A["Același checkpoint"] -->|înregistrează| B
    B["Mutare, indiciu, bară"] -->|compară| C
    C["Rădăcini libere și fixe"] -->|raportează| D["Verdicte distincte"]
```

<details>
<summary><strong>Legendă — Trei fluxuri de dovezi</strong></summary>

- Mutarea nativă, indiciul public și estimarea barei sunt observații distincte.
- Oracolul compară același istoric la H17 și H19.
- Integritatea, indiciile și analiza partidei au verdicte distincte.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [HardHintAuditedGameTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintAuditedGameTest.java)
- [StockfishStudyAuditTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAuditTest.java)
- [HardHintStudyBenchmarkTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintStudyBenchmarkTest.java)

</details>

- **Captură.** `HardHintAuditedGame` cere decizia Hard efectivă, indiciul public și estimarea afișată înaintea fiecărei mutări, inclusiv în prefix și la mutarea adversarului. Inspectarea repetată reutilizează aceeași recepție.
- **Oracol.** Stockfish 19 evaluează istoricul complet la H17 și H19, cu replicile adverse libere. Comenzile și răspunsurile UCI brute rămân într-un singur JSONL legat de sursă.
- **Verdicte.** Integritatea dovezilor și calitatea șahului sunt metode benchmark separate. Un audit valid trebuie să raporteze totuși sugestiile inexacte ca eșec de calitate. [Publicator](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintStudyBenchmarkTest.java)

## Captura pereche

| Observație înainte de mutare | Ce păstrăm |
|---|---|
| Alegerea efectivă a profilului Hard | Poziția, istoricul complet și ce a căutat motorul |
| Indiciul public | Mutările oferite, continuările și efortul de căutare |
| Bara de evaluare | Estimarea afișată și culoarea din perspectiva căreia este exprimată |

O mutare legală consumă observația pregătită. O cerere invalidă o lasă disponibilă pentru reîncercare. Dacă jucătorul alege altceva, păstrăm mutarea efectiv jucată. [Testele capturii](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintAuditedGameTest.java)

<details>
<summary><strong>Limitele căutării și sursa scorurilor</strong></summary>

Mutarea obișnuită, indiciul și dovada tactică au limite de lucru distincte. Bara are propriul scor. Păstrăm drepturile poziției, contoarele, nodurile reale și adâncimile încheiate cu fiecare observație. [Politicile motorului](../../board/ai-quality.md)

</details>

## Verificarea oracolului

Motorul independent evaluează de două ori istoricul exact la fiecare adâncime declarată. O căutare poate alege liber, iar cealaltă pornește obligatoriu cu mutarea verificată. Comparația verifică și prima replică adversă și inspectează poziția finală a fiecărei variante oferite.

- Păstrăm cele două schimburi UCI originale, identitatea binarului și opțiunile de căutare.
- Acceptăm comparația dacă adâncimea atinsă, istoricul complet, scorul exact și continuarea legală corespund cererii.
- Raportăm pierderea ca diferență între scorurile așteptate, considerând diferențele negative zero. [Politica studiului](../../../atf-tests/src/test/resources/hard-hint-study.yaml) stabilește pragul.

[Verificările pentru dovezi străine sau incomplete](../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAuditTest.java)

## Publicarea offline

Generează dintr-o copie curată externă, la o cale explicită din afara depozitului. Fixează sursa, clasele compilate, producătorul, protocolul, YAML-ul și binarul oracolului înainte de joc. Păstrează sursa și clasele neschimbate în timpul generării. După rejucarea independentă, ține amprentele de încredere în afara colecției primite.

<details>
<summary><strong>Rulează comparația offline a indiciilor</strong></summary>

```powershell
$common = @(
  "-Dchess.hardHintStudy.output=$bundle",
  "-Dchess.hardHintStudy.revision=$measuredCommit",
  "-Dchess.hardHintStudy.planSha256=$trustedPlan",
  "-Dchess.hardHintStudy.oracleSha256=$trustedOracle",
  "-Dchess.hardHintStudy.gamesSha256=$trustedGames",
  "-Dchess.hardHintStudy.freezeSha256=$trustedFreeze",
  "-Dchess.qualification.commit=$verifierCommit"
)
mvn test '-Dtest=HardHintStudyBenchmarkTest#publishesEveryPlayedMoveAndEveryOfferedHintAgainstTheOracle' `
  "-Dchess.extent=$freshEvidenceExtent" @common
mvn test '-Dtest=HardHintStudyBenchmarkTest#measuredHintsMeetTheFrozenLargeLossFloor' `
  "-Dchess.extent=$freshQualityExtent" @common
```

</details>

Publicarea rejucă dovezile native și de indiciu fără Stockfish sau emulator. Fiecare rând brut, fază jucată, cerere de oracol și rădăcină oferită trebuie să existe. Lipsa amprentelor, studiul gol sau substituirea unei faze eșuează. Commit-ul producătorului măsurat rămâne distinct de commit-ul verificatorului ulterior.

## Interpretarea celor trei verdicte

- **Integritate:** sursa, istoricul, recepțiile brute și proiecția sunt complete și reproductibile.
- **Calitatea indiciului:** primele sugestii, toate variantele oferite și primele replici adverse rămân sub pragul înghețat. PASS la integritate nu implică acest PASS.
- **Game Review:** `analyzeLine` păstrează linia jucată și nu produce rating pentru un studiu limitat. Compară etichetele cu dovezile H17/H19 ale mutării jucate; neconcordanța este o constatare separată. Punctele logistice locale și WDL Stockfish sunt modele diferite.

Studiile nu estimează Elo și nu dovedesc joc optim împotriva oricărei apărări. Folosește [liga nativă pereche](hard-audit.md#elo-și-partidele-neterminate) pentru forță legată de sursă și intervale de încredere. Repararea unui caz nu permite promovarea când martorii independenți regresează.

## Colecția de referință legată de sursă

Consultați o colecție originală prin planul înghețat, fazele oracolului și verdictul de calitate. Reexecutați regulile pe cazurile păstrate în proiect. [Contractul de admitere](puzzles/learning-archive.md) definește păstrarea unei colecții noi.

## Continuare

Păstrează perechea Caro–Kann corectată înainte și după `6.e6` ca martor de regresie. Păstrează și cazurile corectate de prim indiciu din Italiană și Siciliană. Scorurile native comprimate, candidații mai buni omiși și alternativele secundare inexacte rămân studii nerezolvate legate de sursă. Compară rădăcinile și apărările la același orizont și buget. Soluțiile observate nu devin interdicții FEN în runtime sau etichete de antrenare acceptate automat. Păstrează colecția originală când evaluezi un candidat ulterior. [Feedback curent](../../feedback/README.md)

## Compararea indiciului Caro–Kann corectat

Mențineți istoricul jucat și verificați separat indiciul public, comparația manuală și decizia nativă. O frontieră schimbată recalculează scorurile expuse în modul nou. [Controale de mod, buget și continuitate](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintRecaptureRegressionTest.java)

## Comparația italiană și istorii tematice noi

Verificați recapturile legale și legate, în ambele culori, prin căutări la rece la același orizont. Păstrați drept controale un sacrificiu corect și o comparație întreruptă. [Componente de recaptură](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintQueenRecaptureTest.java)

## Refolosirea dovezilor de oracol fără reetichetare

Reutilizați o recepție doar dacă istoricul, rădăcina, adâncimea și identitatea oracolului coincid cu cererea curentă. Păstrați verdictul original și proveniența. Când egalitatea exactă schimbă ordinea, comparați separat indiciul, previzualizarea și decizia de pe tabla manuală. [Validatorul oracolului](../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAudit.java) · [Controale de egalitate](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintPinSupportTest.java)
