# Web · Paritate cu APK-ul Chess Lab

## Pe scurt

Registrul urmărește diferențele rămase între APK și Web.
[Motor și adaptoare](../../web/README.md#motor-comun-și-adaptoare-de-platformă) ·
[Matricea APK–Web](../../web/parity.md)

| Caz deschis | Dovadă necesară |
| --- | --- |
| [Deschideri și MultiPV](#afișarea-analizei-în-deschideri) | Vedere compactă pe runtime-ul identificat și sanity pe APK semnat. |
| [Voce NVDA și focus](#web-01--motor-și-contract-de-aplicație) | Vorbire observată în RO/EN și revenire după **De ce?**. |
| [Capturi, cursor și meniu](#web-03--componente-și-e2e-pe-contractul-comun) | Capturi pereche cu aceeași sursă, variante și stare. |
| [Upgrade Web](#web-04--calificare-și-publicare) | Biblioteca, analiza și cursorul păstrate după reload și într-un tab existent. |
| [Focus în meniuri](#web-05--meniuri-și-opțiuni-ancorate) · [Reluare analiză](#web-06--culorile-acțiunea-de-final-și-reutilizarea-analizei) | Recepții pe profilele lipsă și selectarea aceleiași poziții memorate. |

## Afișarea analizei în Deschideri

- **P2 · Acceptare randată.** Ambele adaptoare din surse prezintă prima recomandare împreună cu scorul măsurat și reutilizează rezultatul curent la ascunderea/reafișarea AI. Componentele Web simulate acoperă o singură cerere, parcurgerea variantelor, indiciile lecției, erorile și rezultatele expirate; compilarea Android și buildul TeaVM complet trec.
- Dovada rămasă este o vedere compactă prin MCP și următorul sanity al deschiderilor pe APK semnat: scor, bară și prima linie împreună, același bec și tabla fixă la schimbarea variantei.
- Acceptarea randată pereche încă lipsește.
- [Comportamentul deschiderilor](../board/openings.md)

- **P2 · Acceptare MultiPV randată pe versiunea curentă.** Corecția adâncimii complete și a rădăcinilor distincte este livrată, nu în așteptarea publicării.
- Ediția 0.18.0 păstrează contractele Web compilate; runtime-ul publicat cu octeți verificați este identificat de [responsabilul Lite](https://github.com/crististefanita/chess/blob/c83becefe66fb81f0841cd1edf3f96f44ed67959/release/0.18.0/reports/README.md).
- [Observația MCP anterioară](https://github.com/crististefanita/chess/blob/c2be15f62c0132ff4b946b44a8b16a6c428db1fd/release/0.17.1/reports/web-mcp-observation.json) dovedește trei taburi din poziția inițială pe runtime-ul ei, nu contextul ulterior exact `1.e4 c5`.
- Rămâne deschisă numai captura compactă RO/EN a alegerii variantei, cu identitatea runtime-ului curent servit.
- Nu redeschideți defectul de agregare implementat.

## Transport Web și dovezi

- Transportul bazat pe revizii și colectarea dovezilor din browser aparțin contractului Web Chess.
- Calificați schimbările în componentele responsabile cu revizia cererii și dovada originală din raport.
- Raportați la ATF J0 o lacună reutilizabilă cu proba eșuată și coordonata exactă a bibliotecii.
- [Testarea Chess](../testing/README.md)

**Ce dovedește recepția de paritate?**

Începeți din aceeași poziție și identificați sursa, artefactul și profilul fiecărei platforme.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Admiterea recepției
    accDescr: Începeți din aceeași poziție și identificați sursa, artefactul și profilul fiecărei platforme.
    Shared["Caz comun"] -->|identifică| Build["APK și pachet Web"]
    Build -->|observă| Pair{"Capturi pereche?"}
    Pair -->|admite| Evidence["Verdict randat"]
    Pair -->|păstrează| Open["Caz deschis"]
```

<details>
<summary><strong>Legendă — admiterea recepției</strong></summary>

- Contractul componentei documentează starea și revizia. Randarea arată efectul pe adaptor.
- Dovada de captură trebuie să folosească perechea calificată și să păstreze profilul.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Matricea APK–Web](../../web/parity.md)
- [Contractul antetului și al navigării](../testing/README.md#antet-și-navigare-comune)

</details>

## WEB-01 · Motor și contract de aplicație

- **P1 · Responsabil Chess.** `ChessActivity` încă deține meniurile, istoricul, salvarea și replicile întârziate; `WebChessGame` consumă deja `ChessGameSession`.
- Extrage deciziile comune de reluare, anulare și rezultat întârziat din `ChessActivity` și `AnalysisActivity` într-un responsabil testat JVM, păstrând navigarea și politica persistenței.
- [Motor și proiecție](../testing/README.md#motor-și-proiecție)

**Verificări de închidere**

- Pe JVM și în worker, folosiți același caz cu ceas și stocare simulate.
  Verificați poziția, revizia, acțiunile permise și respingerea replicilor expirate.
- În sanity-ul nativ, verificați o singură reluare și ordinea afișată.
- Pe mobil, măsurați separat pornirea la rece și timpul workerului până la prima
  semimutare de analiză, cu același buget. Verificați anularea și schimbarea slotului în timpul calculului.

<details>
<summary><strong>Anunțuri și focus la cititorul de ecran</strong></summary>

- **Game Review · Web.** NVDA 2026.3.1 a reprodus în RO dublarea poziției și a scorului în ediția anterioară. Graficul folosește acum o singură valoare accesibilă, cu poziție și scor.
- Componenta acoperă actualizările repetate, iar Extent respinge o recepție Web cu descrierea duplicată. Confirmați vorbirea pe build-ul corectat în RO și EN. Păstrați focusul pe grafic între două semimutări cu scoruri diferite și verificați revenirea la declanșator după **De ce?**.
- [Cititorul de ecran](../../web/README.md#cititorul-de-ecran-în-analiza-partidei)

</details>

## WEB-02 · Adaptoare și afișaj comun

- **P2 · Folosirea mai bună a lățimii peisaj compacte.** La 740 × 420 dp și font 1.3, sursa și redarea matului măsoară ambele 285 pixeli nativi la 320 dpi (142,5 dp).
- Navigarea încape fără derularea paginii, dar stiva verticală lasă multă lățime nefolosită. Explorați o așezare peisaj comună, cu explicația lângă tablă, păstrând dimensiunea sursă/redare și comenzile de 48 dp.
- Cereți dreptunghiuri în componente RO/EN și capturi native înainte de schimbarea contractului actual fără salturi.
- [Controalele explicației](../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleExplainLayoutTest.java)

- **P2 · Pregătirea accesibilității native compacte.** Proba compactă veche se oprește la comanda Game Review vizibilă, deoarece instantaneul nodului de accesibilitate o raportează indisponibilă. Păstrați observația eșuată; actualizați și verificați nodul real înaintea apăsării, fără creșterea timeout-ului.
- Păstrați verificările Game Review cu text mărit și rotația RO/EN drept controale de regresie separate.
- Acestea nu închid eșecul helperului vechi.

- [Politica comună, comenzile și verificările randate](../testing/README.md#antet-și-navigare-comune) dețin contractul implementat al antetului și navigării; păstrați aici doar criteriile de geometrie, lifecycle și intrare încă neîndeplinite.

## WEB-03 · Componente și E2E pe contractul comun

- **Limita distribuției.** Chess consumă perechile JAR/POM publicate de ATF J0 pentru Reporting și Test Kit.
- La raportarea unei probleme Reporting comune, transmiteți ownerului coordonata bibliotecii și raportul original al componentei care a eșuat.

- **P2 · Dovezi pereche ale adaptoarelor.** Antetul comun și cursorul unic au deja cazuri comune de componentă. Lipsește o recepție randată reutilizabilă pentru aceeași poziție sursă, variantă, cursor și secvență Înapoi pe APK și Web.
- Motorul Web mai vechi păstrat nu trebuie prezentat ca paritate cu un motor nativ mai nou.

- **P2 · Locurile și capturile randate.** Identitatea comună a adversarului, proiecția capturilor, desenatorul Web și rândurile fixe trec verificările JVM, DOM simulat și worker împachetat, inclusiv istoric, întoarcere și reluare.
- Secvența legală a capturilor la semimutările 13–16 se află în `match-capture-rows.json`; contractele și numele testelor sunt în [ghidul partidei cu AI](../../web/README.md#partida-cu-ai) și [strategia de testare](../testing/README.md#analiza-în-partida-cu-ai).
- [Cererea de publicare](../../web/publication.request) identifică pachetul calificat; identitatea octeților și aserțiunile componentelor nu dovedesc paritatea vizuală.

- **Tablă de analiză și liste.** Tabla de studiu proiectează acum aceleași rânduri de capturi ca partida cu AI, la semimutarea selectată, în ambele adaptoare.
- Cele două meniuri de câte zece intrări folosesc contractul comun `MatchStore` și `MatchListEntry`; componentele trec prin a unsprezecea partidă activă și a unsprezecea încheiere după serializare.
- Recepția randată pereche APK/Web rămâne deschisă pentru încadrarea rândurilor compacte și largi, inclusiv istoricul și orientarea studiului.
- Redarea unui indiciu separat pe Web ascunde intenționat capturile studiului, ca să nu le atribuie altei poziții.

- Închideți doar cu capturi pereche din APK-ul calificat și pachetul Web servit, la text 130% în fereastră compactă și într-o fereastră largă. Verificați fiecare nume, nivel, piesă capturată, margine a tablei și meniu, fără decupare sau derularea paginii.
- Legați ambele capturi de identitățile sursei și artefactului.
- Tentativa MCP anterioară a eșuat înainte de deschiderea filei, deci recepția randată rămâne deschisă.

- Folosiți cazurile de istoric al deschiderii și analiză a matului din [contractul comun de testare](../testing/README.md#antet-și-navigare-comune).
- Păstrați separat pentru fiecare adaptor identitățile surselor/artefactelor, profilul RO/EN, starea așteptată și întoarcerea observată. Workerul și geometria nu înlocuiesc randarea nativă sau MCP lipsă.
- Închideți numai când recepțiile pereche arată aceeași linie și stare restaurată, inclusiv după reload/restart, pe APK-ul calificat și bundle-ul Web servit.

## WEB-04 · Calificare și publicare

- **P2 · Continuitatea upgrade-ului Web.** Commitul publicat, cataloagele și octeții APK/Web au deja recepții de livrare identificate.
- Păstrează doar fluxul de upgrade încă neverificat de mai jos: biblioteca partidelor, analiza arhivată și semimutarea reluată după reload și într-un tab deja deschis.
- [Criteriul de actualizare](../testing/README.md#actualizarea-pachetului-web)

- **Criteriu de închidere.** Porniți proba din **Joacă în browser**, sub APK în README, și confirmați manifestul pachetului servit.
- Verificați la upgrade biblioteca de partide, o analiză arhivată și semimutarea de reluare, inclusiv după reîncărcare și într-o filă deja deschisă. [Upgrade Web](../../web/README.md#explicațiile-și-progresul-la-actualizare) · [Procesul de release](../release/README.md#calificare-și-publicare)

## WEB-05 · Meniuri și opțiuni ancorate

- **P2 · Focus, text mărit și contexte rămase.** Tabla de analiză compactă publicată are un meniu ancorat observat și o tablă neschimbată, fără derularea documentului.
- Aceasta nu încheie matricea RO/EN la 130% pentru Puzzles, Game Review și De ce.

- Verificați ultima opțiune, închiderea prin tastatură, revenirea focusului și sursa/cursorul păstrate în aceste contexte, la dimensiuni compacte și desktop.
- Păstrați recepția driverului și capturile pentru fiecare profil lipsă; verdictul componentelor nu implică paritate randată completă. [Contractul meniului](../../web/README.md#meniul-principal-și-piesele)

## WEB-06 · Culorile, acțiunea de final și reutilizarea analizei

- **P2 · Analiză de partidă pe ambele platforme.** Capturați acțiunea rezultatului final, clasele de mutări și revenirea cu săgețile la un semipas deja analizat, pe APK și Web servite din aceeași sursă, în RO și EN. Verificați că poziția memorată reapare fără o cerere nouă și păstrează selecția.
- [Teste de reutilizare](../testing/README.md#componente-pentru-reutilizarea-analizei) · [Jurnalul analizei](../board/game-review.md#lucru-persistent-pe-fiecare-mutare)

- **P2 · Reîncărcarea unei referințe de deschidere memorate.** Verificați prima poziție afișată, proveniența referinței și cursorul după reîncărcare.
- Exercitați stocarea indisponibilă în componentele offline de studiu și analiză și păstrați diagnosticul original.
- [Verificare funcțională](../testing/README.md#acoperire-pe-flux-funcțional)

## Etichetele surselor în redarea memorată

- **P2 · Proveniență randată pe Android.** APK-ul de distribuție semnat conține resursele EN/RO pentru sumarul și scorul Stockfish.
- Verificarea vizuală nativă rămâne parcată până la o rulare autorizată pe emulator.
- Proba Web compactă a observat eticheta Stockfish 19 Lite live și tabla fixă în ambele limbi.
- Referința memorată și estimarea locală rămân acoperite de [componenta auditată Deschideri](../../atf-tests/src/test/java/ro/atf/chess/web/study/ChessWebOpeningStudyTest.java).
- [Sursele scorurilor](../board/analysis-sources.md)