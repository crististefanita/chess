# Partide și navigare pe Web

## Pe scurt

De la meniul principal la partida cu AI sau locală, acest ghid urmărește comenzile, checkpointul și redeschiderea jocului. [Indexul verificării Web](README.md) · [Comportamentul partidei](../docs/board/README.md#partidă-cu-calculatorul)

## Meniul principal și piesele

- **Joacă în browser** deschide meniul Chess Lab în ordinea din APK chiar când există jocuri salvate. **Partide salvate** apare dacă există jocuri active. Adresele `#ai`, `#openings` și `#review` deschid direct ecranul cerut. [Importul și reluarea analizei](game-review.md#analiza-partidei)
- **Nume** și **Setări** încheie meniul. `PlayerProfile` validează numele. Engleza este implicită, iar numele gol apare ca **You** sau **Tu**. Profilul și limba sunt separate de checkpointul partidei, care rămâne intact după editare și redeschidere.
- `ChessPieceArtwork` livrează contururile comune prin worker, iar Web le desenează în grila 48 × 48 a APK-ului. `ChessWebShellTest` verifică ordinea, textele RO/EN față de Android, stocarea, istoricul, URL-ul și reutilizarea SVG. Sanity-ul MCP verifică toate cele șase tipuri de piese înainte de prima mutare. [Matricea funcțiilor](parity.md#contracte-și-probe) · [Strategia de testare](../docs/testing/README.md#partidă-și-istoric)

## Partida cu AI

**Partidă nouă cu calculatorul** oferă Alb, Negru sau Aleatoriu și adversarii Native Basic, Advanced, Hard sau **Stockfish Lite**. Culoarea aleatorie se stabilește o dată. Stocarea folosește checkpointul v7 când trebuie păstrată alegerea Lite. Checkpointurile mai vechi se deschid cu Native.

`MatchOpponentName` alege un nume din lista comună, distinct de adversarii celorlalte partide AI active și independent de nivel. Checkpointul păstrează numele în liste, după reload și la continuare. Jocurile vechi își păstrează numele bazat pe nivel.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: De la tura AI salvată la replica confirmată
    accDescr: Pagina programează un calcul pentru starea curentă, aplică mutarea la revizia așteptată și publică replica doar după salvare.
    participant Page as Pagina partidei
    participant Calc as Worker replică
    participant Game as Worker Java
    participant Slot as Registru local
    Note over Page,Slot: Ultima mutare jucată este deja salvată
    Page->>Page: Programează o replică după 650 ms
    Page->>Calc: Calculează din checkpointul aflat în așteptare
    alt Tură anulată sau stare schimbată
        Note over Page,Calc: Oprește calculul depășit și păstrează tabla curentă
    else Starea este încă actuală
        Calc-->>Page: Întoarce mutarea propusă
        Page->>Game: Aplică la revizia așteptată
        alt Mutare aplicată
            Game-->>Page: Întoarce checkpointul actualizat
            Page->>Slot: Salvează registrul nou
            alt Scrierea reușește
                Slot-->>Page: Confirmă înainte de preluarea replicii
            else Scrierea eșuează sau alt tab schimbă registrul
                Note over Page,Slot: Păstrează starea salvată și raportează eșecul sau conflictul
            end
        else Revizie sau mutare refuzată
            Page->>Slot: Restaurează ultima stare salvată
        end
    end
```

<details>
<summary><strong>Legendă — programare, anulare și salvare</strong></summary>

- Temporizatorul păstrează o singură cerere pentru starea curentă a partidei. Doar tura curentă a AI-ului cu automatizarea activă poate programa o replică. Istoricul, un ecran blocat sau datele schimbate într-un alt tab împiedică programarea.
- Debifarea **Lasă AI-ul să mute** anulează temporizatorul sau workerul activ. Reactivarea în tura curentă a AI-ului programează o singură replică. Workerul partidei verifică din nou revizia și legalitatea înainte să aplice mutarea.
- Reîncărcarea restaurează checkpointul de pe disc. În tura AI se poate programa o replică nouă. După o replică salvată urmează omul la mutare, dacă partida continuă. Un eșec de calcul sau salvare la tura curentă permite reîncercarea.

</details>

<details>
<summary><strong>Referințe — temporizator, worker și verificare</strong></summary>

- [Coordonatorul Web](src/main/web/game-review.mjs) · [Temporizatorul replicii](src/main/web/match-bot-timer.mjs) · [Workerul Web](src/main/web/engine-worker.mjs)
- [Politica adversarului](stockfish.md#mutarea-adversarului) · [Verificarea orientării](../docs/testing/README.md#orientarea-tablei-în-partidă)

</details>

- **Capturi.** `MatchCaptures` urmează semimutarea și orientarea, grupează piesele și arată avansul de material ca **+N**. Pictograma folosește silueta comună, umplerea și conturul APK, la 82% din textul explicației. Tabla folosește piesele detaliate.
- **Locuri.** Numele din profil și adversarul cu **AI + nivel** apar lângă capturi pe compact și deasupra lor în ferestre largi. Rândurile rămân montate chiar și goale, aliniate cu tabla când se afișează bara. Numele lung rămâne complet în eticheta accesibilă și în titlu.
- **Orientare.** **Întoarce tabla** afișează aceeași poziție din partea opusă, inclusiv în istoric. Slotul activ o reține la redeschidere.

Probele de browser folosesc buildul `$site`, executabilul `$edge` și câte un director `$evidence` nou în afara site-ului. Pentru probele publice care au flag dedicat, adaugă URL-ul din README ca ultim argument Node. [Strategia de testare](../docs/testing/README.md)

Driverul verifică fișierele servite sub `/chess/` și reîncarcă în tura Native Hard. TeaVM și JVM calculează replica din același checkpoint salvat, inclusiv numele adversarului și alegerea de deschidere. După schimbarea numelui și limbii, checkpointul rămâne identic. Extent include capturile. Pentru destinația publică, folosește `-Dchess.web.bot.public=true`. [Proba Android](../docs/testing/README.md#partidă-și-istoric)

<details>
<summary><strong>Probă de reîncărcare și Extent</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ai $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebBotPublication' "-Dchess.web.bundle=$site" "-Dchess.web.bot.receipt=$receipt"
```

</details>

## Controlul replicilor AI

Bifa este inactivă în istoric. La poziția curentă, debifarea permite jocul ambelor culori. Tipul partidei, automatizarea și intervenția manuală de partea AI sunt câmpuri separate. O mutare legală jucată pentru AI face partida neeligibilă pentru Elo. Comutarea și reluarea păstrează marcajul și identitatea partidei. Bibliotecile vechi își păstrează clasificarea. [Probele comune JVM și TeaVM](../docs/testing/README.md#controlul-replicilor-ai)

## Analiza în partida cu AI

Analiza pornește debifată, iar opțiunea rămâne în slot. Bara urmează orientarea tablei, scorul Albului apare deasupra istoricului, iar becul stă lângă săgeți.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Legarea analizei de poziția afișată în partidă
    accDescr: La întoarcerea tablei se păstrează sesiunea curentă. Altă partidă, alt checkpoint sau altă semimutare cer un worker nou și un răspuns corelat.
    View["Partidă afișată"] -->|analiză oprită| Stop["Închide analiza"]
    View -->|aceeași poziție| Keep["Păstrează sesiunea"]
    View -->|poziție nouă| Start["Înlocuiește workerul"]
    Start -->|cerere nouă| Reply{"Răspuns curent?"}
    Reply -->|depășit| Drop["Ignoră răspunsul"]
    Reply -->|corespunde| Show["Scor și indiciu"]
    Reply -->|invalid| Unavailable["Analiză indisponibilă"]
```

<details>
<summary><strong>Legendă — identitatea sesiunii, anulare și redare</strong></summary>

- **Păstrează sau înlocuiește.** Sesiunea aparține ID-ului partidei, checkpointului de analiză și semimutării afișate. Întoarcerea aceleiași poziții actualizează afișarea și păstrează sesiunea. Altă sursă sau dezactivarea analizei oprește workerul vechi. Reîncărcarea pornește o pagină nouă cu cache-ul brokerului gol.
- **Acceptă răspunsul curent.** Răspunsurile unui worker înlocuit sau ale altei cereri sunt ignorate. O revizie sau semimutare greșită în răspunsul așteptat face analiza indisponibilă. [Brokerul Stockfish](stockfish.md#cerere-și-validare) poate reutiliza un rezultat exact chiar când se deschide o altă sesiune UI.
- **Redare.** Becul golește selecția și arată recomandarea. La poziția curentă, poți juca la destinația legală dacă nu ai selectat o piesă. Redarea păstrează dimensiunea tablei sursă și comenzile fixe, cu derulare separată a explicației. Închiderea revine la poziția din istoric. Redeschiderea slotului revine la ultima mutare, cu indiciul ascuns.

</details>

<details>
<summary><strong>Referințe — sesiune, worker și verificare</strong></summary>

- [Coordonatorul analizei din partidă](src/main/web/match-inline-analysis.mjs) · [Workerul motorului](src/main/web/engine-worker.mjs) · [Testele sesiunii](tests/navigation/home-menu.test.mjs)
- [Probe de componentă și UI](../docs/testing/README.md#analiza-în-partida-cu-ai)

</details>

**📊 Analiza partidei** apare odată cu rezultatul la poziția finală. Meniul permite analiza și în timpul jocului când analiza AI este activă și există mutări. [Calcul pe mutare și redeschidere](game-review.md#reluarea-analizei-unei-partide-arhivate)

## Opțiunile partidei cu AI

- Meniul folosește `MatchControls` din APK. Se deschide lângă buton, poate urca și derulează intern. Escape sau apăsarea în exterior închid panoul, cu restaurarea focusului conform comenzii. În istoric rămân acțiunile de navigare.
- O remiză acceptată sau o renunțare confirmată trimite același ID în arhivă. Dacă AI refuză remiza, jocul rămâne la poziția curentă.
- **Tablă de analiză** folosește `AnalysisEntry` la poziția afișată și păstrează orientarea. Poți analiza ambele culori și consulta teoria deschiderilor. **Înapoi** restaurează selecția și focusul. Vizita contextuală are marcaj propriu, iar reîncărcarea URL-ului deschide studiul independent. [Cazuri comune JVM și Web](../docs/testing/README.md#tabla-de-analiză-dintr-o-partidă)

## Partide salvate și încheiate

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Salvează mutarea și reia checkpointul
    accDescr: Biblioteca locală separă jocul activ de rezultat. La redeschidere, workerul reface poziția din checkpoint.
    Store["Registru"] -->|active| Active["Salvate"]
    Store -->|încheiate| Archive["Rezultate"]
    Active -->|încarcă| Restore["Checkpoint"]
    Archive -->|deschide| History["Istoric"]
```

<details>
<summary><strong>Legendă — biblioteca și redeschiderea</strong></summary>

- Browserul scrie o singură înregistrare locală versionată. La prima rulare, migrează împreună partidele locale și AI din vechiul format.
- Listele folosesc `MatchStore` și păstrează până la zece intrări fiecare, cu cele mai noi primele. Rândul arată data, semimutările, profilul și, pentru AI, adversarul cu nivelul său. Rezultatul este din perspectiva jucătorului.
- La redeschiderea unui slot activ, checkpointul reface mutările legale, tura, orientarea și opțiunile salvate. Schimbarea partidei sau a poziției invalidează comenzile din revizia precedentă.

</details>

<details>
<summary><strong>Referințe — stocare și afișare</strong></summary>

- [Stocarea comună](../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java) · [Matricea APK–Web](parity.md#contracte-și-probe)
- [Probe de componentă și publicare](../docs/testing/README.md#partide-salvate-arhivă-și-continuare)

</details>

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Continuă jocul de la o semimutare aleasă
    accDescr: Confirmarea păstrează prefixul de mutări și îl scrie în slotul curent sau într-un slot separat când sursa este arhivă.
    Ply["Semimutare"] -->|confirmă| Route["Sursă"]
    Route -->|activă| Same["Același slot"]
    Route -->|arhivată| New["Slot nou"]
```

<details>
<summary><strong>Legendă — continuarea jocului</strong></summary>

- **Continuă de aici** păstrează prefixul prin poziția aleasă. Într-un joc activ rescrie slotul lui. Din tabla arhivei cere un slot liber sau reutilizabil și păstrează sursa. Dacă toate sloturile sunt active, tabla rămâne la poziția aleasă.
- La AI, confirmarea permite răspuns automat sau manual. Continuarea din arhivă preia orientarea afișată în noul slot și păstrează orientarea salvată a arhivei.

</details>

<details>
<summary><strong>Referințe — regăsire și continuare</strong></summary>

- [Proiecția sloturilor](../atf-tests/src/test/java/ro/atf/chess/match/presentation/MatchListsProjectionTest.java) · [Continuarea dintr-un raport salvat](game-review.md#continuarea-din-analiza-partidei)

</details>

`ChessWebLedgerPublication` publică recepția celor două liste. Pentru destinația publică, folosește `-Dchess.web.ledger.public=true`.

<details>
<summary><strong>Probă pentru biblioteca locală</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ledger $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebLedgerPublication' "-Dchess.web.bundle=$site" "-Dchess.web.ledger.receipt=$receipt"
```

</details>

`ChessWebMatchListPresentationTest` verifică nivelurile AI în RO și EN. Proba `ChessWebMatchListPlaywrightE2e` migrează câte o partidă locală și AI, validează listele, încheie partida locală și verifică arhiva, reîncărcarea și geometria tablei de analiză. Extent include imagini, clicuri, aserțiuni, commit, versiunea Chromium și amprenta buildului. Setează `$sourceCommit` la SHA-ul complet și `$extent` la o cale nouă.

<details>
<summary><strong>Probă Playwright pentru liste</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebMatchListPlaywrightE2e' "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$edge" "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.web.playwright.extent=$extent"
```

</details>

## Partida locală și o analiză nouă

**Partidă locală** permite mutările ambelor culori și alegerea piesei la promovare. Workerul validează fiecare mutare, iar pagina salvează checkpointul înainte să o afișeze. Reîncărcarea reface istoricul și tura din acel checkpoint.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Calculul unei analize noi pentru poziția confirmată
    accDescr: Un worker separat analizează checkpointul confirmat și raportează progresul pe semimutare. Anularea oprește workerul. Rezultatul este acceptat doar pentru partida și checkpointul curente.
    Match["Checkpoint confirmat"] -->|analizează| Job["Worker de analiză"]
    Job -->|pe semimutare| Progress["Progres"]
    Job -->|gata| Current{"Același checkpoint?"}
    Job -->|anulează| Stop["Oprește workerul"]
    Stop -->|reia jocul| Match
    Current -->|da| Report["Raport pozițional"]
    Current -->|expirat| Drop["Respinge rezultatul"]
```

<details>
<summary><strong>Legendă — partidă, worker și rezultat</strong></summary>

- **Analizează partida** trimite checkpointul confirmat către un worker Stockfish Lite separat. Progresul numără semimutările analizate din acel checkpoint.
- **Anulează** oprește workerul și lasă partida salvată gata de continuare. Pagina acceptă numai mesajele calculului curent. La final verifică partida și ruta curente, apoi compară checkpointul rezultatului cu cel al cererii.
- Raportul local este pozițional, fără estimare Elo. Proba din browser anulează primul calcul, reîncarcă la semimutarea a treia, calculează raportul partidei în curs, apoi joacă `d8h4` și cere un raport nou pentru șah-mat.

</details>

<details>
<summary><strong>Referințe — ciclul analizei și testul din browser</strong></summary>

- [Controlerul partidei și ciclul workerului](src/main/web/game-review.mjs) · [Testul partidei active în browser](tests/publication/browser-game-review.mjs)
- [Matricea funcțiilor](parity.md#contracte-și-probe) · [Politica analizei](../docs/board/game-review.md#evaluarea-unei-semimutări)

</details>

Proba `--active` verifică reluarea, analiza nouă și capturile legate de build. Extent compară și fiecare semimutare analizată cu o referință Stockfish recalculată. [Comparația exactă](verification.md#compararea-analizelor-stockfish-în-extent). [Probe comune și native](../docs/testing/README.md#reluarea-game-review-pe-android-și-web)

<details>
<summary><strong>Probă pentru analiza din partida activă</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --active $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebGamePublication' "-Dchess.web.bundle=$site" "-Dchess.web.game.receipt=$receipt"
```

</details>
