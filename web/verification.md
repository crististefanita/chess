# Verificarea Web

## Pe scurt

Probele acoperă workerul împachetat, randarea reală și starea persistentă în browser. Selectorii JVM și Node izolează contractul înaintea probei randate. [Strategia de testare](../docs/testing/README.md)

## Paritatea Web a motorului

Rulează din rădăcina checkout-ului cu PowerShell 7, JDK 21, Maven și Node.js. Folosește un `$workRoot` extern, nou. Adaugă `-Offline` la build și `-o` la Maven când cache-ul conține toate dependențele.

<details>
<summary><strong>Construiește și verifică pachetul local</strong></summary>

```powershell
$site = ./web/Build-ChessWeb.ps1 -WorkRoot $workRoot
$report = Join-Path (Split-Path -Parent $site) 'web-parity.html'
mvn -B -ntp -pl atf-tests -am test '-Dtest=ChessWebRulesComponentTest,ChessWebParityPublication,SuiteGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.web.bundle=$site" "-Dchess.extent=$report"
```

</details>

<details>
<summary><strong>Generarea resurselor și portabilitatea workerului</strong></summary>

Buildul Web compilează motorul Java 17 cu TeaVM 0.15.0 într-un modul ES. Workerul execută regulile, cataloagele, partida locală și comenzile pentru analiză.

- Pe JVM și Android, încărcătorul citește YAML de pe classpath. Buildul Web trece aceleași resurse prin SnakeYAML 2.2 în etapa de generare, cu respingerea cheilor duplicate și a aliasurilor de colecții. Datele generate păstrează tipurile, ordinea și textul. Indexul ECO păstrează octeții originali. Compilatorul Web primește încărcătorul portabil și clasele motorului. SnakeYAML rămâne în etapa de generare. [Încărcătorul Web](src/main/java/ro/atf/chess/ChessResourceLoader.java) · [Generatorul](tools/GenerateChessResources.java)

- În codul verificat, folosirea SnakeYAML în browser bloca inițializarea regulilor la `System.getLogger`. Generarea rezolvă dependența la build. Serializarea checkpointului păstrează formatul existent printr-un `StringBuilder`, care funcționează și în runtime-ul TeaVM. Aceleași cazuri verifică poziția inițială, rocada, en passant, promovarea, rezultatele partidei, restaurarea checkpointului, deschiderile și puzzle-urile.

- Nucleul portabil folosește `PortableSha256` pentru ID-urile dovezilor Hard și identitatea checkpointurilor Game Review. Produce octeți SHA-256 standard fără descoperirea dinamică a furnizorilor JCA și păstrează valorile hex și Base64 existente. `PortableSha256Test` verifică vectori cunoscuți, limitele paddingului și paritatea cu JDK-ul; `ChessWebParityPublication` compară ambele ID-uri din workerul compilat cu ieșirea JVM. `TeaVmPortabilityGovernanceTest` respinge căutarea furnizorilor sau a claselor prin class-loader în sursele nucleului de producție. Compilarea Java nu înseamnă că Web-ul a trecut: compilați bundle-ul TeaVM și rulați `ChessWebParityPublication` înainte de calificarea workerului.

</details>

<details>
<summary>Probe și limite — Paritatea Web a motorului</summary>

`ChessWebRulesComponentTest` verifică motorul și cataloagele pe JVM. `ChessWebParityPublication` execută aceleași cazuri în workerul TeaVM pentru toate resursele folosite. Rulați proba explicit cu pachetul din TMP. [Build și probe Web](#paritatea-web-a-motorului)

`PortableSha256Test` verifică vectorii SHA-256 standard, limitele blocurilor de padding și păstrarea ID-urilor identice pentru istoricul dovezii și checkpointul Game Review, comparate cu JDK-ul. `ChessWebParityPublication` trimite ambele ID-uri prin workerul compilat și le compară cu ieșirea JVM. `TeaVmPortabilityGovernanceTest` respinge descoperirea furnizorilor și încărcarea dinamică de clase în sursele nucleului de producție, inclusiv printr-un fixture negativ. Procesul de release trebuie să compileze bundle-ul TeaVM real și să ruleze `ChessWebParityPublication`; trecerea JVM singură nu califică rularea Web.

### Intrarea în meniul Web

`ChessWebShellTest` compară titlul și grupurile din Web cu resursele APK. Componentele de navigare simulează istoricul browserului, accesul direct la o secțiune și revenirea la meniu. Guvernanța verifică adresa publică din README, iar sanity-ul pornește din acel link într-un profil nou. [Contractul meniului](games.md#meniul-principal-și-piesele)

- Pentru culoarea inițială, `MatchSetupTest` și `ChessWebParityPublication#packagedWorkerResolvesAndSavesTheSharedColorChoices` folosesc același fixture cu rezultate explicite pentru Alb, Negru și ambele rezultate aleatorii. Raportul verifică numărul de extrageri, orientarea, tura și păstrarea culorii după redeschidere.
- Adaptorul de test verifică și respingerea unei replici AI cu revizie expirată. `ChessWebShellTest` compară ordinea și textele RO/EN ale opțiunilor cu resursele Android.

`ChessWebStudyShellTest` verifică regula comună și structura comenzilor. `ChessWebBoardSizingTest` evaluează expresiile CSS reale pe zece cazuri independente de lățime, înălțime, bară și text, inclusiv intrări aritmetice respinse. `BoardSizingGovernanceTest` verifică proprietarul unic al dimensiunii și derularea consumatorilor. Componentele califică acest contract; ele nu înlocuiesc măsurarea în browser.

În Browser MCP, folosiți Tabla de analiză ca reper la aceeași fereastră și mărime a textului. Comparați Probleme, AI, Partide salvate redeschise și Deschideri la 360 × 640, 740 × 420 și 1280 × 900 CSS px. Măsurați pătratul, bara și comenzile înainte și după navigare. Paginile standard AI și de probleme nu cer derularea documentului; explicațiile se derulează în propria zonă. Păstrați țintele de 48 px, toate cele opt rânduri și absența depășirii orizontale. [Regula de dimensionare](study.md#tabla-din-probleme-și-din-partidă)

### Paritatea meniurilor și indiciilor

- `ChessWebShellTest` compară acțiunile principale și de partidă cu Android și
  verifică recuperarea importurilor pe ruta proprie. Nume și Setări sunt ultimele acțiuni principale.
- `ChessWebOptionsMenuTest` testează controlerul real de meniu cu dimensiuni
  simulate, schimbări de fereastră, tastatură și focus. Includeți dimensiuni
  compacte și desktop, text 130%, origine derulată și liste lungi.
- `HintReplayPresentationTest` verifică afișajul comun, cursoarele independente
  ale liniilor și adaptorul Android. Poziția selectată în istoric se păstrează.
- [`HintArrowTest`](../atf-tests/src/test/java/ro/atf/chess/HintArrowTest.java) verifică poziția efectivă a vârfului față de centrul destinației pentru mutări orizontale, verticale, diagonale și de cal, scurte și lungi, în ambele orientări și la dimensiuni diferite ale celulelor. Compară modelul JVM, SVG-ul Web și Canvas-ul de analiză simulat pe aceleași cazuri de celule măsurate, inclusiv table cu latura impară și margini de celule rotunjite. Distanța așteptată este 12% din latura celulei; adaptorul Android delegă modelului testat.
- `WebUiParityGovernanceTest` cere ca RAG să citeze aceste componente și secțiunea
  responsabilă. O suprafață necunoscută rămâne semnalată pentru revizuire.

Folosiți browserul MCP pentru proba Web randată și Android pentru adaptorul
nativ. Consemnați separat aceste observații și verdictul componentelor offline.

### Geometria comună a tablei

Panoul nativ, SVG-ul de studiu, Canvas-ul analizei și analiza AI inline au un singur contract de geometrie. Consultați [atlasul arhitecturii](../docs/architecture.md#motorul-și-limitele-platformelor) înainte de a schimba un adaptor de platformă.

- `HintArrowTest` compară modelul JVM și rendererele Web reale cu limite simulate, inclusiv celule rotunjite și ambele orientări. Păstrați valorile complete ale aserțiunilor și distanța de 12% față de centrul destinației.
- `BoardPanelLayoutTest`, `MatchAnalysisParityTest` și `ChessWebBoardSizingTest` protejează pătratul util, bara de analiză și tabla fixă la navigare sau reluare.
- RAG citează aceste componente și o observație focalizată Android/MCP pentru fiecare adaptor de geometrie înregistrat. Citarea este un plan, nu o rulare încheiată.
- Randați doar parcursul afectat pe compact RO/EN, text 130%, cu aceeași poziție sursă și cursor. Legați identitățile APK-ului semnat și bundle-ului servit de recepții; geometria offline nu certifică paritatea randată.

### Controlul replicilor AI

- Selectați `ChessWebParityPublication#packagedWorkerKeepsAiIdentityThroughManualControl` în comanda Maven pentru pachetul TeaVM. `MatchControlsTest` și workerul citesc același fixture pentru comutarea fără mutare manuală și pentru mutarea legală jucată de partea AI.
- Proba workerului cere același ID, slot și checkpoint după redeschidere, respinge replica de la o revizie expirată și verifică efectul mutării manuale asupra estimării Elo. `MatchLedgerTest` verifică și clasificarea la încărcarea salvărilor vechi.
- [Comanda Maven](#paritatea-web-a-motorului) · [Datele comune](../atf-tests/src/test/resources/match-automation-cases.json)

- `MatchControlsTest` verifică disponibilitatea comutatorului la poziția curentă, în istoric și după încheiere. `ChessWebShellTest` verifică etichetele RO și EN cu resursele Android.
- Un ceas și un calcul simulate verifică anularea prin `AbortSignal` și ignorarea unui rezultat livrat după anulare. În sanity-ul de interfață, treceți în modul manual în tura AI, efectuați o mutare legală și redeschideți același slot.
- Reactivați automatizarea în tura AI și observați o singură replică. [Contractul partidei](games.md#controlul-replicilor-ai)

### Analiza în partida cu AI

Comparați același checkpoint și aceeași semimutare în JVM și în worker. Folosiți probele native și de browser pentru bara randată, bec și tabla fixă.

`MatchCapturesTest` verifică semimutarea selectată, ambele orientări, locul fiecărui jucător, capturile AI și istoricul restaurat. Mock-ul `match-captures.test.mjs` acoperă toate cele cinci tipuri capturabile, siluetele comune pe grila de 48 de unități, paleta și scara pictogramei din APK, gruparea, textele accesibile RO/EN, rândurile fixe de sus și jos și datele invalide sau vechi. Contractul stilistic citește desenatorul nativ drept reper. Aceste componente rulează fără emulator.

`AnalysisCaptureParityTest` aplică aceeași proiecție a capturilor liniei manuale de studiu și execută sub Extent comenzile simulate ale analizei Web. Verifică semimutarea exactă, replica adversarului, întoarcerea, începutul, restaurarea și golirea la redarea altei linii. `AnalysisActivity` folosește `MatchCapturesView`, iar adaptorul Web folosește `renderMatchCaptures`. Comparația randată APK/Web rămâne proprietara verificării vizuale.

`MatchSeatParityTest` verifică cele trei nume comune ale adversarilor și execută cazurile Web simulate pentru locurile de la masă, cu Extent. Acestea verifică numele omului și AI-ului lângă capturile proprii, orientarea normală și întoarsă, marcajele turei în istoric, descrierile RO/EN, prescurtarea numelor lungi și geometria fixă a rândurilor compacte și largi. Workerul TeaVM împachetat trebuie să proiecteze același nume; astfel JavaScript nu păstrează o a doua mapare. Pentru închiderea parității vizuale rămân necesare recepții randate pereche, compacte și largi.

`match-capture-rows.json` păstrează o partidă legală, jucată manual pe API 28,
cu două capturi ale AI-ului și una a omului. Proiecția JVM, randarea Web simulată
și workerul TeaVM împachetat folosesc aceleași așteptări pentru semimutările
13–16. Workerul verifică și întoarcerea tablei și reluarea;
`ChessWebParityPublication#packagedWorkerProjectsRecordedApkCaptureFrames`
scrie câte o aserțiune Extent pentru fiecare cadru. Aceste componente nu
dovedesc randarea identică a bundle-ului servit acum de Pages.

`publication-request.test.mjs` acceptă exact un commit static și o amprentă
de manifest și respinge cererile greșite, duplicate sau substituite. Workflow-ul
Pages citește cererea validată numai când se schimbă pe `main` și verifică
întregul arbore Git static înainte de publicare.

`MatchHistorySelectionTest` verifică cursorul pentru o singură mutare prin paisprezece cazuri comune. Componenta Web acoperă ambele formate de transport, anunțurile neschimbate, creșterea istoricului, ramificarea și cursoarele expirate. Workerul compilat verifică paritatea proiecției și orientarea. În Browser MCP, parcurgeți Start, prima mutare, o mutare intermediară și ultima pe profil compact, landscape și desktop; verificați o singură etichetă între săgeți, indiciile limitelor și dreptunghiul tablei neschimbat. Adaptorul APK folosește cursorul comun în partidă și păstrează banda istoricului din Tabla de analiză.

`NavigationGovernanceTest` înregistrează stilurile comune pentru titlu, Back și navigare, adaptoarele care consumă proiecția liniei și colecțiile de variante care trebuie păstrate. Probele de componentă păstrează istoricul complet din Tabla de analiză, ramurile din deschideri și linia calculată și comenzile indiciu/Pericol ale problemelor. Proba Web randată vizitează Partide, Probleme, Deschideri și Tabla de analiză, inclusiv revenirea contextuală prin Back; capturile Web nu dovedesc randarea Android.

`ReplayBoardLayoutTest` verifică latura sursei în adaptorul nativ, comenzile fixe,
explicațiile lungi, redimensionarea și geometria lipsă. `ChessWebStudyShellTest#replayChromeKeepsFixedSlots`
publică verificările CSS în Extent; adaptoarele simulate verifică separat
capturarea înainte de ascunderea sursei, variantele independente, pașii și redeschiderea.
În Browser MCP, deschideți Linie calculată, Linia de mat și o previzualizare din
Tabla de analiză pe fiecare profil de mai sus. Comparați laturile sursei și
redării, apoi dreptunghiurile tablei și săgeților după Înainte, Înapoi,
schimbarea variantei și revenire. Înregistrați înălțimea documentului,
derularea dialogului și capturile încorporate. Explicația se poate derula;
tabla și comenzile rămân fixe. Compilarea nativă și componentele de geometrie
pregătesc paritatea APK, fără să califice randarea Android.
[Contractul comun de redare](../docs/board/README.md#redare-la-dimensiunea-sursei)

### Sanity nativ la dimensiunea sursei

[Ghidul redării Android](../docs/testing/android/android-replay.md#dimensiunea-sursei-și-textul-mărit) descrie proiecția dispozitivului, alegerea profilului și validarea recepțiilor Extent.

<details>
<summary>Cazuri comune, ecrane și recepții</summary>

Selectați `MatchAnalysisParityTest` și
`ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` în comanda
Maven pentru pachetul TeaVM. Cazurile comune fixează checkpointul și semimutarea
afișată. Fiecare caz declară și alegerea deschiderii; porniți partida cu această
alegere înainte de compararea checkpointului versionat. Astfel, fixture-ul nu
pretinde o proveniență pe care testul nu a creat-o. Comparați opțiunea după restaurare, evaluarea albului, linia de mat din
poziția istorică și starea terminală.
[Comanda Maven](README.md) · [Datele comune](../atf-tests/src/test/resources/match-analysis-cases.json)

`ChessWebShellTest` exercită în Node schimbarea poziției în timpul calculului
și refuzul indiciului care nu mai este legal în poziția afișată. Un mock al
workerului urmărește starea barei, eliberarea selecției o singură dată și
redarea liniei. Poziția din afara teoriei și cazul de mat compară rezultatul
analizei în partidă și pe Tabla de analiză.

- În proba de interfață, deschideți meniul principal cu o analiză deja importată. Titlul rămâne singur în antet, iar analiza se poate deschide din zona de import.
- Începeți o partidă cu bifa oprită și verificați absența panoului. Porniți una cu analiză și comparați dreptunghiurile barei și tablei de la poziția de start.
- Declanșați becul din rândul istoricului și parcurgeți o semimutare în previzualizare, apoi verificați poziția și revenirea focusului. Comparați laturile tablei de origine și ale redării pentru **Linie calculată**, redarea puzzle-ului și Tabla de analiză la 360 × 640, 1280 × 900 și 740 × 420 CSS px. Verificați 64 de casete pătrate, comenzile vizibile, absența depășirii orizontale și o nouă măsurare a originii la redeschidere. Componentele acoperă capturarea înaintea ascunderii barei, geometria invalidă și parcurgerea fără recapturare. La redeschiderea partidei, verificați bifa salvată, orientarea și încadrarea la text mărit.
- [Contractul Web](games.md#analiza-în-partida-cu-ai)

- Pentru proba pereche RO/EN, porniți din aceeași partidă după **1.e4 e5**.
  Alegeți poziția 1/2 și verificați bara din stânga, evaluarea +0,05 pentru
  Alb și indiciul **…Nc6**. Redați pașii 0 → 1 → 2 → 1 pe tabla variantei.
  Închideți la 1/2 și redeschideți același slot la 2/2. Bara indică
  +0,19 pentru Alb; pe Web am verificat și noul indiciu **Nf3**.

| Adaptor | Profil compact, text 1,3× | Proba și dovada |
|---|---|---|
| Android | 720 × 1280, 320 dpi | Verifică APK-ul izolat sau semnat în RO și EN, cu pregătire și restart real. Publicatorul verifică recepțiile și capturile. |
| Web | 360 × 640 CSS px | Browser MCP măsoară tabla și salvează capturi la istoric, redare, întoarcere și reluare. `ChessWebMatchAnalysisPublication` leagă cele două limbi de rulare, revizie și runtime. |

Pentru Android, folosiți `-AnalysisOnly -CompactMatchAnalysisOnly`. Adăugați `-Distribution -SourceCommit <sha>` pentru APK-ul semnat exact. Importați recepțiile și capturile originale cu `AndroidSanityPublication#publishCompactMatchAnalysisSanity`.

Publicatorul Web primește directorul recepțiilor prin
`-Dchess.web.match.browser`, directorul runtime prin
`-Dchess.web.match.runtime` și valorile execuției prin
`-Dchess.web.match.runId` și `-Dchess.web.match.source`. Alegeți un HTML
nou prin `-Dchess.web.match.extent`. Testele negative verifică recepțiile
substituite, coordonatele deformate și abaterea de la linia comună.

- Comparați tabla înainte și după săgeți, la întoarcerea din previzualizare și
  după redeschiderea slotului. În APK, verificați pătratul maxim după ce măsurați
  zona utilă fără barele de sistem și rezervați loc pentru jucători și comenzi.
  Profilul Android măsurat lasă un dreptunghi de 694 × 665 px pentru tablă,
  după rezervarea barei de evaluare și a intervalului. Latura de 665 px
  (332,5 dp) atinge limita de înălțime. Web urmează reperul comun din Tabla de
  analiză, separat de geometria nativă. Bara de 8 px și intervalul de 5 px
  rămân de-a lungul întregului pătrat. Comparați rezultatul Web cu reperul la
  aceeași fereastră și mărime a textului. Becul păstrează ținta de 48 px; pe
  pagini scunde, păstrați-l în fereastră fără schimbarea pătratului. **Mat în 1**
  păstrează dreptunghiul după rezolvare, Next și Back.

</details>

### Actualizarea pachetului Web

În componentă, verificați că adresele din `index.html` indică aceeași
versiune pentru toate stilurile și modulul de intrare, inclusiv după
schimbarea unui singur fișier. Urmăriți importurile relative și workerul
până la motorul TeaVM din directorul versiunii. Un pachet cu același manifest
trebuie să aibă aceeași adresă de runtime. [Schema livrării Pages](parity.md#publicarea-linkului)

- Pentru sanity în browser MCP, păstrați un profil care a deschis ediția anterioară și are o partidă salvată. După publicare, reîncărcați normal din linkul README, cu memoria cache activă.
- Verificați adresele efectiv cerute, reluarea slotului și funcționarea barei și a becului. În Extent, înregistrați revizia, directorul runtime, checkpointul și capturile.
- Identificați publicarea Actions prin commitul static exact și manifestul runtime. O probă HTTP ocolește memoria cache și verifică octeții serviți pentru fiecare fișier. [Publicarea Web](parity.md#publicarea-linkului)

Proba de migrare în același tab a redeschis slotul pe site-ul public cu
stilurile și modulul din aceeași versiune; becul a arătat e2–e4. Proba locală
cu cache activ a păstrat și poziția după 1.e4 Nc6 înainte de un indiciu nou.

### Orientarea tablei în partidă

- `MatchControlsTest` verifică disponibilitatea acțiunii în partidă și în istoric. `MatchStoreTest` și `ChessWebParityPublication#packagedWorkerPreservesTheMatchWhenFlipping` folosesc același fixture pentru păstrarea poziției, istoricului și orientării la redeschidere.
- Workerul respinge o replică rămasă la revizia veche. `ChessWebShellTest` folosește un ceas simulat și verifică înlocuirea programării vechi cu o singură replică la revizia curentă.
- [Comanda de verificare](#paritatea-web-a-motorului)

- În proba de interfață, deschideți o partidă, reveniți la o semimutare din istoric și alegeți **Întoarce tabla**. Comparați colțurile, tura, semimutarea și dreptunghiul tablei.
- Verificați revenirea focusului la butonul din antet și orientarea după redeschidere. Fixture-ul de arhivă verifică orientarea noului slot la continuare și perspectiva originală la redeschiderea arhivei.
- [Comportamentul partidei](games.md#partida-cu-ai)

### Partide salvate, arhivă și continuare

Folosiți componentele pentru starea sloturilor și a arhivei, continuare, selecția în grafic și focusul logic. Păstrați probe reale pentru randare și tehnologii asistive.

<details>
<summary>Verificări pentru stocare, navigare și focus</summary>

`MatchStoreTest`, `MatchLedgerTest` și `MatchLedgerPreferencesTest` verifică migrarea, ordinea, retenția și selecția slotului. Cazurile acoperă rescrierea slotului activ, o continuare separată din arhivă și refuzul când toate sloturile sunt ocupate. `ChessWebLedgerPublication` verifică biblioteca după reîncărcare, checkpointurile și capturile din Edge. [Probe Web](games.md#partide-salvate-și-încheiate)

`MatchListsProjectionTest` trece prin ambele limite de zece intrări într-un instantaneu durabil: a unsprezecea partidă activă înlocuiește cel mai vechi slot, o partidă încheiată părăsește Salvate, iar al unsprezecelea rezultat șterge numai cea mai veche arhivă. Redeschide stocarea și verifică intrările comune ale listelor fără emulator. Cu `chess.web.bundle`, un test al workerului împachetat repetă ambele limite de unsprezece intrări și verifică proiecțiile Web Salvate și Încheiate după reîncărcare.

`ChessWebMatchListPresentationTest` verifică eticheta adversarului pentru fiecare nivel AI în ambele limbi, fără browser. `ChessWebMatchListPlaywrightE2e` păstrează un singur flux randat: deschide ambele liste, încheie o partidă locală, reîncarcă tabla arhivată și navighează prin istoricul tablei de analiză la dimensiune compactă. Înregistrează acțiunile, încadrarea măsurată, imaginile, aserțiunile punctuale, commitul sursă și amprenta pachetului într-un raport Extent. Folosiți contractele JAR/POM oficiale J0 Reporting și Test Kit. Debug UI inspectează numai un raport existent, fără să ruleze E2E. [Comanda de rulare](games.md#partide-salvate-și-încheiate)

`MatchLedgerReviewTest` verifică persistența analizei și a poziției de reluare per arhivă, respingerea unui checkpoint sau cache din altă partidă, migrarea unui rezultat unic și evacuarea completă. `ChessWebArchiveReviewsPublication` validează două analize calculate de worker, pozițiile redeschise după reîncărcare și capturile din aceeași rulare. [Reluarea analizei arhivate](game-review.md#reluarea-analizei-unei-partide-arhivate)

- `ArchivedReviewContinuationTest` verifică poziția exactă din istoric, slotul separat, biblioteca plină și o singură replică AI după reluare. `ChessWebArchiveContinuationPublication` compară dovada din browser cu checkpointul, analiza și poziția de reluare originale, inclusiv după o mutare în partida nouă.
- Android păstrează proba nativă de continuare din arhivă în `-GameReviewOnly`. [Continuarea din Game Review](game-review.md#continuarea-din-analiza-partidei)

- `GameReviewGraphParityTest` folosește partida de 185 de semimutări din APK și poziții de control verificate separat. În JVM verifică punctul 184 la geometria nativă și la două lățimi Web, ambele capete, piesele Staunton originale și dimensiunile capturilor.
- Sanity-ul Android păstrează atingerea și redarea nativă. `ChessWebReviewGraphPublication` cere coordonatele trimise de interfață către worker, poziția de pe tablă, rândul vizibil și marcajul din arhivă după reîncărcare.
- [Graficul Game Review](game-review.md#graficul-analizei-partidei)

- `ChessWebReviewAccessibilityTest` verifică în Node destinațiile de focus, limitele istoricului și derularea necesară. `GameReviewSessionTest` verifică revenirea la poziția jucată după **De ce?**.
- `MatchAnalysisCacheComponentTest` verifică reutilizarea exclusiv a analizei complete, identitatea exactă a sursei pentru indiciile jucabile, resetarea cursorului, invalidarea, respingerea lucrului incomplet și evacuarea LRU fără browser sau emulator. `ChessWebReviewPresentationTest` rulează în Node contractele pentru culorile clasificărilor și acțiunea finală, iar aserțiunile sunt raportate prin Extent. `NavigationGovernanceTest` verifică în adaptoarele Web și Android consultarea cache-ului înaintea unei noi analize, păstrarea poziției-sursă pentru indiciile jucabile și eliberarea ei la limita corectă.
- Sanity-ul Edge păstrează proba Tab, săgeți și revenirea cu focus vizibil la font 1,3×. Reperul Android compact RO/EN verifică încadrarea și păstrarea poziției.
- [Tastatura în Game Review](game-review.md#tastatura-în-analiza-partidei) · [Redarea compactă](../docs/testing/README.md#redare-comună-pe-ecran-compact)

Pentru cititoare de ecran, `ChessWebReviewAccessibilityTest` verifică textele RO/EN, limitele graficului și sursa fiecărui anunț. Sanity-ul urmărește valoarea graficului, rândul selectat și revenirea din **De ce?**. Extent indică sursa fiecărei observații, precum arborele Chromium, un eveniment Android sau o cerere către sintetizator. [Cititorul de ecran Web](game-review.md#cititorul-de-ecran-în-analiza-partidei) · [Proba TalkBack](../docs/testing/README.md#proba-talkback)

Pe Android, `-MatchMenusOnly` verifică listele și deschiderea rândurilor salvate și încheiate. `-GameReviewOnly` verifică o mutare alternativă în continuare și păstrarea intrării arhivate. [Partidă și istoric](../docs/testing/README.md#partidă-și-istoric)

</details>

### Studiu Web

Testele de componentă simulează tabla, stocarea și temporizatorul. Ele verifică geometria săgeții în ambele orientări, etichetele RO/EN din resursele APK, accesul la explicațiile lungi, focusul, istoricul, reluarea unei apărări și răspunsurile întârziate după închiderea ecranului.

`ChessWebStudyShellTest` rulează și workerul compilat când primește `-Dchess.study.bundle`. Raportul Extent consemnează deschiderea celor șase capitole, catalogul RO/EN de deschideri, poziția de analiză, izolarea Game Review și refuzul continuării când toate cele zece locuri sunt ocupate. [Comenzile Studiu](study.md#studiu)

### Reluarea Game Review pe Android și Web

- `GameReviewSessionTest` verifică selecția semimutării, cele două ramuri, bookmarkul și refuzul comenzilor expirate. `ChessGameSessionTest` verifică poziția restaurată și analiza unei linii neterminate.
- Probele Edge folosesc pachetul compilat pentru import, analiză nouă și reîncărcare reală. Publicatorul Extent verifică mutările, cache-ul de analiză, identitatea pachetului și capturile.
- [Comenzile de rulare](game-review.md#analiza-partidei)

</details>
