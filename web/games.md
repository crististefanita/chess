# Partide și navigare pe Web

## Pe scurt

Folosește acest ghid pentru meniul principal, configurarea AI, comenzile, partidele salvate și analiza locală. [Indexul verificării Web](README.md) · [Comportamentul partidei](../docs/board/README.md#partidă-cu-calculatorul)

## Meniul principal și piesele

- **Joacă în browser** din README deschide meniul principal **Chess Lab**, inclusiv când există partide sau o analiză salvată. Grupurile urmează ordinea din APK.
- **Partide salvate** apare când există partide active, iar **Partidă nouă cu calculatorul** deschide configurarea. Adresele explicite, cum sunt `#ai`, `#openings` și `#review`, deschid ecranul cerut.
- **Profil** validează numele prin `PlayerProfile`, iar **Setări** păstrează limba în browser. [Matricea funcțiilor](parity.md#contracte-și-probe)

- Ecranul principal se încheie cu Nume și Setări.
- Importul și reluarea analizelor importate se află pe ecranul de analiză
  `#review`. Analiza unei partide se redeschide din partida sau arhiva ei.

- Partida locală, partida cu AI și Analiza partidei folosesc siluetele și detaliile comune din `ChessPieceArtwork`. Web primește contururile din worker și le desenează în coordonatele 48 × 48 din APK.
- `ChessWebShellTest` verifică ordinea și textele RO/EN față de resursele Android, persistența simulată și reutilizarea SVG. Sanity-ul MCP deschide meniul și verifică toate cele șase tipuri de piese înaintea primei mutări.
- [Strategia de testare](../docs/testing/README.md#partidă-și-istoric)

## Partida cu AI

Culoarea, dificultatea și automatizarea aparțin slotului salvat. Schimbarea numelui, a limbii sau a orientării tablei păstrează poziția curentă.

MatchCaptures furnizează rândurile de capturi de sus și de jos pentru semimutarea selectată și orientarea tablei. Ambele adaptoare folosesc aceleași siluete `ChessPieceArtwork` pe grila de 48 de unități. Web respectă desenarea capturilor din APK: numai silueta, aceeași umplere deschisă/închisă și același contur, iar pictograma are 82% din dimensiunea textului explicativ. Piesele repetate sunt grupate, avantajul material apare ca +N, iar rândurile goale rămân montate pentru ca replica AI sau navigarea în istoric să nu deplaseze tabla. Tabla folosește separat desenul detaliat al pieselor.

`MatchOpponentName` furnizează ambelor adaptoare Alex, Mira sau Atlas pentru nivelurile Basic, Advanced și Hard. APK-ul și Web arată numele adversarului cu **AI + nivel** lângă piesele capturate de acesta și numele din profil lângă capturile omului. În ferestre compacte, ambele încap în rândul rezervat; în ferestre largi, numele stă deasupra capturilor. Când bara de evaluare este vizibilă, conținutul locului urmează aceeași deplasare a coloanei tablei. Rândurile rămân montate la întoarcerea tablei, navigarea în istoric și reîncărcare, astfel încât conținutul lor nu schimbă poziția tablei pătrate. Numele lungi sunt prescurtate doar vizual și rămân complete în eticheta accesibilă și în titlu.

<details>
<summary><strong>Configurare, preferințe locale și probă de reîncărcare</strong></summary>

- **Partidă nouă cu calculatorul** deschide aceleași opțiuni ca pe Android, Alb, Negru sau Aleatoriu, și nivelurile Basic, Advanced și Hard. Workerul alege culoarea aleatorie o singură dată la crearea jocului și păstrează culoarea rezultată și nivelul în checkpoint.
- Browserul salvează tura curentă înainte de a afișa mutarea și programează căutarea după pauza de 650 ms când replicile automate sunt active. După reîncărcare, poziția și automatizarea salvată decid dacă urmează o replică AI.
- Workerul respinge reviziile expirate, iar o replică deja salvată lasă jucătorul la mutare.

- Din **Opțiunile partidei**, **Întoarce tabla** (**Flip board**) schimbă perspectiva la aceeași poziție, inclusiv în istoric. O partidă în desfășurare păstrează orientarea în slotul ei și o restabilește la redeschidere.
- În previzualizarea unei partide arhivate, **Continuă de aici** transmite orientarea afișată noului slot. Arhiva își păstrează orientarea salvată.
- [Verificarea orientării](../docs/testing/README.md#orientarea-tablei-în-partidă)

- Din meniul principal, schimbați limba în **Setări** și numele afișat în **Nume**. După salvarea limbii se redeschide același meniu, inclusiv când browserul păstrează o analiză.
- Reveniți în meniul principal pentru a modifica **Nume** sau **Setări**, apoi redeschideți partida salvată. Browserul păstrează profilul separat, astfel încât checkpointul partidei este conservat.
- Limba implicită este engleza, iar un nume gol afișează **You** sau **Tu**, în funcție de limbă. `ChessWebShellTest` verifică reîncărcarea cu stocare, istoric și adresă simulate.
- [Strategia de testare](../docs/testing/README.md)

Cu `$site`, `$edge` și un dosar `$evidence` nou în TMP:

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ai $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebBotPublication' "-Dchess.web.bundle=$site" "-Dchess.web.bot.receipt=$receipt"
```

- Proba pornește browserul sub `/chess/`, reîncarcă în tura calculatorului și verifică mutarea cu JVM. Schimbă apoi numele și limba, reîncarcă și confirmă că partida are același checkpoint.
- Raportul încorporează capturile. Pentru verificarea destinației publice, treceți URL-ul din README ca ultim argument al comenzii Node și adăugați `-Dchess.web.bot.public=true` la publicarea Extent.
- Driverul verifică fișierele servite înaintea probei Edge. [Proba Android](../docs/testing/README.md#partidă-și-istoric)

</details>

## Controlul replicilor AI

- La poziția curentă a unei partide cu AI, debifează **Lasă AI-ul să mute** ca să poți juca și pentru culoarea calculatorului. Bifa este inactivă la navigarea în istoric.
- Alegerea se salvează în același slot și se aplică la redeschidere. Browserul calculează replica separat de salvarea ei.
- Dezactivarea anulează replica programată sau calculul aflat în curs. Reactivarea la tura AI cere o singură replică, salvată numai la revizia curentă.

- Tipul partidei, automatizarea curentă și marcajul pentru mutări jucate manual de partea AI sunt câmpuri distincte. O mutare legală jucată pentru calculator marchează partida ca neeligibilă pentru estimarea Elo.
- Comutarea și reluarea automatizării păstrează identitatea și eligibilitatea. Analiza partidei poate analiza partida și permite o continuare cu replici automate din arhiva unei partide cu AI, păstrând marcajul folosit pentru estimarea Elo.
- Bibliotecile vechi păstrează clasificarea folosită de versiunea care le-a salvat. [Probele comune JVM și TeaVM](../docs/testing/README.md#controlul-replicilor-ai)

## Analiza în partida cu AI

- În configurarea unei partide noi, bifează opțiunea de analiză pentru a afișa bara de evaluare și indiciile în joc. Inițial bifa este oprită.
- Alegerea aparține slotului și se păstrează la redeschidere. În orice partidă poți studia poziția separat și muta ambele culori în **Tablă de analiză** din opțiunile partidei.

- Bara ocupă toată înălțimea laturii stângi a tablei. Scorul apare deasupra istoricului, iar becul stă lângă săgeți, inclusiv la poziția de start.
- Culoarea din bară urmează orientarea tablei și scorul folosește perspectiva albului. Istoricul reutilizează evaluarea completă pentru o semimutare deja analizată; o poziție nouă se calculează o singură dată.
- Se păstrează în memorie doar analizele complete, cu dovadă, într-un cache limitat la 64 de poziții pentru partida neschimbată. Schimbarea identificatorului partidei îl golește, iar revenirea la o poziție memorată resetează cursorul becului. Reîncărcarea aplicației pornește cu un cache gol.
- La poziția finală, rezultatul oferă aceeași acțiune **📊 Analiza partidei** ca APK-ul. Acțiunea apare doar la final; navigarea la o semimutare anterioară arată starea poziției fără această acțiune.

- Becul eliberează selecția curentă și arată mutarea recomandată. Butonul sugestiei deschide linia pe tabla de previzualizare, unde săgețile parcurg mutările fără să modifice partida.
- **Linie calculată**, **Linia de mat** și previzualizările din Tabla de analiză preiau latura tablei vizibile înainte de deschidere. Pașii și schimbările de variantă păstrează pătratul; redeschiderea măsoară sursa din nou. Rânduri fixe pentru antet și navigare încadrează tabla. Explicația se derulează în spațiul rămas, fără suprapuneri sau derularea întregului dialog.
- Închiderea revine la semimutarea din istoric, iar redeschiderea slotului revine la capătul partidei cu indiciul ascuns. Tabla de analiză oferă și teoria deschiderilor.
- La poziția curentă, atingerea destinației marcate joacă indiciul legal când selecția tablei este liberă. Browserul calculează analiza într-un worker separat.
- Schimbarea poziției sau ieșirea din partidă invalidează rezultatul anterior. [Probele de componentă și interfață](../docs/testing/README.md#analiza-în-partida-cu-ai)

## Opțiunile partidei cu AI

Meniul partidei cu AI folosește aceeași proiecție a comenzilor ca Android. Verificați rezultatele comune înainte de a proba navigarea platformei.

- Numele și configurarea unei partide noi se accesează din meniul principal.
  Zona de sub tabla unei partide AI active conține comenzile și analiza partidei.
- Meniurile cu trei linii se deschid lângă buton. Poziționarea comună folosește
  fereastra vizibilă, deschide deasupra când este nevoie și derulează intern listele lungi.
  Escape și apăsarea în exterior închid panoul, cu revenirea focusului la cerere.

<details>
<summary><strong>Comenzi cu mock, trasee de browser și Extent</strong></summary>

- Meniul urmează `MatchControls` din APK. **Tablă de analiză** pornește la poziția afișată, iar **Analiza partidei** este disponibilă la încheiere și în timpul jocului dacă opțiunea **Analiză AI pentru o partidă nouă** a fost bifată și există mutări. În istoric rămân acțiunile de navigare. Remiza acceptată și renunțarea confirmată păstrează același ID în arhivă. Dacă AI-ul refuză oferta, partida continuă din aceeași poziție.

- Comanda **Tablă de analiză** dintr-o partidă activă sau încheiată folosește `AnalysisEntry`. Studiul pornește de la semimutarea afișată și păstrează orientarea.
- **Înapoi** revine la aceeași partidă, cu selecția și focusul restaurate. Studiul contextual are marcaj propriu pe durata vizitei, iar reîncărcarea adresei deschide studiul independent.
- [Cazurile comune JVM și Web](../docs/testing/README.md#tabla-de-analiză-dintr-o-partidă)

</details>

## Partide salvate și încheiate

Listele separă sloturile active de rezultatele arhivate. Semimutarea afișată și continuarea depind de lista din care s-a deschis partida.

<details>
<summary><strong>Stocare, istoric și dovezi în browser</strong></summary>

- **Partide salvate** arată numai partidele în desfășurare. **Partide încheiate** arată numai rezultatele arhivate.
- Ambele liste folosesc `MatchStore` și păstrează cel mult zece intrări fiecare, ordonate de la cea mai nouă. Interfața afișează data, numărul de semimutări și profilul.
- La o partidă cu AI, rezultatul este din perspectiva jucătorului.

- Săgețile tablei schimbă poziția afișată. **Continuă de aici** cere confirmarea și păstrează mutările până la poziția selectată.
- Pentru o partidă activă rescrie slotul curent. Din arhivă pornește o partidă separată într-un slot liber sau reutilizabil, cu sursa păstrată.
- Dacă toate sloturile sunt active, utilizatorul rămâne la poziția selectată. Într-o partidă cu AI, confirmarea poate lăsa replica automată activă sau poate trece la control manual.

- Browserul păstrează biblioteca într-o singură înregistrare locală versionată. La prima deschidere, salvează împreună partidele locale și AI din versiunea Web anterioară.
- La deschiderile ulterioare citește biblioteca salvată. Schimbarea partidei sau a poziției din istoric invalidează comenzile din revizia precedentă.
- [Matricea APK–Web](parity.md#contracte-și-probe)

Cu `$site`, `$edge` și un dosar `$evidence` nou în TMP:

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ledger $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebLedgerPublication' "-Dchess.web.bundle=$site" "-Dchess.web.ledger.receipt=$receipt"
```

Pentru destinația publică, transmiteți URL-ul din README ca ultim argument Node și adăugați `-Dchess.web.ledger.public=true` la publicarea Extent.

Proba scurtă `ChessWebMatchListPlaywrightE2e` rulează site-ul împachetat într-un browser Chromium real. Migrează o partidă locală și una cu AI, verifică ambele liste, încheie partida locală, reîncarcă tabla arhivată și verifică geometria și istoricul tablei de analiză. Raportul Extent include imaginile, acțiunile de clic, aserțiunile punctuale, commitul sursă, versiunea browserului și amprenta pachetului. `ChessWebMatchListPresentationTest` verifică toate nivelurile AI în RO și EN fără browser; `MatchListsProjectionTest` acoperă ambele limite de zece intrări. Transmiteți probei Playwright o cale nouă pentru raport, site-ul împachetat, executabilul Chromium și commitul sursă complet. [Strategia de testare](../docs/testing/README.md#partide-salvate-arhivă-și-continuare)

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebMatchListPlaywrightE2e' "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$edge" "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.web.playwright.extent=$extent"
```

</details>

## Partida locală și o analiză nouă

- **Partidă locală** permite mutările ambelor culori și oferă alegerea piesei la promovare. Workerul validează fiecare mutare.
- Pagina salvează checkpointul canonic înainte de a afișa poziția rezultată. Reîncărcarea pornește un worker nou și reface istoricul, culoarea la mutare și mutările legale din checkpoint.
- [Matricea funcțiilor](parity.md#contracte-și-probe)

- **Analizează partida** capturează checkpointul confirmat și calculează raportul cu `GameReview.analyzeLine`, la bugetul din `game-review.yaml`. Un worker dedicat emite progresul pe semimutare.
- **Anulează** oprește workerul de calcul, iar partida se poate continua din același checkpoint. Pagina acceptă analiza completă când partida corespunde încă instantaneului analizat.
- Raportul pentru jocul local rămâne fără estimare Elo. [Politica analizei](../docs/board/game-review.md#evaluarea-unei-semimutări)

Cu `$site` din build, `$edge` la executabilul Edge și un dosar `$evidence` nou în TMP, rulați partida prin interfață și publicați recepția. Extent verifică reluarea, analiza nouă și capturile legate de pachetul testat. [Probe comune și native](../docs/testing/README.md#reluarea-game-review-pe-android-și-web)

<details>
<summary><strong>Rulează analiza proaspătă în partida activă</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --active $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebGamePublication' "-Dchess.web.bundle=$site" "-Dchess.web.game.receipt=$receipt"
```

</details>
