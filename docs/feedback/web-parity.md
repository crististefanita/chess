# Web · Paritate cu APK-ul Chess Lab

## Pe scurt

Registrul urmărește diferențele rămase între APK și Web.
[Motor și adaptoare](../../web/README.md#motor-comun-și-adaptoare-de-platformă) ·
[Matricea APK–Web](../../web/parity.md)

## Afișarea analizei în Deschideri

**P2 · Acceptare randată.** Ambele adaptoare din surse prezintă prima recomandare împreună cu scorul măsurat și reutilizează rezultatul curent la ascunderea/reafișarea AI. Componentele Web simulate acoperă o singură cerere, parcurgerea variantelor, indiciile lecției, erorile și rezultatele expirate; compilarea Android și buildul TeaVM complet trec. Dovada rămasă este o vedere compactă prin MCP și următorul sanity al deschiderilor pe APK semnat: scor, bară și prima linie împreună, același bec și tabla fixă la schimbarea variantei. Acceptarea randată pereche încă lipsește. [Comportamentul deschiderilor](../board/openings.md)

**P2 · Acceptare MultiPV randată pe versiunea curentă.** Corecția adâncimii complete și a rădăcinilor distincte este livrată, nu în așteptarea publicării. Ediția 0.18.0 păstrează contractele Web compilate; runtime-ul publicat cu octeți verificați este identificat de [responsabilul Lite](../../release/0.18.0/reports/README.md). [Observația MCP anterioară](https://github.com/crististefanita/chess/blob/c2be15f62c0132ff4b946b44a8b16a6c428db1fd/release/0.17.1/reports/web-mcp-observation.json) dovedește trei taburi din poziția inițială pe runtime-ul ei, nu contextul ulterior exact `1.e4 c5`. Rămâne deschisă numai captura compactă RO/EN a alegerii variantei, cu identitatea runtime-ului curent servit. Nu redeschideți defectul de agregare implementat.

## Ce preluăm din J4

Card Table Browser 0.2.0 și JAR-ul său de teste oferă contracte pentru
masa de cărți. O extracție J4/Chess are sens pentru un utilitar independent
de joc, dacă proba identifică un consumator în fiecare proiect, un API
stabil și codul duplicat care poate fi eliminat. Candidații sunt
transportul cu revizii și colectarea dovezilor din browser.
[Pachetele Card Table Browser 0.2.0](https://github.com/crististefanita/atf_j4/tree/3d2b7b11eedd6aadd48a82fd7858ef195e21f12e/atf-ui-browser/lib)

## WEB-01 · Motor și contract de aplicație

**P1 · Responsabil Chess.** `ChessActivity` încă deține meniurile, istoricul, salvarea și replicile întârziate; `WebChessGame` consumă deja `ChessGameSession`. Extrage deciziile comune de reluare, anulare și rezultat întârziat din `ChessActivity` și `AnalysisActivity` într-un responsabil testat JVM, păstrând navigarea și politica persistenței. [Motor și proiecție](../testing/README.md#motor-și-proiecție)

**Verificări de închidere**

- Pe JVM și în worker, folosiți același caz cu ceas și stocare simulate.
  Verificați poziția, revizia, acțiunile permise și respingerea replicilor expirate.
- În sanity-ul nativ, verificați o singură reluare și ordinea afișată.
- Pe mobil, măsurați separat pornirea la rece și timpul workerului până la prima
  semimutare de analiză, cu același buget. Verificați anularea și schimbarea slotului în timpul calculului.

<details>
<summary><strong>Anunțuri și focus la cititorul de ecran</strong></summary>

**Game Review · Web.** NVDA 2026.3.1 a reprodus în RO dublarea poziției și a scorului în ediția anterioară. Graficul folosește acum o singură valoare accesibilă, cu poziție și scor. Componenta acoperă actualizările repetate, iar Extent respinge o recepție Web cu descrierea duplicată. Confirmați vorbirea pe build-ul corectat în RO și EN. Păstrați focusul pe grafic între două semimutări cu scoruri diferite și verificați revenirea la declanșator după **De ce?**. [Cititorul de ecran](../../web/README.md#cititorul-de-ecran-în-analiza-partidei)

</details>

## WEB-02 · Adaptoare și afișaj comun

**P2 · Folosirea mai bună a lățimii peisaj compacte.** La 740 × 420 dp și
font 1.3, sursa și redarea matului măsoară ambele 285 pixeli nativi la
320 dpi (142,5 dp). Navigarea încape fără derularea paginii, dar stiva
verticală lasă multă lățime nefolosită. Explorați o așezare peisaj comună,
cu explicația lângă tablă, păstrând dimensiunea sursă/redare și comenzile
de 48 dp. Cereți dreptunghiuri în componente RO/EN și capturi native înainte
de schimbarea contractului actual fără salturi.
[Controalele explicației](../../atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java)

**P2 · Pregătirea accesibilității native compacte.** Proba compactă veche se oprește la comanda Game Review vizibilă, deoarece instantaneul nodului de accesibilitate o raportează indisponibilă. Păstrați observația eșuată; actualizați și verificați nodul real înaintea apăsării, fără creșterea timeout-ului. Păstrați verificările Game Review cu text mărit și rotația RO/EN drept controale de regresie separate. Acestea nu închid eșecul helperului vechi.

[Politica comună, comenzile și verificările randate](../testing/README.md#antet-și-navigare-comune) dețin contractul implementat al antetului și navigării; păstrați aici doar criteriile de geometrie, lifecycle și intrare încă neîndeplinite.

## WEB-03 · Componente și E2E pe contractul comun

**Limita distribuției.** Chess consumă perechile JAR/POM publicate J0 Reporting și Test Kit. `atf-ui` și `atf-debug-ui` din J1 sunt module sursă; copierea unui JAR necalificat în Chess ar ascunde proveniența. Dacă după această probă locală este nevoie de un adaptor browser reutilizabil, cerem proprietarului J1 un pachet binar versionat și acceptare la consumator; un contract neutru Reporting defect se raportează separat proprietarului J0, cu raportul eșuat și coordonata exactă.

**P2 · Dovezi pereche ale adaptoarelor.** Antetul comun și cursorul unic au deja cazuri comune de componentă. Lipsește o recepție randată reutilizabilă pentru aceeași poziție sursă, variantă, cursor și secvență Înapoi pe APK și Web. Motorul Web mai vechi păstrat nu trebuie prezentat ca paritate cu un motor nativ mai nou.

**P2 · Locurile și capturile randate.** Identitatea comună a adversarului,
proiecția capturilor, desenatorul Web și rândurile fixe trec verificările JVM,
DOM simulat și worker împachetat, inclusiv istoric, întoarcere și reluare.
Secvența legală a capturilor la semimutările 13–16 se află în
`match-capture-rows.json`; contractele și numele testelor sunt în
[ghidul partidei cu AI](../../web/README.md#partida-cu-ai) și
[strategia de testare](../testing/README.md#analiza-în-partida-cu-ai).
[Cererea de publicare](../../web/publication.request) identifică pachetul
calificat; identitatea octeților și aserțiunile componentelor nu dovedesc paritatea vizuală.

**Tablă de analiză și liste.** Tabla de studiu proiectează acum
aceleași rânduri de capturi ca partida cu AI, la semimutarea selectată, în ambele
adaptoare. Cele două meniuri de câte zece intrări folosesc contractul comun
`MatchStore` și `MatchListEntry`; componentele trec prin a unsprezecea partidă
activă și a unsprezecea încheiere după serializare. Recepția randată pereche
APK/Web rămâne deschisă pentru încadrarea rândurilor compacte și largi, inclusiv
istoricul și orientarea studiului. Redarea unui indiciu separat pe Web ascunde
intenționat capturile studiului, ca să nu le atribuie altei poziții.

Închideți doar cu capturi pereche din APK-ul calificat și pachetul Web servit,
la text 130% în fereastră compactă și într-o fereastră largă. Verificați fiecare
nume, nivel, piesă capturată, margine a tablei și meniu, fără decupare sau
derularea paginii. Legați ambele capturi de identitățile sursei și artefactului.
Tentativa MCP anterioară a eșuat înainte de deschiderea filei, deci recepția
randată rămâne deschisă.

- Folosiți cazurile de istoric al deschiderii și analiză a matului din [contractul comun de testare](../testing/README.md#antet-și-navigare-comune).
- Păstrați separat pentru fiecare adaptor identitățile surselor/artefactelor, profilul RO/EN, starea așteptată și întoarcerea observată. Workerul și geometria nu înlocuiesc randarea nativă sau MCP lipsă.
- Închideți numai când recepțiile pereche arată aceeași linie și stare restaurată, inclusiv după reload/restart, pe APK-ul calificat și bundle-ul Web servit.

## WEB-04 · Calificare și publicare

**P2 · Continuitatea upgrade-ului Web.** Commitul publicat, cataloagele și octeții APK/Web au deja recepții de livrare identificate. Păstrează doar fluxul de upgrade încă neverificat de mai jos: biblioteca partidelor, analiza arhivată și semimutarea reluată după reload și într-un tab deja deschis. [Criteriul de actualizare](../testing/README.md#actualizarea-pachetului-web)

**Criteriu de închidere.** Porniți proba din **Joacă în browser**, sub
APK în README, și confirmați manifestul pachetului servit. Verificați
la upgrade biblioteca de partide, o analiză arhivată și semimutarea de
reluare, inclusiv după reîncărcare și într-o filă deja deschisă.
[Upgrade Web](../../web/README.md#explicațiile-și-progresul-la-actualizare) ·
[Procesul de release](../release/README.md#calificare-și-publicare)

## WEB-05 · Meniuri și opțiuni ancorate

**P2 · Focus, text mărit și contexte rămase.** Tabla de analiză compactă publicată are un meniu ancorat observat și o tablă neschimbată, fără derularea documentului. Aceasta nu încheie matricea RO/EN la 130% pentru Puzzles, Game Review și De ce.

Verificați ultima opțiune, închiderea prin tastatură, revenirea focusului și sursa/cursorul păstrate în aceste contexte, la dimensiuni compacte și desktop. Păstrați recepția driverului și capturile pentru fiecare profil lipsă; verdictul componentelor nu implică paritate randată completă. [Contractul meniului](../../web/README.md#meniul-principal-și-piesele)

## WEB-06 · Culorile, acțiunea de final și reutilizarea analizei

**Componentele trec; calificarea randată pereche rămâne deschisă.** Web atribuie fiecărei mutări grupul de culori din APK și arată acțiunea localizată **📊 Analiza partidei** la poziția finală. La redeschiderea unei semimutări deja analizate în aceeași partidă neschimbată se reutilizează doar analiza completă, cu dovadă. Cache-ul păstrează obiectul poziției sursă pentru identitatea liniei jucabile, resetează cursorul becului la reutilizare, reține cel mult 64 de poziții și se golește la schimbarea identificatorului partidei. Analiza incompletă și lucrul altei partide nu sunt reutilizate. Cache-ul există doar în proces; după reload poate fi necesar un nou calcul. `MatchAnalysisCacheComponentTest` și `ChessWebReviewPresentationTest` califică acum contractele cache-ului și prezentării prin aserțiuni de componentă și Extent; `NavigationGovernanceTest` verifică folosirea aceluiași contract în adaptoarele Android și Web.

Identitatea portabilă a workerului și porțile TeaVM/paritate aparțin [ghidului buildului Web](../../web/README.md#build-și-verificare). Cache-ul și prezentarea au încă nevoie de recepții vizuale APK/Web pereche pentru un rezultat terminat în RO/EN și reluarea istoricului; codul comun și paritatea workerului nu demonstrează singure paritatea vizuală.

- Poarta de componentă acoperă fiecare grup de clasificare, etichetele textuale, vizibilitatea doar la final, blocajele din timpul analizei, accesarea aceleiași perechi identificator/semimutare, redarea liniei cu obiectul de poziție exact, resetarea becului, evacuarea LRU la 64 de poziții, invalidarea la schimbarea partidei și respingerea lucrului incomplet.
- Închideți doar cu recepții pereche APK/Web pentru rezultatul final și lista colorată în RO/EN, plus o secvență observată Înapoi/Înainte care arată revenirea imediată la o semimutare AI memorată, fără o căutare nouă. Sursa comună singură nu dovedește paritatea randată.

Cache-ul de indicii din proces este separat de jurnalul persistent al analizei pe mutare. Contractele componentelor sunt în [ghidul deschiderilor](../board/openings.md#referințe-măsurate-pentru-deschideri), [ghidul analizei](../board/game-review.md#lucru-persistent-pe-fiecare-mutare) și [matricea de testare](../testing/README.md#componente-pentru-reutilizarea-analizei). Lucrul Stockfish durabil Android trece componentele și un sanity API 28 în două procese la font 1.3, inclusiv agregare fără căutări și geometrie stabilă Înapoi/Înainte. Scrierile refuzate sunt verificate în componente. [Sursă și limite](../testing/android/apk-review.md#observația-curentă). Mai rămân referința de deschidere după reload, eroarea de stocare Web și randarea pereche APK semnat/Web în ambele limbi. Sanity-ul nu este o livrare semnată nouă.

## Etichetele surselor în redarea memorată

**P2 · Proveniența explicită a estimării.** Scorul și PV-urile deschiderii memorate sunt măsurători Stockfish 19. HintPreview afișează și o estimare statică nativă între prima și ultima tablă; această valoare nu este delta prefixului consemnată de Stockfish. [Harta surselor](../board/analysis-sources.md) deține acum distincția. Etichetele redării trebuie să identifice estimarea statică nativă și producătorul referinței, fără confundarea perspectivelor. Închideți cu negative de componentă pentru surse inversate și etichete observate pereche.

Captura anterioară Browser MCP a arătat cele trei selectoare de indiciu pe două rânduri în fereastra compactă. Redarea limitează acum la un singur rând doar aceste selectoare: controale egale, etichete pe o linie și înălțimea existentă de 48 px. Contractul de componentă verifică lățimile sursă 288, 344, 468 și 592 px; celelalte colecții de linii își păstrează împachetarea. Confirmarea în pixeli prin Browser MCP rămâne deschisă; la fel recepția APK pereche și etichetele RO/EN la text mărit.

## Chenarul redării raportat la sursă

**P2 · Confirmare randată.** Limita fixă a dialogurilor informative nu mai guvernează redarea recomandării: aceasta preia tabla sursă, adaugă spațiere limitată și păstrează dimensiunea între taburi și săgeți. Cele 25 de cazuri ale controlerului trec, inclusiv patru lățimi sursă controlate pe limbă și izolarea de dialogurile explicative. [Contractul de layout](../board/openings.md#dimensiunea-ferestrei-de-redare)

Noul chenar mai cere dovezi actuale în pixeli pe fereastra implicită și 360×740: dreptunghiurile sursă/redare, limitarea la viewport, vizibilitatea etichetelor și întoarcerea la lecția neschimbată. Tentativa Browser MCP consemnată a expirat înainte de o captură utilizabilă. Capturile precedente califică vechiul chenar cu trei taburi, nu această geometrie schimbată.
