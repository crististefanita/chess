# Matricea executabilă de testare

## Pe scurt

Porniți de la comportamentul modificat. Identificați modulul care răspunde de cod și alegeți cel mai restrâns nivel de testare care poate observa comportamentul vizat.

### Alegerea celui mai restrâns test util

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alegerea testului care observă schimbarea
    accDescr: Urmăriți schimbarea de la modulul responsabil până la cel mai restrâns test și rezultatul lui.
    Change["Schimbare"] -->|indică| Owner["Modul responsabil"]
    Owner -->|selectează| Test["Granița testului"]
    Test -->|produce| Evidence["Rezultat"]
```

<details>
<summary><strong>Legendă — selecție și scop</strong></summary>

- Modulul responsabil indică punctul de pornire. Testele pentru Chess Core rulează prin `atf-tests`.
- Alegeți cea mai restrânsă graniță care exercită comportamentul. Folosiți un parcurs Android sau în browser dacă riscul depinde de platformă.
- Păstrați rezultatul cu selectorul, executorul și datele de intrare originale.

</details>

<details>
<summary><strong>Referințe — responsabilitate și selecție</strong></summary>

- [Strategia de testare](../docs/testing/ATF_TestingStrategy.md)
- [Modulul de teste ATF](README.md)

</details>

| Ce vreți să verificați? | De unde începeți |
|---|---|
| Găsiți modulul și executorul potrivit | [Matricea detaliată modul × nivel de testare](#matrice-detaliată-modul--nivel-de-testare) |
| Rulați o suită JVM sau o metodă de test | [Suite JVM](#suite-jvm) |
| Rulați verificări Android sau Web ori importați o recepție existentă | [Executori și dovezi](#executori-și-dovezi) |
| Rulați un studiu cu date externe | [Porțile dovezilor externe](#porțile-dovezilor-externe) |
| Vedeți cum verifică LangGraph dovezile JVM | [Revizuirea cu LangGraph](#revizuirea-cu-langgraph) |
| Revizuiți o schimbare în această pagină | [Guvernanța matricei](#guvernanța-matricei) |

✅ marchează o verificare JVM offline pentru modulul responsabil. Celulele cu nume indică probe selectate explicit. Linia arată că matricea nu are un selector reprezentativ la acel nivel.

<!-- chess-coverage-summary -->
| Modul responsabil | Unitar | Componentă | Integrare | E2E | Granița verificată |
|---|:---:|:---:|:---:|:---:|---|
| [`android`](../android/README.md) | — | — | — | — | Rădăcina Gradle deleagă aplicației. |
| [`android/app`](../android/app/README.md) | — | ✅ | — | [Dispozitiv](#executori-și-dovezi) | Prezentarea recomandărilor în JVM și analiza nativă în aplicația instalată. |
| [`atf-tests`](README.md) | — | ✅ | [Recepție](#executori-și-dovezi) | — | Contracte de produs offline și importul dovezii Android board sanity originale. |
| [`chess-core`](../chess-core/README.md) | — | ✅ | — | — | Istoricul partidei păstrează rocada și captura en passant la reluare. |
| [`release-tools`](../release-tools/README.md) | — | ✅ | [PowerShell](#executori-și-dovezi) | — | Pregătirea planului RAG și argumentele spațiului de lucru Maven. |
| [`web`](../web/README.md) | [Node.js](#executori-și-dovezi) | ✅ | [Worker](#executori-și-dovezi) | [Playwright](#executori-și-dovezi) | Navigarea prin variante, interfața Web, workerul împachetat și parcursul Stockfish cu indiciu, recapitulare și reîncărcare. |
<!-- /chess-coverage-summary -->

Marcajele arată ce graniță poate fi selectată. Pentru rezultatul rulării, consultați raportul sau recepția originală a testului. Convenția de prezentare urmează [matricea ATF-J8](https://github.com/crististefanita/atf_j8/blob/main_RO/docs/testing/ATF_TestingGuide.md).

### Selectori exacți

`chess-core` rulează prin modulul Maven `atf-tests`. Selectați clasa sau metoda JUnit prin `-Dtest`. Rulați comenzile Node.js și PowerShell indicate din rădăcina proiectului.

<details>
<summary><strong>Deschideți matricea executabilă completă</strong></summary>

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

</details>

## Matrice detaliată modul × nivel de testare

`—` indică un nivel fără selector reprezentativ. Clasele sau metodele se selectează prin Maven/JUnit, iar comenzile `node`, `pwsh` și `.ps1` folosesc executorul indicat.

- **Unitar.** Comportament izolat, cu intrări controlate.
- **Componentă.** Comportament coerent în interiorul unui subsistem.
- **Integrare.** Interfață reală între două părți sau medii de execuție.
- **E2E.** Un parcurs în aplicația Android instalată sau într-un browser real.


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

Rădăcina Gradle `android` deleagă modulului `android/app`. Reactorul Maven compilează `chess-core` ca surse de producție ale modulului `atf-tests`.

## Executori și dovezi

| Graniță | Înainte de rulare | Ce demonstrează rezultatul |
|---|---|---|
| Maven / JUnit | Folosiți JDK 21, Maven și Node.js disponibile în PATH. Alegeți o cale Extent nouă la fiecare rulare. | Aserțiunile JVM selectate. Testele de componentă ale interfeței Web includ contracte de accesibilitate rulate prin Node.js. |
| Web / Node.js | Rulați filtrul exact după numele testului din matrice, din rădăcina proiectului. | Contractul izolat de navigare prin variante și diagnosticul Node.js. |
| Unelte de release / PowerShell | Folosiți PowerShell 7 și un director `$workRoot` alocat rulării. | Validarea argumentelor pentru depozitul Maven la nivel de script și diagnosticul acesteia. |
| Android / recepție board sanity | Indicați recepția originală `prepare` la `chess.android.receipt`, cu celelalte fișiere ale fazelor și capturile aceleiași rulări. | Verdictul original al verificării board sanity și proveniența lui în Extent. |
| Android / aplicație instalată | Pregătiți `-Adb`, `-Serial` și `-LeaseFile`, apoi folosiți `-AnalysisOnly` pentru intrarea din matrice. [Executor Android](../docs/testing/android/sanity.md) | Parcursul de analiză instrumentat pe dispozitivul selectat. |
| Web / worker împachetat | Construiți pachetul Web cu workerul TeaVM și indicați locația lui prin `chess.web.bundle`. [Build Web](../web/README.md) | Integrarea workerului împachetat cu analiza integrată a partidei. |
| Web / Playwright | Furnizați `chess.web.bundle`, `chess.web.playwright.browser` și un `chess.stockfish.browser.extent` nou. [Stockfish Web](../web/stockfish.md#verificare) | Parcursul real în browser de la indiciul Stockfish la recapitulare și reîncărcare. |

### Publicarea unei recepții Android

Publicatorul importă rezultatul board sanity. Intrarea `-AnalysisOnly` din matrice rulează un parcurs Android separat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la board sanity la raportul Extent
    accDescr: Board sanity produce o recepție nativă. Publicatorul JUnit o importă în Extent.
    Runner["Board sanity"] -->|produce| Receipt["Recepție nativă"]
    Receipt -->|intră în| Publisher["Publicator JUnit"]
    Publisher -->|consemnează| Report["Raport Extent"]
```

<details>
<summary><strong>Legendă — proveniența recepției</strong></summary>

- Board sanity produce recepția originală, fișierele fazelor și capturile.
- `AndroidSanityPublication#publishBoardSanity` importă acea rulare. TalkBack are un publicator dedicat.
- Extent păstrează verdictul importat și originea lui.

</details>

<details>
<summary><strong>Referințe — executor și publicator</strong></summary>

- [Ghidul Android sanity](../docs/testing/android/sanity.md)
- [Sursa publicatorului](src/test/java/ro/atf/chess/AndroidSanityPublication.java)

</details>

## Suite JVM

Folosiți intrarea implicită pentru verificările offline. În IDE, rulați suita ca test JUnit. Pentru a izola un contract în Maven, selectați o clasă sau o metodă exactă cu `-Dtest`.

| Intrare JUnit | Ce verifică |
|---|---|
| `ChessJvmSuite` | Intrarea Maven implicită pentru componente și guvernanță. Exclude toate testele etichetate `benchmark`. |
| `ChessComponentSuite` | Verificări JVM offline pentru reguli, poziții și probleme, progres, partide, deschideri, indicii și geometrie. Include contracte de accesibilitate Web rulate prin Node.js. |
| `ChessGovernanceSuite` | Granițele surselor de producție, inventarul suitelor, rezultatele și diagnosticul Extent, legăturile locale din documentație, politica AI și calificarea release-ului. |
| `ChessDiagramGovernanceSuite` | Verificări dedicate pentru Markdown și diagrame prin API-ul public de audit. Cele douăsprezece metode aparțin deja suitei primare `ChessGovernanceSuite`. Numărați fiecare metodă o singură dată. |
| `ChessBenchmarkSuite` | Stockfish, liga offline și ancora Elo. Fiecare probă activată explicit cere intrările documentate. |

Din rădăcina proiectului, în copia de lucru temporară, alocați un `$mavenRepo` separat fiecărei copii folosite în paralel. Folosiți un `$workRoot` nou pentru rapoarte. [Configurarea depozitului privat](../release-tools/README.md#build-și-comenzi)

<details>
<summary><strong>Rulați selecția JVM</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
mvn @mavenRepo test '-Dtest=ChessMatchTest#historyPreservesCastlingAndEnPassant' "-Dchess.extent=$workRoot/match-history.html"
```

</details>

[Sursele suitelor JUnit](src/test/java/ro/atf/chess/suites)

### Porțile dovezilor externe

JUnit marchează ca omise probele bazate pe recepții dacă proprietatea de ieșire lipsește sau este goală. Furnizarea căii activează proba și impune revizia și amprentele fixate în protocolul studiului. Recepțiile lipsă, străine sau modificate duc la eșecul probei activate.

| Probă | Proprietate de activare |
|---|---|
| Auditul indiciilor Hard | `chess.hardHintStudy.output` |
| Publicarea ligii Hard | `chess.hardLeague.output` |
| Studiu de probleme cu motorul nativ | `chess.puzzleStudy.output` |
| Colecția auditului indiciilor | `chess.hintAudit.output` |
| Arhiva învățării și auditul de după partidă | `chess.learning.output` |

`SuiteGovernanceTest` verifică apartenența la suite și condițiile de activare. Verificarea fără intrări rulează clasele bazate pe recepții fără proprietățile de intrare și cere omiterea cazurilor benchmark. [Configurarea Stockfish, ligii și ancorei Elo](../docs/board/ai-quality.md#control-la-fiecare-schimbare)

<details>
<summary>Dovezi din benchmarkuri și audituri</summary>

- **Liga offline.** `AiLeagueBenchmarkTest` joacă 72 de partide cu cel mult trei workeri și verifică independent reluarea fiecăreia. Folosiți un TSV nou la `-Dchess.league` și o cale Extent nouă pentru rezultate și checkpointuri.
- **Transfer Hard.** În `ChessBenchmarkSuite`, o probă din `HardQuestTransferBenchmarkTest` verifică fiecare problemă publică și independentă pe baza poziției și a obiectivului. Cealaltă măsoară decizia adversarului Hard doar pe baza poziției și consemnează în Extent totalurile pe capitol, ratările și plafonul. Pragul la Antrenament tactic este 39 pentru lotul înghețat de 48 de ID-uri. [Pragurile de regresie](src/test/resources/hard-quest-transfer.yaml)
- **Căutarea pentru probleme.** Păstrați căutarea din aceeași apelare și distingeți plafonul repertoriului de cel adaptiv. Auditul folosește cazuri negative și praguri de precizie înghețate. [Contractul auditului problemelor](../docs/testing/engine/hard-audit.md#auditul-puzzle-urilor-fără-obiectiv-transmis-adversarului)
- **CLI-ul RAG și recepțiile.** [RagCliEncodingTest](src/test/java/ro/atf/chess/RagCliEncodingTest.java) pornește JVM-uri separate și folosește PowerShell 7.4+ (`pwsh` în PATH sau `chess.pwsh`). Paginile de cod vechi pentru stdout și stderr trebuie să producă octeți UTF-8 valizi. Datele Unicode păstrează amprentele citărilor. Proiectele invalide, ancorele lipsă și intrarea coruptă duc la eșec fără o recepție de succes. Extent păstrează comanda, codul de ieșire și octeții originali.

</details>

<details>
<summary>Comparația shift-left și dovezile analizei</summary>

- **Comparați A/B/C pe aceleași date de test.** Rulați suita curentă, candidatul cu verificările existente și candidatul cu teste unitare directe. Păstrați câte o verificare la granița fiecărui adaptor distribuit. [Exemplul MatchStore](README.md#acoperirea-persistenței)
- **Măsurați același bytecode de producție.** Folosiți fișiere de execuție JaCoCo noi și clasele corespunzătoare. Raportați separat contoarele de linii și ramuri din aria analizată, mutațiile negative așteptate și cazurile de excepție. [Contoare JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
- **Auditați calculul analizei.** `CoachingProofTest`, `CoachingProofOracleTest` și `CoachingStabilityTest` verifică liniile forțate, contabilizarea rezervei, întreruperea, cache-ul și alegerea mutării la rădăcină. Înregistrați separat nodurile obișnuite și recepția dovezii.
- **Păstrați proveniența.** Păstrați formatul original al jurnalelor vechi. Verificările tactice încheiate și măsurătorile independente cu Stockfish sau Elo susțin fiecare propria concluzie.

</details>

## Revizuirea cu LangGraph

Pilotul activat explicit reconciliază planul JVM ordonat cu fișierele Surefire XML originale. Maven și JUnit stabilesc verdictele testelor.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: LangGraph reconciliază planul și recepțiile
    accDescr: Planul JVM ordonat și recepțiile Surefire originale intră în revizuirea consultativă.
    Plan["Plan JVM exact"] -->|fixează ordinea| Audit["Revizuire LangGraph"]
    Receipts["Surefire XML"] -->|oferă dovezi| Audit
    Audit -->|scrie| Result["Checkpoint consultativ"]
```

<details>
<summary><strong>Legendă — scop consultativ</strong></summary>

- Reluarea verifică rularea înregistrată și intrările fixate. Reconcilierea distinge recepțiile lipsă, observate, revalidate și invalide.
- `RagLangGraphPilotAudit` citește artefactele existente ale pilotului. Activați-l prin `chess.langgraph.dir` și folosiți o cale Extent nouă.
- Android, Web și calificarea release-ului au propriile porți pentru dovezi.

</details>

<details>
<summary><strong>Referințe — pilotul și auditul executabil</strong></summary>

- [Comanda auditului LangGraph](../release-tools/README.md#pilotul-langgraph)
- [Sursa auditului](src/test/java/ro/atf/chess/RagLangGraphPilotAudit.java)

</details>



## Guvernanța matricei

| Verificare | Ce controlează |
|---|---|
| [TestMatrixGovernanceTest](src/test/java/ro/atf/chess/TestMatrixGovernanceTest.java) | Un rând pentru fiecare modul întreținut, nivelul și selectorul exacte, legătura directă către README și existența selectorului. |
| [SuiteGovernanceTest](src/test/java/ro/atf/chess/SuiteGovernanceTest.java) | O singură suită primară pentru fiecare metodă JVM auditată, plus granițele dintre probele offline și cele activate explicit. |
| [DocumentationGovernanceTest](src/test/java/ro/atf/chess/DocumentationGovernanceTest.java) | Fișierele și ancorele Markdown locale, inclusiv legăturile din feedback. |
| [MarkdownDiagramGovernanceTest](src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java) | Structura Mermaid portabilă, etichetele săgeților și legendele pliate imediat sub diagrame. |
| [DocumentationPairGovernanceTest](src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java) | Poarta pentru pereche compară inventarul documentelor versionate EN/RO, structura și destinațiile legăturilor. Revizuiți sensul traducerii în ambele ediții. |

Când se schimbă un modul responsabil sau un selector, verificați-l în surse și în declarațiile de build, actualizați tabelul marcat în ambele ediții și rulați suita de guvernanță. Păstrați aliniate comenzile, limitele dovezilor și legăturile către secțiuni în EN și RO. [Reguli de redactare](../docs/governance/README.md) · [Ciclul de viață al dovezilor](../docs/testing/documentation-lifecycle.md)

Pentru fluxuri noi, folosiți `LR` pentru ca responsabilitățile și dovezile să se citească de la stânga la dreapta. Fiecare diagramă răspunde la o singură întrebare, cu etichete scurte între ghilimele, săgeți etichetate, legendă și referințe locale imediat dedesubt. [Bune practici ATF-J0 pentru diagrame](https://github.com/crististefanita/atf_j0/blob/cb654a4c/docs/practices/README_Atf_DocumentationBestPractices.md#diagrams-one-question-one-perspective)
