# Verificarea comună a partidei și tablei

## Pe scurt

Folosiți poziții fixe și istorice salvate pentru navigare, deschideri, partide și analiză. Proprietarii funcțiilor indică acele cazuri care cer randare reală sau ciclul de viață al platformei. [Strategia de testare](../docs/testing/README.md)

## Tabla de analiză dintr-o partidă

<details>
<summary>Probe și limite — Tabla de analiză dintr-o partidă</summary>

- `AnalysisLineTest` și workerul TeaVM citesc `contextual-analysis.json`. Cazurile fixează checkpointul, semimutarea vizibilă și orientarea pentru o partidă cu AI, o arhivă după abandon și o poziție de mat.
- Ele verifică ramificarea, respingerea unui cursor invalid și păstrarea sursei. Componenta cu mock-uri verifică revenirea la partidă și la declanșator, păstrarea marcajului studiului independent și ignorarea răspunsurilor întârziate după ieșire.
- [Contractele APK–Web](../web/parity.md#contracte-și-probe)

Rulați din copia din TMP, cu `$site` din buildul Web.

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=AnalysisLineTest,ChessWebAnalysisStudyTest,ChessWebStudyShellTest#packagedWorkerSharesTheContextualAnalysisCasesWithTheJvm' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.study.bundle=$site" "-Dchess.extent=$report"
```

În sanity, deschideți o partidă la o mutare din istoric, deschideți tabla de analiză și reveniți. Verificați cursorul, orientarea și focusul. Cazurile de legalitate și persistență rămân în componente. [Tabla de analiză pe Web](../web/README.md#studiu)

</details>

## Deschideri

<details>
<summary>Probe și limite — Deschideri</summary>

- `OpeningCatalogTest` verifică parcurgerea pentru ambele culori, pozițiile finale distincte și recunoașterea noilor linii în indexul ECO. `OpeningLessonTest` verifică o singură semimutare la fiecare apăsare, pauza replicii și rejucarea din istoric.
- `MatchAiGovernanceTest` verifică pozițiile de comparație cu Stockfish pentru fiecare lecție. În Engleză și Nimzo-indiană, pozițiile noi măsoară răspunsul negrului înainte de retragerea calului, respectiv de schimbul de pe c3.
- În Catalană și Alapin, comparația pornește cu albul la mutare după ultima replică din lecție.

- Pentru paritatea vizuală APK–Web, `OpeningLessonTest` verifică latura tablei, pragul pentru două coloane și încadrarea după măsurarea etichetelor. `ChessWebOpeningStudyTest` verifică treptele indiciului și contractul de afișare fără browser.
- Componentele afișării deschiderilor cer și scorul, bara și prima recomandare dintr-un singur rezultat încheiat. Numără cererile de analiză la parcurgerea variantelor, ascunderea și reafișarea AI; resping răspunsul întârziat după plecarea și revenirea la același cadru; păstrează indiciile lecției și acoperă rezultatele în așteptare, eșuate și goale. Aceste verificări simulate nu certifică randarea Android.
- `BoardSizingGovernanceTest` leagă pragul compact Web de `OpeningLessonLayout.sidePanelBreakpoint()` și cere derularea internă a detaliilor. Un singur E2E Playwright verifică apoi lecția reală EN/RO la 740 × 420 și text 130%: fără depășirea documentului, ambele etichete, detalii alăturate, pătrat la cel mult 2 px de modelul nativ, geometrie stabilă la Următoarea/Anterioara și capturi incluse. Raportul consemnează browserul, commitul, hashul bundle-ului, acțiunile și aserțiunile punctuale. Acest control Web nu înlocuiește captura separată a APK-ului semnat.

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=OpeningLessonTest,BoardSizingGovernanceTest,ChessWebOpeningStudyTest,ChessWebOpeningLandscapePlaywrightE2e' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$edge" "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.web.opening.extent=$openingExtent" "-Dchess.extent=$componentExtent"
```
- În sanity, deschideți Italiana C54 cu albele la `0 / 12`, apoi dezvăluiți `e2–e4`. Repetați la font 1,3× pe profilul compact de 360 × 640 unități logice și pe cel orizontal de 1280 × 900.
- Laturile țintă sunt 288 și 592 de unități. Comparați poziția tablei înainte și după indiciu, conturul lui `e2`, textul complet și comenzile de minimum 48 de unități.
- În Extent consemnați densitatea și zona utilă de pe Android, viewportul Web și capturile pereche. [Lecțiile](../docs/board/openings.md) · [Probele Studiu](../web/README.md#studiu)

Pe Android, rulați sanity cu `-OpeningsOnly`. Proba joacă destinația indicată în Italiană și sugestia AI compatibilă cu lecția. Verifică mesajul pentru varianta spaniolă sugerată de AI, navigarea în ambele sensuri, rejucarea dintr-o poziție anterioară și tabla orientată pentru negru.

La două apăsări **Următoarea**, proba compară coordonatele și dimensiunile tablei și ale celulelor `a1` și `h8`: când apare **Continuă lecția** și când revine **Indiciu lecție**. Folosește fereastra emulatorului și două măsurători native compacte, de până la 320 × 480 dp și 280 × 440 dp. Extent cere ambele comparații chiar dacă numărul total de aserțiuni este corect.

```powershell
mvn test '-Dtest=AndroidSanityPublication#publishOpeningSanity' "-Dchess.android.receipt=$receipt"
```

Setați `$receipt` la `openings.txt` din dosarul TMP tipărit de runner. Raportul include aserțiunile native și cadrele pentru catalog, indiciu, analiză și rejucare.

Pentru APK-ul semnat, folosiți `-Distribution -IncludeOpenings -SourceCommit <sha>`. Proba folosește același APK instalat ca sanity-ul de bază și salvează recepția și capturile în subdirectorul `openings`.

</details>

## Partidă și istoric

<details>
<summary>Probe și limite — Partidă și istoric</summary>

Verificați în componente partidele, stocarea și analiza. Folosiți sanity-ul Android pentru restarturi de proces, navigarea nativă și dovezi din randare.

<details>
<summary>Responsabili, probe native și publicarea Extent</summary>

`ChessGameBotSessionTest` verifică profilul și culoarea după restaurare, proprietatea turei și respingerea unei replici duplicate. `ChessWebBotPublication` publică proba Edge la `/chess/` și compară mutarea livrată de worker cu JVM. [Sanity Web cu AI](../web/README.md#partida-cu-ai)

`-ActiveMatchOnly` verifică poziția exactă după restart pe tura jucătorului. Publicați recepția `active-match-prepare.txt` cu `AndroidSanityPublication#publishActiveMatchSanity`.

- `-PendingBotOnly` oprește procesul în tura botului într-o partidă Advanced cu jucătorul la Negru. La relansare, proba verifică o singură replică legală după istoric, profilul și poziția.
- Publicați `pending-bot-prepare.txt` cu `AndroidSanityPublication#publishPendingBotSanity` și `-Dchess.android.receipt=$receipt`. Extent leagă capturile de APK, de rulare și de PID-urile distincte.

- `MatchControlsTest` verifică comenzile din meniu în partida activă, în
  istoric și după rezultat, inclusiv remiza doar la tura jucătorului și sensul
  bifei **Lasă AI-ul să mute**. `MatchToolbarResourcesTest` verifică antetul
  comun, țintele tactile, încadrarea textului și etichetele RO/EN.
  Proba nativă deschide meniul la font 1,3×, întoarce tabla păstrând aceleași
  coordonate și verifică poziția selectată în banda de mutări.

- `MatchStoreTest` rulează persistența de producție cu preferințe în memorie și ceas fix. Verifică listele disjuncte după migrare și restart, salvarea atomică la încheiere, reutilizarea locului arhivat și plafonul celor zece partide active.
- `MatchListEntryTest` respinge construirea unui rând pentru meniul greșit. `MatchArchiveTest` verifică și codec-ul analizei, plafonul și identitatea checkpoint-ului.

- `MatchListEntryTest` verifică datele afișate pentru partide în curs, partide încheiate, remize, renunțări și salvări vechi. `MainMenuLayoutTest` verifică textele în română și engleză, ierarhia dintre titlu, mutări și dată, contrastul etichetei și poziția butonului **Înapoi**.
- `MatchSlotsTest` verifică ordinea de înlocuire, controlul manual și respingerea replicilor AI vechi. Android păstrează un parcurs pe meniu, cu o captură a listei și o verificare a deschiderii partidei.

`ChessMatchTest` verifică reluarea din fiecare poziție a unei partide terminate, salvarea variantei noi, rocada, en passant și repetarea poziției. `GameReviewTest` verifică matul ratat, variantele comparate, transpoziția ECO, schimbarea categoriei la configurarea pragului, anularea și estimarea din perspectiva jucătorului. `GameReviewGovernanceTest` verifică valorile implicite, bugetul, reperele Elo și legalitatea liniilor importate. [Metodă, interacțiune și praguri](../docs/board/game-review.md)

- Pentru geometrie, `GameReviewLayoutTest` verifică pătratul maxim, comenzile fixe și spațiul rămas explicației în profiluri portret compacte și late, inclusiv cu text mai mare. Același calcul poziționează tabla în teoria deschiderilor și în **De ce?**.
- `GameReviewGraphLayoutTest` verifică selecția din centrul fiecărui punct pe grafice înguste și partide lungi, rotunjirea între puncte, capetele și cazurile fără lățime utilă. `GameReviewTimelineTest` verifică alinierea cu partida, dispariția deschiderii după prima navigare, limitele cursorului, saltul la moment-cheie, parcurgerea variantei și revenirea la poziția jucată fără modificarea istoricului.

- Proba nativă, opțiunile pentru APK-ul semnat și publicarea Extent sunt în [Calificarea Android a analizei partidei](../docs/testing/android/apk-review.md#calificarea-android-a-analizei-partidei).

`GameReviewTimelineTest` acoperă matul permis și ratat, promovarea la damă și la turn, captura decisivă, schimbul compensat, orizontul inegal și liniile vechi invalide. `MatchStoreTest` verifică restaurarea marcajului după redeschiderea stocării, continuarea separată și invalidarea când se schimbă identitatea. `AndroidReceiptTest` respinge o captură substituită, o fază preluată din altă rulare și un restart raportat cu același PID.

`GameReviewTest` reconciliază tabelul cu mutările individuale, inclusiv zerourile și rolurile inversate când jucătorul are negrul. `MatchActionsTest` verifică refuzul, redeschiderea rezultatului salvat, mutarea din istoric și respingerea unei salvări care suprascrie un mat. [Fluxul jucătorului](../docs/board/README.md#partidă-cu-calculatorul)

- Pentru analiza AI, rulați `-AnalysisOnly`. Prima fază pornește dintr-un joc salvat și verifică becul din istoric, două semimutări ale variantei, geometria tablei și revenirea la cursor fără schimbarea salvării.
- Faza din `analysis-restore/` verifică poziția și indiciul ascuns după restart. Sunt cinci aserțiuni înainte de restart și două după.
- `-IncludeManualAnalysis` rulează și tabla manuală cu același ID.

- `MatchHintTest` verifică ordinea variantelor, destinația jucabilă, promovarea exactă și prioritatea selecției manuale. Include un caz în care mutarea indicată aparține culorii care a mutat deja.
- `MatchEvaluationTest` verifică perspectiva albului, formatarea și proporțiile barei pentru avantaj, egalitate și final. `MatchSetupTest` verifică alegerile de culoare, adâncimile AI, salvările anterioare și mutarea de deschidere a motorului când omul joacă cu negrul.
- `PlayerProfileTest` verifică validarea numelui, iar `MainMenuLayoutTest` verifică gruparea și opțiunile celor două dropdownuri.

- `HintPreviewTest` verifică pașii motorului pe poziții reale, revenirea exactă, matul, schimbul compensat și respingerea unei linii ilegale. Proba din Siciliană urmărește `…Qxf2+ Kxf2` și verifică diferența față de start din perspectiva negrului.
- `MatchHintTest` acoperă una, două și trei linii și exclude o alternativă pozitivă din afara ferestrei de 25 cp. `HintComparisonTest` verifică ordinea comună a becului, dialogului și mutării la atingere în Siciliană, Caro–Kann și Catalană, pentru ambele culori.
- Extent consemnează mutările, orizontul comun și consumul sub plafonul configurat. Probele redau ambele linii, păstrează varianta la revenire și resping indiciul din alt cadru.
- Réti și Alehina verifică păstrarea mutării când inversarea nu este confirmată. Explicația verifică replica de mat, captura necompensată și diferența de scor.
- `AndroidReceiptTest` reproduce fără emulator PNG-ul substituit și faza străină, inclusiv când metadatele au fost actualizate. Extent păstrează rezultatele native, ID-ul, amprenta APK-ului și capturile confirmate de amprentele din instrumentare.

```powershell
mvn test '-Dmaven.repo.local=target/maven-repo' '-Dtest=AndroidSanityPublication#publishMatchAnalysisSanity' '-Dchess.android.receipt=<dosar>/analysis-prepare.txt'
```

`ChessMatchTest` verifică reconstrucția înainte și după replica botului, accesul la pozițiile din istoric, matul, rocada, en passant și repetarea. După fazele de probleme, runnerul pornește cu date proaspete și execută `match-prepare`, `match-restore` și `match-settled` în procese distincte, păstrând partida între ele. Verifică poziția inițială, săgețile, selecția directă, revenirea la ultima mutare, blocarea mutărilor în istoric și identitatea partidei salvate.

Partida nativă cu AI afișează o singură etichetă a mutării selectate. Oracolul sanity o compară cu `MatchHistorySelection.at(match, ply).compact()` după navigare și reluare; valoarea greșită raportează textul așteptat și pe cel observat. Tabla manuală de analiză păstrează oracolul listei complete. Pregătirea indiciului, poziția selectată și textul istoricului rămân verificări distincte.

Proba nativă a partidei cu AI așteaptă indiciul verificat complet, fără să trateze fereastra scurtă a tranziției UI ca termen al motorului. Proba Android semnată permite cel mult 90 de secunde, raportează starea efectivă a panoului și becului la expirare și cere în continuare poziția selectată exactă, indiciul ascuns, recomandarea legală și partida salvată neschimbată. Fereastra de 12 secunde rămâne pentru tranzițiile UI obișnuite.

</details>

</details>

## Tablă de analiză

<details>
<summary>Probe și limite — Tablă de analiză</summary>

- `AnalysisLineTest` verifică navigarea, ramificarea, mutările speciale și exportul prefixului. Un cursor în istoric poate deschide analiza partidei sursă încheiate dacă linia întreagă îi păstrează mutările.
- O ramură diferită, o partidă în curs și un mat jucat manual folosesc analiza de studiu. `GameReviewTest` verifică analiza tuturor mutărilor și criteriile Elo.
- `MatchSlotsTest` verifică locul zece, refuzul la capacitate și respingerea răspunsurilor AI vechi. `MainMenuLayoutTest` acoperă intrarea localizată din meniu.

- Pentru Android folosiți `-ManualAnalysisOnly` sau `-IncludeManualAnalysis`.
  Proba deschide tabla din meniu, joacă `1.d4` în afara celor trei sugestii inițiale,
  confirmă refacerea listei, apoi schimbă două trasee cu aceeași primă mutare
  și parcurge Italiana până la ultima semimutare pe ecran complet, cu tabla fixă. Verifică explicația ultimei
  mutări, revenirea cu săgeata și închiderea previzualizării la cursorul inițial.
  După ieșirea din repertoriu verifică indiciul motorului. La revenirea în istoric,
  captura arată eticheta de teorie sub tabla fixă, iar ultima aserțiune confirmă
  că mutarea indicată nu creează o partidă salvată. `OpeningTheoryTest` acoperă
  cele trei trasee, toate mutările din YAML, transpozițiile, rocada și trecerea
  de la lecții la indexul ECO și la motor. Verifică Alapin și trecerea la motor, ramificarea în Franceză și sufixul Catalanei după transpoziție. Verifică și ruta `1.d4 Nf6 2.c4 g6`, unde noile poziții aduc alte trei trasee, apoi unul și refac lista la revenirea în istoric. Publicați `manual-analysis.txt`
  cu `-Dtest=AndroidSanityPublication#publishManualAnalysisSanity` și
  `-Dchess.android.receipt=$receipt`. Raportul are cinci aserțiuni și o captură
  legată de recepție. Proba confirmă în PNG toate cele patru colțuri ale tablei.
  Pe API 28, când dimensiunile logice și fizice diferă, captează cadrul fizic
  complet. În rularea combinată, publicatorul Extent confruntă și ID-ul
  fazei de joc din directorul părinte. [Utilizare](../docs/board/README.md#tablă-de-analiză)

- `-MatchMenusOnly` rulează cele două meniuri pe aceeași instalare. Pentru probe separate de dezvoltare, folosiți `-MatchSlotsOnly` sau `-MatchArchiveOnly`.
- Publicați cu `AndroidSanityPublication#publishMatchSlotsSanity` sau `#publishMatchArchiveSanity` și recepția fazei. Extent leagă aserțiunea, captura încorporată și amprenta ei de același pas Android.
- Identitatea execuției include procesul, commitul, amprenta APK-ului pentru distribuție și un ID nativ de rulare. `-MatchMenusOnly` folosește același ID pentru Saved și Finished; probele separate generează fiecare un ID. Extent respinge marcajul nativ lipsă sau substituit și fazele din rulări diferite. [Partide salvate și încheiate](../docs/board/README.md#partidă-cu-calculatorul)

</details>

## Antet și navigare comune

`UiChrome` definește dimensiunile comenzilor și destinațiile Înapoi. Android aplică politica în elementele native. Web preia constantele și rutele generate.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Politica de navigare comună
    accDescr: UiChrome din Java alimentează Android și Web. Ambele adaptoare folosesc aceeași politică de navigare.
    Policy["UiChrome"] -->|aplică| Android["Android"]
    Policy -->|exportă| Web["Web"]
```

<details>
<summary><strong>Legendă — politica și dovezile de randare</strong></summary>

- **Android** aplică politica prin `ChessHeader` și `CenteredControls`.
- **Web** folosește rezultatul `GenerateUiChrome` în DOM și CSS.
- **Cazurile comune** verifică adaptoarele. Capturile native și MCP demonstrează randarea efectivă.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [UiChrome.java](src/main/java/ro/atf/chess/locale/UiChrome.java)
- [BoardPanelLayoutTest.java](../atf-tests/src/test/java/ro/atf/chess/board/BoardPanelLayoutTest.java)

</details>

<details>
<summary>Contracte de afișare, date de test și acceptare</summary>

- **Antet și opțiuni.** Titlul începe lângă Înapoi și poate ocupa două rânduri. Ținta Înapoi rămâne de 48 dp/pixeli CSS la text mărit. Opțiunile deschid din dreapta un meniu ancorat, cu derulare proprie.
- **Analiza partidei.** Antetul Web folosește toată lățimea și păstrează marginea și încadrarea titlului. Celelalte antete Web centrează grupul Înapoi și titlu. Recepția verifică 390 pixeli CSS la text 130%. Android păstrează marginea de 16 dp. `NavigationGovernanceTest` verifică ambele declarații de adaptor.
- **Comenzi și Înapoi.** Navigarea rămâne centrată în 384 px logici. Bifa compactă **AI** păstrează numele accesibil și starea. Înapoi duce din redare la sursă, din problemă la capitole și din capitole acasă. Modelul păstrează varianta, cursorul liniei și partida.
- **Componente.** `UiChromeParityTest` și `chrome-contract.test.mjs` folosesc `ui-chrome-cases.json`. Acoperă ferestre înguste, compacte, scunde, peisaj, desktop și densități fracționare cu text mărit. Rutele greșite, meniurile ieșite din pagină și deriva generării produc eșec.
- **Suprapunere nativă.** Măsurați conținutul înainte de ancorare și așezați-l într-o zonă cu derulare. După deschidere verificați tabla fixă și pixelii neacoperiți. Aliniați textul mărit la începutul zonei. `AndroidAdapterApiTest` verifică compatibilitatea Java la API 28, inclusiv `Stream.toList()`.
- **Randare în pereche.** Folosiți `1.e4 c5 2.c3 h5` pentru istoricul Alapin și `1.f3 e5 2.g4 Qh4#` pentru Analiză și **De ce?**. Fiecare adaptor păstrează sursa, varianta, cursorul, comenzile legale și starea la revenire. Colectați observații efective pe fiecare platformă.
- **Calificare.** `GenerateUiChrome` reproduce modulul urmărit. Reutilizarea exclusivă a interfeței cere commitul și amprenta motorului calificat. [Matricea APK–Web](../web/parity.md) · [Procesul de release](../docs/release/README.md)

</details>

## Componente pentru reutilizarea analizei

- **OpeningReferenceComponentTest** parcurge fiecare cadru al catalogului actual fără furnizor de căutare live, verifică liniile legale și deltele albului și respinge producătorul expirat, prefixele duplicate și PV-urile ilegale. O intrare finală eliminată trebuie să apeleze furnizorul live exact o dată. Controlerul Web simulat verifică și eticheta localizată de referință, proveniența și parcurgerea fără cerere nouă.
- **ReviewJournalComponentTest** folosește comparații native reale și tranzacții de preferințe: paritate la agregare, restart, lucru lipsă, eliminarea ramurii schimbate, politică/versiune coruptă, dovezi ilegale, proprietar înlocuit, commit eșuat și oprirea colectorului. Comparațiile brute complete rămân separate de contextul clasificării finale.
- **ReviewProgressWebComponentTest** rulează opt cazuri Node cu workeri/stocare controlate: retenție, salvare expirată, așteptarea aceluiași calcul, reunire, barieră de salvare durabilă, eșec/reîncercare și păstrarea lucrului parțial. Wrapperul existent al deschiderilor rulează toate cele 26 cazuri de controler. Ambele publică aserțiuni auditabile prin ATF Reporting. Nu implică browser sau emulator.

- **ReviewIncrementalPersistenceComponentTest** leagă colectorul real din fundal de MatchStore. Verifică o comparație nativă salvată pe mutare, întreruperea după semimutarea doi, reluarea cu doar două salvări lipsă și agregarea scorurilor memorate fără un nou apel de calcul. Recrearea stocării simulează restartul în componentă; nu pretinde o probă de proces Android.

- **HintSelectableLinesComponentTest** verifică toate cadrele măsurate, redarea cu una/două/trei linii și respingerea celui de-al patrulea candidat înainte de sloturile native. Șase cazuri DOM suplimentare verifică fiecare tab, starea selectată și cursorul independent în ambele limbi; păstrează toate comparațiile anterioare. [Convențiile surselor](../docs/board/analysis-sources.md)

- Cele două cazuri de dimensionare a redării folosesc lățimi sursă controlate de 288, 344, 468 și 592 px. Cer o singură captură la deschidere, geometrie stabilă între taburi/pași, o captură nouă la redeschidere și eliminarea suprascrierii pentru dialogurile obișnuite. Controalele CSS păstrează limita tablei lecției și admit doar chenarul redării. Încadrarea reală în pixeli se verifică separat prin MCP.

- Contractul layoutului redării ține toate selectoarele de indicii pe un rând la lățimile sursă de 288, 344, 468 și 592 px. Butoanele împart lățimea, păstrează ținta de atingere și eticheta pe un rând; regula globală de împachetare rămâne pentru colecțiile fără legătură. Aceasta este dovadă CSS/componentă, nu captură randată.

Rulează din checkout-ul izolat cu JDK 21 și Node; alege un director extern pentru TMP și Extent.

```powershell
$env:TMP = $workRoot
$env:TEMP = $workRoot
mvn -pl atf-tests -am test '-Dtest=OpeningReferenceComponentTest,HintSelectableLinesComponentTest,ReviewJournalComponentTest,ReviewIncrementalPersistenceComponentTest,ReviewProgressWebComponentTest,ChessWebOpeningStudyTest,GameReviewTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/analysis-reuse.html"
```

Compilează Android și TeaVM după modificarea codului comun. Recepțiile componentelor și compilării acoperă propriile limite; randarea APK/Web, restartul fizic și cota reală a browserului cer probe de platformă selectate separat. [Datele deschiderilor](../docs/board/openings.md#referințe-măsurate-pentru-deschideri) · [Contractul jurnalului](../docs/board/game-review.md#lucru-persistent-pe-fiecare-mutare)

[API-ul de audit și extragerea pachetelor](../atf-tests/README.md) definesc limita compatibilității și rularea suitei focalizate.
