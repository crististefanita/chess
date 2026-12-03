# Strategia de testare

## Pe scurt

| Schimbare | Începeți aici |
|---|---|
| Stare de domeniu sau contract de adapter | [Alegeți nivelul](#alegerea-nivelului) · [Suite JVM](#suite-jvm) |
| Forța Native Hard | [Pași ordonați](hard-progress.md) · [Feedback curent](../feedback/hard.md) · [Transfer independent și Elo](hard-ab-elo.md) |
| Raportare sau modificarea testelor | [Extent](#raportare-extent) · [Reper revizuit](#schimbarea-testelor-față-de-o-bază-git) |
| Documentație | [Politică și gărzi](../governance/README.md) · [Ciclu](documentation-lifecycle.md) |
| Distribuție | [Responsabilul release-ului](../release/README.md#calificare-și-publicare) |


Alegeți cel mai mic nivel de testare care poate observa schimbarea. Construiți dintr-o copie a sursei în TMP.

- [Dovezile UI obligatorii la promovare](ui-promotion.md) leagă diff-ul efectiv revizuit de recepțiile compacte native/browser. `UiPromotionGateTest` acoperă offline respingerile și un diff valid fără UI; randarea efectivă rămâne o observație separată de platformă.

<details>
<summary>Native Hard și Lite — protocoalele măsurării</summary>

- [Statusul Native Hard](hard-status.md) separă matele cu toate apărările, conversia materială și instantaneul Elo pereche.
- [Native A/B și Elo](hard-ab-elo.md) guvernează viteza/forța, observațiile profesorului, transferul și ratingul; algoritmul, bugetul și timpul sunt experimente separate.
- [Frontiera în șah](native-forcing-frontier.md) separă cheia corectă de PV neînchis, cu dovadă Stockfish portabilă și negative.
- [Diagnosticul celor patru profiluri](four-profile-calibration.md) adaugă Lite, catalogul curent, continuări tehnice și obiective nerezolvate. [Reperul mai mare al celor trei profiluri](current-profile-calibration.md) păstrează 300 de jocuri și incertitudinea sa.
- [Fiabilitatea și calibrarea adversarului Lite](lite-opponent.md) separă decizia fără scor de coaching exact, reproduce opririle și verifică pilot/final în maximum 100 jocuri.
- [Recalibrarea separată a ancorei](four-profile-calibration.md#recalibrarea-separată-a-ancorei) măsoară Basic cu o ancoră mai slabă și reduce cenzurarea Lite prin pilot separat, lot final fixat, componente negative și replay brut. Pilotul și finalul împart plafonul de 100 partide.
- [Studiul celor șase copii](hard-continuation-copies.md) separă bugetul, orizontul și reutilizarea; câștigul, regresia și referința invalidă au porți distincte.
- [Cache pe decizie](hard-cache-reuse.md) separă corectitudinea, nodurile, CPU și meciul corectat; importul nu este apel Native nou.
- [Curarea training-060](training-060-curation.md) păstrează sursa/progresul și verifică promovările prin dovadă brută portabilă și componente negative.

</details>

- [Suite JVM](#suite-jvm) verifică regulile, adaptoarele și guvernanța fără emulator.
- [Sanity Android](#sanity-android) și [paritate Web](#paritatea-web-a-motorului) verifică randarea, lifecycle și accesibilitatea reală.
- [Dovezile Extent](#raportare-extent) leagă aserțiunile de rulare. [Calificarea](../release/README.md#calificare-și-publicare) guvernează promovarea.

- [Calificarea Stockfish](../../web/stockfish.md#verificare) separă componente, transport gazdă, WASM și APK real. ChessWebStockfishTransportTest importă aserțiunile originale Node și respinge recepțiile străine/goale. Validarea comună nu declară Android trecut. Native Hard rămâne independent.

<details>
<summary>Dovezi pentru deschideri și repertoriu</summary>

Variația deschiderilor este guvernată de [OpeningVarietyTest](../../atf-tests/src/test/java/ro/atf/chess/OpeningVarietyTest.java): întregul catalog redactat, decizii native la toate nivelurile, eșecuri de persistare atomică, salvări vechi, istoric și înlocuirea sloturilor. Indiciul aceleiași poziții și analiza finală trebuie să fie identice între alegerile partidelor. O partidă auditată nouă măsoară separat calitatea transferului față de aceste contracte deterministe de componentă.

Schimbările repertoriului cer propria verificare a domeniului: fixează rădăcina verificată independent și toate semimutările PV oferite, compară replicile adverse libere la H17/H19, păstrează orizontul și alocația de noduri și include un context unde aceeași mutare de piesă este bună. O corecție de poziție exactă nu trebuie raportată drept câștig general de căutare ori Elo. [Exemplu nativ și dovadă independentă](../../atf-tests/src/test/java/ro/atf/chess/NimzoRepertoireTest.java)

</details>


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Contract["Contract schimbat"] -->|selectează| JVM["Componente JVM"]
    Contract -->|cere platformă| Platform["Probă Android sau<br/>Web"]
    JVM -->|aserțiuni| Extent["Extent HTML"]
    Platform -->|recepții observate| Extent
    Extent -->|revizuiește domeniul| Review["Acceptanța<br/>dovezilor"]
```

<details>
<summary>Legendă — nivelul testului și dovezile sunt alegeri separate</summary>

- Componentele exercită contracte de producție prin intrări controlate.
- Probele pe dispozitiv, worker împachetat și browser randat observă propriile limite; importul unei recepții nu execută din nou acea probă.
- Extent păstrează comparațiile și capturile efective, iar acceptanța revizuiește sursa, selecția și domeniul observat.

</details>

## Alegerea nivelului

- **Componentă** pentru reguli, progres, persistență, ordonare și layout măsurabil. Folosiți store-ul real cu preferințe în memorie și aserțiuni pe valori observabile.
- **Guvernanță** pentru reguli de structură, proveniență, contracte de raportare și publicare. Includeți o probă negativă când un artefact incomplet ar putea primi PASS.
- **Sanity Android** când comportamentul depinde de Activity, preferințele Android, procese, randarea nativă sau accesibilitate. Păstrați doar parcursul care validează integrarea lipsă din componente.
- **Benchmark** numai pentru comparații cu Stockfish, calibrarea boților sau măsurători de timp. Țineți intrările fixe și raportați separat rezultatele opționale.

Alegeți cel mai mic nivel care observă contractul. Verificați regulile în
JVM, iar integrarea nativă și restartul real pe Android. În Extent, urmăriți
aserțiunea, diagnosticul și, unde este necesară, captura checkpointului.

## Motor și proiecție

<details>
<summary>Probe și limite — Motor și proiecție</summary>

Verificați în JVM legalitatea mutărilor, proiecția tablei și soluțiile din cataloage. Comparați mutările cu oracolul independent chess.js.

<details>
<summary>Reguli, oracole pentru cataloage și comenzi de regenerare</summary>

`ChessComponentTest` verifică poziția inițială, orientarea și legalitatea, cu oracole independente. Cazurile includ numărul pozițiilor la primele trei mutări individuale, rocada, en passant, promovarea și matul.

`BoardPanelLayoutTest` verifică geometria panoului pentru ferestre înalte, scunde și etichete mai înalte. Dimensiunea tablei se calculează din spațiul rămas după măsurarea ambelor etichete.

- `MainMenuLayoutTest` verifică ordinea celor șase capitole, textele RO/EN și derularea într-o fereastră scundă. `QuestStepTest` verifică piesele și culoarea la mutare înainte și după apărare, reluarea și blocarea navigării până la rezolvare. Acoperă și redarea unui mat alternativ din catalog, cu explicația lui, plus revenirea la linia de referință pentru date vechi sau invalide.

- `QuestCatalogTest` enumeră fiecare mutare legală pentru toate cele 500 de probleme și cere o singură soluție de mat. O probă separă șahul cu apărare de mat.
- O altă probă verifică patul, rocada prin șah și captura en passant care ar expune propriul rege. Amprenta completă a mulțimilor de mutări se compară cu [`quest-oracle.yaml`](../../chess-core/src/main/resources/quest-oracle.yaml), produs de `chess.js` 1.4.0.

`QuestCatalogTest` recalculează din YAML ordinea strict crescătoare a problemelor Mat în 1 și verifică pozițiile repetate în cataloage. Cazurile negative acoperă un mat alternativ, o temă incorectă, un ID retras, o poziție apropiată cu aceeași soluție și copii obținute prin simetrie. `QuestProgressTest` verifică reluarea după reordonare și retragerea unei poziții fără creditarea înlocuitoarei.

`QuestHintTest` verifică pentru toate cele 500 de probleme că prima treaptă expune exclusiv plecarea, iar a doua destinația validată de motor. După apărarea adversarului, indiciul trebuie să folosească următoarea poziție. `QuestProgressTest` verifică pragurile după reluare și reordonare, idempotența rezolvărilor și finalul unui catalog de altă lungime.

- `MateExplanationTest` confruntă pentru toate cele 500 de probleme piesele care dau șah și explicațiile câmpurilor de fugă cu amprenta produsă de chess.js. Probele pentru `mate-101` și `mate-102` folosesc pozițiile din catalog și verifică faptul că pornesc în șah, indiciile și fiecare apărare legală. O probă separată cere o apărare legală după un șah care lasă adversarului mutări.

```powershell
./scripts/update-mate-one-order.ps1 -ChessJs $chessJs
```

Setați `$chessJs` la fișierul CommonJS din pachetul extras chess.js 1.4.0. Verificatorul citește versiunea din `package.json`. Motorul independent rulează în TMP și nu intră în APK. [chess.js](https://github.com/jhlywa/chess.js/tree/v1.4.0) · [Regenerarea ordinii și a dovezii](../board/quest-curation.md#configurarea-capitolelor)

`MateInTwoCatalogTest` verifică exact 300 de poziții, absența matului imediat, o singură cheie, fiecare apărare legală și toate maturile din ramurile rezultate. Amprenta calculată de Chess Lab trebuie să coincidă cu cea produsă independent de chess.js.

```powershell
node scripts/verify-mate-in-two.cjs $chessJs chess-core/src/main/resources/mate-in-two.yaml chess-core/src/main/resources/mate-in-two.sha256
```

`MateInThreeCatalogTest` verifică 200 de poziții cu mat exact în trei, unicitatea primei mutări și toate continuările câștigătoare după prima apărare. Amprenta este comparată cu cea calculată de chess.js 1.4.0.

```powershell
node scripts/verify-mate-in-three.cjs $chessJs chess-core/src/main/resources/mate-in-three.yaml chess-core/src/main/resources/mate-in-three.sha256
```

</details>

### Invariantele legalității poziției

[VirtualLegalityComponentTest](../../atf-tests/src/test/java/ro/atf/chess/VirtualLegalityComponentTest.java)
și [RayOccupancyComponentTest](../../atf-tests/src/test/java/ro/atf/chess/RayOccupancyComponentTest.java)
oferă opt teste de componentă. Compară listele complete și ordonate de mutări
legale și tactice, șahul și rezultatul, cheile de repetiție și tablele rezultate cu
[LegalityReferencePosition](../../atf-tests/src/test/java/ro/atf/chess/LegalityReferencePosition.java)
și [LegalityReferenceRules](../../atf-tests/src/test/java/ro/atf/chess/LegalityReferenceRules.java),
referințe rezervate testelor și înghețate din `800d1a527df3d8f094b2538767dcee82ed58cf8e`.
Această referință a poziției complete păstrează calculul anterior al legalității,
independent de calea optimizată a atacurilor virtuale și ocupării.

Acoperirea include numere cunoscute ale arborilor de mutări, parcursuri
diferențiale cu sămânță fixă, imutabilitatea părintelui, mutări publice respinse,
fiecare alegere de promovare, en passant pentru ambele culori și transferurile
turnului la rocadă. Controalele razelor verifică cea mai apropiată piesă din
fiecare direcție, razele goale și biții 0 și 63. Variantele YAML controlate
păstrează vectorii acceptați și modurile prin salt sau pe rază. Fiecare mască de
ocupare trebuie să corespundă pieselor de pe tabla finală. Acestea sunt
[contracte de păstrare a regulilor](../board/ai-quality.md#legalitatea-poziției-și-ocuparea-tablei);
calitatea căutării și performanța cer dovezi proprii.

### Buget adaptiv Hard

`HardAdaptivePolicyTest` verifică tipurile cheilor YAML, limita de bază și
limita maximă, adâncimea minimă completă, reutilizarea măsurată a cache-ului,
riscul pe coloana regelui și izolarea deciziilor. Verificarea rezervată a schimbului
este inclusă în aceeași alocație. O probă efectivă de verificare imbricată acoperă
ultimele noduri până la bază și până la maxim, cu și fără semnalul de schimb nerezolvat.
`AiOpeningRegressionTest` păstrează controalele capturii de pion expus și ale
pionului apărat după încheierea celei de-a cincea semimutări. `MatchSetupTest`
și `RookEndgameHistoryTest` verifică maximul configurat și rezultatele legale.
Proba de istoric rejucă o secvență înghețată, astfel încât schimbarea alocației
de căutare să nu genereze alt fixture înaintea aserțiunii.

Folosiți `hard-adaptive.yaml` curent când comparați 100.000 fix, 200.000 fix
și căutarea adaptivă. Comparați fiecare mutare pe aceeași sursă și păstrați
istoricul complet. Un buget mai mare poate schimba mutarea preferată, deci
verificați replica adversă și WDL-ul rezultat cu Stockfish. Raportați deciziile
efective, adâncimile complete, nodurile și timpul CPU înainte de interpretarea
estimării Elo. Liga ordonării învățate folosește propria sursă și politică
înghețate. Estimarea ei Elo aparține acelui comparator exact.

### Integritatea indiciului și deschiderile comune

`HintFrontierTest` compară `…Nxc2+` până după `Qxc2`, recaptura nebunului din
debut și două sacrificii de mat corecte, cu mutarea sprijinului ca contraexemplu.
Cache-ul încălzit, rece și dezactivat trebuie să coincidă după o tăiere cu fereastră
îngustă. YAML respinge peste 200.000 de noduri, iar deciziile publice taxează
orizonturile inițiale, frontiera tactică și comparația la adâncime comună din plafon.

`MatchHintTest`, `HintComparisonTest` și `HintPreviewTest` cer ca becul,
comparația, atingerea destinației și rejucarea să păstreze aceleași mutări evaluate.
Rejucarea conservă checkpoint-ul și nu adaugă un răspuns neevaluat. Aserțiunile
comparării disting orizontul nominal complet de frontiera sa limitată.

`OpeningPlayTest` acoperă Basic, Advanced și Hard după deschideri umane diferite,
schimbarea ramurii, transpozițiile exacte, pierderea rocadei și ieșirea reală
din teorie. Replicile pe profil și cele rezervate analizei își păstrează domeniul.
Regulile efective rejucă fiecare cadru și întreaga continuare documentată.

[Frontiera indiciului](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java) · [Contractele deschiderilor](../../atf-tests/src/test/java/ro/atf/chess/OpeningPlayTest.java) · [Paritatea rejucării Web](../../atf-tests/src/test/java/ro/atf/chess/WebHintReplayComponentTest.java)

`HintRecaptureRegressionTest` protejează comparația forțantă captură de pion/piesă, indiciul corect precedent, identitatea cache-ului încălzit/rece/dezactivat, schimburile întrerupte și YAML plafonat. [Corecția Caro–Kann măsurată](../board/ai-quality.md#indiciul-carokann-și-verificarea-recapturii-după-pionul-cu-șah)

`HintQueenRecaptureTest` protejează atacul italian de dezvoltare asupra damei, recaptura legală de pion, cache-ul separat al seminței/comparației, păstrarea orizontului complet la întrerupere, identitatea tablei manuale/atingerii și ofertele corecte de damă. Dezactivarea limitei trebuie să reproducă vechiul indiciu. [Corecția italiană măsurată](../board/ai-quality.md#recaptura-damei-și-continuitatea-indiciului-italian)

`HintPinSupportTest` guvernează departajările defensive ale scorurilor exacte egale, apărarea sigură a unei piese ușoare legate relativ, contraexemplele, ambele culori, prioritatea numerică, istoricul păstrat și calea comună de indiciu manual/partidă. Ținta rămâne H5 la 200k, cu −21/−21 cp neschimbat. [Audit sicilian](../board/ai-quality.md#egalități-exacte-în-siciliană-și-apărarea-piesei-legate)

### Colecția offline de indicii

`HintAuditSessionTest` validează planul versionat, reluarea întregului istoric,
ancorele de încredere, materialul efectiv, rangurile indisponibile și protecția
ieșirii cu mock-uri. Metoda benchmark cu etichetă separată înregistrează trasee
scurte reale și bugete comparate din aceeași poziție, printr-un apel pe decizie.
Raportul Extent păstrează identitatea sursei, checkpoint-urile, FEN, variantele
oferite și comparate, replicile, adâncimile și nodurile efective. [Rulare și interpretare](hint-audit.md)

`HardHintAuditedGameTest` leagă jocul nativ, indiciile publice și bara la fiecare checkpoint. `StockfishStudyAuditTest` respinge UCI brut, rădăcini, istorii, orizonturi și identități de oracol modificate. `HardHintStudyBenchmarkTest` publică offline colecția înregistrată cu verdicte separate de integritate și calitate șahistă. [Audit pereche și publicare](hard-hint-study.md)

### Auditul nativ al partidelor Hard

Fiecare semimutare, inclusiv replica adversarului, cere analiza efectivă Hard cu istoric. Componentele resping recepții lipsă sau străine; publicatorul benchmark rejucă dovezile înainte de Elo și Extent. [Protocol, comandă și interpretare](hard-audit.md)

Porniți altă campanie doar după ce un candidat numit schimbă o ratare păstrată printr-un mecanism general. Comparați întâi minimax independent, limite TT înguste/complet deschise, cache rece/cald, repetiții, ieșiri legale din șah și întreruperi. Problemele izolează cauza, păstrând etapele, sacrificiile și apărările. Înghețați familii noi înainte de profesor; cereți linie completă și conversie înainte de duel. Separați WDL/CP/mat de ΔElo și păstrați neterminatele. Alocarea redusă nu dovedește viteză, nici mai mult lucru cu aceleași alegeri forță. [Priorități și controale consultate](../feedback/hard.md)

### Analiză Stockfish și transport Android

Fațada [StockfishCoaching](../../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java) și transportul [StockfishTransport](../../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) sunt separate de adversarul Native. Partida, tabla manuală, deschiderea și review-ul cer FEN/istoric complet, identitate exactă de sursă/opțiuni și PV legale. Comparațiile liber/jucat au adâncime comună încheiată, fără limite amestecate sau lot MultiPV parțial. PV mai lungă nu dovedește forță; căutarea încheiată nu este dovadă exhaustivă, iar plafonul cerut nu este lucrul consumat.

Componentele `StockfishCoachingComponentTest`, `AndroidStockfishCoachingTest` și `ExternalEngineAnalysisTest` verifică istorice, cohorte complete, anulare, arhive și perspectiva WDL. Stockfish blocat permite adversarului Native programat independent să încheie cu aceeași mutare, orizont și lucru. Proba Web compilată verifică și ea această graniță cu adversarul Java real. Extent păstrează numerele și aserțiunile rulării; componentele nu califică randarea Android.

`StockfishNativeTransportTest` este probă host reală activată prin `chess.stockfish.executable` și `chess.stockfish.receipts` extern. PASS-ul propriu păstrează transcriptul, indicii/review validate și închiderea procesului. Sursa, digestul și UCI `position`/`go`/`info`/`bestmove` rămân auditabile; binarul host nu substituie pachetul Android.

Android țintește API 26 pe ARM64, x86_64 și ARMv7, cu Stockfish Lite 19 local și rețeaua mică compatibilă. Verificați [manifestul](../../android/app/src/main/assets/stockfish/manifest.json), pinii binar/sursă/date pe ABI, notificările GPL și [controlul Gradle](../../android/stockfish-package.gradle). Build/lint trec separat pentru [contractul deciziei adversarului](lite-opponent.md); licența și rețeta își păstrează octeții fixați. APK-ul nou cere acceptarea nativă proprie. APK-ul identificat trebuie să pornească motorul și să exercite partidă/tablă/deschidere/review, anulare și restart, cu UCI, aserțiuni și capturi; fără PASS dispozitiv dedus din componente sau host.

Persistența are domenii explicite: Web și Android reiau durabil comparațiile externe complete pe semimutare. Spațiul Android `stockfish-work` este separat de cache-ul RAM de 64 de intrări, recepțiile de diagnostic și arhivele finale. `StockfishReviewPersistenceComponentTest` verifică recuperarea, istoricul/furnizorul schimbat, datele corupte și scrierea refuzată. `ReviewControlsLayoutTest` verifică geometria compactă; sanity-ul nativ în două procese observă separat Lite împachetat și randarea la font 1.3. [Acceptare APK](apk-review.md) · [Contractul stocării](../../web/stockfish.md#analize-salvate)
</details>

## Paritatea Web a motorului

<details>
<summary>Probe și limite — Paritatea Web a motorului</summary>

`ChessWebRulesComponentTest` verifică motorul și cataloagele pe JVM. `ChessWebParityPublication` execută aceleași cazuri în workerul TeaVM pentru toate resursele folosite. Rulați proba explicit cu pachetul din TMP. [Build și probe Web](../../web/README.md)

`PortableSha256Test` verifică vectorii SHA-256 standard, limitele blocurilor de padding și păstrarea ID-urilor identice pentru istoricul dovezii și checkpointul Game Review, comparate cu JDK-ul. `ChessWebParityPublication` trimite ambele ID-uri prin workerul compilat și le compară cu ieșirea JVM. `TeaVmPortabilityGovernanceTest` respinge descoperirea furnizorilor și încărcarea dinamică de clase în sursele nucleului de producție, inclusiv printr-un fixture negativ. Procesul de release trebuie să compileze bundle-ul TeaVM real și să ruleze `ChessWebParityPublication`; trecerea JVM singură nu califică rularea Web.

### Intrarea în meniul Web

`ChessWebShellTest` compară titlul și grupurile din Web cu resursele APK. Componentele de navigare simulează istoricul browserului, accesul direct la o secțiune și revenirea la meniu. Guvernanța verifică adresa publică din README, iar sanity-ul pornește din acel link într-un profil nou. [Contractul meniului](../../web/README.md#meniul-principal-și-piesele)

- Pentru culoarea inițială, `MatchSetupTest` și `ChessWebParityPublication#packagedWorkerResolvesAndSavesTheSharedColorChoices` folosesc același fixture cu rezultate explicite pentru Alb, Negru și ambele rezultate aleatorii. Raportul verifică numărul de extrageri, orientarea, tura și păstrarea culorii după redeschidere.
- Adaptorul de test verifică și respingerea unei replici AI cu revizie expirată. `ChessWebShellTest` compară ordinea și textele RO/EN ale opțiunilor cu resursele Android.

`ChessWebStudyShellTest` verifică regula comună și structura comenzilor. `ChessWebBoardSizingTest` evaluează expresiile CSS reale pe zece cazuri independente de lățime, înălțime, bară și text, inclusiv intrări aritmetice respinse. `BoardSizingGovernanceTest` verifică proprietarul unic al dimensiunii și derularea consumatorilor. Componentele califică acest contract; ele nu înlocuiesc măsurarea în browser.

În Browser MCP, folosiți Tabla de analiză ca reper la aceeași fereastră și mărime a textului. Comparați Probleme, AI, Partide salvate redeschise și Deschideri la 360 × 640, 740 × 420 și 1280 × 900 CSS px. Măsurați pătratul, bara și comenzile înainte și după navigare. Paginile standard AI și de probleme nu cer derularea documentului; explicațiile se derulează în propria zonă. Păstrați țintele de 48 px, toate cele opt rânduri și absența depășirii orizontale. [Regula de dimensionare](../../web/README.md#tabla-din-probleme-și-din-partidă)

### Paritatea meniurilor și indiciilor

- `ChessWebShellTest` compară acțiunile principale și de partidă cu Android și
  verifică recuperarea importurilor pe ruta proprie. Nume și Setări sunt ultimele acțiuni principale.
- `ChessWebOptionsMenuTest` testează controlerul real de meniu cu dimensiuni
  simulate, schimbări de fereastră, tastatură și focus. Includeți dimensiuni
  compacte și desktop, text 130%, origine derulată și liste lungi.
- `HintReplayPresentationTest` verifică afișajul comun, cursoarele independente
  ale liniilor și adaptorul Android. Poziția selectată în istoric se păstrează.
- [`HintArrowTest`](../../atf-tests/src/test/java/ro/atf/chess/HintArrowTest.java) verifică poziția efectivă a vârfului față de centrul destinației pentru mutări orizontale, verticale, diagonale și de cal, scurte și lungi, în ambele orientări și la dimensiuni diferite ale celulelor. Compară modelul JVM, SVG-ul Web și Canvas-ul de analiză simulat pe aceleași cazuri de celule măsurate, inclusiv table cu latura impară și margini de celule rotunjite. Distanța așteptată este 12% din latura celulei; adaptorul Android delegă modelului testat.
- `WebUiParityGovernanceTest` cere ca RAG să citeze aceste componente și secțiunea
  responsabilă. O suprafață necunoscută rămâne semnalată pentru revizuire.

Folosiți browserul MCP pentru proba Web randată și Android pentru adaptorul
nativ. Consemnați separat aceste observații și verdictul componentelor offline.

### Geometria comună a tablei

Panoul nativ, SVG-ul de studiu, Canvas-ul analizei și analiza AI inline au un singur contract de geometrie. Consultați [atlasul arhitecturii](../architecture.md#motorul-și-limitele-platformelor) înainte de a schimba un adaptor de platformă.

- `HintArrowTest` compară modelul JVM și rendererele Web reale cu limite simulate, inclusiv celule rotunjite și ambele orientări. Păstrați valorile complete ale aserțiunilor și distanța de 12% față de centrul destinației.
- `BoardPanelLayoutTest`, `MatchAnalysisParityTest` și `ChessWebBoardSizingTest` protejează pătratul util, bara de analiză și tabla fixă la navigare sau reluare.
- RAG citează aceste componente și o observație focalizată Android/MCP pentru fiecare adaptor de geometrie înregistrat. Citarea este un plan, nu o rulare încheiată.
- Randați doar parcursul afectat pe compact RO/EN, text 130%, cu aceeași poziție sursă și cursor. Legați identitățile APK-ului semnat și bundle-ului servit de recepții; geometria offline nu certifică paritatea randată.

### Controlul replicilor AI

- Selectați `ChessWebParityPublication#packagedWorkerKeepsAiIdentityThroughManualControl` în comanda Maven pentru pachetul TeaVM. `MatchControlsTest` și workerul citesc același fixture pentru comutarea fără mutare manuală și pentru mutarea legală jucată de partea AI.
- Proba workerului cere același ID, slot și checkpoint după redeschidere, respinge replica de la o revizie expirată și verifică efectul mutării manuale asupra estimării Elo. `MatchLedgerTest` verifică și clasificarea la încărcarea salvărilor vechi.
- [Comanda Maven](../../web/README.md) · [Datele comune](../../atf-tests/src/test/resources/match-automation-cases.json)

- `MatchControlsTest` verifică disponibilitatea comutatorului la poziția curentă, în istoric și după încheiere. `ChessWebShellTest` verifică etichetele RO și EN cu resursele Android.
- Un ceas și un calcul simulate verifică anularea prin `AbortSignal` și ignorarea unui rezultat livrat după anulare. În sanity-ul de interfață, treceți în modul manual în tura AI, efectuați o mutare legală și redeschideți același slot.
- Reactivați automatizarea în tura AI și observați o singură replică. [Contractul partidei](../../web/README.md#controlul-replicilor-ai)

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
[Contractul comun de redare](../board/README.md#redare-la-dimensiunea-sursei)

### Sanity nativ la dimensiunea sursei

Folosiți `run-android-sanity.ps1 -ReplayViewportOnly` din copia externă de build,
cu registrul comun de rezervare și serverul/serialul ADB explicite. Construiți
atât `:app:assembleSanity`, cât și `:app:assembleSanityAndroidTest`; compilarea
aplicației singure nu verifică apelurile dialogurilor din instrumentare.

Faza focalizată deschide Linie calculată, indiciile din Tabla de analiză și
Linia de mat în EN/RO, pe profiluri logice de 360 × 640, 740 × 420 și
1280 × 900 dp: 720 × 1280 și 1480 × 840 pixeli nativi la 320 dpi, respectiv
1920 × 1350 la 240 dpi, font 1.0. Profilul mare rămâne sub limita de lățime
a emulatorului API 28; dimensiunile limitate tacit sunt respinse la preflight.
Barele Android reduc fereastra utilă; aceste dimensiuni nu afirmă identitatea
cu viewporturile CSS din Web. Folosiți profiluri Android calibrate prin densitate,
fără a trata pixelii CSS din Web drept pixeli fizici ai dispozitivului.
Runnerul restaurează dimensiunea, densitatea și fontul în `finally` și
eliberează propria rezervare. Pachetul izolat păstrează aplicația obișnuită.

Fiecare execuție cere douăzeci de verificări ordonate: latura sursei, toate
liniile tablei, comenzile fixe de 48 dp, Înainte/Înapoi, o variantă calculată
și una teoretică reale și revenirea. `ReplayViewportFixture` este comun cu
testul JVM care verifică două alternative calculate legale. Proba așteaptă
indiciul activ și evaluarea finalizată, independent de afișarea istoricului
ca mutare unică sau listă. Nu injectați o variantă suplimentară în interfață
pentru a face proba de navigare să treacă.

Publicați din checkoutul extern complet, cu `<run>` egal cu directorul
afișat de runner:

```powershell
mvn -B -ntp test '-Dtest=AndroidSanityPublication#publishSourceReplaySanity' `
    '-Dchess.android.receipt=<run>'
```

`android-source-sized-replay.html` include verificările native și patru capturi
per profil/limbă. Verifică execuția, procesul, APK-ul, hashurile recepției și
capturilor și profilul exact. Aserțiunile lipsă, înlocuite sau duplicate și un
profil greșit produc FAIL în `AndroidSourceReplayReceiptTest`.
Înainte/Înapoi cer și semimutarea afișată corectă, selectarea variantei și
mutarea efectivă de mat; coordonatele neschimbate nu sunt suficiente.
Acest sanity de dezvoltare nu califică APK-ul semnat al unei ediții.
Folosiți `-Dchess.extent=<raport>` pentru un fișier nou ales explicit. Duratele
raportului descriu validarea/publicarea recepțiilor; latența acțiunilor native nu este măsurată.

Rulați publicarea Android explicită într-o comandă JUnit separată, cu o cale
nouă de raport. Nu o combinați cu testele de componentă sub același
`chess.extent`: fiecare deține propria sesiune, iar admiterea fișierului existent
trebuie să refuze suprascrierea unui raport cu celălalt.

În API 28, framebufferul complet poate include benzi în jurul unui ecran
logic cu alt raport de aspect. `FramebufferProjection` acceptă maparea doar
când viewportul primar Android corespunde ecranului curent și întregului
dreptunghi de conținut centrat. Verificările pixelilor folosesc dreptunghiul
validat și păstrează PNG-ul original. Decuparea, viewportul lipsă/străin sau
rotația nesuportată produc FAIL; verificările de aspect existente din
`ScreenCaptureGeometry` rămân neschimbate.

API 28 raportează `deviceSize` și `physicalFrame` în coordonatele de după
orientare. Nu le rotiți încă o dată. După lansarea aplicației, așteptați
concordanța activității reluate curente, rotației displayului și viewportului
InputReader înainte de calibrarea atingerii sau capturilor. Launcherul portret
poate recrea aplicația; o activitate veche nu poate furniza vederile sau etichetele.
[Proiecția displayului Android](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-9.0.0_r61/services/core/java/com/android/server/display/DisplayDevice.java#L147-L208).

Pentru text mărit și rotație fizică, construiți APK-ul semnat **și** instrumentarea
cu `-Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest`.
Pe un emulator curat folosiți `-Distribution -ReplayEnlargedOnly -SourceCommit <sha>`.
Proba păstrează cele trei profiluri logice și ambele limbi la font 1.3. Cazul
portret cere rotație 0; cele două cazuri peisaj cer rotație observată 90,
cu dimensiunile displayului nerotit inversate înainte de blocarea rotației.
Setarea cerută singură nu califică rotirea fizică.
Fiecare caz pornește și se stabilizează în orientarea declarată. Matricea nu
rotește un dialog de redare deja deschis și nu califică restaurarea stării sale.

Faza mărită păstrează cele douăzeci de verificări ale geometriei și cursorului
și adaugă revenirea cu Back din dialogurile calculat, teoretic și de mat.
Back trebuie să restaureze dreptunghiul sursei și focusul de intrare în
fereastra sursă; aceasta nu califică focusul de accesibilitate TalkBack.
Textul suplimentar rămâne în viewportul explicației; tabla și comenzile
tactile rămân în afara derulării paginii. Runnerul restaurează dimensiunea,
densitatea, fontul și setările rotației utilizatorului în `finally`.

Publicați cu `AndroidSanityPublication#publishSignedSourceReplaySanity` și
același director al recepțiilor. Sunt obligatorii varianta release, certificatul
comun aplicație/test și octeții APK-ului instalat, markerii exacți de font,
rotație și profil, douăzeci și trei de aserțiuni ordonate și patru capturi
legate de fiecare limbă/profil. Intrarea separată
`publishEnlargedSourceReplaySanity` este numai pentru dezvoltare și nu
califică un APK semnat. [Identitatea de semnare](../release/README.md#calificare-și-publicare).

<details>
<summary>Cazuri comune, ecrane și recepții</summary>

Selectați `MatchAnalysisParityTest` și
`ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` în comanda
Maven pentru pachetul TeaVM. Cazurile comune fixează checkpointul și semimutarea
afișată. Fiecare caz declară și alegerea deschiderii; porniți partida cu această
alegere înainte de compararea checkpointului versionat. Astfel, fixture-ul nu
pretinde o proveniență pe care testul nu a creat-o. Comparați opțiunea după restaurare, evaluarea albului, linia de mat din
poziția istorică și starea terminală.
[Comanda Maven](../../web/README.md) · [Datele comune](../../atf-tests/src/test/resources/match-analysis-cases.json)

`ChessWebShellTest` exercită în Node schimbarea poziției în timpul calculului
și refuzul indiciului care nu mai este legal în poziția afișată. Un mock al
workerului urmărește starea barei, eliberarea selecției o singură dată și
redarea liniei. Poziția din afara teoriei și cazul de mat compară rezultatul
analizei în partidă și pe Tabla de analiză.

- În proba de interfață, deschideți meniul principal cu o analiză deja importată. Titlul rămâne singur în antet, iar analiza se poate deschide din zona de import.
- Începeți o partidă cu bifa oprită și verificați absența panoului. Porniți una cu analiză și comparați dreptunghiurile barei și tablei de la poziția de start.
- Declanșați becul din rândul istoricului și parcurgeți o semimutare în previzualizare, apoi verificați poziția și revenirea focusului. Comparați laturile tablei de origine și ale redării pentru **Linie calculată**, redarea puzzle-ului și Tabla de analiză la 360 × 640, 1280 × 900 și 740 × 420 CSS px. Verificați 64 de casete pătrate, comenzile vizibile, absența depășirii orizontale și o nouă măsurare a originii la redeschidere. Componentele acoperă capturarea înaintea ascunderii barei, geometria invalidă și parcurgerea fără recapturare. La redeschiderea partidei, verificați bifa salvată, orientarea și încadrarea la text mărit.
- [Contractul Web](../../web/README.md#analiza-în-partida-cu-ai)

- Pentru proba pereche RO/EN, porniți din aceeași partidă după **1.e4 e5**.
  Alegeți poziția 1/2 și verificați bara din stânga, evaluarea +0,05 pentru
  Alb și indiciul **…Nc6**. Redați pașii 0 → 1 → 2 → 1 pe tabla variantei.
  Închideți la 1/2 și redeschideți același slot la 2/2. Bara indică
  +0,19 pentru Alb; pe Web am verificat și noul indiciu **Nf3**.

| Adaptor | Profil compact, text 1,3× | Proba și dovada |
|---|---|---|
| Android | 720 × 1280, 320 dpi | `-AnalysisOnly -CompactMatchAnalysisOnly` verifică APK-ul izolat în dezvoltare. Pentru ediție, adăugați `-Distribution -SourceCommit <sha>` ca să verificați exact APK-ul semnat. Ambele probe fac pregătire și restart real în RO și EN. `AndroidSanityPublication#publishCompactMatchAnalysisSanity` verifică recepțiile și capturile. |
| Web | 360 × 640 CSS px | Browser MCP măsoară tabla și salvează capturi la istoric, redare, întoarcere și reluare. `ChessWebMatchAnalysisPublication` leagă cele două limbi de rulare, revizie și runtime. |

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

<details>
<summary>Recrearea redării deschise la font 1.3</summary>

Folosiți build-ul semnat cu `-Distribution -ReplayRotationOnly -SourceCommit <sha>`.
Proba compactă EN/RO rotește fiecare suprafață deja deschisă 0° → 90° → 0°,
cerând o altă Activity reluată la fiecare rotire. Verifică indiciul AI
dezvăluit, varianta calculată/de teorie, cursorul fiecărei variante,
semimutarea matului, tabla istorică sursă și partida salvată nemodificată.
Back revine în fereastra sursă recreată. Geometria se măsoară din nou din
sursa noii orientări; dimensiunea portret în pixeli nu se reutilizează.

Publicați separat cu `AndroidSanityPublication#publishOpenReplayRotationSanity`,
`-Dchess.android.receipt=<run>` și un `-Dchess.extent=<report>` nou.
Admiterea cere 32 de verificări native per limbă, opt marcaje ordonate de
recreare per proces, fontul/profilul 1.3 măsurat, octeții APK semnați identici
și șaisprezece capturi distincte încorporate în EN/RO. Negativele de componentă resping
pași lipsă, aserțiuni înlocuite, rotații duplicate și alt profil.
Proba nu certifică moartea procesului sau focusul/vorbirea TalkBack.

`ReplayCheckpoint` păstrează într-un format mic versionat identitatea sursei,
liniile UCI ordonate, indiciul/varianta și cursorii independenți. Activity îl
salvează înainte ca pauza să anuleze workerul și recalculează analiza sursei
după recreare. Restaurarea cere aceeași sursă și toate semnăturile liniilor;
o poziție, continuare sau mod diferit respinge starea veche. Nu se reține
Activity, Dialog sau worker, iar restaurarea nu joacă în partida salvată.

</details>

### Actualizarea pachetului Web

În componentă, verificați că adresele din `index.html` indică aceeași
versiune pentru toate stilurile și modulul de intrare, inclusiv după
schimbarea unui singur fișier. Urmăriți importurile relative și workerul
până la motorul TeaVM din directorul versiunii. Un pachet cu același manifest
trebuie să aibă aceeași adresă de runtime. [Schema pachetului](../../web/README.md#identitatea-pachetului-web)

- Pentru sanity în browser MCP, păstrați un profil care a deschis ediția anterioară și are o partidă salvată. După publicare, reîncărcați normal din linkul README, cu memoria cache activă.
- Verificați adresele efectiv cerute, reluarea slotului și funcționarea barei și a becului. În Extent, înregistrați revizia, directorul runtime, checkpointul și capturile.
- Identificați publicarea Actions prin commitul static exact și manifestul runtime. O probă HTTP ocolește memoria cache și verifică octeții serviți pentru fiecare fișier. [Publicarea Web](../../web/parity.md#publicarea-linkului)

Proba de migrare în același tab a redeschis slotul pe site-ul public cu
stilurile și modulul din aceeași versiune; becul a arătat e2–e4. Proba locală
cu cache activ a păstrat și poziția după 1.e4 Nc6 înainte de un indiciu nou.

### Orientarea tablei în partidă

- `MatchControlsTest` verifică disponibilitatea acțiunii în partidă și în istoric. `MatchStoreTest` și `ChessWebParityPublication#packagedWorkerPreservesTheMatchWhenFlipping` folosesc același fixture pentru păstrarea poziției, istoricului și orientării la redeschidere.
- Workerul respinge o replică rămasă la revizia veche. `ChessWebShellTest` folosește un ceas simulat și verifică înlocuirea programării vechi cu o singură replică la revizia curentă.
- [Comanda de verificare](../../web/README.md#motorul-chess-lab-în-browser)

- În proba de interfață, deschideți o partidă, reveniți la o semimutare din istoric și alegeți **Întoarce tabla**. Comparați colțurile, tura, semimutarea și dreptunghiul tablei.
- Verificați revenirea focusului la butonul din antet și orientarea după redeschidere. Fixture-ul de arhivă verifică orientarea noului slot la continuare și perspectiva originală la redeschiderea arhivei.
- [Comportamentul partidei](../../web/README.md#partida-cu-ai)

### Partide salvate, arhivă și continuare

Folosiți componentele pentru starea sloturilor și a arhivei, continuare, selecția în grafic și focusul logic. Păstrați probe reale pentru randare și tehnologii asistive.

<details>
<summary>Verificări pentru stocare, navigare și focus</summary>

`MatchStoreTest`, `MatchLedgerTest` și `MatchLedgerPreferencesTest` verifică migrarea, ordinea, retenția și selecția slotului. Cazurile acoperă rescrierea slotului activ, o continuare separată din arhivă și refuzul când toate sloturile sunt ocupate. `ChessWebLedgerPublication` verifică biblioteca după reîncărcare, checkpointurile și capturile din Edge. [Probe Web](../../web/README.md#partide-salvate-și-încheiate)

`MatchListsProjectionTest` trece prin ambele limite de zece intrări într-un instantaneu durabil: a unsprezecea partidă activă înlocuiește cel mai vechi slot, o partidă încheiată părăsește Salvate, iar al unsprezecelea rezultat șterge numai cea mai veche arhivă. Redeschide stocarea și verifică intrările comune ale listelor fără emulator. Cu `chess.web.bundle`, un test al workerului împachetat repetă ambele limite de unsprezece intrări și verifică proiecțiile Web Salvate și Încheiate după reîncărcare.

`ChessWebMatchListPresentationTest` verifică eticheta adversarului pentru fiecare nivel AI în ambele limbi, fără browser. `ChessWebMatchListPlaywrightE2e` păstrează un singur flux randat: deschide ambele liste, încheie o partidă locală, reîncarcă tabla arhivată și navighează prin istoricul tablei de analiză la dimensiune compactă. Înregistrează acțiunile, încadrarea măsurată, imaginile, aserțiunile punctuale, commitul sursă și amprenta pachetului într-un raport Extent. Folosiți contractele JAR/POM oficiale J0 Reporting și Test Kit; modulele sursă J1 `atf-ui` și `atf-debug-ui` rămân implementări de referință până la calificarea distribuției lor binare. Debug UI inspectează numai un raport existent, fără să ruleze E2E. [Comanda de rulare](../../web/README.md#partide-salvate-și-încheiate)

`MatchLedgerReviewTest` verifică persistența analizei și a poziției de reluare per arhivă, respingerea unui checkpoint sau cache din altă partidă, migrarea unui rezultat unic și evacuarea completă. `ChessWebArchiveReviewsPublication` validează două analize calculate de worker, pozițiile redeschise după reîncărcare și capturile din aceeași rulare. [Reluarea analizei arhivate](../../web/README.md#reluarea-analizei-unei-partide-arhivate)

- `ArchivedReviewContinuationTest` verifică poziția exactă din istoric, slotul separat, biblioteca plină și o singură replică AI după reluare. `ChessWebArchiveContinuationPublication` compară dovada din browser cu checkpointul, analiza și poziția de reluare originale, inclusiv după o mutare în partida nouă.
- Android păstrează proba nativă de continuare din arhivă în `-GameReviewOnly`. [Continuarea din Game Review](../../web/README.md#continuarea-din-analiza-partidei)

- `GameReviewGraphParityTest` folosește partida de 185 de semimutări din APK și poziții de control verificate separat. În JVM verifică punctul 184 la geometria nativă și la două lățimi Web, ambele capete, piesele Staunton originale și dimensiunile capturilor.
- Sanity-ul Android păstrează atingerea și redarea nativă. `ChessWebReviewGraphPublication` cere coordonatele trimise de interfață către worker, poziția de pe tablă, rândul vizibil și marcajul din arhivă după reîncărcare.
- [Graficul Game Review](../../web/README.md#graficul-analizei-partidei)

- `ChessWebReviewAccessibilityTest` verifică în Node destinațiile de focus, limitele istoricului și derularea necesară. `GameReviewSessionTest` verifică revenirea la poziția jucată după **De ce?**.
- `MatchAnalysisCacheComponentTest` verifică reutilizarea exclusiv a analizei complete, identitatea exactă a sursei pentru indiciile jucabile, resetarea cursorului, invalidarea, respingerea lucrului incomplet și evacuarea LRU fără browser sau emulator. `ChessWebReviewPresentationTest` rulează în Node contractele pentru culorile clasificărilor și acțiunea finală, iar aserțiunile sunt raportate prin Extent. `NavigationGovernanceTest` verifică în adaptoarele Web și Android consultarea cache-ului înaintea unei noi analize, păstrarea poziției-sursă pentru indiciile jucabile și eliberarea ei la limita corectă.
- Sanity-ul Edge păstrează proba Tab, săgeți și revenirea cu focus vizibil la font 1,3×. Reperul Android compact RO/EN verifică încadrarea și păstrarea poziției.
- [Tastatura în Game Review](../../web/README.md#tastatura-în-analiza-partidei) · [Redarea compactă](#redare-comună-pe-ecran-compact)

Pentru cititoare de ecran, `ChessWebReviewAccessibilityTest` verifică textele RO/EN, limitele graficului și sursa fiecărui anunț. Sanity-ul urmărește valoarea graficului, rândul selectat și revenirea din **De ce?**. Extent indică sursa fiecărei observații, precum arborele Chromium, un eveniment Android sau o cerere către sintetizator. [Cititorul de ecran Web](../../web/README.md#cititorul-de-ecran-în-analiza-partidei) · [Proba TalkBack](#proba-talkback)

Pe Android, `-MatchMenusOnly` verifică listele și deschiderea rândurilor salvate și încheiate. `-GameReviewOnly` verifică o mutare alternativă în continuare și păstrarea intrării arhivate. [Partidă și istoric](#partidă-și-istoric)

</details>

### Studiu Web

Testele de componentă simulează tabla, stocarea și temporizatorul. Ele verifică geometria săgeții în ambele orientări, etichetele RO/EN din resursele APK, accesul la explicațiile lungi, focusul, istoricul, reluarea unei apărări și răspunsurile întârziate după închiderea ecranului.

`ChessWebStudyShellTest` rulează și workerul compilat când primește `-Dchess.study.bundle`. Raportul Extent consemnează deschiderea celor șase capitole, catalogul RO/EN de deschideri, poziția de analiză, izolarea Game Review și refuzul continuării când toate cele zece locuri sunt ocupate. [Comenzile Studiu](../../web/README.md#studiu)

### Reluarea Game Review pe Android și Web

- `GameReviewSessionTest` verifică selecția semimutării, cele două ramuri, bookmarkul și refuzul comenzilor expirate. `ChessGameSessionTest` verifică poziția restaurată și analiza unei linii neterminate.
- Probele Edge folosesc pachetul compilat pentru import, analiză nouă și reîncărcare reală. Publicatorul Extent verifică mutările, cache-ul de analiză, identitatea pachetului și capturile.
- [Comenzile de rulare](../../web/README.md#analiza-partidei)

</details>

## Tactică și punctaj

<details>
<summary>Probe și limite — Tactică și punctaj</summary>

- `QuestRewardsTest` verifică seria între capitole, plafonul bonusului, restaurarea unei încercări asistate, punctajul anterior și totalurile. `TacticsCatalogTest` verifică cheia unică, lipsa matului imediat, continuitatea ID-urilor și câștigul care rezistă răspunsurilor legale la capătul liniei.
- `QuestPayoffTest` verifică reluarea etapelor, capturile, finalul alternativ și restaurarea soluțiilor vechi. YAML-ul indică proveniența pozițiilor.
- Amprenta conține cheia și câștigul de material recalculate de chess.js.

- `QuestDefenseStudyTest` verifică toate studiile din [catalogul explicațiilor](../../chess-core/src/main/resources/quest-defense-studies.yaml). Controlează cheia, replica legală, limba, bilanțul de pe tablă și compatibilitatea cu progresul salvat.
- Proba `measuresHardOnReviewedDefensesWithoutGivingItTheLesson` măsoară cheile și mutările ulterioare separat. La fiecare poziție fixată, motorul primește numai tabla și profilul Hard.
- Concordanța cu linia de studiu rămâne o măsurătoare, iar legalitatea și plafonul sunt aserțiuni.

Pentru explicațiile din Tactică, rulați `run-android-sanity.ps1 -TacticsExplanationOnly` cu parametrizarea ADB din [Sanity Android](#sanity-android). Proba deschide din tablă reluarea normală pentru `tactic-002` și studiul cu replica `…Kg8` pentru `tactic-043`. Verifică navigarea, materialul afișat și păstrarea punctelor după închidere.

Publicați `android-tactics-explanation.html` cu `-Dtest=AndroidSanityPublication#publishTacticsExplanationSanity` și `-Dchess.android.receipt=<dosar>/tactics-explanation.txt`. Extent include capturile și verifică ID-ul de rulare, recepția și amprentele PNG raportate de instrumentare.

- Pentru ultima mutare din `training-069`, rulați `-TrainingFinishOnly`. `QuestPayoffTest` verifică obiectivul imediat, linia legală după `Rd8+` și punctajul unic.
- Sanity verifică accesul la explicație după șah, reluarea pe tablă, păstrarea progresului și redeschiderea explicației după rezolvare. Publicați raportul cu `-Dtest=AndroidSanityPublication#publishTrainingFinishSanity` și recepția `training-finish.txt`.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/tactics.yaml chess-core/src/main/resources/tactics.sha256
```

</details>

## Reluarea explicațiilor din puzzle

<details>
<summary>Probe și limite — Reluarea explicațiilor din puzzle</summary>

[QuestReplayTest](../../atf-tests/src/test/java/ro/atf/chess/QuestReplayTest.java)
verifică pe pozițiile din catalog semimutarea salvată în Mat în 2, fiecare
cadru în ambele direcții la Mat în 3 și premiul exact de 10 puncte.

Proba nativă păstrează verificarea comenzilor la font mărit, deschiderea după
apărarea salvată, rotația tablei, pixelii pieselor și progresul după închiderea
explicației. Inclusiv când două mutări se termină pe același pătrat, poziția
pieselor separă apărarea de cadrul final.

- Pe Android 9, la 720 × 1280 logic și 320 dpi, screenshotul UI Automation poate decupa cadrul fizic de 1080 × 1920. Proba verifică în fereastră tabla și comenzile, apoi folosește cadrul complet și verifică pe PNG toate cele patru colțuri ale tablei.
- La 1080 × 1920 nativ folosește UI Automation. Ambele runde folosesc font 1,3×.
- Recepția replayDisplay înregistrează profilul și sursa capturii. [Testul de geometrie](../../atf-tests/src/test/java/ro/atf/chess/ScreenCaptureGeometryTest.java)

</details>

## Progresul problemelor

<details>
<summary>Probe și limite — Progresul problemelor</summary>

Verificați în JVM punctajul, navigarea, progresul salvat și geometria capitolelor. Păstrați probe native pentru tablă, comenzi și starea salvată la restart.

<details>
<summary>Suitele capitolelor, probe native și verificări de catalog</summary>

`AppLanguagePreferenceTest` verifică selecția implicită, persistența limbii
și scrierea respinsă. `MainMenuLayoutTest` fixează **Setări** în grupul Profil.
Proba `-PuzzleUxOnly` alege ambele limbi din selector, redeschide meniul și
verifică **Deschideri** după schimbare, cu partida, profilul și progresul păstrate.

- `QuestHintTest` acoperă pașii piesă → mutare → explicație, iar
  `PuzzleExplainLayoutTest` verifică structura explicației, comenzile de 48 dp
  și spațiul rezervat pentru **Pericol**. Becul, săgeata și cartea disting cele
  trei acțiuni pe ecran. Explicația pune titlul și ieșirea în antet. Mutarea și
  dovada se derulează sub tabla fixă. Probele `-PuzzleMateReplayOnly` și
  `-PuzzleDangerOnly` păstrează verificările native ale liniei și marcajului.

- Antetul celor șase capitole afișează punctele capitolului și seria globală de la două rezolvări consecutive. Săgețile și becul stau sub tablă.
- Meniul din antet afișează opțiunile în aceeași zonă, păstrând poziția și latura tablei. **Întoarce tabla** schimbă orientarea, iar **Meniu principal** păstrează problema, semimutarea și recompensele înainte de întoarcerea la ecranul principal.
- Comanda de sistem **Înapoi** închide întâi opțiunile. Din ecranul de joc revine la **Probleme**.
- Detaliile se pot derula. Zona rezervată păstrează un rând de stare și locul pentru opțiuni, astfel încât tabla să folosească toată lățimea când încape.

| Probă | Contract urmărit |
|---|---|
| `PuzzleChromeLayoutTest` | Înălțimea scorului compact la 280/320 dp, trecerea măsurată la unul sau două rânduri și ținte de 48 dp păstrate în subsol. |
| `PuzzleChromePresentationComponentTest` | Trunchierea scorului, pictograma becului compactă și țintele de 48 dp neschimbate în adaptoarele Android/Web. |
| Sanity Android cu `-PuzzleUxOnly` | Verifică toate cele șase capitole în română și engleză. Deschide opțiunile, întoarce tabla și revine cu progresul păstrat. Controlează geometria tablei și blocarea comenzilor la limite, în timpul unei replici sau înainte de rezolvare. |

- Rulați `-PuzzleUxOnly -PuzzleLanguage ro` pe 720 × 1280 la 320 dpi și `-PuzzleUxOnly -PuzzleLanguage en` pe 1080 × 1920 la 440 dpi, ambele la font 1,3×. Publicați cele șase puncte de control ale fiecărei rulări cu `AndroidSanityPublication#publishPuzzleUxSanity`.
- Extent leagă fiecare comparație și captură încorporată de recepția nativă. Identificatorii `puzzle_options`, `puzzle_flip_board`, `puzzle_main_menu`, `puzzle_points`, `puzzle_streak`, `quest_previous` și `quest_next` permit verificarea comenzilor prin arborele de accesibilitate.

`BoardPanelLayoutTest` verifică lățimea maximă a tablei de joc și de reluare
la patru lățimi, plus o fereastră scundă și text mărit. Proba Android
`-PuzzleDangerOnly` compară partida, puzzle-ul și explicația în aceeași fereastră.

- `QuestDangerTest` verifică matul pe poziția finală, capturile în ambele culori, recaptura care anulează câștigul, patul, piesa legată și en passant. `-PuzzleDangerOnly` verifică pe Android activarea la cerere, stingerea la navigare, motivul accesibil și păstrarea punctelor.
- Publicați recepția `puzzle-danger.txt` prin `AndroidSanityPublication#publishPuzzleDangerSanity`. Extent leagă aserțiunile și capturile de aceeași rulare și același APK.

- `QuestStoreTest` folosește store-ul de producție cu preferințe în memorie. Verifică reluarea cursorului după ID în **Tactică** și **Antrenament tactic**, rezolvarea fără puncte duplicate, seria comună și totalurile separate.
- Include preferințele moștenite și retry-ul după o scriere respinsă. `QuestProgressTest` verifică următoarea problemă nerezolvată după extinderea catalogului.

- `QuestCatalogTest` verifică 1.238 de poziții publice distincte și 24 de poziții independente. `TacticsCatalogTest` verifică dovada materială a celor 114 exerciții de Antrenament tactic și a lotului independent.
- `MainMenuLayoutTest` verifică titlurile și totalurile. `ChessComponentSuite` rulează fără emulator.
- `DocumentationGovernanceTest` și `ReleaseGovernanceTest` verifică linkurile locale, versiunea și secțiunea de descărcare.

La schimbarea catalogului material, rulați verificarea cheii și a amprentei pentru fiecare capitol afectat. Verificatorul reface și liniile publicate în `payoff-line`, inclusiv răspunsurile legale după ultima mutare. Amprenta continuă să urmărească cheia și rezultatul orizontului de trei semimutări.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/training.yaml chess-core/src/main/resources/training.sha256
node scripts/verify-tactics.cjs $chessJs atf-tests/src/test/resources/tactical-transfer-holdout.yaml atf-tests/src/test/resources/tactical-transfer-holdout.sha256
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/intermezzo.yaml chess-core/src/main/resources/intermezzo.sha256
```

</details>

</details>

## Suite JVM

[Profilul de acoperire MatchStore](../../atf-tests/README.md#acoperirea-persistenței) oferă exemplul JVM executabil pentru compararea testelor de persistență pe aceiași octeți de producție.

Când muți acoperirea mai devreme, păstrează o probă la granița fiecărui adaptor folosit în producție și exercită ramurile de decizie în teste unitare directe. Compară A (suita live), B (candidatul cu verificările existente) și C (candidatul cu teste unitare directe) pe aceleași fixture-uri. În studiile JVM folosește contoarele JaCoCo de ramuri și linii doar pentru clasele de producție vizate, cu fișiere de execuție noi și octeții claselor corespunzătoare. Exercită explicit erorile deoarece JaCoCo nu le numără ca ramuri. Raportează separat rezultatele, mutațiile negative deliberate și acoperirea. [Contoare JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/counters.html)

Verificarea dinamică de coaching aparține componentelor: `CoachingProofTest`,
`CoachingProofOracleTest` și `CoachingStabilityTest` acoperă șirurile forțate legale,
contabilizarea rezervei comune, dovezile întrerupte, compatibilitatea cache-ului și
protecția calificată a rădăcinii. Studiile păstrează nodurile obișnuite și recepția
separată a dovezii. Jurnalele vechi își păstrează forma inițială când câmpul dovezii
nu exista; citirea nu fabrică o calificare curentă. O frontieră tactică încheiată nu
înlocuiește controalele independente Stockfish sau măsurarea Elo în partide pereche.

| Intrare JUnit | Ce verifică |
|---|---|
| `ChessComponentSuite` | Regulile, pozițiile și problemele, progresul, partida, deschiderile, indiciile și geometria verificată în JVM. Include contractele de accesibilitate Web rulate prin Node.js. Rulează offline. |
| `ChessGovernanceSuite` | Boundary-urile surselor de producție, inventarul suitelor, rezultatele și diagnosticul din Extent, legăturile locale din documentație, politica AI și calificarea release-ului. |
| `ChessDiagramGovernanceSuite` | Subset Markdown/diagrame în pachet propriu, prin API-ul public de audit. Cele douăsprezece metode aparțin în continuare numai suitei primare `ChessGovernanceSuite`; nu combinați subsetul cu părintele pentru a număra o execuție suplimentară. |
| `ChessBenchmarkSuite` | Stockfish, liga offline și ancora Elo. Fiecare probă pornește când primește intrările documentate. |
| `ChessJvmSuite` | Intrarea Maven implicită. Rulează componentele și guvernanța; benchmarkurile cu dovezi externe rămân opționale. |


### Porțile dovezilor externe

`ChessJvmSuite` exclude metodele etichetate benchmark, astfel încât rularea curată nu deschide directorul personal de studiu. În `ChessBenchmarkSuite`, probele bazate pe recepții sunt activate numai dacă proprietatea directorului de ieșire nu este goală; altfel apar ca omise, nu ca aserțiuni trecute. Odată activată, proba cere revizia și amprentele fixate separat și respinge recepțiile lipsă, străine sau modificate.

| Probă | Proprietate de activare |
|---|---|
| Audit indicii Hard | `chess.hardHintStudy.output` |
| Publicare ligă Hard | `chess.hardLeague.output` |
| Studiu puzzle nativ | `chess.puzzleStudy.output` |
| Colecția auditului indiciilor | `chess.hintAudit.output` |
| Arhiva învățării și auditul final | `chess.learning.output` |

`SuiteGovernanceTest` verifică separarea suitei implicite de benchmarkuri și porțile intrărilor. Proba fără intrări invocă și clasele cu recepții, fără proprietăți, și cere omiterea cazurilor benchmark. Protocoalele studiilor dețin argumentele suplimentare de revizie și amprentă.

Din copia TMP, cu JDK 21, Maven și Node.js disponibil în PATH, rulați suita necesară. Alocă `$mavenRepo` separat în fiecare checkout paralel. [Configurarea depozitului privat](../../release-tools/README.md#build-și-comenzi)

```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
```

- În IDE, porniți clasa suitei ca test JUnit. Pentru un singur caz, folosiți clasa sau metoda direct, de exemplu `-Dtest=ChessMatchTest#historyPreservesCastlingAndEnPassant`.
- Folosiți un fișier Extent nou la fiecare rulare. `ChessJvmSuite` exclude toate cazurile `benchmark`; rulați `ChessBenchmarkSuite` separat, cu intrările documentate pentru colectarea sau replay-ul dovezilor externe.
- [Intrările JUnit](../../atf-tests/src/test/java/ro/atf/chess/suites)

JUnit omite probele cu dovezi externe când directorul lor de ieșire/recepții lipsește; `SuiteGovernanceTest` verifică poarta fiecărei clase sau metode. Furnizarea directorului activează proba, iar recepțiile lipsă sau modificate eșuează normal. Maven implicit nu execută metode benchmark. [Configurarea Stockfish, ligii și ancorei Elo](../board/ai-quality.md#control-la-fiecare-schimbare)

`AiLeagueBenchmarkTest` joacă cele 72 de partide ale ligii într-un pool de cel mult trei workeri și verifică separat replay-ul fiecărui rezultat; folosiți o cale TSV nouă în `-Dchess.league` și un Extent nou. Astfel, testul acoperă căutările simultane și păstrarea checkpoint-urilor fiecărui joc.

- `HardQuestTransferBenchmarkTest` rulează în `ChessBenchmarkSuite`. O probă cere soluția corectă pentru fiecare quest public și independent, folosind poziția și obiectivul.
- Cealaltă măsoară decizia adversarului Hard folosind numai poziția. Extent arată totalurile pe capitol, ratările și respectarea plafonului.
- Pragul de 39 la Antrenament tactic se aplică celor 48 de ID-uri din lotul înghețat. [Pragurile de regresie](../../atf-tests/src/test/resources/hard-quest-transfer.yaml)

- `SuiteGovernanceTest` compară planurile descoperite de JUnit. Fiecare metodă JVM cu audit aparține unei singure suite primare.
- Publicarea recepțiilor Android și TalkBack are intrări explicite. `DocumentationGovernanceTest` verifică fișierele și ancorele Markdown locale, inclusiv cele din feedback.

[RagCliEncodingTest](../../atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java) aparține suitei de guvernanță. Invocă CLI-ul compilat în JVM-uri separate și PowerShell 7.4+ (`pwsh` în PATH sau `chess.pwsh`), forțează pagini de cod vechi pentru stdout/stderr și compară octeții UTF-8 strict. Datele Unicode valide păstrează amprentele citărilor; proiectele invalide, ancorele lipsă și intrarea coruptă trebuie să eșueze fără recepție de succes. Extent păstrează comenzile, codurile de ieșire și octeții originali ai ieșirii/erorilor, fără emulator.

Auditul puzzle-urilor păstrează căutarea efectivă din aceeași apelare și distinge plafonul repertoriului de cel adaptiv, cu teste negative și praguri de precizie înghețate. [Contract și interpretare](hard-audit.md#auditul-puzzle-urilor-fără-obiectiv-transmis-adversarului)


## Schimbarea testelor față de o bază Git

- Comparați schimbarea cu SHA-ul complet al commitului revizuit. Folosiți un worktree Git din TMP, cu istoricul necesar.
- Verificarea citește separat HEAD, indexul și fișierele de lucru. O mutare apare ca ștergerea căii vechi și adăugarea căii noi.
- Se verifică și editările în interiorul unui test.

| Schimbare | Condiție |
|---|---|
| Adăugare independentă | Intră în inventarul și suita care îi corespund. |
| Editare a testului, resursei sau selectorului | Control cu baza, calea exactă, contractul și metoda ce îl verifică. |
| Ștergere sau mutare | Acord explicit de ștergere și test înlocuitor într-un fișier distinct. |
| Mutare din Android în JVM | Metoda trece în suita de componente și controlul identifică proba nativă păstrată. |

- În [registrul testChanges](test-changes.yaml), completați un control pentru fiecare cale existentă afectată. Indicați ID-ul, baza, calea sursă, calea înlocuitoare, clasa și metoda exactă, contractul păstrat și dreptul de ștergere.
- Când mutați o verificare nativă, adăugați calea și eticheta stabilă a verificării Android păstrate. Revizorul confirmă echivalența aserțiunilor și păstrează dovada Android pentru gesturi, randare, date Android sau restart real.
- Verificarea Git controlează selecția, execută metoda JVM și confirmă referința la controlul nativ.

```powershell
mvn test "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent"
```

- Setați valoarea reviewBase la SHA-ul complet al strămoșului comun ales pentru revizuire și testChangeExtent la o cale HTML nouă în TMP. Testul arhivează decizia și scrie separat Extent pentru metodele executate.
- O bază nouă cere reconcilierea registrului. Scoateți intrarea când revizia de bază include deja schimbarea.
- Preflight-ul de distribuție acceptă recepția pentru un candidat Git curat și o bază distinctă. [Preflight](../release/README.md#calificare-și-publicare)

## Raportare Extent

Rădăcina studiilor externe este `C:\work\sah`; execuțiile curente folosesc `.studii`, iar dovezile utile ale studiilor încheiate se agregă în `.studii/retained`. Păstrați sursele de producător neregenerabile, PGN/UCI, recepțiile și semnatarul protejat. Cache-urile Maven/Gradle regenerabile se elimină după inventar și salvarea bibliotecilor locale necesare. O mutare a worktree-urilor cere repararea și verificarea legăturilor Git; harta căilor istorice nu rescrie recepțiile originale.

- Un test JVM auditat care se încheie normal trebuie să evalueze cel puțin o aserțiune în **TEST BODY**. O comparație exclusiv în setup sau teardown produce FAIL în JUnit și în Extent.
- Eșecurile și întreruperile existente își păstrează diagnosticul. `ExtentGovernanceTest` verifică execuția directă și în suită.

În Extent, deschideți scenariul, **TEST BODY** și **Assertions** pentru a vedea valorile așteptate, valorile observate și rezultatul fiecărei comparații. Extensia măsoară execuția de la setup la teardown, apoi publică starea și diagnosticul JUnit. `ExtentGovernanceTest` verifică HTML-ul produs pentru PASS, FAIL, SKIP și pentru un caz fără comparații.

- Pentru cele două meniuri Android, fiecare checkpoint grupează acțiunea, comparația nativă și captura PNG încorporată. La reluarea unei partide, aserțiunea verifică poziția și evidențierea ultimei mutări în imagine.
- Verificați că aserțiunile se pot extinde și că amprentele corespund recepției, APK-ului, commitului și capturilor. O captură absentă, invalidă, substituită sau repetată între cele două ecrane produce FAIL cu diagnostic în HTML.
- `ExtentGovernanceTest` exercită publicarea offline. [Calificarea ediției](../release/README.md#calificare-și-publicare)

Pentru Analiza partidei, păstrați recepția nativă, identitatea APK-ului și raportul Extent. Verificați amprentele raportului și ale capturilor în dovezile ediției. [Calificarea ediției](../release/README.md#calificare-și-publicare)

- Captura UI Automation poate avea dimensiuni raster mai mici decât ecranul real al emulatorului. Comparațiile de pixeli proiectează dreptunghiurile din coordonate de ecran în coordonatele bitmapului folosind dimensiunile reale ale displayului; verificarea vizibilității elementelor rămâne bazată pe limitele native ale ferestrei. Astfel, redimensionarea capturii nu devine un fals eșec vizual.

### Identitatea recepțiilor și comparațiile evaluate

O comparație aparține ownerului, scenariului și fazei originale. Verificați rezultatul testului și celulele complete așteptate/observate; un PV legal, un fișier de artefact sau un număr potrivit nu înlocuiesc obiectivul cerut.

`ComponentQualification` respinge alt commit, altă rulare, suită, inventar de cazuri sau recepție brută care nu trece. `ReleaseGovernanceTest` furnizează negativele. `ExtentAudit` refuză un corp de componentă PASS fără aserțiuni auditate.

`ReportArtifactInspector.inspect(path, profile)` primește inventarul componentelor/dovezilor declarat independent. În Browser MCP, inspectați panoul Tests live selectat și ownerul său; template-urile sursă ascunse și copiile proiectate sunt DOM-uri separate. Închiderea părintelui ascunde subarborele, iar redeschiderea reface starea locală a disclosure-ului selectată anterior.

## Sanity Android

Rezervați emulatorul pentru contractele care cer Android. La calificarea release-ului, corelați recepțiile native cu APK-ul candidat și cu dispozitivul.

<details>
<summary>Pregătire, recepții de fază și verificări negative</summary>

- Chess Lab acceptă API 26 și versiunile ulterioare. Jocul și lecțiile folosesc navigarea de sistem pentru API 26–32 și callback-ul platformei de la API 33.
- Proba de analiză trimite comanda Înapoi prin Android după mutarea Hard și verifică revenirea în meniu cu partida păstrată. Lint verifică API-urile și resursele din APK.

- Verificați separat compatibilitatea surselor împachetate în aplicație:
  rulați `gradlew.bat :app:lintDebug` din `android`, în TMP. Maven verifică
  motorul pe JDK 21; build-ul Gradle și lint răspund la întrebări diferite
  despre compilare și API-ul minim. Proba nativă confirmă apoi comportamentul.

Pentru calificare, folosiți un emulator rezervat și curat. Din copia TMP,
setați `ANDROID_HOME` către SDK 36, încărcați identitatea de semnare și
construiți APK-ul de distribuție și instrumentarea lui.
[Semnare și calificare](../release/README.md#calificare-și-publicare)

```powershell
Push-Location android
.\gradlew.bat -Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest
Pop-Location
./scripts/run-android-sanity.ps1 -Adb adb -Serial <serial> -LeaseFile <registru-rezervare> -Distribution -SourceCommit <sha>
```

Runnerul refuză o instalare existentă a pachetului de distribuție.
Folosiți registrul comun de rezervare pe dispozitivele partajate. Varianta
cu alt ID de aplicație rămâne o probă de dezvoltare și nu califică APK-ul.

1. Prima instrumentare verifică meniul, culoarea, cele două trepte ale becului și încadrarea în română la font 1,3×. Rezolvă două poziții în Tactică și trece la a doua poziție nerezolvată din Antrenament tactic. În Mat în 2 observă mutarea înainte de apărare și pauza de cel puțin 650 ms. În Mat în 3 închide tabla cu a doua apărare în așteptare.
2. Runnerul oprește procesul. A doua instrumentare verifică răspunsul restant, pragul de cinci rezolvări, poziția și punctele restaurate în Tactică și reluarea celei de-a doua probleme nerezolvate din Antrenament tactic.
3. Extent cere un ID comun de rulare și PID-uri distincte pentru cele cinci faze. Verifică cele 58 de perechi ID–etichetă din `prepare`, cele 26 de comparații din `restore` și recepțiile de partidă. Diagnosticul apare lângă comparația nativă.

La modificarea instrumentării, sincronizați inventarul `prepare` și numărul de aserțiuni pe fază cu `AndroidSanityPublication`. Pentru a regenera raportul, copiați dovezile native într-un dosar nou și rulați `-Dtest=AndroidSanityPublication#publishBoardSanity` cu `-Dchess.android.receipt=<dosar>/prepare.txt` și `-Dchess.android.runId=<runId>`. Citiți `runId` din `execution.json`.

`AndroidReceiptTest` verifică offline randarea celor 58 de aserțiuni și respingerea unei aserțiuni lipsă, a unui ID duplicat, a unei etichete substituite și a unei faze din altă rulare. Proba de reluare verifică și respingerea unei etichete străine pentru Antrenament tactic, cu numărul total păstrat.

</details>

## Upgrade al progresului

<details>
<summary>Probe și limite — Upgrade al progresului</summary>

- Sanity-ul de distribuție pornește de la o instalare curată. Pentru proba separată de upgrade, porniți de la un emulator curat, verificați că cele două APK-uri au același certificat și instalați întâi ediția publicată.
- Creați progres, opriți procesul și instalați candidatul cu `adb install -r`. Verificați `versionCode`, timpul primei instalări, PID-urile și ID-urile problemelor, apoi comparați punctele, seria și apărarea rămasă în curs.

În componentă, `QuestStoreTest` verifică reordonarea și extinderea
capitolului cu același ID și punctaj, inclusiv refuzul acordării duble.
Restartul Android verifică restaurarea aceleiași instalări.
Doar instalarea peste o ediție existentă dovedește migrarea între APK-uri.

- La upgrade-ul de la 0.9.0 la 0.10.0, problema `mate-008` s-a redeschis la `23/500`, cu două rezolvări și 20 de puncte. În vechiul catalog avea rangul 3.
- Faza Android pentru restartul aceleiași versiuni verifică rangul 3 pentru datele pregătite în acea versiune. O probă de upgrade verifică ID-ul memorat și rangul lui din noul YAML.

Pe API 28, un profil de probă salvat de 0.9.0 a păstrat după upgrade 105 ID-uri rezolvate, 1.072 de puncte, seria de trei, încercarea asistată și mutarea finală salvată. La prima deschidere, Mat în 3 a executat a doua apărare restantă și a ținut **Următoarea** blocată până la mat.

- Verificați și un capitol de mat completat anterior. `mate-129`, `mate2-024nn` și `mate3-02YEp` rămân ultimele în capitolele lor, iar toate pozițiile noi din aceste capitole sunt înaintea lor.
- În APK-ul 0.10.0 publicat, Mat în 1 afișa `500/500` cu `102/500` rezolvate și **Următoarea** dezactivată. **Precedentă** deschidea problema de la `499/500`.

</details>

## Tabla de analiză dintr-o partidă

<details>
<summary>Probe și limite — Tabla de analiză dintr-o partidă</summary>

- `AnalysisLineTest` și workerul TeaVM citesc `contextual-analysis.json`. Cazurile fixează checkpointul, semimutarea vizibilă și orientarea pentru o partidă cu AI, o arhivă după abandon și o poziție de mat.
- Ele verifică ramificarea, respingerea unui cursor invalid și păstrarea sursei. Componenta cu mock-uri verifică revenirea la partidă și la declanșator, păstrarea marcajului studiului independent și ignorarea răspunsurilor întârziate după ieșire.
- [Contractele APK–Web](../../web/parity.md#contracte-și-probe)

Rulați din copia din TMP, cu `$site` din buildul Web.

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=AnalysisLineTest,ChessWebAnalysisStudyTest,ChessWebStudyShellTest#packagedWorkerSharesTheContextualAnalysisCasesWithTheJvm' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.study.bundle=$site" "-Dchess.extent=$report"
```

În sanity, deschideți o partidă la o mutare din istoric, deschideți tabla de analiză și reveniți. Verificați cursorul, orientarea și focusul. Cazurile de legalitate și persistență rămân în componente. [Tabla de analiză pe Web](../../web/README.md#studiu)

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
- În Extent consemnați densitatea și zona utilă de pe Android, viewportul Web și capturile pereche. [Lecțiile](../board/openings.md) · [Probele Studiu](../../web/README.md#studiu)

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

`ChessGameBotSessionTest` verifică profilul și culoarea după restaurare, proprietatea turei și respingerea unei replici duplicate. `ChessWebBotPublication` publică proba Edge la `/chess/` și compară mutarea livrată de worker cu JVM. [Sanity Web cu AI](../../web/README.md#partida-cu-ai)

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

`ChessMatchTest` verifică reluarea din fiecare poziție a unei partide terminate, salvarea variantei noi, rocada, en passant și repetarea poziției. `GameReviewTest` verifică matul ratat, variantele comparate, transpoziția ECO, schimbarea categoriei la configurarea pragului, anularea și estimarea din perspectiva jucătorului. `GameReviewGovernanceTest` verifică valorile implicite, bugetul, reperele Elo și legalitatea liniilor importate. [Metodă, interacțiune și praguri](../board/game-review.md)

- Pentru geometrie, `GameReviewLayoutTest` verifică pătratul maxim, comenzile fixe și spațiul rămas explicației în profiluri portret compacte și late, inclusiv cu text mai mare. Același calcul poziționează tabla în teoria deschiderilor și în **De ce?**.
- `GameReviewGraphLayoutTest` verifică selecția din centrul fiecărui punct pe grafice înguste și partide lungi, rotunjirea între puncte, capetele și cazurile fără lățime utilă. `GameReviewTimelineTest` verifică alinierea cu partida, dispariția deschiderii după prima navigare, limitele cursorului, saltul la moment-cheie, parcurgerea variantei și revenirea la poziția jucată fără modificarea istoricului.

- Pentru integrarea nativă, rulați `run-android-sanity.ps1 -GameReviewOnly` după construirea variantei `sanity`. La calificarea APK-ului folosiți `-Distribution -GameReviewOnly -SourceCommit <sha>`.
- Prima fază are 23 de aserțiuni și cinci capturi, inclusiv selecția semimutării 184 din partida de 185. Fazele **De ce?** și reluare adaugă șapte aserțiuni și patru capturi.
- Ele verifică fereastra pe tot ecranul, tabla fixă în ambele linii și ambele evaluări cu adâncimea. **Înapoi** păstrează mutarea și zona vizibilă din istoric.
- Proba verifică și anularea, redeschiderea după oprirea procesului și continuarea separată cu arhiva intactă. Publicați `android-game-review.html` din `game-review.txt` cu `-Dtest=AndroidSanityPublication#publishGameReviewSanity` și `-Dchess.android.receipt=$receipt`.
- Păstrați recepțiile și capturile celor trei faze împreună. Extent verifică identificatorul comun de rulare, PID-urile distincte la reluare, identitatea APK-ului și a dispozitivului și amprenta fiecărei capturi.
- [Semnare și calificare](../release/README.md#calificare-și-publicare) · [Comportamentul review-ului](../board/game-review.md#navigarea-în-review-și-variantele-recomandate)

`GameReviewTimelineTest` acoperă matul permis și ratat, promovarea la damă și la turn, captura decisivă, schimbul compensat, orizontul inegal și liniile vechi invalide. `MatchStoreTest` verifică restaurarea marcajului după redeschiderea stocării, continuarea separată și invalidarea când se schimbă identitatea. `AndroidReceiptTest` respinge o captură substituită, o fază preluată din altă rulare și un restart raportat cu același PID.

`GameReviewTest` reconciliază tabelul cu mutările individuale, inclusiv zerourile și rolurile inversate când jucătorul are negrul. `MatchActionsTest` verifică refuzul, redeschiderea rezultatului salvat, mutarea din istoric și respingerea unei salvări care suprascrie un mat. [Fluxul jucătorului](../board/README.md#partidă-cu-calculatorul)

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
  fazei de joc din directorul părinte. [Utilizare](../board/README.md#tablă-de-analiză)

- `-MatchMenusOnly` rulează cele două meniuri pe aceeași instalare. Pentru probe separate de dezvoltare, folosiți `-MatchSlotsOnly` sau `-MatchArchiveOnly`.
- Publicați cu `AndroidSanityPublication#publishMatchSlotsSanity` sau `#publishMatchArchiveSanity` și recepția fazei. Extent leagă aserțiunea, captura încorporată și amprenta ei de același pas Android.
- Identitatea execuției include procesul, commitul, amprenta APK-ului pentru distribuție și un ID nativ de rulare. `-MatchMenusOnly` folosește același ID pentru Saved și Finished; probele separate generează fiecare un ID. Extent respinge marcajul nativ lipsă sau substituit și fazele din rulări diferite. [Partide salvate și încheiate](../board/README.md#partidă-cu-calculatorul)

</details>

## Redare comună pe ecran compact

<details>
<summary>Probe și limite — Redare comună pe ecran compact</summary>

Rulați `scripts/run-android-sanity.ps1 -Distribution -ReplayCompactOnly -SourceCommit <sha>` după build-ul semnat în TMP. Proba configurează profilul portret 720 × 1280, 320 dpi, font 1,3×, pornește aplicația în română și apoi în engleză, cu date de test independente, și restaurează profilul emulatorului la final.

În fiecare limbă, deschide un traseu din Teoria deschiderilor și ambele variante din **De ce?**, urmărește comenzile și textul, derulează explicația și revine la poziția de pornire. Verifică dreptunghiul tablei și al săgeților la schimbarea variantei și a pasului. Testele JVM păstrează acoperirea geometriei și a cursorului fără emulator.

- Publicați raportul cu `-Dtest=AndroidSanityPublication#publishReplayCompactSanity` și `-Dchess.android.receipt=<recepția RO>`. `android-replay-compact.html` include cele 12 aserțiuni și patru capturi.
- Raportul cere ambele limbi și același APK, commit, profil, dispozitiv și ID de rulare, cu procese distincte. [Calificarea ediției](../release/README.md#calificare-și-publicare)

</details>

## Proba TalkBack

<details>
<summary>Probe și limite — Proba TalkBack</summary>

1. Activați TalkBack pe emulator. În **Mat în 1**, deschideți **Indiciu**, apoi **Arată mutarea**. Atingeți culoarea la mutare și glisați de două ori spre dreapta prin intrarea tactilă a emulatorului. După fiecare gest, capturați evenimentul Android `TYPE_VIEW_ACCESSIBILITY_FOCUSED` și cadrul cu focusul. Repetați după **Întoarce tabla**. [Intrarea tactilă a emulatorului](https://developer.android.com/studio/run/emulator-console)
2. Folosiți o poziție deterministă cu negrul la mutare și regina neagră pe d8, apoi navigați la h4 cu oricare culoare jos. Înregistrați dispozitivul, API-ul, evenimentele de focus și capturile în execuția Extent. Nu reutilizați rezultatul altei rulări.
3. `QuestHintTest` verifică proiecția în ambele orientări. Sanity-ul verifică actualizarea legăturilor native. Proba glisărilor are propriul raport și folosește evenimentele de focus ca dovadă.

Pentru republicare, rulați `TalkBackPublication#publishTalkBackGestures` din copia TMP și indicați logul prin `-Dchess.talkback.gestures`. Logul unei singure probe conține evenimentele `J7FocusProbe` și markerii `J7ProbeMarker`, de la `BLACK_ANCHOR_START` la `WHITE_DESTINATION_END`. În același director puneți `emulator.json`, capturile `BLACK-color.png`, `BLACK-PIECE.png`, `BLACK-DESTINATION.png` și echivalentele `WHITE-*`.

- Pentru vorbire, activați **Display speech output**. La a cincea rezolvare, comparați mesajul unic de mat și prag cu ce se anunță după întoarcere, revenirea din meniu și repornire.
- Păstrați PCM-ul sintetizat numai pentru investigarea vorbirii; înregistrați textul anunțat și tranzițiile focusului în execuția Extent curentă.

### Game Review

- Activați TalkBack și **Explore by touch** pe emulator. Rulați fazele native `talkback-review-ro` și `talkback-review-en` din copia TMP.
- Fiecare folosește aceeași partidă arhivată. Focalizați graficul, apoi mutarea selectată.
- Intrați în **De ce?** și reveniți prin **Înapoi**. Verificați focusul pe butonul de deschidere și semimutarea salvată.

Pe API 28, TalkBack 7.2 a sintetizat o dată pe limbă poziția 3 din 4 și scorul albului de 0 la sută. Proba a capturat audio și la mutarea selectată și la revenirea pe **De ce?**. `GameReviewGraphLayoutTest` verifică offline același punct al graficului și formatarea scorului. [Cititorul de ecran Web](../../web/README.md#cititorul-de-ecran-în-analiza-partidei)

- Pentru auditul vorbirii, rulați `TalkBackPublication#publishGameReviewTalkBack` cu `-Dchess.talkback.review` către directorul `run-<id>`. Pentru fiecare limbă, păstrați în același director recepția nativă, metadatele execuției și cele trei capturi.
- Jurnalul comun `talkback.log` conține limitele acțiunilor `J7ReviewProbe` și recepțiile `J7ReviewSpeech` cu text și audio PCM acceptat de observator pentru procesul TalkBack. Extent verifică identitatea, digesturile și anunțurile în fiecare interval.
- [Proba Web](../../web/README.md#cititorul-de-ecran-în-analiza-partidei)

[Tabla de joc](../board/README.md) · [Procesul de release](../release/README.md)

### Studii de puzzle cu Hard nativ

`HintCandidateCoverageTest` verifică cele patru rădăcini siciliene, scorurile brute, siguranța damei, contraexemplele, fallback-ul și bugetele mici. `StockfishFenAuditTest` verifică originea FEN, contoarele și respingerea proiecțiilor împrumutate. [Procedură, inventar și limite](hard-puzzle-study.md)

`NativeMateDefenseBenchmarkTest` recalculează offline toate problemele de mat contra tuturor apărărilor legale și reutilizează `NativeMateAudit` cu componentele țintite. [Comenzi și limite](hard-puzzle-study.md#calificare-și-pașii-următori)

Corecția ofertei acceptate din Spaniolă este protejată de `RuyReplyTest`, inclusiv
contraexemplele scandinave de transfer și admiterea legală în oglindă.
`ScotchWitnessTest` păstrează următorul martor independent de rădăcină și mat.
`RuyComparisonBenchmarkTest` și `ScotchContinuationBenchmarkTest` păstrează explicit
roșie calitatea continuărilor încă nerezolvate; nu sunt aserțiuni verzi de componentă
sau parcursuri în emulator. [Metoda auditului](learning-archive.md)

`ScotchPromotionEvidenceTest` acoperă offline promovarea liniei complete și
substituirea sursei, cu toate cele 28 de faze brute H17/H19 ale unei reparații respinse.
Reutilizează `CoachingLineEvidence` la publicarea studiului.
`ScotchReviewClassificationBenchmarkTest` adaugă clasificarea efectivă pe o mutare
la scopurile runtime nerezolvate.
[Admiterea rădăcinii și a liniei complete](learning-archive.md#admiterea-rădăcinii-și-a-liniei-complete)

</details>

## Antet și navigare comune

<details>
<summary>Probe și limite — Antet și navigare comune</summary>

Politica Java `UiChrome` deține dimensiunile logice ale comenzilor, destinațiile contextuale Înapoi și zona centrată de navigare. `ChessHeader` și `CenteredControls` o aplică pe Android; `GenerateUiChrome` exportă constantele și destinațiile către adapterul Web. Titlurile încep lângă Înapoi, ocupă cel mult două rânduri și păstrează ținta Înapoi de 48 dp/pixeli CSS. Opțiunile stau în dreapta, iar meniul urmărește butonul în interiorul ferestrei. Un meniu scund are propria derulare.

Analiza partidei folosește pe Web un antet cât lățimea ecranului în pagina flex. Fără această lățime, antetul se micșorează până la titlu și butonul Înapoi, iar grupul apare centrat. La 390 pixeli CSS și text 130%, recepția din browser verifică marginea stângă și limitele titlului. Antetul Android păstrează marginea inițială de 16 dp. `NavigationGovernanceTest` verifică declarațiile ambelor adaptoare; recepția din browser verifică geometria randată și include capturile în Extent.

Bifa din joc afișează **AI** pe lățimi compacte și păstrează numele accesibil complet și starea selectată. Navigarea mutărilor este centrată și limitată la 384 de pixeli logici. Ecranele păstrează comenzile, varianta selectată, cursorul fiecărei linii și partida salvată. Mărirea textului nu micșorează ținta tactilă. Înapoi din reluare revine la sursă; din problemă revine la capitole; din lista capitolelor revine acasă.

`ui-chrome-cases.json` este executat de `UiChromeParityTest` pe JVM și de `chrome-contract.test.mjs` pe Web. Acoperă ferestre înguste, compacte, cu densitate fracționară, peisaj, desktop și scunde, inclusiv text 1,3×. Deriva generării, destinațiile greșite și meniul în afara ferestrei resping componentele. Sanity nativ verifică antetul real, capturile și comenzile; MCP verifică adapterul Web randat. Separă aceste observații de geometria pură.

Meniul nativ trebuie să-și măsoare conținutul intrinsec înaintea alegerii limitelor ancorate, apoi să folosească un layout explicit al copilului în propria zonă de derulare. Verificați explicația închisă înaintea suprapunerii; după deschidere comparați limitele neschimbate ale tablei și doar pixelii neacoperiți. Aliniați explicațiile mărite sus, astfel încât fereastra internă să nu înceapă la mijlocul textului rezervat. **AndroidAdapterApiTest** respinge apelul **Stream.toList()** observat în Java pentru adaptor și instrumentare; **Collectors.toList()** rămâne compatibil cu proba API 28. Această protecție sursă restrânsă completează execuția nativă.

Pentru randare pereche, folosiți `1.e4 c5 2.c3 h5` la întoarcerea din istoricul deschiderii la linia Alapin jucată și `1.f3 e5 2.g4 Qh4#` pentru analiză și De ce. Fiecare adaptor consemnează poziția sursă, varianta selectată, cursorul, comenzile legale și starea la întoarcere. Un fixture comun sau rezultatul workerului nu califică o observație nativă/browser lipsă.

`GenerateUiChrome` trebuie să reproducă exact modulul urmărit înainte de calificare. Eșecul compilării motorului nu poate fi ascuns de împachetarea UI: la reutilizare exclusiv UI, consemnează separat commitul și amprenta motorului calificat. [Matrice APK–Web](../../web/parity.md) · [Proces de release](../release/README.md)

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Policy["Politică Java<br/>pentru antet"] -->|limite native| Android["Vederi Android"]
    Policy -->|constante generate| Web["DOM și CSS Web"]
    Cases["Cazuri comune"] -->|verificări JVM| Android
    Cases -->|verificări Node| Web
```

<details>
<summary>Legendă — politică comună și dovezi din adaptere</summary>

- Politica furnizează dimensiuni și destinații.
- Cazurile comune verifică ambele proiecții; capturile native și MCP verifică randarea.
- Regulile jocului, bugetele AI și salvarea rămân la responsabilii existenți.

</details>

</details>

## Componente pentru reutilizarea analizei

- **OpeningReferenceComponentTest** parcurge fiecare cadru al catalogului actual fără furnizor de căutare live, verifică liniile legale și deltele albului și respinge producătorul expirat, prefixele duplicate și PV-urile ilegale. O intrare finală eliminată trebuie să apeleze furnizorul live exact o dată. Controlerul Web simulat verifică și eticheta localizată de referință, proveniența și parcurgerea fără cerere nouă.
- **ReviewJournalComponentTest** folosește comparații native reale și tranzacții de preferințe: paritate la agregare, restart, lucru lipsă, eliminarea ramurii schimbate, politică/versiune coruptă, dovezi ilegale, proprietar înlocuit, commit eșuat și oprirea colectorului. Comparațiile brute complete rămân separate de contextul clasificării finale.
- **ReviewProgressWebComponentTest** rulează opt cazuri Node cu workeri/stocare controlate: retenție, salvare expirată, așteptarea aceluiași calcul, reunire, barieră de salvare durabilă, eșec/reîncercare și păstrarea lucrului parțial. Wrapperul existent al deschiderilor rulează toate cele 26 cazuri de controler. Ambele publică aserțiuni auditabile prin ATF Reporting. Nu implică browser sau emulator.

- **ReviewIncrementalPersistenceComponentTest** leagă colectorul real din fundal de MatchStore. Verifică o comparație nativă salvată pe mutare, întreruperea după semimutarea doi, reluarea cu doar două salvări lipsă și agregarea scorurilor memorate fără un nou apel de calcul. Recrearea stocării simulează restartul în componentă; nu pretinde o probă de proces Android.

- **HintSelectableLinesComponentTest** verifică toate cadrele măsurate, redarea cu una/două/trei linii și respingerea celui de-al patrulea candidat înainte de sloturile native. Șase cazuri DOM suplimentare verifică fiecare tab, starea selectată și cursorul independent în ambele limbi; păstrează toate comparațiile anterioare. [Convențiile surselor](../board/analysis-sources.md)

- Cele două cazuri de dimensionare a redării folosesc lățimi sursă controlate de 288, 344, 468 și 592 px. Cer o singură captură la deschidere, geometrie stabilă între taburi/pași, o captură nouă la redeschidere și eliminarea suprascrierii pentru dialogurile obișnuite. Controalele CSS păstrează limita tablei lecției și admit doar chenarul redării. Încadrarea reală în pixeli se verifică separat prin MCP.

- Contractul layoutului redării ține toate selectoarele de indicii pe un rând la lățimile sursă de 288, 344, 468 și 592 px. Butoanele împart lățimea, păstrează ținta de atingere și eticheta pe un rând; regula globală de împachetare rămâne pentru colecțiile fără legătură. Aceasta este dovadă CSS/componentă, nu captură randată.

Rulează din checkout-ul izolat cu JDK 21 și Node; alege un director extern pentru TMP și Extent.

```powershell
$env:TMP = $workRoot
$env:TEMP = $workRoot
mvn -pl atf-tests -am test '-Dtest=OpeningReferenceComponentTest,HintSelectableLinesComponentTest,ReviewJournalComponentTest,ReviewIncrementalPersistenceComponentTest,ReviewProgressWebComponentTest,ChessWebOpeningStudyTest,GameReviewTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/analysis-reuse.html"
```

Compilează Android și TeaVM după modificarea codului comun. Recepțiile componentelor și compilării acoperă propriile limite; randarea APK/Web, restartul fizic și cota reală a browserului cer probe de platformă selectate separat. [Datele deschiderilor](../board/openings.md#referințe-măsurate-pentru-deschideri) · [Contractul jurnalului](../board/game-review.md#lucru-persistent-pe-fiecare-mutare)

[API-ul de audit și extragerea pachetelor](../../atf-tests/README.md) definesc limita compatibilității și rularea suitei focalizate.
