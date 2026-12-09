# Paritatea și recuperarea analizei partidei în APK

Android și Web derivă categoriile mutărilor, precizia, comparația jucător–AI, punctele graficului și ramurile din modelul comun `GameReview`. Stockfish Lite furnizează observații exacte liber/jucat la aceeași adâncime completă. Nivelul adversarului Native și politica sa Elo rămân independente; analiza externă incompletă nu este completată cu Native.

## Lucru incremental

Colectorul Android din fundal și analiza partidei în curs sau încheiate folosesc aceeași pregătire durabilă. O arhivă finalizată se deschide direct. Analiza tablei de studiu se face la cerere, fără ID de partidă pentru persistență.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Restaurarea și salvarea analizei exacte Stockfish
    accDescr: Colectorul restaurează prefixul compatibil, pregătește perechile lipsă la adâncime comună și publică progresul după salvarea fiecărei perechi.
    Input["Partidă + furnizor"] -->|restaurează| Prefix["Prefix verificat"]
    Prefix -->|de la primul gol| Missing{"Lipsește un pas?"}
    Missing -->|da| Search["Liber + jucat"]
    Search -->|adâncime comună| Commit["Scrie perechea"]
    Commit -->|durabil| Progress["Publică progresul"]
    Progress -->|pasul următor| Missing
    Missing -->|nu| Report["Compune raportul"]
    Search -->|fără adâncime| Stop["Oprește pregătirea"]
    Commit -->|scriere refuzată| Stop
```

<details>
<summary><strong>Legendă — restaurare, persistență și finalizare</strong></summary>

- Spațiul de lucru leagă ID-ul stabil al partidei și checkpointul așteptat. Jurnalul verifică separat checksum-ul, poziția inițială, mutările și proveniența motorului. Fără date salvate, pornește de la zero. Datele corupte sau străine sunt respinse. O ramură validă păstrează prefixul comun exact.
- Fiecare pereche păstrează CP sau mat, WDL, PV-urile legale complete și costul observat la cea mai mare adâncime comună finalizată. După deschiderea motorului instalat, un jurnal complet trece direct la agregare, fără căutare UCI.
- Colectorul afișează întâi numărul restaurat. Stocarea trebuie să accepte perechea înainte de a avansa progresul. Păstrează un prefix compatibil mai lung și respinge o partidă înlocuită sau o stare care nu mai este prefixul istoricului curent. Jurnalul de lucru și arhiva finală au stocare separată.

</details>

<details>
<summary><strong>Referințe — jurnal, stocare și comportament observat</strong></summary>

- [StockfishReviewJournal.java](../../../chess-core/src/main/java/ro/atf/chess/StockfishReviewJournal.java) · [StockfishCoaching.java](../../../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java)
- [MatchStore.java](../../../chess-core/src/main/java/ro/atf/chess/MatchStore.java) · [StockfishReviewPersistenceComponentTest.java](../../../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java)

</details>

## Contract de afișare

- Folosiți antetul comun Înapoi/titlu și tabla pătrată.
- Păstrați stabile Înapoi, becul, Înainte și momentul-cheie. Pictograma compactă de explicație își păstrează eticheta accesibilă și locul; acțiunile contextuale rămân la capăt.
- Păstrați cursorul, ramura și semantica scorurilor/categoriilor. Navigarea nu deplasează tabla.
- Păstrați țintele de 48 dp, centrați comenzile și folosiți alt rând în ferestre foarte înguste. Fontul mărit schimbă înălțimea textului măsurat, nu țintele pictogramelor.
- Raportul se derulează independent pentru acces la grafic, comparație și istoricul complet. Tabla și comenzile rămân în spațiul lor de analiză.

## Verificări țintite

| Strat | Ce verifică |
|---|---|
| Persistență JVM | [Regresia de persistență](../../../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java) acoperă întreruperea, sufixul lipsă, agregarea, ramificarea, refuzul furnizorului sau datelor corupte, eșecul scrierii, workerii depășiți și adâncimea comună. |
| Geometrie și navigare | [Controalele review](../../../atf-tests/src/test/java/ro/atf/chess/ReviewControlsLayoutTest.java), sesiunea, istoricul și graficul acoperă dimensiunea ferestrei, textul mărit, țintele de apăsare, cursorul și modelul comun. |
| Furnizor și recepții | [Adaptorul Stockfish](../../../atf-tests/src/test/java/ro/atf/chess/AndroidStockfishCoachingTest.java) verifică rutarea. [Controlul recepțiilor](../../../atf-tests/src/test/java/ro/atf/chess/AndroidReviewParityEvidenceTest.java) respinge dovezile lipsă sau eșuate. [Guvernanța Game Review](../../../atf-tests/src/test/java/ro/atf/chess/GameReviewGovernanceTest.java) verifică politica și limitele codului. |
| Persistență pe APK | [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java) rulează `stockfish-review-collect` și `stockfish-review-resume`. Păstrați prefixul durabil, restartul real, căutările lipsă, redeschiderea din arhivă și cadrul original. |

Fazele `stockfish-review-*` folosesc un ID nou și preferințe izolate în aplicația `.sanity`. Rezervați emulatorul comun, rulați colectarea, opriți forțat acea aplicație și rulați reluarea cu același ID. Păstrați JSON-urile originale, logurile instrumentării, identitatea APK-ului și captura. Restaurați fontul și setările și eliberați rezervarea în `finally`. Tratați această probă de persistență separat de calificarea semnată de mai jos.

`AndroidReviewParityPublication` importă intrările originale în ATF Extent. Respinge aserțiuni native lipsă/eșuate, fișiere substituite, același proces, istoric schimbat și scoruri fără liniile UCI originale. Raportul include aserțiunile, manifestul, recepțiile/UCI integral și captura; originalele rămân externe pentru replay și controlul integrității.

## Calificarea Android a analizei partidei

Pentru dezvoltare, construiți varianta `sanity` și rulați `scripts/run-android-sanity.ps1 -GameReviewOnly`. Pe un dispozitiv curat și rezervat, calificați pachetul semnat cu `-Distribution -GameReviewOnly -SourceCommit <sha> -QualificationRunId <id>`. Dacă diff-ul afectează și fluxurile de bază, folosiți `-IncludeGameReview` și luați recepția din `game-review/`.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cele trei faze ale analizei partidei pe Android
    accDescr: Scriptul resetează datele de test după analiza de bază, oprește forțat procesul din faza De ce și reia în alt proces.
    Base["Analiză · 23"] -->|reset| Why["De ce? · 5"]
    Why -->|oprire| Restore["Reluare · 2"]
```

<details>
<summary><strong>Legendă — ce se păstrează la repornirea procesului</strong></summary>

- `game-review` verifică spațiul de analiză, comenzile și redeschiderea din arhivă.
- `game-review-why` verifică ambele scoruri și adâncimea când e cazul, restabilește porțiunea vizibilă din istoric la Înapoi, parcurge ambele ramuri și salvează varianta jucată deschisă.
- `game-review-why-restore` redeschide acea variantă cu alt PID. Confirmarea creează o partidă separată și păstrează arhiva.

</details>

<details>
<summary><strong>Referințe — script, instrumentare și calificare</strong></summary>

- [Scriptul sanity](../../../scripts/run-android-sanity.ps1)
- [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java)
- [NativeQualification](../../../release-tools/src/main/java/ro/atf/chess/release/NativeQualification.java)

</details>

Publicați `android-game-review.html` din `game-review.txt` cu `-Dtest=AndroidSanityPublication#publishGameReviewSanity` și `-Dchess.android.receipt=$receipt`. Păstrați împreună cele trei recepții originale, metadatele execuției și capturile. Publicatorul verifică ID-ul rulării, schimbarea PID-ului între De ce și reluare, identitatea APK-ului și a dispozitivului și amprentele capturilor.

Folosiți același candidat și ID de rulare în [cererea de promovare](ui-promotion.md#contractul-recepțiilor). Pentru APK-ul semnat 0.18.4, cele trei faze Game Review au trecut 30 de aserțiuni pe API 28, repartizate 23, 5 și 2. Ultima fază a verificat restaurarea revizuirii într-un proces nou al aplicației. [Dovezile originale 0.18.4](../../../release/0.18.4/reports/README.md) · [Edițiile publicate](../../../release/README.md#ediția-publicată)

## Observația istorică din sanity

Studiul de paritate din 2026-11-29 (`SAH_STUDY_ROOT/.studii/2026-11-29-apk-review-parity`) a trecut 23 de aserțiuni originale pe API 28, la factorul de font 1.3. După două comparații salvate, un proces nou a reluat analiza de la semimutarea 2, a căutat semimutările 3–4 și a agregat raportul din aceste comparații. Înapoi și Înainte au păstrat dreptunghiul tablei, iar APK-ul capturat provenea din `ae8e9c9cb0dd6ba21f487374130ad06a69c3d1fb`.

Este o probă sanity țintită. Nu califică o livrare semnată nouă, toate rotațiile în ambele limbi, TalkBack fizic sau completarea analizei exacte în toate contextele anterior incomplete. Acestea păstrează acceptarea separată în [feedback](../../feedback/stockfish-web.md). Linkurile ediției curente identifică în continuare artefactul publicat.

## Livrare semnată 0.18.1

Ediția [0.18.1](https://github.com/crististefanita/chess/blob/fb51ed59206b7219dcd33cdb15c99f1014380ac8/release/0.18.1/reports/README.md) transportă această corecție în APK-ul de distribuție semnat, sursa `7c71dc5e13eed97193732806634c0b4adb42686e`. Proba nouă API 28 verifică 23 de aserțiuni pe pachetul de distribuție: două comparații sunt salvate înainte de force-stop, un proces nou reia de la prefix și calculează numai partea lipsă, iar agregarea finală nu lansează căutări. Navigarea și cadrul real rămân legate de jurnalele UCI originale. Proba anterioară izolată își păstrează sursa și domeniul original.

Sursa aplicației și revizia instrumentării sunt declarate separat. Corecțiile oracolului reconciliază batch-ul publicat cu jurnalul UCI exact, inclusiv la reutilizarea cache-ului; cel mai nou jurnal nu este obligatoriu cel afișat. Proba compactă acoperă indiciile Stockfish în RO/EN și restartul. Compatibilitatea rendererului YAML este un fixture explicit, distinct de intrarea Stockfish a utilizatorului. Matricea completă de rotație și vorbire rămâne în feedback.
