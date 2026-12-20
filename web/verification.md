# Verificarea Web

## Pe scurt

Începe cu proba cea mai restrânsă care poate observa schimbarea. Păstrează poziția, orientarea și limba când compari adaptoarele. [Indexul profilurilor](README.md#build-și-verificare) · [Strategia de testare](../docs/testing/README.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alegerea verificărilor pentru o schimbare Web
    accDescr: Alege componenta, workerul împachetat sau proba randată după comportamentul verificat.
    Change["Schimbare Web"] -->|logică| Test["JVM sau Node"]
    Change -->|paritate| Worker["Worker TeaVM"]
    Change -->|interacțiune| Screen["Probă în browser"]
```

<details>
<summary><strong>Legendă — alege ce trebuie observat</strong></summary>

- Componentele izolează regulile, stocarea, temporizarea și intrările respinse.
- Verificarea workerului împachetat compară ieșirea TeaVM cu JVM pe aceleași fixture-uri.
- Proba de platformă observă interfața randată. Păstrează identitatea candidatului și valorile măsurate în fiecare recepție.

</details>

<details>
<summary><strong>Referințe — selecție și dovadă</strong></summary>

- [Pachete de teste](tests/README.md) · [Comparația JVM și worker](../atf-tests/src/test/java/ro/atf/chess/web/evidence/parity/ChessWebParityPublication.java) · [Contracte APK–Web](parity.md#contracte-și-probe)

</details>

## Paritatea Web a motorului

| Selecție | Observație |
| --- | --- |
| `ChessWebRulesComponentTest` | Reguli, rezultate și cataloage pe JVM. |
| `ChessWebParityPublication` cu `chess.web.bundle` | Rezultate JVM/worker pe aceleași cazuri și structura livrării. Cele două adrese istorice din rădăcină trebuie fie să existe amândouă, fie să lipsească amândouă. |
| `PortableSha256Test` · `TeaVmPortabilityGovernanceTest` | Vectori de hash JDK și portabilitate, inclusiv refuzul încărcării dinamice a furnizorilor sau claselor. |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Construirea motorului portabil și verificarea workerului împachetat
    accDescr: Resursele se generează pe JVM-ul de build, motorul Java și adaptorul se traduc, apoi workerul din pachet se compară cu rezultatele JVM.
    Data["YAML și index ECO"] -->|generează| Portable["Loader portabil"]
    Portable -->|compilează Java| Engine["Modul TeaVM"]
    Engine -->|împachetează| Bundle["Runtime imuabil"]
    Bundle -->|aceleași cazuri| Parity["Dovadă JVM-worker"]
```

<details>
<summary><strong>Legendă — generare, împachetare și paritate</strong></summary>

- Generatorul folosește SnakeYAML pe JVM-ul de build și păstrează octeții indexului ECO. Compilarea folosește loaderul generat în locul celui obișnuit, sursele Java comune și adaptorul Web. SnakeYAML rămâne în afara classpath-ului tradus de TeaVM.
- Împachetarea verifică resursele Stockfish înainte de a crea runtime-ul. Amprenta manifestului ordonat dă numele `runtime/<SHA-256>/`. Apoi `index.html` indică acel runtime. Un fișier imuabil existent este acceptat doar dacă octeții coincid.
- `ChessWebParityPublication#workerAndJvmShareTheRulesAndData` rulează aceleași cazuri prin `run-parity-worker.mjs` și verifică structura livrării. Admite ambele adrese istorice din rădăcină sau absența ambelor. Dacă există doar workerul sau doar motorul în rădăcină, verificarea eșuează. [Procedura Pages](parity.md#publicarea-linkului) leagă separat arborele static calificat, artefactul și octeții serviți.

</details>

<details>
<summary><strong>Referințe — build, împachetare și verificarea parității</strong></summary>

- [Intrarea de build](tools/Build-ChessWeb.ps1) · [Generatorul de resurse](tools/GenerateChessResources.java) · [Dependențele compilatorului](tools/teavm-dependencies.xml)
- [Împachetarea Web](tools/package-web.mjs) · [Testele împachetării](tests/publication/package-web.test.mjs) · [Publicatorul parității](../atf-tests/src/test/java/ro/atf/chess/web/evidence/parity/ChessWebParityPublication.java)

</details>

Rulați din rădăcina checkout-ului cu PowerShell 7, JDK 21, Maven și Node.js. Alegeți un `$workRoot` extern nou și pregătiți argumentele depozitului Maven privat. Compilatorul Web își rezolvă separat dependențele. Folosiți `-Offline` pentru buildul Web și `-o` pentru selecția Maven când cache-urile lor sunt complete. [Configurarea depozitului privat](../release-tools/README.md#build-și-comenzi)

<details>
<summary><strong>Construiește runtime-ul și compară workerul din pachet cu JVM</strong></summary>

<!-- chess-pair: example -->
```powershell
$site = ./web/tools/Build-ChessWeb.ps1 -WorkRoot $workRoot
$report = Join-Path (Split-Path -Parent $site) 'web-parity.html'
mvn @mavenRepo -pl atf-tests -am test '-Dtest=ChessWebRulesComponentTest,ChessWebParityPublication,SuiteGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.web.bundle=$site" "-Dchess.extent=$report"
```

</details>

Buildul curat și arborele static fixat prin [publication.request](publication.request) folosesc adrese de runtime versionate. Din ambele lipsesc workerul și motorul istorice din rădăcină. Dacă un arbore păstrează acele adrese, păstrați perechea și octeții originali.

Folosiți același `$site` la verificarea workerului și la [proba Stockfish randată](stockfish.md#proba-stockfish-randată). [Verificările Node.js directe pe pachet](tests/README.md#execuție-locală) au propriul diagnostic.

### Intrarea în meniul Web

- **Componentă.** `ChessWebShellTest` compară titlul și grupurile EN/RO cu Android și verifică rutele directe, istoricul și revenirea. `MatchSetupTest` oferă cazurile de culoare pentru `ChessWebParityPublication#packagedWorkerResolvesAndSavesTheSharedColorChoices`.
- **Browser MCP.** Pornește din linkul README-ului principal, într-un profil nou. Consemnează ordinea meniului, limba și revenirea din ruta verificată. [Meniul și piesele](games.md#meniul-principal-și-piesele)

### Paritatea meniurilor și indiciilor

| Selecție | Observație |
| --- | --- |
| `ChessWebOptionsMenuTest` · `WebUiParityGovernanceTest` | Încadrare, Escape, focus și suprafețe necunoscute. Include compact și desktop, text 130%, pagină derulată și liste lungi. |
| `HintReplayPresentationTest` · `HintArrowTest` | Cursoare independente în redare și vârful săgeții oprit la 12% din latura casetei înaintea centrului țintei, inclusiv cu rotunjiri și în ambele orientări. |

Păstrează pozițiile așteptate și măsurate în Extent. Folosește Browser MCP și o captură Android separată pentru suprafața afectată. [Studiu și navigare](study.md#studiu)

### Geometria comună a tablei

`BoardPanelLayoutTest`, `ChessWebBoardSizingTest` și `BoardSizingGovernanceTest` acoperă pătratul, bara de evaluare, spațiul pe verticală și dimensiunile invalide. `NavigationGovernanceTest` verifică titlul comun, Înapoi și proiecția liniei. [Dimensionarea și navigarea](study.md#tabla-din-probleme-și-din-partidă)

Folosește [profilurile și comenzile din Studiu](study.md#verificarea-studiului) pentru compact, desktop și landscape. Acolo este inclus și selectorul `ChessWebOpeningLandscapePlaywrightE2e`.

Pentru o redare modificată, consemnează cele 64 de casete pătrate, laturile tablei sursă și ale redării, dreptunghiurile comenzilor, derularea dialogului și geometria la Înainte, Înapoi și schimbarea variantei. Leagă observațiile Web de runtime-ul servit, iar pe cele Android de APK. [Contractul de redare](../docs/board/README.md#redare-la-dimensiunea-sursei)

### Controlul replicilor AI

- **Selecție.** `MatchControlsTest` și `ChessWebParityPublication#packagedWorkerKeepsAiIdentityThroughManualControl` folosesc [fixture-ul de automatizare](../atf-tests/src/test/resources/match-automation-cases.json). `ChessWebShellTest` verifică anularea și textele EN/RO. `MatchLedgerTest` acoperă clasificarea salvărilor vechi.
- **Dovadă.** Slotul, ID-ul și checkpointul, respingerea unei replici depășite, o singură replică la reactivare și eligibilitatea Elo după o mutare manuală. [Comportamentul replicilor](games.md#controlul-replicilor-ai)

### Analiza în partida cu AI

- **Partida comună.** `MatchAnalysisParityTest` verifică aceeași deschidere, același checkpoint v6 cu numele adversarului și aceeași semimutare, inclusiv pentru evaluare, mat și starea terminală. JVM verifică și checkpointurile vechi. Pe workerul împachetat selectează `packagedWorkerProjectsInlineMatchAnalysis` din `ChessWebParityPublication`. [Cazuri comune](../atf-tests/src/test/resources/match-analysis-cases.json)
- **Capturile originale.** `MatchCapturesTest`, `AnalysisCaptureParityTest` și `packagedWorkerProjectsRecordedApkCaptureFrames` din același publicator verifică valorile Extent pentru semimutările 13–16, inversarea tablei și reload. [Cadre cu piese capturate](../atf-tests/src/test/resources/match-capture-rows.json) · [Randare simulată](tests/match/presentation/match-captures.test.mjs)
- **Locuri și istoric.** `MatchSeatParityTest`, `MatchSetupTest` și `MatchHistorySelectionTest` verifică locurile stabile, numele distincte, etichetele de început și capăt și aceeași semimutare afișată.

`MatchAnalysisParityTest` verifică obligatoriu cazurile numerice Native pe JVM. Metoda cu workerul împachetat cere `-Dchess.web.nativeCompatibility=true` pentru fostul furnizor Native. Fiecare caz de compatibilitate are o limită de 600 de secunde pentru procesul care execută căutarea Native compilată cu TeaVM. Probele implicite ale workerului păstrează limita de 180 de secunde. Pentru comportamentul Stockfish curent, folosiți [verificările providerului](stockfish.md#verificare).

Urmează [ghidul analizei AI](games.md#analiza-în-partida-cu-ai) pentru traseul din interfață. Asociază capturile pe compact și lat când verifici încadrarea vizuală.

### Sanity nativ la dimensiunea sursei

| Adaptor | Profil compact | Dovadă |
| --- | --- | --- |
| Android | 720 × 1280 · 320 dpi · 1,3× | Configurare EN/RO, redare și restart de proces. |
| Web | 360 × 640 · 130% | Capturi EN/RO în browser la istoric, redare, revenire și reluare. |

- **Componentă.** `ReplayBoardLayoutTest` și `ChessWebStudyShellTest#replayChromeKeepsFixedSlots` verifică pozițiile fixe și geometria invalidă. `ChessWebMatchAnalysisEvidenceTest` verifică faptul că un lot pentru poziția curentă nu poate valida scorul sau varianta din istoric.
- **Android.** Rulează `-AnalysisOnly -CompactMatchAnalysisOnly`, cu `-Distribution -SourceCommit <sha>` pentru APK-ul semnat exact. Importă recepțiile originale cu `AndroidSanityPublication#publishCompactMatchAnalysisSanity`. [Dispozitiv și recepție](../docs/testing/android/android-replay.md#dimensiunea-sursei-și-textul-mărit)
- **Web.** `ChessWebMatchAnalysisPublication` verifică `chess.web.match.browser`, `chess.web.match.runtime`, `chess.web.match.runId` și `chess.web.match.source`. Folosește o cale nouă pentru `chess.web.match.extent`. Publicatorul rulează Node pe acel runtime imuabil și salvează loturile de referință lângă capturile originale. [Referința Stockfish](tests/match/analysis/stockfish-match-reference.mjs) · [Publicatorul JVM](../atf-tests/src/test/java/ro/atf/chess/web/evidence/match/ChessWebMatchAnalysisPublication.java)

| Checkpoint | Aserțiune |
| --- | --- |
| Istoric după 1.e4 | Bara, eticheta Stockfish localizată și mutarea indicată corespund lotului exact pentru semimutarea 1. Săgețile înainte și înapoi păstrează dreptunghiul tablei de joc. |
| Linie și revenire | Pașii 0 → 1 → 2 → 1 afișează prima mutare, replica și revenirea din aceeași variantă principală. Tabla de redare rămâne pătrată și fixă. Închiderea reface semimutarea 1 și indiciul ei. |
| Redeschidere la 2/2 | Indiciul este inițial ascuns. Dezvăluirea folosește lotul exact separat pentru semimutarea 2. |
| Lățime utilă | La 130%, bara de 8 px, spațiul de 5 px și tabla pătrată umplu lățimea dintre marginile interioare. Ținta bulbului rămâne complet vizibilă și are cel puțin 48 px. |

<details>
<summary><strong>Publică ambele recepții compacte din browser</strong></summary>

Folosiți același ID de rulare, aceeași revizie sursă și același runtime imuabil pentru capturile EN și RO. Node din PATH trebuie să poată citi acel runtime. Puteți indica executabilul cu `-Dchess.web.node=<cale>`.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebMatchAnalysisPublication' `
    "-Dchess.web.match.browser=$browserReceipts" "-Dchess.web.match.runtime=$runtime" `
    "-Dchess.web.match.runId=$runId" "-Dchess.web.match.source=$sourceCommit" `
    "-Dchess.web.match.extent=$extent"
```

</details>

### Actualizarea pachetului Web

- **Componentă.** `PagesWorkflowComponentTest` verifică fluxul arborelui static. [Testele cererii](tests/publication/publication-request.test.mjs) resping cererile greșite, duplicate și înlocuite.
- **Livrare.** Leagă commitul static și manifestul de execuția Actions, apoi compară prin HTTPS octeții serviți. [Procedura Pages](parity.md#publicarea-linkului)
- **Browser MCP.** Refolosește profilul care a salvat o partidă pe pachetul anterior. Reîncarcă din README cu cache activ. Consemnează adresele resurselor, checkpointul reluat, evaluarea și indiciul funcțional.

### Orientarea tablei în partidă

`MatchControlsTest`, `MatchStoreTest` și `ChessWebParityPublication#packagedWorkerPreservesTheMatchWhenFlipping` verifică poziția, istoricul și orientarea. `ChessWebShellTest` verifică înlocuirea replicii vechi cu una singură la revizia curentă. În [traseul partidei](games.md#partida-cu-ai), consemnează semimutarea din istoric, colțurile tablei și focusul după revenire.

### Partide salvate, arhivă și continuare

| Selecție | Dovadă |
| --- | --- |
| `MatchStoreTest` · `MatchLedgerTest` · `MatchLedgerPreferencesTest` · `MatchListsProjectionTest` | Migrare, ambele limite de zece, înlocuire și redeschidere. |
| `ChessWebMatchListPresentationTest` · `ChessWebMatchListPlaywrightE2e` · `ChessWebLedgerPublication` | Paritatea etichetelor, listele inițiale, reîncărcarea, checkpointurile și capturile. Serverul loopback trebuie să livreze WASM cu `application/wasm`, iar browserul trebuie să reîncarce pagina fără erori. [Comenzi pentru partidele salvate](games.md#partide-salvate-și-încheiate) |
| `MatchLedgerReviewTest` · `ArchivedReviewContinuationTest` · `ChessWebArchiveReviewsPublication` · `ChessWebArchiveContinuationPublication` | Identități separate în arhivă, analiză salvată, punctul exact de continuare și refuzul când sloturile sunt pline. [Reluarea analizei arhivate](game-review.md#reluarea-analizei-unei-partide-arhivate) · [Continuare](game-review.md#continuarea-din-analiza-partidei) |

Android folosește `-MatchMenusOnly` și `-GameReviewOnly` pentru recepțiile proprii. [Sanity nativ](../docs/testing/android/sanity.md#sanity-android)

### Studiu Web

Pentru o schimbare la adaptorul tablei de analiză, RAG selectează `ChessWebAnalysisStudyTest` și indică proba separată `study-analysis-worker.mjs` pe site-ul compilat. [Probele de studiu pe motorul compilat](study.md#verificarea-studiului) · [Verificarea tablei de analiză compilate](../.github/workflows/chess-web-analysis.yml)

În funcție de suprafața afectată, selectează `ChessWebQuestStudyTest`, `ChessWebOpeningStudyTest` sau `ChessWebAnalysisStudyTest`. `ChessWebStudyShellTest` rulează și workerul cu `chess.study.bundle`. [Profiluri, comenzi și capturi Studiu](study.md#verificarea-studiului)

### Reluarea Game Review pe Android și Web

| Selecție | Dovadă |
| --- | --- |
| `ChessGameSessionTest` · `GameReviewSessionTest` · `MatchAnalysisCacheComponentTest` | Poziție restaurată, cursorul variantei, identitatea cache-ului, invalidare și refuzul comenzilor depășite. |
| `GameReviewGraphParityTest` · `ChessWebReviewGraphPublication` | Punctul selectat din grafic și mutarea vizibilă rămân legate după reload. [Proba graficului](game-review.md#graficul-analizei-partidei) |
| `ChessWebReviewPresentationTest` · `ChessWebReviewAccessibilityTest` | Calificative, focus, încadrare și sursa fiecărui anunț. [Proba tastaturii](game-review.md#tastatura-în-analiza-partidei) · [Cititor de ecran](game-review.md#cititorul-de-ecran-în-analiza-partidei) |

[Comenzile pentru analiza partidei](game-review.md#analiza-partidei) acoperă importul și reload-ul real. [Proba TalkBack](../docs/testing/android/sanity.md#proba-talkback)

### Alegerea referinței după motor

| Probă | Referință | Ce trebuie să coincidă |
| --- | --- | --- |
| Replica Native Hard după reîncărcare | Calculul Native pe JVM din configurarea și alegerea de deschidere salvate exact | O singură replică UCI, noul checkpoint și Negrul la mutare. [Proba partidei cu AI](games.md#partida-cu-ai) |
| Compatibilitatea analizei Native | Fixture-uri numerice Native pe JVM și adaptorul explicit de compatibilitate TeaVM | Aceeași evaluare și variantă Native pentru același checkpoint și aceeași semimutare. [Probele analizei AI](#analiza-în-partida-cu-ai) |
| Import, grafic, tastatură și cititor de ecran | Același raport JVM importat și amprenta lui | Mutarea selectată, punctul din grafic, linia, focusul și vorbirea după restaurare. [Probele analizei partidei](game-review.md#analiza-partidei) |
| Rapoarte noi pentru partida activă și arhive | Rulare independentă a WASM-ului Stockfish din pachet în ordinea calculelor | Analiza proiectată exact și ambele loturi pe semimutare. [Comparația Stockfish](#compararea-analizelor-stockfish-în-extent) |
| Analiză compactă într-o partidă cu AI | Loturi Stockfish exacte din pachet pentru pozițiile din istoric și cea curentă | Scorul localizat, bara, indiciul și redarea din semimutarea afișată. [Recepția compactă](#sanity-nativ-la-dimensiunea-sursei) |

Ambele runtime-uri calculează sămânța de amestecare din aceleași câmpuri ale tablei și folosesc regula JVM originală pentru indicii din interval. Alegerile salvate păstrează ordinea istorică JVM. Proba de paritate verifică secvențele din poziția inițială și după 1.e4, inclusiv granițele ciclurilor și o alegere salvată mare. [Alegerea portabilă a deschiderii](../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningRepertoire.java) · [Regresia replicii determinate de alegerea salvată](../atf-tests/src/test/java/ro/atf/chess/web/evidence/ChessWebBotEvidenceTest.java)

### Compararea analizelor Stockfish în Extent

Publicatoarele pentru partida activă și arhive compară rapoarte din același build Stockfish, cu aceeași politică de căutare. JVM decodează ambele rapoarte pentru checkpointul exact, verifică liniile legale și reconstruiește analiza cu calificative. Probele separate de paritate Native compară în continuare motorul intern pe JVM și TeaVM.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Compararea pe JVM a analizei Stockfish din browser cu referința
    accDescr: Edge înregistrează analiza din pachetul servit. Un proces Node nou rulează același Stockfish fixat, pornind de la checkpoint. JVM decodează ambele rezultate și verifică fiecare semimutare.
    Edge["Analiză în Edge"] -->|recepție| Jvm["Verificare JVM"]
    Checkpoint["Checkpoint exact"] -->|rulare nouă| Node["WASM fixat în Node"]
    Node -->|referință| Jvm
    Jvm -->|pe semimutare| Extent["Extent"]
```

<details>
<summary><strong>Legendă — intrări reproductibile și verificări exacte</strong></summary>

- Edge furnizează checkpointul, raportul sau registrul, observațiile și capturile. Proba partidei active acoperă anularea, o linie în curs și analiza nouă după `d8h4`. Proba de arhivă verifică două rapoarte independente, modurile lor de rating și marcajele după reîncărcare.
- Referința pornește câte un proces Node nou pentru fiecare probă și trimite aceeași succesiune de checkpointuri și moduri de rating prin brokerul din pachet. Astfel păstrează reutilizarea căutărilor exacte anterioare din probă. Verifică amprentele scriptului și WASM-ului Stockfish și salvează analizele de referință și diagnosticul lângă recepția browserului.
- Extent verifică egalitatea rapoartelor, calificativele, scorurile, adâncimea și ambele linii pe semimutare. Verifică și fiecare lot complet de căutare liberă și forțată, inclusiv centipionii sau distanța până la mat, WDL, variantele principale, nodurile și adâncimea selectivă. Timpul rămâne în dovada originală ca telemetrie a gazdei și este exclus din comparație.

</details>

<details>
<summary><strong>Referințe — rularea de referință și validarea recepțiilor</strong></summary>

- [Referința Stockfish în Node](tests/publication/stockfish-review-reference.mjs) · [Comparația JVM](../atf-tests/src/test/java/ro/atf/chess/web/stockfish/WebStockfishReviewReference.java) · [Testul de regresie al comparației](../atf-tests/src/test/java/ro/atf/chess/web/stockfish/WebStockfishReviewReferenceTest.java)
- [Publicatorul partidei active](../atf-tests/src/test/java/ro/atf/chess/web/evidence/ChessWebGamePublication.java) · [Publicatorul arhivelor](../atf-tests/src/test/java/ro/atf/chess/web/evidence/review/ChessWebArchiveReviewsPublication.java)

</details>

Rulați [proba partidei active](games.md#partida-locală-și-o-analiză-nouă) și [proba de arhivă](game-review.md#reluarea-analizei-unei-partide-arhivate) pe rând, cu site-ul construit și câte un director nou de dovezi. Publicatoarele folosesc `node` din PATH, configurabil prin `-Dchess.web.node=<cale>`.

## Revizuirea dovezilor cu LangGraph

Folosește LangGraph ca să verifici că rezultatele JVM originale aparțin schimbării revizuite. Actions pornește de la diferențele Git. Pilotul de release fixează și dovada buildului. Browserul și Android trimit propriile observații către ReleaseGate.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"sequence":{"actorMargin":32,"width":104,"messageMargin":24,"diagramMarginX":8,"diagramMarginY":8}}}%%
sequenceDiagram
    accTitle: Revizuirea LangGraph de la intrarea Java la checkpoint
    accDescr: LangGraph verifică identitatea înainte să compare planul și XML-urile originale. O identitate diferită oprește revizia.
    participant Input as Revizie
    participant Graph as LangGraph
    Input->>Graph: Pornire sau reluare
    alt Identitate validă
        Graph->>Graph: Compară planul și XML
        Graph-->>Input: Checkpoint nou
    else Identitate schimbată
        Graph-->>Input: Oprire cu eroare
    end
```

<details>
<summary><strong>Legendă — identitate, ordine și amprente fixate</strong></summary>

- **Intrări.** Actions compară sursa și baza revizuită. Pilotul de release adaugă amprenta dovezii buildului. [Workflow-ul și dovezile din Actions](../release-tools/README.md#rag-în-actions)
- **Reluare.** `verifyResume` verifică același domeniu al reviziei, commitul, baza, ID-ul rulării și amprenta planului. Pentru release verifică și amprenta dovezii buildului. O identitate schimbată oprește revizia înaintea scrierii unui checkpoint.
- `compareSelection` compară listele în ordine. `reconcileReceipts` rulează pentru ambele rezultate ale comparației și aplică prima regulă potrivită din tabel. XML-ul fixat trebuie să păstreze amprenta admisă. Un original primit primește o amprentă fixată, iar o amprentă neschimbată este revalidată.
- Fiecare rezultat se scrie într-un fișier nou din afara checkoutului, cu modul `ADVISORY_ONLY`. Octeții checkpointului existent se păstrează. CLI-ul semnalează distinct un verdict negativ și o eroare de execuție.

</details>

<details>
<summary><strong>Referințe — revizuire și acceptare</strong></summary>

- [Comenzile pilotului](../release-tools/README.md#pilotul-langgraph) · [Implementarea LangGraph](../release-tools/langgraph/pilot.mjs) · [RagLangGraphPilotAudit](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagLangGraphPilotAudit.java) · [Calificarea ediției](../docs/release/README.md#calificare-și-publicare)

</details>

| Prima condiție îndeplinită | Starea checkpointului |
|---|---|
| Selecția din diff și planul exact diferă, inclusiv ca ordine. | `DIFFERENT` |
| Există o recepție neașteptată sau invalidă ori un XML admis a fost schimbat sau a dispărut. | `RECEIPTS_INVALID` |
| O cale revizuită cere încă verificare manuală. | `NEEDS_REVIEW` |
| Revizia sursei a selectat zero clase JVM directe. | `NO_JVM_CHECKS` |
| O recepție din plan încă lipsește. | `PENDING` |
| Toate recepțiile din plan corespund, iar condițiile precedente lipsesc. | `RECEIPTS_MATCHED` |
