# Auditul indiciilor native cu Stockfish

## Pe scurt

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

- [HardHintAuditedGameTest](../../../atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGameTest.java)
- [StockfishStudyAuditTest](../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAuditTest.java)
- [HardHintStudyBenchmarkTest](../../../atf-tests/src/test/java/ro/atf/chess/HardHintStudyBenchmarkTest.java)

</details>

- **Captură.** `HardHintAuditedGame` cere decizia Hard efectivă, indiciul public și estimarea afișată înaintea fiecărei mutări, inclusiv în prefix și la mutarea adversarului. Inspectarea repetată reutilizează aceeași recepție.
- **Oracol.** Stockfish 19 evaluează istoricul complet la H17 și H19, cu replicile adverse libere. Comenzile și răspunsurile UCI brute rămân într-un singur JSONL legat de sursă.
- **Verdicte.** Integritatea dovezilor și calitatea șahului sunt metode benchmark separate. Un audit valid trebuie să raporteze totuși sugestiile inexacte ca eșec de calitate. [Publicator](../../../atf-tests/src/test/java/ro/atf/chess/HardHintStudyBenchmarkTest.java)

## Captura pereche

Hard nativ păstrează alocația configurată de 100k–200k noduri suplimentare; căutarea H3 inițială nu intră în acel contor. Căutarea obișnuită a indiciului nativ are propriul plafon de 200k de noduri pentru căutarea inițială, frontiera tactică și comparație. Dovada tactică are contor și plafon proprii. Bara folosește estimarea proprie. Niciun scor nativ în centipioni nu este scor Stockfish sau probabilitate calibrată de victorie. [Politici](../../board/ai-quality.md)

Recepția păstrează checkpoint-ul, FEN-ul, culoarea, contoarele, drepturile, PV-urile native efective, toate indiciile oferite, candidații diagnostici, orizonturile selectat și inițial, nodurile și estimarea afișată pentru alb. Sugestia publică poate diferi de alegerea nativă. O altă mutare legală a adversarului își păstrează identitatea; nu eticheta sugestia drept mutare jucată.

[Componentele capturii pereche](../../../atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGameTest.java) resping dovezi lipsă, schimbate sau străine. Mutarea invalidă păstrează recepția în așteptare; una legală o consumă. Colectorul apelează fiecare căutare nativă și de indiciu o singură dată pe checkpoint.

## Verificarea oracolului

Folosește procese Stockfish 19 reci, un fir, hash de 32 MiB, putere completă și ieșire WDL. Se constrânge numai prima mutare testată. Compară fiecare alegere efectivă și sugestie publică cu o căutare liberă pe același istoric și orizont complet. Evaluează independent prima replică adversă din fiecare PV și inspectează finalul liniei. Colecția nu evaluează exhaustiv toate replicile ipotetice ulterioare.

`StockfishStudyAudit` verifică binarul, rularea și sursa, comenzile exacte, adâncimea atinsă, scorul UCI fără limită de fereastră, WDL, nodurile efective și PV-ul legal. O limită de tăiere nu poate înlocui o valoare exactă. FEN-ul și contoarele identice nu autorizează alt istoric. Proiecția respinge varianta oferită lipsă, altă rădăcină sau alt orizont. [Componente negative](../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAuditTest.java)

Scorul așteptat este `W + D/2` în miimi, pentru culoarea la mutare. Păstrează valorile brute libere și constrânse; pierderea diagnostică este diferența plafonată la zero. Pragul fix al pierderii mari este 150‰. Diferențele mici dintre căutări reci separate nu sunt câștiguri Elo. [Politica studiului](../../../atf-tests/src/test/resources/hard-hint-study.yaml)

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

Mențineți istoricul jucat și verificați separat indiciul public, comparația manuală și decizia nativă. O frontieră schimbată recalculează scorurile expuse în modul nou. [Controale de mod, buget și continuitate](../../../atf-tests/src/test/java/ro/atf/chess/HintRecaptureRegressionTest.java)

## Comparația italiană și istorii tematice noi

Verificați recapturile legale și legate, în ambele culori, prin căutări la rece la același orizont. Păstrați drept controale un sacrificiu corect și o comparație întreruptă. [Componente de recaptură](../../../atf-tests/src/test/java/ro/atf/chess/HintQueenRecaptureTest.java)

## Refolosirea dovezilor de oracol fără reetichetare

Reutilizați o recepție doar dacă istoricul, rădăcina, adâncimea și identitatea oracolului coincid cu cererea curentă. Păstrați verdictul original și proveniența. Când egalitatea exactă schimbă ordinea, comparați separat indiciul, previzualizarea și decizia de pe tabla manuală. [Validatorul oracolului](../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java) · [Controale de egalitate](../../../atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java)
