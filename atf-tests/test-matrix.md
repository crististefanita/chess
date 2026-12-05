# Matricea executabilă de testare

## Pe scurt

Alegeți rândul după proprietarul codului și rulați selectorul în executorul indicat. Matricea arată intrările reprezentative. Fiecare nivel afișat are un selector real.

## Modul × nivel de testare

<!-- chess-test-matrix -->
| Modul | Unitar | Componentă | Integrare | E2E | Surse și dovezi |
|---|---|---|---|---|---|
| `android` | — | — | — | — | [Surse și dovezi](../android/README.md) |
| `android/app` | — | `AndroidStockfishCoachingTest` | — | `./scripts/run-android-sanity.ps1 -AnalysisOnly` | [Surse și dovezi](../android/app/README.md) |
| `atf-tests` | — | `ChessComponentSuite` | `AndroidSanityPublication#publishBoardSanity` | — | [Surse și dovezi](README.md) |
| `chess-core` | — | `ChessMatchTest#historyPreservesCastlingAndEnPassant` | — | — | [Surse și dovezi](../chess-core/README.md) |
| `release-tools` | — | `RagPlanPreparationTest` | `pwsh -File release-tools/scripts/tests/MavenRepositoryArguments.Tests.ps1 -WorkRoot $workRoot` | — | [Surse și dovezi](../release-tools/README.md) |
| `web` | `node --test --test-name-pattern "Line cursors distinguish" web/tests/navigation/line-navigation.test.mjs` | `ChessWebShellTest` | `ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` | `ChessWebStockfishPlaywrightE2e#realStockfishHintReviewAndReloadRemainUsable` | [Surse și dovezi](../web/README.md) |
<!-- /chess-test-matrix -->

- Linia indică un nivel fără intrare în această hartă. Rădăcina Gradle Android deleagă aplicației. Maven compilează Chess Core ca director de surse al modulului atf-tests.
- Selectorii JUnit rulează din rădăcina proiectului, prin reactorul Maven, cu un Extent nou. Node și PowerShell au diagnostice proprii. La importul unei recepții native, Extent păstrează originea și verdictul.
- Proba pachetului Web cere workerul TeaVM construit. Selectorii E2E Android și browser cer platforma pregătită și rulează doar explicit. Publicatorul Android importă o recepție existentă.

- **Condiții de platformă.** Android cere `-Adb`, `-Serial` și `-LeaseFile`. E2E în browser cere `chess.web.bundle`, `chess.web.playwright.browser` și un `chess.stockfish.browser.extent` nou. [Executor Android](../docs/testing/android/sanity.md) · [Stockfish Web](../web/stockfish.md#verificare)

## Suite JVM

Folosiți punctul implicit pentru verificările offline. Alegeți o suită pentru o zonă sau selectați metoda exactă dacă schimbarea atinge un singur contract.

<details>
<summary>Comparația shift-left și dovezile analizei</summary>

- **Comparați A/B/C pe aceleași date.** Rulați suita live, candidatul cu verificările existente și candidatul cu teste unitare directe. Păstrați câte o probă de integrare pentru fiecare adaptor distribuit. [Exemplul MatchStore](README.md#acoperirea-persistenței)
- **Măsurați același bytecode de producție.** Folosiți execuții JaCoCo noi și clasele corespunzătoare. Raportați separat acoperirea liniilor și ramurilor, mutațiile negative și cazurile de excepție. [Contoare JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
- **Auditați calculul analizei.** `CoachingProofTest`, `CoachingProofOracleTest` și `CoachingStabilityTest` acoperă liniile forțate, contabilizarea rezervei, întreruperea, cache-ul și alegerea mutării. Păstrați separat nodurile obișnuite și recepția dovezii.
- **Păstrați proveniența.** Jurnalele vechi își păstrează formatul original. Probele tactice încheiate, verificările Stockfish și Elo susțin fiecare propria concluzie.

</details>

| Intrare JUnit | Ce verifică |
|---|---|
| `ChessComponentSuite` | Regulile, pozițiile și problemele, progresul, partida, deschiderile, indiciile și geometria verificată în JVM. Include contractele de accesibilitate Web rulate prin Node.js. Rulează offline. |
| `ChessGovernanceSuite` | Boundary-urile surselor de producție, inventarul suitelor, rezultatele și diagnosticul din Extent, legăturile locale din documentație, politica AI și calificarea release-ului. |
| `ChessDiagramGovernanceSuite` | Subset Markdown/diagrame în pachet propriu, prin API-ul public de audit. Cele douăsprezece metode aparțin în continuare numai suitei primare `ChessGovernanceSuite`; nu combinați subsetul cu părintele pentru a număra o execuție suplimentară. |
| `ChessBenchmarkSuite` | Stockfish, liga offline și ancora Elo. Fiecare probă pornește când primește intrările documentate. |
| `ChessJvmSuite` | Intrarea Maven implicită. Rulează componentele și guvernanța; benchmarkurile cu dovezi externe rămân opționale. |


### Porțile dovezilor externe

`ChessJvmSuite` exclude metodele etichetate benchmark, astfel încât rularea curată nu deschide directorul personal de studiu. În `ChessBenchmarkSuite`, probele bazate pe recepții sunt activate numai dacă proprietatea directorului de ieșire nu este goală; altfel apar ca omise, nu ca aserțiuni trecute. Odată activată, proba cere revizia și amprentele fixate separat și respinge recepțiile lipsă, străine sau modificate.

| Probă | Proprietate de activare |
|---|---|
| Audit indicii Hard | `chess.hardHintStudy.output` |
| Publicare ligă Hard | `chess.hardLeague.output` |
| Studiu puzzle nativ | `chess.puzzleStudy.output` |
| Colecția auditului indiciilor | `chess.hintAudit.output` |
| Arhiva învățării și auditul final | `chess.learning.output` |

`SuiteGovernanceTest` verifică separarea suitei implicite de benchmarkuri și porțile intrărilor. Proba fără intrări invocă și clasele cu recepții, fără proprietăți, și cere omiterea cazurilor benchmark. Protocoalele studiilor dețin argumentele suplimentare de revizie și amprentă.

`SuiteGovernanceTest` verifică și intrarea separată pentru auditul opțional LangGraph. Selectează `RagLangGraphPilotAudit` cu `chess.langgraph.dir` și o cale Extent nouă. [Comanda auditului LangGraph](../release-tools/README.md#pilotul-langgraph)

Din copia TMP, cu JDK 21, Maven și Node.js disponibil în PATH, rulați suita necesară. Alocă `$mavenRepo` separat în fiecare checkout paralel. [Configurarea depozitului privat](../release-tools/README.md#build-și-comenzi)

<details>
<summary><strong>Rulează selecția JVM</strong></summary>

```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
```

</details>

- În IDE, porniți clasa suitei ca test JUnit. Pentru un singur caz, folosiți clasa sau metoda direct, de exemplu `-Dtest=ChessMatchTest#historyPreservesCastlingAndEnPassant`.
- Folosiți un fișier Extent nou la fiecare rulare. `ChessJvmSuite` exclude toate cazurile `benchmark`; rulați `ChessBenchmarkSuite` separat, cu intrările documentate pentru colectarea sau replay-ul dovezilor externe.
- [Intrările JUnit](src/test/java/ro/atf/chess/suites)

JUnit omite probele cu dovezi externe când directorul lor de ieșire/recepții lipsește; `SuiteGovernanceTest` verifică poarta fiecărei clase sau metode. Furnizarea directorului activează proba, iar recepțiile lipsă sau modificate eșuează normal. Maven implicit nu execută metode benchmark. [Configurarea Stockfish, ligii și ancorei Elo](../docs/board/ai-quality.md#control-la-fiecare-schimbare)

`AiLeagueBenchmarkTest` joacă cele 72 de partide ale ligii într-un pool de cel mult trei workeri și verifică separat replay-ul fiecărui rezultat; folosiți o cale TSV nouă în `-Dchess.league` și un Extent nou. Astfel, testul acoperă căutările simultane și păstrarea checkpoint-urilor fiecărui joc.

- `HardQuestTransferBenchmarkTest` rulează în `ChessBenchmarkSuite`. O probă cere soluția corectă pentru fiecare quest public și independent, folosind poziția și obiectivul.
- Cealaltă măsoară decizia adversarului Hard folosind numai poziția. Extent arată totalurile pe capitol, ratările și respectarea plafonului.
- Pragul de 39 la Antrenament tactic se aplică celor 48 de ID-uri din lotul înghețat. [Pragurile de regresie](src/test/resources/hard-quest-transfer.yaml)

- `SuiteGovernanceTest` compară planurile descoperite de JUnit. Fiecare metodă JVM cu audit aparține unei singure suite primare.
- Publicarea recepțiilor Android și TalkBack are intrări explicite. `DocumentationGovernanceTest` verifică fișierele și ancorele Markdown locale, inclusiv cele din feedback.

- **CLI RAG.** [RagCliEncodingTest](src/test/java/ro/atf/chess/RagCliEncodingTest.java) rulează CLI-ul compilat în JVM-uri separate și în PowerShell 7.4+ (`pwsh` în PATH sau `chess.pwsh`). Paginile de cod vechi pentru stdout și stderr trebuie să producă în continuare octeți UTF-8 valizi.
- **Dovezi RAG.** Datele Unicode valide păstrează amprentele citărilor. Proiectele invalide, ancorele lipsă și intrarea coruptă produc eșec fără recepție de succes. Extent păstrează comanda, codul de ieșire și octeții originali stdout/stderr.

Auditul puzzle-urilor păstrează căutarea efectivă din aceeași apelare și distinge plafonul repertoriului de cel adaptiv, cu teste negative și praguri de precizie înghețate. [Contract și interpretare](../docs/testing/engine/hard-audit.md#auditul-puzzle-urilor-fără-obiectiv-transmis-adversarului)
