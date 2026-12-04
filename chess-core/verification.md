# Verificarea motorului

## Pe scurt

Aici se aleg verificările de legalitate, indicii și forță măsurată. Componentele folosesc poziții fixe. Analiza independentă și partidele pereche au intrări și recepții proprii. [Strategia de testare](../docs/testing/README.md)

## Motor și proiecție

<details>
<summary>Native Hard și Lite — protocoalele măsurării</summary>

- [Statusul Native Hard](../docs/testing/engine/hard-status.md) separă matele cu toate apărările, conversia materială și instantaneul Elo pereche.
- [Native A/B și Elo](../docs/testing/hard-ab-elo.md) guvernează viteza/forța, observațiile profesorului, transferul și ratingul; algoritmul, bugetul și timpul sunt experimente separate.
- [Frontiera în șah](../docs/testing/engine/search/native-forcing-frontier.md) separă cheia corectă de PV neînchis, cu dovadă Stockfish portabilă și negative.
- [Diagnosticul celor patru profiluri](../docs/testing/engine/calibration/four-profile-calibration.md) adaugă Lite, catalogul curent, continuări tehnice și obiective nerezolvate. [Reperul mai mare al celor trei profiluri](../docs/testing/engine/calibration/current-profile-calibration.md) păstrează 300 de jocuri și incertitudinea sa.
- [Fiabilitatea și calibrarea adversarului Lite](../docs/testing/engine/calibration/lite-opponent.md) separă decizia fără scor de coaching exact, reproduce opririle și verifică pilot/final în maximum 100 jocuri.
- [Recalibrarea separată a ancorei](../docs/testing/engine/calibration/four-profile-calibration.md#recalibrarea-separată-a-ancorei) măsoară Basic cu o ancoră mai slabă și reduce cenzurarea Lite prin pilot separat, lot final fixat, componente negative și replay brut. Pilotul și finalul împart plafonul de 100 partide.
- [Studiul celor șase copii](../docs/testing/engine/search/hard-continuation-copies.md) separă bugetul, orizontul și reutilizarea; câștigul, regresia și referința invalidă au porți distincte.
- [Cache pe decizie](../docs/testing/engine/search/hard-cache-reuse.md) separă corectitudinea, nodurile, CPU și meciul corectat; importul nu este apel Native nou.
- [Curarea training-060](../docs/testing/engine/puzzles/training-060-curation.md) păstrează sursa/progresul și verifică promovările prin dovadă brută portabilă și componente negative.

</details>

<details>
<summary>Dovezi pentru deschideri și repertoriu</summary>

Variația deschiderilor este guvernată de [OpeningVarietyTest](../atf-tests/src/test/java/ro/atf/chess/OpeningVarietyTest.java): întregul catalog redactat, decizii native la toate nivelurile, eșecuri de persistare atomică, salvări vechi, istoric și înlocuirea sloturilor. Indiciul aceleiași poziții și analiza finală trebuie să fie identice între alegerile partidelor. O partidă auditată nouă măsoară separat calitatea transferului față de aceste contracte deterministe de componentă.

Schimbările repertoriului cer propria verificare a domeniului: fixează rădăcina verificată independent și toate semimutările PV oferite, compară replicile adverse libere la H17/H19, păstrează orizontul și alocația de noduri și include un context unde aceeași mutare de piesă este bună. O corecție de poziție exactă nu trebuie raportată drept câștig general de căutare ori Elo. [Exemplu nativ și dovadă independentă](../atf-tests/src/test/java/ro/atf/chess/NimzoRepertoireTest.java)

</details>

<details>
<summary>Probe și limite — Motor și proiecție</summary>

Verificați în JVM legalitatea mutărilor, proiecția tablei și soluțiile din cataloage. Comparați mutările cu oracolul independent chess.js.

<details>
<summary>Reguli, oracole pentru cataloage și comenzi de regenerare</summary>

`ChessComponentTest` verifică poziția inițială, orientarea și legalitatea, cu oracole independente. Cazurile includ numărul pozițiilor la primele trei mutări individuale, rocada, en passant, promovarea și matul.

`BoardPanelLayoutTest` verifică geometria panoului pentru ferestre înalte, scunde și etichete mai înalte. Dimensiunea tablei se calculează din spațiul rămas după măsurarea ambelor etichete.

- `MainMenuLayoutTest` verifică ordinea celor șase capitole, textele RO/EN și derularea într-o fereastră scundă. `QuestStepTest` verifică piesele și culoarea la mutare înainte și după apărare, reluarea și blocarea navigării până la rezolvare. Acoperă și redarea unui mat alternativ din catalog, cu explicația lui, plus revenirea la linia de referință pentru date vechi sau invalide.

- `QuestCatalogTest` enumeră fiecare mutare legală pentru toate cele 500 de probleme și cere o singură soluție de mat. O probă separă șahul cu apărare de mat.
- O altă probă verifică patul, rocada prin șah și captura en passant care ar expune propriul rege. Amprenta completă a mulțimilor de mutări se compară cu [`quest-oracle.yaml`](src/main/resources/quest-oracle.yaml), produs de `chess.js` 1.4.0.

`QuestCatalogTest` recalculează din YAML ordinea strict crescătoare a problemelor Mat în 1 și verifică pozițiile repetate în cataloage. Cazurile negative acoperă un mat alternativ, o temă incorectă, un ID retras, o poziție apropiată cu aceeași soluție și copii obținute prin simetrie. `QuestProgressTest` verifică reluarea după reordonare și retragerea unei poziții fără creditarea înlocuitoarei.

`QuestHintTest` verifică pentru toate cele 500 de probleme că prima treaptă expune exclusiv plecarea, iar a doua destinația validată de motor. După apărarea adversarului, indiciul trebuie să folosească următoarea poziție. `QuestProgressTest` verifică pragurile după reluare și reordonare, idempotența rezolvărilor și finalul unui catalog de altă lungime.

- `MateExplanationTest` confruntă pentru toate cele 500 de probleme piesele care dau șah și explicațiile câmpurilor de fugă cu amprenta produsă de chess.js. Probele pentru `mate-101` și `mate-102` folosesc pozițiile din catalog și verifică faptul că pornesc în șah, indiciile și fiecare apărare legală. O probă separată cere o apărare legală după un șah care lasă adversarului mutări.

```powershell
./scripts/update-mate-one-order.ps1 -ChessJs $chessJs
```

Setați `$chessJs` la fișierul CommonJS din pachetul extras chess.js 1.4.0. Verificatorul citește versiunea din `package.json`. Motorul independent rulează în TMP și nu intră în APK. [chess.js](https://github.com/jhlywa/chess.js/tree/v1.4.0) · [Regenerarea ordinii și a dovezii](../docs/board/quest-curation.md#configurarea-capitolelor)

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

[VirtualLegalityComponentTest](../atf-tests/src/test/java/ro/atf/chess/VirtualLegalityComponentTest.java)
și [RayOccupancyComponentTest](../atf-tests/src/test/java/ro/atf/chess/RayOccupancyComponentTest.java)
oferă opt teste de componentă. Compară listele complete și ordonate de mutări
legale și tactice, șahul și rezultatul, cheile de repetiție și tablele rezultate cu
[LegalityReferencePosition](../atf-tests/src/test/java/ro/atf/chess/LegalityReferencePosition.java)
și [LegalityReferenceRules](../atf-tests/src/test/java/ro/atf/chess/LegalityReferenceRules.java),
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
[contracte de păstrare a regulilor](../docs/board/ai-quality.md#legalitatea-poziției-și-ocuparea-tablei);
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

[Frontiera indiciului](../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java) · [Contractele deschiderilor](../atf-tests/src/test/java/ro/atf/chess/OpeningPlayTest.java) · [Paritatea rejucării Web](../atf-tests/src/test/java/ro/atf/chess/WebHintReplayComponentTest.java)

`HintRecaptureRegressionTest` protejează comparația forțantă captură de pion/piesă, indiciul corect precedent, identitatea cache-ului încălzit/rece/dezactivat, schimburile întrerupte și YAML plafonat. [Corecția Caro–Kann măsurată](../docs/board/ai-quality.md#indiciul-carokann-și-verificarea-recapturii-după-pionul-cu-șah)

`HintQueenRecaptureTest` protejează atacul italian de dezvoltare asupra damei, recaptura legală de pion, cache-ul separat al seminței/comparației, păstrarea orizontului complet la întrerupere, identitatea tablei manuale/atingerii și ofertele corecte de damă. Dezactivarea limitei trebuie să reproducă vechiul indiciu. [Corecția italiană măsurată](../docs/board/ai-quality.md#recaptura-damei-și-continuitatea-indiciului-italian)

`HintPinSupportTest` guvernează departajările defensive ale scorurilor exacte egale, apărarea sigură a unei piese ușoare legate relativ, contraexemplele, ambele culori, prioritatea numerică, istoricul păstrat și calea comună de indiciu manual/partidă. Ținta rămâne H5 la 200k, cu −21/−21 cp neschimbat. [Audit sicilian](../docs/board/ai-quality.md#egalități-exacte-în-siciliană-și-apărarea-piesei-legate)

### Colecția offline de indicii

`HintAuditSessionTest` validează planul versionat, reluarea întregului istoric,
ancorele de încredere, materialul efectiv, rangurile indisponibile și protecția
ieșirii cu mock-uri. Metoda benchmark cu etichetă separată înregistrează trasee
scurte reale și bugete comparate din aceeași poziție, printr-un apel pe decizie.
Raportul Extent păstrează identitatea sursei, checkpoint-urile, FEN, variantele
oferite și comparate, replicile, adâncimile și nodurile efective. [Rulare și interpretare](../docs/testing/engine/hint-audit.md)

`HardHintAuditedGameTest` leagă jocul nativ, indiciile publice și bara la fiecare checkpoint. `StockfishStudyAuditTest` respinge UCI brut, rădăcini, istorii, orizonturi și identități de oracol modificate. `HardHintStudyBenchmarkTest` publică offline colecția înregistrată cu verdicte separate de integritate și calitate șahistă. [Audit pereche și publicare](../docs/testing/engine/hard-hint-study.md)

### Auditul nativ al partidelor Hard

Fiecare semimutare, inclusiv replica adversarului, cere analiza efectivă Hard cu istoric. Componentele resping recepții lipsă sau străine; publicatorul benchmark rejucă dovezile înainte de Elo și Extent. [Protocol, comandă și interpretare](../docs/testing/engine/hard-audit.md)

Porniți altă campanie doar după ce un candidat numit schimbă o ratare păstrată printr-un mecanism general. Comparați întâi minimax independent, limite TT înguste/complet deschise, cache rece/cald, repetiții, ieșiri legale din șah și întreruperi. Problemele izolează cauza, păstrând etapele, sacrificiile și apărările. Înghețați familii noi înainte de profesor; cereți linie completă și conversie înainte de duel. Separați WDL/CP/mat de ΔElo și păstrați neterminatele. Alocarea redusă nu dovedește viteză, nici mai mult lucru cu aceleași alegeri forță. [Priorități și controale consultate](../docs/feedback/hard.md)

### Analiză Stockfish și transport Android

- [Calificarea Stockfish](../web/stockfish.md#verificare) separă componente, transport gazdă, WASM și APK real. ChessWebStockfishTransportTest importă aserțiunile originale Node și respinge recepțiile străine/goale. Validarea comună nu declară Android trecut. Native Hard rămâne independent.

Fațada [StockfishCoaching](src/main/java/ro/atf/chess/StockfishCoaching.java) și transportul [StockfishTransport](src/main/java/ro/atf/chess/StockfishTransport.java) sunt separate de adversarul Native. Partida, tabla manuală, deschiderea și review-ul cer FEN/istoric complet, identitate exactă de sursă/opțiuni și PV legale. Comparațiile liber/jucat au adâncime comună încheiată, fără limite amestecate sau lot MultiPV parțial. PV mai lungă nu dovedește forță; căutarea încheiată nu este dovadă exhaustivă, iar plafonul cerut nu este lucrul consumat.

Componentele `StockfishCoachingComponentTest`, `AndroidStockfishCoachingTest` și `ExternalEngineAnalysisTest` verifică istorice, cohorte complete, anulare, arhive și perspectiva WDL. Stockfish blocat permite adversarului Native programat independent să încheie cu aceeași mutare, orizont și lucru. Proba Web compilată verifică și ea această graniță cu adversarul Java real. Extent păstrează numerele și aserțiunile rulării; componentele nu califică randarea Android.

`StockfishNativeTransportTest` este probă host reală activată prin `chess.stockfish.executable` și `chess.stockfish.receipts` extern. PASS-ul propriu păstrează transcriptul, indicii/review validate și închiderea procesului. Sursa, digestul și UCI `position`/`go`/`info`/`bestmove` rămân auditabile; binarul host nu substituie pachetul Android.

Android țintește API 26 pe ARM64, x86_64 și ARMv7, cu Stockfish Lite 19 local și rețeaua mică compatibilă. Verificați [manifestul](../android/app/src/main/assets/stockfish/manifest.json), pinii binar/sursă/date pe ABI, notificările GPL și [controlul Gradle](../android/stockfish-package.gradle). Build/lint trec separat pentru [contractul deciziei adversarului](../docs/testing/engine/calibration/lite-opponent.md); licența și rețeta își păstrează octeții fixați. APK-ul nou cere acceptarea nativă proprie. APK-ul identificat trebuie să pornească motorul și să exercite partidă/tablă/deschidere/review, anulare și restart, cu UCI, aserțiuni și capturi; fără PASS dispozitiv dedus din componente sau host.

Persistența are domenii explicite: Web și Android reiau durabil comparațiile externe complete pe semimutare. Spațiul Android `stockfish-work` este separat de cache-ul RAM de 64 de intrări, recepțiile de diagnostic și arhivele finale. `StockfishReviewPersistenceComponentTest` verifică recuperarea, istoricul/furnizorul schimbat, datele corupte și scrierea refuzată. `ReviewControlsLayoutTest` verifică geometria compactă; sanity-ul nativ în două procese observă separat Lite împachetat și randarea la font 1.3. [Acceptare APK](../docs/testing/android/apk-review.md) · [Contractul stocării](../web/stockfish.md#analize-salvate)
</details>
