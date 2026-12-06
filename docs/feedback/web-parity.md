# Web · Paritate cu APK-ul Chess Lab

## Pe scurt

Registrul urmărește diferențele rămase între APK și Web.
[Motor și adaptoare](../../web/README.md#motor-comun-și-adaptoare-de-platformă) ·
[Matricea APK–Web](../../web/parity.md)

## Afișarea analizei în Deschideri

**P2 · Acceptare randată.** Ambele adaptoare din surse prezintă prima recomandare împreună cu scorul măsurat și reutilizează rezultatul curent la ascunderea/reafișarea AI. Componentele Web simulate acoperă o singură cerere, parcurgerea variantelor, indiciile lecției, erorile și rezultatele expirate; compilarea Android și buildul TeaVM complet trec. Dovada rămasă este o vedere compactă prin MCP și următorul sanity al deschiderilor pe APK semnat: scor, bară și prima linie împreună, același bec și tabla fixă la schimbarea variantei. Acceptarea randată pereche încă lipsește. [Comportamentul deschiderilor](../board/openings.md)

**P2 · Acceptare MultiPV randată pe versiunea curentă.** Corecția adâncimii complete și a rădăcinilor distincte este livrată, nu în așteptarea publicării. Ediția 0.18.0 păstrează contractele Web compilate; runtime-ul publicat cu octeți verificați este identificat de [responsabilul Lite](../../release/0.18.0/reports/README.md). [Observația MCP anterioară](https://github.com/crististefanita/chess/blob/c2be15f62c0132ff4b946b44a8b16a6c428db1fd/release/0.17.1/reports/web-mcp-observation.json) dovedește trei taburi din poziția inițială pe runtime-ul ei, nu contextul ulterior exact `1.e4 c5`. Rămâne deschisă numai captura compactă RO/EN a alegerii variantei, cu identitatea runtime-ului curent servit. Nu redeschideți defectul de agregare implementat.

## Transport Web și dovezi

Transportul bazat pe revizii și colectarea dovezilor din browser aparțin contractului Web Chess. Calificați schimbările în componentele responsabile cu revizia cererii și dovada originală din raport. Raportați la ATF J0 o lacună reutilizabilă cu proba eșuată și coordonata exactă a bibliotecii. [Testarea Chess](../testing/README.md)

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

**Limita distribuției.** Chess consumă perechile JAR/POM publicate de ATF J0 pentru Reporting și Test Kit. La raportarea unei probleme Reporting comune, transmiteți ownerului coordonata bibliotecii și raportul original al componentei care a eșuat.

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

**P1 · Recuperarea arhivei Android pe API 26–33.** Lintul offline semnalează trei apeluri `Stream.toList()` în `MatchStore.archiveOrder()` la minSdk 26. Folosește o operație compatibilă și păstrează ordinea arhivei și comportamentul la reîncercare. Cere componentele MatchStore și `lintRelease` înainte de a califica următorul APK semnat. [Testele recuperării arhivei](../../atf-tests/src/test/java/ro/atf/chess/MatchStoreRecoveryTest.java)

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

**P2 · Analiză de partidă pe ambele platforme.** Capturați acțiunea rezultatului final, clasele de mutări și revenirea cu săgețile la un semipas deja analizat, pe APK și Web servite din aceeași sursă, în RO și EN. Verificați că poziția memorată reapare fără o cerere nouă și păstrează selecția. [Teste de reutilizare](../testing/README.md#componente-pentru-reutilizarea-analizei) · [Jurnalul analizei](../board/game-review.md#lucru-persistent-pe-fiecare-mutare)

**P2 · Reîncărcarea unei referințe de deschidere memorate.** Verificați prima poziție afișată, proveniența referinței și cursorul după reîncărcare. Exercitați stocarea indisponibilă în componentele offline de studiu și analiză și păstrați diagnosticul original. [Verificare funcțională](../testing/README.md#acoperire-pe-flux-funcțional)

## Etichetele surselor în redarea memorată

**P2 · Proveniență randată pe Android.** APK-ul de distribuție semnat conține resursele EN/RO pentru sumarul și scorul Stockfish. Verificarea vizuală nativă rămâne parcată până la o rulare autorizată pe emulator. Proba Web compactă a observat eticheta Stockfish 19 Lite live și tabla fixă în ambele limbi. Referința memorată și estimarea locală rămân acoperite de [componenta auditată Deschideri](../../atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java). [Sursele scorurilor](../board/analysis-sources.md)

**P2 · Controalele redării compacte.** La 360 × 740, dialogul Web curent afișează trei opțiuni pe un rând și păstrează tabla fixă după schimbarea variantei și pasul următor. Zonele de apăsare măsoară 44 CSS px față de contractul de 48 px. O acțiune goală ocupă spațiu sub tablă când comparația nu are un salt util. Verifică țintele de 48 px și elimină acțiunea goală, păstrând lățimea sursei, numele accesibile și tabla fixă.

## Chenarul redării raportat la sursă

**P2 · Confirmare randată.** Limita fixă a dialogurilor informative nu mai guvernează redarea recomandării: aceasta preia tabla sursă, adaugă spațiere limitată și păstrează dimensiunea între taburi și săgeți. Cele 25 de cazuri ale controlerului trec, inclusiv patru lățimi sursă controlate pe limbă și izolarea de dialogurile explicative. [Contractul de layout](../board/openings.md#dimensiunea-ferestrei-de-redare)

La 360 × 740 eticheta sursei a rămas vizibilă, iar tabla a rămas pătrată și fixă după schimbarea variantei și pasul următor, în EN și RO. Fereastra implicită și comparația dreptunghiurilor între sursă și redare rămân deschise. Înregistrează limitarea la fereastră și poziția lecției după închidere.
