# Studiu și geometria tablei pe Web

## Pe scurt

Folosește acest ghid pentru Probleme, Deschideri și Tabla de analiză. [Indexul verificării Web](README.md) · [Lecția de deschidere](../docs/board/openings.md)

## Studiu

- Meniul **Studiu** deschide **Probleme**, **Deschideri** și **Tablă de analiză**. Ecranele folosesc tabla comună, aceleași piese ca pe Android și comenzi RO/EN.
- Săgețile tastaturii parcurg pătratele în ordinea afișată. Indiciul marchează piesa la prima treaptă și adaugă săgeata la dezvăluirea destinației, în ambele orientări.
- SVG-ul din Studiu și Canvas-ul din Analiza partidei folosesc același [`hint-arrow.mjs`](src/main/web/hint-arrow.mjs). Vârful geometric se oprește la 12% din latura celulei înaintea centrului destinației, cu originea, dimensiunea capului, grosimea tijei și conturul păstrate. Corespondentul Android este [`HintArrow`](../chess-core/src/main/java/ro/atf/chess/HintArrow.java); componentele compară geometria pentru ambele orientări, dimensiuni de celulă diferite și limite de celule rotunjite.

- **Probleme** (`#puzzles`) folosește catalogul APK, inclusiv Mat în 1, 2 și 3. `QuestStore` și `QuestRewards` păstrează local problema curentă pe capitol, etapa, rezultatele și punctajul. Indiciul arată întâi piesa, apoi destinația. **Următoarea** se activează după rezolvare. Explicația are propria zonă de derulare. Pe ecranele înguste, punctele și seria rămân pe un singur rând; trunchierea vizuală nu înlocuiește textul complet al scorului. Pictograma becului are 20 px, iar ținta rămâne 48 px.
- **Deschideri** (`#openings`) folosește catalogul și `OpeningLesson` pentru poziții, mutări, istoric și replica de carte. Selectați explicația lecției pentru textul complet. În analiza AI, comparația deschide mutarea decisivă când aceasta există în varianta verificată.
- **Tablă de analiză** (`#analysis`) folosește `AnalysisLine` pentru mutări, ramificare și cursor. Bara de evaluare stă în stânga, iar selecția se păstrează la vedere în rândul cu istoricul și comenzile. Rândurile fixe de lângă tablă arată capturile semimutării selectate, folosind proiecția, desenul și descrierile accesibile ale partidei cu AI; redarea unui indiciu separat golește aceste rânduri. Analiza partidei revine la poziția selectată. **Continuă de aici** rezervă un loc liber și păstrează orientarea și alegerea replicilor AI.

- Atât în probleme, cât și în partide, meniul cu trei linii se deschide sub buton fără să deplaseze tabla. Escape închide meniul și readuce focusul la buton.
- Un clic în afară îl închide. Deschiderile folosesc limita din Tabla de analiză și bara de evaluare comună. Explicațiile mai lungi se derulează separat.

## Tabla din Probleme și din partidă

- În partida cu AI, pe mobil, ansamblul format din tablă și bara de evaluare folosește lățimea disponibilă în interiorul marginilor comune ale paginii când aceasta limitează latura pătratului. Când analiza este activă, bara și intervalul ei ocupă o fâșie în stânga.
- Tabla de analiză este reperul pentru dimensiune. `board-layout.css` deține o singură limită adaptivă, încadrată de coloana comună și de antetul, navigarea, stările și etichetele jucătorilor din ecranul de referință. Geometria reperului rămâne neschimbată. Navigarea prin istoric și redeschiderea slotului păstrează pătratul.
- Între săgețile partidei apare doar mutarea care a produs poziția selectată, de exemplu **1. e2–e4** sau **1… e7–e5**. **Start** identifică poziția inițială. Prima mutare este ambră, iar ultima turcoaz; o mutare unică combină indiciile. Etichetele accesibile numesc și limita. Continuarea stă în afara acestui rând. `MatchHistorySelection` deține cursorul JVM; adaptoarele Web și APK împart paisprezece cazuri, inclusiv captură, rocadă, promovare, redeschidere și ramificare.
- Deschideri oferă reperul pentru titlu și Back, iar Tabla de analiză pentru navigarea compactă. `chess-controls.css` partajează scara titlului, săgețile de 48 px și stilul poziției. `line-navigation.mjs` proiectează limita liniei selectate. Adaptoarele de joc, studiu și previzualizare păstrează formularea proprie, istoricul complet și selectorii de variante; schimbarea liniei păstrează cursorul deținut de ecran. Navigarea problemelor păstrează indiciul sau Pericol. Back revine în contextul care a deschis ecranul, iar opțiunile rămân ancorate de propriul buton.
- Titlurile antetelor se aliniază la începutul logic al textului inclusiv într-un catalog centrat. În partidă, automatizarea precedă butonul de opțiuni din extremitatea dreaptă. Meniurile comune se aliniază la marginea apropiată a butonului, se deschid dedesubt sau deasupra în funcție de spațiu și rămân în fereastra vizibilă. Verificați începutul textului titlului, nu doar containerul său extensibil.
- Prima configurare AI are Back chiar înainte să existe o partidă. Back și Anulează părăsesc formularul prin aceeași acțiune și păstrează partida salvată din care a fost deschis.
- Partidă nouă, Partide salvate și ecranele de studiu folosesc `--play-column`, aceleași margini ale paginii și paleta de bază din Tabla de analiză. Pe landscape compact, marginea paginii se reduce pentru toate ecranele. Antetul nu primește o suprafață mai lată decât conținutul. Bara de evaluare vizibilă ocupă 8 px și un interval de 5 px; pătratul folosește lățimea rămasă până la limita comună.
- O altă rută de joc sau studiu resetează derularea moștenită a documentului înainte de afișarea conținutului. Parcurgerea mutărilor în același ecran păstrează poziția paginii; Back și Forward nu adaugă o intrare duplicată în istoricul rutelor.
- Problemele, partidele AI, partidele salvate redeschise și Deschiderile consumă aceeași limită de referință. Scorul problemelor sau explicațiile mai lungi nu scad încă o rezervă de înălțime. Ferestrele standard AI și de probleme păstrează tabla și comenzile de 48 px în fereastră; detaliile problemelor se derulează intern. Indiciul AI își rezervă rândul înainte de afișare. În ferestre scunde, tura și profilul împart un rând, cu text accesibil complet și elipsă vizuală la nevoie. Continuarea își păstrează spațiul și când este ascunsă.
- La 740 × 420 pixeli CSS și text 130%, o lecție de deschideri urmează pragul nativ `OpeningLessonLayout`: tabla și explicația stau în coloane alăturate, ambele etichete ale jucătorilor rămân vizibile și numai coloana detaliilor se poate derula. Tabla Web măsoară aproximativ 257 px, lângă pătratul de 258 de unități logice al modelului nativ; Următoarea și Anterioara îi păstrează dreptunghiul. Documentul încape în fereastră. Catalogul lecțiilor rămâne într-o coloană centrată.
- [Proba compactă RO/EN](../docs/testing/README.md#analiza-în-partida-cu-ai)

`ChessWebBoardSizingTest` verifică zece cazuri independente pentru dimensiuni,
bare, ferestre scunde și text mărit. `BoardSizingGovernanceTest` păstrează un
singur proprietar CSS și interzice a doua reducere după înălțime în consumatori.
Browser MCP furnizează comparația randată. [Verificarea dimensiunilor](../docs/testing/README.md#intrarea-în-meniul-web)

## Explicațiile și progresul la actualizare

- **Tactică**, **Antrenament tactic** și **Mutarea intermediară** folosesc aceeași linie `QuestPayoff` ca APK-ul. Redarea arată mutarea, captura, bilanțul material și, când există, lecția sau studiul apărării.
- **Pericol** marchează câmpul verificat și anunță motivul separat. Săgețile schimbă pasul redării fără să schimbe rezolvarea sau punctajul.

- Proba de actualizare pornește de la pachetul public și rezolvă câte o problemă din Tactică și Mutarea intermediară. Lăsați Antrenamentul tactic după prima replică a adversarului, apoi servește candidatul la aceeași adresă.
- Reîncărcarea trebuie să păstreze poziția exactă, cele două rezolvări și cele 20 de puncte. Rezolvarea rămasă trebuie să ducă totalul la 30.
- În componentă, `material-progress-previous.json` conține o salvare produsă de pachetul Pages publicat anterior, cu revizia sursă și pozițiile de control.

## Verificarea studiului

Pentru profilul implicit de **1280 × 720 CSS px**, deschide lecția italiană în EN și RO. Alege o recomandare, schimbă tabul și parcurge o mutare înainte și înapoi. Verifică păstrarea dimensiunii tablei sursă și rândul de taburi de 48 px. După închidere și reload, compară cursorul și geometria lecției, verifică derularea zero și confirmă revenirea focusului pe declanșator la închidere.

Pentru controlul automat în fereastra orizontală, selectează `ChessWebOpeningLandscapePlaywrightE2e` cu `chess.web.bundle`, `chess.web.playwright.browser`, `chess.web.playwright.source` și o cale nouă pentru `chess.web.opening.extent`. Proba verifică ambele limbi la 740 × 420, cu text la 130%.

Testele cu stocare și controale simulate rulează în copia TMP. Pentru proba integrată, transmiteți pachetul TeaVM. Testul parcurge comenzile workerului prin Node.js.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyShellTest,ChessWebQuestStudyTest,ChessWebOpeningStudyTest,ChessWebAnalysisStudyTest' "-Dchess.study.bundle=$site" "-Dchess.extent=$report"
```

Pentru proba vizuală folosiți browserul MCP la 360 × 640 CSS px cu text la 130%, apoi la 1280 × 900 CSS px cu text la 100%. Reperul nativ compact este APK-ul 0.15.2 la 720 × 1280, 320 dpi și font 1,3×. Consemnați dimensiunea ferestrei utile și păstrați aceeași poziție și limbă în capturile pereche.

| Flux | Verificare în browser MCP |
|---|---|
| Probleme | Rezolvați câte o problemă din Mat în 1, 2 și 3. Verificați cele două trepte ale indiciului, reluarea după o apărare și punctele după reîncărcare. Măsurați tabla înainte și după deschiderea meniului și verificați revenirea focusului cu Escape. |
| Deschideri | Deschideți lecția italiană. Verificați poziția tablei înainte și după indiciu, încadrarea barei și accesul la comenzi pe compact, desktop și fereastră orizontală scundă. |
| Tablă de analiză | Jucați o linie suficient de lungă pentru derulare. Selectați un pas din istoric, verificați bara, poziția și rândul selectat, apoi deschideți Analiza partidei și reveniți. |

Testați și schimbarea adresei între cele trei destinații Studiu, apoi comenzile Înapoi și Înainte din browser. Publicatorul `ChessWebStudyPublication` atașează imaginile în Extent și verifică profilul, amprenta originalului și originea cadrelor Android. Capturile native din alte ediții sau profiluri servesc ca repere și păstrează verdictul vizual integral deschis.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyPublication' "-Dchess.web.study.browser=$browserReceipts" "-Dchess.web.study.native=$nativeReferences" "-Dchess.web.study.source=$sourceCommit" "-Dchess.web.study.extent=$report"
```

[Matricea de paritate](parity.md#contracte-și-probe) · [Dovezile edițiilor publicate](../release/README.md)
