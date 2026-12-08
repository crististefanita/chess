# Analiza partidei pe Web

## Pe scurt

Ghidul urmărește calculul pe mutare, salvarea și revenirea la analiză. Pentru selecția testelor și criteriile platformelor, consultă [Indexul verificării Web](README.md) și [regulile analizei partidei](../docs/board/game-review.md).

## Analiza partidei

Deschide Analiza partidei prin HTTPS sau pe `localhost` pentru Web Crypto și SHA-256. Arhiva JSON conține `id`, `checkpoint`, `review` și opțional `bookmark`. `review` este cache-ul produs de `GameReviewCodec` pentru acel checkpoint al partidei.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alegerea și validarea comparației Web pe semimutare
    accDescr: Când prima recomandare coincide cu mutarea jucată, rezultatul liber este suficient. Altfel, codul caută rădăcina jucată și alege cea mai mare adâncime comună finalizată.
    Free["Căutare liberă"] -->|lot exact| Same{"Liderul e jucat?"}
    Same -->|da| Reuse["Reutilizează liderul"]
    Same -->|nu| Force["Caută mutarea jucată"]
    Force -->|compară adâncimi| Common{"Adâncime comună?"}
    Reuse -->|același lot| Java["Validare Java"]
    Common -->|cea mai mare| Java
    Common -->|lipsește| Stop["Respinge perechea"]
    Java -->|valid| Journal["Salvează perechea"]
    Java -->|invalid| Stop
    Journal -->|după scriere| Progress["Avansează progresul"]
```

<details>
<summary><strong>Legendă — mutare identică, rădăcină forțată și jurnal</strong></summary>

- **Aceeași mutare.** Dacă prima recomandare la cea mai mare adâncime liberă completă este chiar mutarea jucată, reutilizează observația. Altfel, calculează o singură PV restrânsă la mutarea jucată, țintind adâncimea liberă, și alege cea mai mare adâncime finalizată în ambele căutări.
- **Validare.** PV-ul forțat trebuie să înceapă cu mutarea jucată. Furnizorul, buildul și opțiunile trebuie să coincidă. Java validează istoricul legal complet și liniile aceleiași semimutări. [Contractul de dovezi Stockfish](stockfish.md#scoruri-indicii-și-review) descrie regulile pentru scorul exact.
- **Pregătire și agregare.** În pregătire, jurnalul așteaptă fiecare scriere înainte de afișarea progresului. Agregarea finală cu jurnal pregătit cere fiecare poziție exactă și respinge perechile lipsă sau schimbate fără să caute. Observațiile validate dau clasificările, precizia și variantele din **De ce?**.

</details>

<details>
<summary><strong>Referințe — căutare, jurnal și regresii</strong></summary>

- [Politica de căutare Web](src/main/web/stockfish-analysis.mjs) · [Jurnalul Web](src/main/web/stockfish-journal.mjs) · [Testele jurnalului](tests/stockfish/stockfish-journal.test.mjs)
- [Evaluarea unei semimutări](../docs/board/game-review.md#evaluarea-unei-semimutări)

</details>

UI-ul și workerul păstrează aceeași revizie a sesiunii. `GameReviewSession` și `GameReviewTimeline` gestionează mutarea, ramura și pasul. O comandă cu revizie expirată păstrează starea curentă. [Contractul de navigare](../docs/board/game-review.md#navigarea-în-review-și-variantele-recomandate)

Rulează întâi componentele. Pentru rețetele de browser și Extent, pregătește directorul extern `$workRoot`, directorul buildului `$site`, executabilul `$edge` și un director `$evidence` nou în afara site-ului pentru fiecare probă. Rețetele care indică un flag `public` acceptă URL-ul din README ca ultim argument Node. `-GameReviewOnly` păstrează pe Android acoperirea gesturilor și a restartului de proces. [Strategia și dovezile analizei](../docs/testing/README.md#reluarea-game-review-pe-android-și-web)

<details>
<summary><strong>Pregătește classpath-ul JVM</strong></summary>

Pregătește o singură dată classpath-ul JVM înainte de a genera fixture-urile.

```powershell
$cpFile = Join-Path $workRoot 'game-review-classpath.txt'
mvn -B -ntp -pl atf-tests test-compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath "-Dmdep.outputFile=$cpFile"
$dependencies = (Get-Content -LiteralPath $cpFile -Raw).Trim()
$cp = @('atf-tests/target/classes', 'atf-tests/target/test-classes', $dependencies) -join [IO.Path]::PathSeparator
```

</details>

Proba de import folosește un fixture reproductibil și verifică poziția, ambele variante din **De ce?** și revenirea la mutarea salvată după reload.

<details>
<summary><strong>Rulează selecția JVM pentru Analiza partidei</strong></summary>

```powershell
$fixture = Join-Path $workRoot 'game-review.json'
java -cp $cp ro.atf.chess.GameReviewArchiveFixture $fixture
node ./web/tests/publication/browser-game-review.mjs $site $fixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewPublication' "-Dchess.web.bundle=$site" "-Dchess.web.review.fixture=$fixture" "-Dchess.web.review.receipt=$receipt"
```

</details>

## Culorile mutărilor din analiza partidei

Lista și APK-ul folosesc aceleași culori. **Strălucită**, **Excelentă tactic** și **Cea mai bună** folosesc accentul analizei. **Greșeală**, **Ocazie ratată** și **Greșeală gravă** folosesc avertizarea. Celelalte folosesc culoarea textului principal. Eticheta accesibilă include clasificarea.

`ChessWebReviewPresentationTest` verifică toate clasificările, vizibilitatea acțiunii după final, blocarea ei în timpul calculului și ruta comună din meniu. Dovada randării APK/Web are propria recepție. [Regulile prezentării](src/main/web/review-presentation.mjs)

## Reluarea analizei unei partide arhivate

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Redeschiderea raportului arhivat la poziția salvată
    accDescr: Găsește partida după ID și validează raportul salvat. La nevoie recalculează din checkpointul arhivat și atașează raportul doar dacă arhiva îl mai acceptă.
    Entry["ID de partidă arhivată"] -->|citește poziția| Report{"Raport valid?"}
    Report -->|da| Bookmark["Reface marcajul"]
    Report -->|cere analiză| Worker["Analizează istoricul"]
    Worker -->|checkpoint egal| Save["Atașează după ID"]
    Save -->|salvează| Bookmark
    Bookmark -->|restaurează| View["Poziția din analiză"]
```

<details>
<summary><strong>Legendă — arhivă, raport și marcaj</strong></summary>

- **Partide încheiate → Analizează partida** identifică arhiva după ID-ul stabil. Raportul salvat trebuie validat pentru acea partidă și identitatea analizei. Dacă lipsește sau e invalid, raportul nou pornește din checkpointul arhivat.
- Analiza unei partide cu AI poate folosi un jurnal asociat ID-ului partidei. Jurnalul validează succesiunea exactă de mutări și identitatea motorului. Un istoric schimbat poate refolosi prefixul comun validat. Raportul nou se atașează numai dacă arhiva mai acceptă același checkpoint și salvarea registrului reușește.
- **Deschide analiza** reface semimutarea, ramura, pasul din linie și starea **De ce?**. Analizele importate și cele ale partidelor active au stocare locală separată. Migrarea veche atașează raportul doar dacă un singur checkpoint arhivat corespunde. La limita de zece partide, eliminarea intrării șterge și raportul, și marcajul său.

</details>

<details>
<summary><strong>Referințe — validare, stocare și reluare</strong></summary>

- [Controlerul arhivei în browser](src/main/web/game-review.mjs) · [Validarea raportului și a marcajului](src/main/java/ro/atf/chess/WebGameReview.java) · [Datele intrării arhivate](../chess-core/src/main/java/ro/atf/chess/MatchStore.java)
- [Jurnalul exact](src/main/web/stockfish-journal.mjs) · [Testele de reluare a jurnalului](tests/review/review-progress.test.mjs) · [Probe de componentă](../docs/testing/README.md#reluarea-game-review-pe-android-și-web)

</details>

Proba de arhivă calculează două analize cu workerul real și verifică ambele poziții după reload. Extent compară ambele rapoarte cu o referință Stockfish recalculată. [Comparația exactă](verification.md#compararea-analizelor-stockfish-în-extent). Pentru destinația publică, publică în Extent cu `-Dchess.web.archive.reviews.public=true`.

<details>
<summary><strong>Verifică analiza unei partide arhivate</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --archives $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebArchiveReviewsPublication' "-Dchess.web.bundle=$site" "-Dchess.web.archive.reviews.receipt=$receipt"
```

</details>

## Continuarea din analiza partidei

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Continuarea într-o partidă nouă de la o poziție legală din arhivă
    accDescr: ID-ul și revizia partidei trebuie să corespundă. Numai o poziție jucată înaintea ultimei mutări permite alocarea unui slot. Dacă nu există un slot liber, analiza rămâne deschisă.
    Review["Analiză arhivată"] -->|verifică poziția| History{"Poziție anterioară?"}
    History -->|da| Slot{"Slot liber?"}
    History -->|schimbă poziția| Review
    Slot -->|salvează prefix| Match["Partidă activă nouă"]
    Slot -->|plin| Keep["Analiza rămâne deschisă"]
```

<details>
<summary><strong>Legendă — cursor valid, slot și arhivă</strong></summary>

- **Continuă de aici** cere ID-ul arhivei deschise și revizia curentă a analizei. Alegeți o semimutare din istoricul jucat înaintea mutării finale. Din **De ce?** sau dintr-o linie de redare, reveniți mai întâi la istoric.
- Un slot liber primește o partidă nouă cu prefixul jucat, orientarea și modul de joc de origine. Pentru o partidă cu AI, confirmarea alege replicile automate. Arhiva originală își păstrează raportul și marcajul.
- Dacă toate cele zece sloturi sunt active sau salvarea eșuează, analiza rămâne deschisă. Browserul intră în partida nouă după salvarea registrului.

</details>

<details>
<summary><strong>Referințe — verificările continuării</strong></summary>

- [Verificarea reviziei în worker](src/main/java/ro/atf/chess/WebGameReview.java) · [Regulile comune de continuare](../chess-core/src/main/java/ro/atf/chess/MatchLedger.java)
- [Contractul de componentă](../atf-tests/src/test/java/ro/atf/chess/ArchivedReviewContinuationTest.java) · [Probe de componentă și sanity](../docs/testing/README.md#partide-salvate-arhivă-și-continuare)

</details>

Proba de continuare verifică partida nouă, salvarea ei și arhiva originală după reload. Pentru destinația publică, publică în Extent cu `-Dchess.web.archive.continuation.public=true`.

<details>
<summary><strong>Verifică reluarea din Analiza partidei</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --review-continue $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebArchiveContinuationPublication' "-Dchess.web.bundle=$site" "-Dchess.web.archive.continuation.receipt=$receipt"
```

</details>

## Graficul analizei partidei

Graficul afișează scorul albului, axa neutră și poziția selectată. Atingerea folosește același calcul ca APK-ul și selectează aceeași semimutare pe tablă, în listă și în marcaj. Tabla și comenzile rămân fixe, iar raportul se derulează separat. Piesele folosesc aceleași contururi Staunton. Partidele eligibile cu AI afișează estimarea Elo.

Fixture-ul de 185 de semimutări verifică atingerea la două lățimi, inclusiv la punctul 184, și păstrarea poziției după reload. Pentru destinația publică, publică în Extent cu `-Dchess.web.graph.public=true`. [Probe de componentă și sanity](../docs/testing/README.md#partide-salvate-arhivă-și-continuare)

<details>
<summary><strong>Fixture de partidă lungă și probă de browser</strong></summary>

```powershell
$fixture = Join-Path $workRoot 'review-graph.json'
java -cp $cp ro.atf.chess.GameReviewGraphFixture $fixture
node ./web/tests/publication/browser-game-review.mjs $site $fixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewGraphPublication' "-Dchess.web.bundle=$site" "-Dchess.web.graph.fixture=$fixture" "-Dchess.web.graph.receipt=$receipt"
```

</details>

## Tastatura în analiza partidei

Tab parcurge tabla, comenzile, graficul și rândul selectat din istoric. Focusul și anunțul urmează intenția acțiunii după răspunsul workerului.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Aplicarea comenzii înainte de focus și anunț
    accDescr: Workerul verifică revizia așteptată. UI-ul aplică starea acceptată și dirijează anunțul numai dacă focusul utilizatorului a rămas același.
    Input["Comandă din analiză"] -->|revizie cerută| Version{"Verdict worker"}
    Version -->|depășită| Recover["Recuperare"]
    Version -->|aplicată| State["Aplică și afișează"]
    State -->|același focus| Focus["Alege focusul"]
    Focus -->|după acțiune| Output["Un canal de anunț"]
    State -->|focus mutat| Preserve["Păstrează focusul"]
```

<details>
<summary><strong>Legendă — revizie, focus și sursa anunțului</strong></summary>

- O comandă depășită are propriul traseu de recuperare. Analizele arhivate și importate își restaurează starea salvată. Analiza din Studiu semnalează eșecul și păstrează vizita curentă.
- Coordonatorul sare peste controalele ascunse sau dezactivate. Dacă utilizatorul și-a mutat focusul între timp, acesta rămâne pe noul control. Anunțul se decide după o acțiune aplicată și cu documentul în focus.
- Raportul derulează doar cât să arate controlul relevant. Graficul selectează aceeași semimutare pe tablă și în istoric. Deschiderea și închiderea **De ce?** păstrează poziția raportului.

</details>

<details>
<summary><strong>Referințe — politica de focus, anunțurile și probele</strong></summary>

- [Coordonatorul analizei](src/main/web/game-review.mjs) · [Candidații pentru focus](src/main/web/review-focus.mjs) · [Rutarea anunțurilor](src/main/web/review-announcement.mjs)
- [Testele tastaturii și focusului](tests/review/accessibility/review-focus.test.mjs) · [ChessWebReviewAccessibilityTest](../atf-tests/src/test/java/ro/atf/chess/ChessWebReviewAccessibilityTest.java)

</details>

| Acțiune | Focus preferat | Sursa anunțului |
|---|---|---|
| Săgeți, Home, End, Page Up sau Page Down în grafic | Cursorul graficului | Valoarea controlului, cu poziția, mutarea și scorul Albului când e disponibil. |
| Sus, Jos, Home sau End în istoric | Rândul selectat | Focusul rândului, cu mutarea și poziția. |
| Deschide **De ce?** sau folosește **Înapoi** | **Înapoi** la deschidere, **De ce?** la revenire | Focusul controlului așteptat. |
| Acțiuni din bara de comenzi | Declanșatorul sau un control vecin disponibil | Mesaj de stare. |

Graficul, istoricul și explicația folosesc mesajul de stare dacă ținta preferată a anunțului nu este disponibilă.

Componentele Node publică în Extent contractele de focus. Proba Edge folosește fontul 1,3× și aceeași poziție de mat în patru semimutări ca la calificarea APK. Pentru destinația publică, folosește `-Dchess.web.focus.public=true`. [Strategia de testare](../docs/testing/README.md#partide-salvate-arhivă-și-continuare)

<details>
<summary><strong>Înregistrează dovezile de focus și tastatură</strong></summary>

```powershell
$componentReport = Join-Path $workRoot 'review-focus-components.html'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewAccessibilityTest' "-Dchess.extent=$componentReport"
$focusFixture = Join-Path $workRoot 'review-focus.json'
java -cp $cp ro.atf.chess.GameReviewArchiveFixture $focusFixture --focus
node ./web/tests/publication/browser-game-review.mjs $site $focusFixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewFocusPublication' "-Dchess.web.bundle=$site" "-Dchess.web.focus.fixture=$focusFixture" "-Dchess.web.focus.receipt=$receipt"
```

</details>

## Cititorul de ecran în analiza partidei

`ChessWebReviewAccessibilityTest` verifică textele EN/RO și traseele anunțurilor din [secțiunea despre tastatură](#tastatura-în-analiza-partidei).

Proba Edge reia fixture-ul de tastatură și păstrează valorile și focusul din arborele de accesibilitate. Pentru destinația publică, folosește `-Dchess.web.accessibility.public=true`. Pentru validarea vorbirii, consemnează separat cititorul, limba și mesajele trimise efectiv sintetizatorului. [Strategia de testare](../docs/testing/README.md#proba-talkback)

<details>
<summary><strong>Rulează proba cu cititorul de ecran</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs --accessibility $site $focusFixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewAccessibilityPublication' "-Dchess.web.bundle=$site" "-Dchess.web.accessibility.fixture=$focusFixture" "-Dchess.web.accessibility.receipt=$receipt"
```

</details>
