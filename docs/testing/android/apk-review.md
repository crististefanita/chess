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

- [StockfishReviewJournal.java](../../../chess-core/src/main/java/ro/atf/chess/review/persistence/StockfishReviewJournal.java) · [StockfishCoaching.java](../../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java)
- [MatchStore.java](../../../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java) · [StockfishReviewPersistenceComponentTest.java](../../../atf-tests/src/test/java/ro/atf/chess/review/persistence/StockfishReviewPersistenceComponentTest.java)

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
| Persistență JVM | [Regresia de persistență](../../../atf-tests/src/test/java/ro/atf/chess/review/persistence/StockfishReviewPersistenceComponentTest.java) acoperă întreruperea, sufixul lipsă, agregarea, ramificarea, refuzul furnizorului sau datelor corupte, eșecul scrierii, workerii depășiți și adâncimea comună. |
| Geometrie și navigare | [Controalele review](../../../atf-tests/src/test/java/ro/atf/chess/review/layout/ReviewControlsLayoutTest.java), sesiunea, istoricul și graficul acoperă dimensiunea ferestrei, textul mărit, țintele de apăsare, cursorul și modelul comun. |
| Furnizor și recepții | [Adaptorul Stockfish](../../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/AndroidStockfishCoachingTest.java) verifică rutarea. [Controlul recepțiilor](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/review/AndroidReviewParityEvidenceTest.java) respinge dovezile lipsă sau eșuate. [Guvernanța Game Review](../../../atf-tests/src/test/java/ro/atf/chess/governance/ui/GameReviewGovernanceTest.java) verifică politica și limitele codului. |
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
- [NativeQualification](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/NativeQualification.java)

</details>

Publicați `android-game-review.html` din `game-review.txt` cu `-Dtest=AndroidSanityPublication#publishGameReviewSanity` și `-Dchess.android.receipt=$receipt`. Păstrați împreună cele trei recepții originale, metadatele execuției și capturile. Publicatorul verifică ID-ul rulării, schimbarea PID-ului între De ce și reluare, identitatea APK-ului și a dispozitivului și amprentele capturilor.

Folosiți același candidat și ID de rulare în cererea de promovare. Păstrați rezultatele, setările dispozitivului și recepțiile originale alături de APK-ul publicat. [Cererea de promovare](ui-promotion.md#contractul-recepțiilor) · [Dovezile edițiilor publicate](../../../artifacts/releases/README.md#ediția-publicată)

## Alegerea dovezilor pentru recuperare

Folosiți o probă sanity țintită pentru a investiga un restart sau o regresie vizuală. Folosiți calificarea semnată când se verifică APK-ul distribuit. Alegeți verificările de limbă, rotație și vorbire în funcție de comportamentul afectat. [Acceptarea pe platformă](../../feedback/stockfish-web.md)

Când ajustați o probă, consemnați separat sursa aplicației și revizia instrumentării. Reconciliați ce s-a afișat cu jurnalul original al motorului pentru acțiunea observată. Scenariul de rejucare inclus în APK verifică geometria și comenzile, iar proba Stockfish observă analiza produsă de furnizorul împachetat.
