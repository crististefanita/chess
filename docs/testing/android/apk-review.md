# Paritatea și recuperarea analizei partidei în APK

Android și Web derivă categoriile mutărilor, precizia, comparația jucător–AI, punctele graficului și ramurile din modelul comun `GameReview`. Stockfish Lite furnizează observații exacte liber/jucat la aceeași adâncime completă. Nivelul adversarului Native și politica sa Elo rămân independente; analiza externă incompletă nu este completată cu Native.

## Lucru incremental

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Save["Partidă salvată"] -->|validează| Pair{"Lipsesc perechi?"}
    Pair -->|da| Search["Compară rădăcini"]
    Search -->|salvează| Journal["Pereche exactă"]
    Journal -->|afișează| Progress["Progres"]
    Progress -->|următorul pas| Pair
    Pair -->|nu| Archive["Analiză arhivată"]
```

<details>
<summary><strong>Legendă — dovezi înainte de progres și categorii</strong></summary>

- Identitatea include partida, istoricul exact și proveniența motorului instalat.
- Numai perechile complete la adâncime comună trec granița persistenței.
- Scrierea eșuată oprește progresul și finalizarea.
- Agregarea folosește observațiile restaurate; nu inițiază altă căutare.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [StockfishReviewJournal.java](../../../chess-core/src/main/java/ro/atf/chess/StockfishReviewJournal.java)
- [StockfishReviewPersistenceComponentTest.java](../../../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java)

</details>

`StockfishReviewJournal` păstrează CP/mat, WDL, PV-urile legale complete și costul raportat efectiv. Checksum-ul detectează coruperea; buildul/sursa/opțiunile motorului și poziția inițială/istoricul exact determină reutilizarea. Ramificarea păstrează doar prefixul comun. Datele respinse sunt recalculate, nu clasificate. Tranzacția eșuată oprește progresul și finalizarea. ID-urile stabile resping workerii depășiți; colectorul vechi nu poate suprascrie un prefix compatibil mai lung. Lucrul Native și arhivele finale au spații și codec-uri separate.

Colectorul Android din fundal, analiza partidei în curs și cea finală folosesc aceeași pregătire durabilă. Jurnalul complet restaurat verifică identitatea motorului instalat, dar nu trimite căutări UCI. Arhiva finală se deschide direct. Analiza tablei de studiu rămâne la cerere, fără ID de partidă.

## Contract de afișare

- Folosiți antetul comun Înapoi/titlu și tabla pătrată.
- Păstrați stabile Înapoi, becul, Înainte și momentul-cheie. Pictograma compactă de explicație își păstrează eticheta accesibilă și locul; acțiunile contextuale rămân la capăt.
- Păstrați cursorul, ramura și semantica scorurilor/categoriilor. Navigarea nu deplasează tabla.
- Păstrați țintele de 48 dp, centrați comenzile și folosiți alt rând în ferestre foarte înguste. Fontul mărit schimbă înălțimea textului măsurat, nu țintele pictogramelor.
- Raportul se derulează independent pentru acces la grafic, comparație și istoricul complet. Tabla și comenzile rămân în spațiul lor de analiză.

## Verificări țintite

| Strat | Punct de intrare | Dovezi |
|---|---|---|
| Componente | Persistența analizei | Prefix întrerupt, restaurare independentă de proces, sufix lipsă, agregare, ramură, furnizor/corupere, scriere refuzată, worker depășit și adâncime comună |
| Componente | `ReviewControlsLayoutTest` și testele existente de geometrie/sesiune/istoric/grafic | Ferestre înguste/late, text mărit măsurat, ținte, cursor și model comun |
| Componente | `AndroidStockfishCoachingTest` · `AndroidReviewParityEvidenceTest` | Rutare către motorul extern și refuzul dovezilor native lipsă sau eșuate. |
| Guvernanță | `GameReviewGovernanceTest` | Limitele politicii și ale surselor de analiză. |
| Sanity nativ | `BoardSanity`, fazele `stockfish-review-collect` și `stockfish-review-resume` | Lite împachetat, prefix durabil, restart real, numai căutările lipsă, arhivă și cadrul randat original |

Verificările de persistență rulează prin `StockfishReviewPersistenceComponentTest`.

Fazele native folosesc un ID nou și preferințe izolate în aplicația `.sanity`. Rezervați emulatorul comun. Rulați colectarea, opriți forțat acea aplicație și rulați reluarea cu același ID. Păstrați JSON-urile originale, logurile instrumentării, identitatea APK și captura. Restaurați fontul/setările și eliberați rezervarea în `finally`; nu goliți și nu dezinstalați aplicația principală pentru a forța succesul.

`AndroidReviewParityPublication` importă intrările originale în ATF Extent. Respinge aserțiuni native lipsă/eșuate, fișiere substituite, același proces, istoric schimbat și scoruri fără liniile UCI originale. Raportul include aserțiunile, manifestul, recepțiile/UCI integral și captura; originalele rămân externe pentru replay și controlul integrității.

## Calificarea Android a analizei partidei

1. Pentru o probă de dezvoltare, construiți varianta `sanity` și rulați `scripts/run-android-sanity.ps1 -GameReviewOnly`. Pentru pachetul semnat folosiți `-Distribution -GameReviewOnly -SourceCommit <sha> -QualificationRunId <id>`. Dacă diff-ul afectează și fluxurile de bază, folosiți `-IncludeGameReview` și preluați recepția din subdirectorul `game-review`.
2. Folosiți partida arhivată din datele de test și selectați doar mutările necesare. Verificați afișarea pe tot ecranul, tabla fixă, evaluările și adâncimea din **De ce?**, revenirea la mutarea și porțiunea vizibilă din istoric la **Înapoi**, anularea, restartul de proces și o continuare separată cu arhiva intactă.
3. Publicați `android-game-review.html` din `game-review.txt` cu `-Dtest=AndroidSanityPublication#publishGameReviewSanity` și `-Dchess.android.receipt=$receipt`. Păstrați fazele native și capturile împreună. Extent verifică ID-ul comun, PID-urile distincte la reluare, identitatea APK-ului și a dispozitivului și amprentele capturilor.

Folosiți același candidat și același ID de rulare în [cererea de promovare](ui-promotion.md#contractul-recepțiilor). Numărul de aserțiuni și identitatea recepțiilor publicate se găsesc în [catalogul edițiilor](../../../release/README.md#ediția-publicată).

## Observația istorică din sanity

Studiul din 2026-11-29 este în `C:\work\sah\.studii\2026-11-29-apk-review-parity`. Sanity-ul API 28 a trecut 23 de aserțiuni originale la font 1.3. S-a oprit după două comparații confirmate, a reluat într-un proces nou de la semimutarea 2, a căutat numai semimutările 3–4 și a agregat raportul fără căutări noi. Înapoi/Înainte au păstrat dreptunghiul tablei. Sursa APK-ului capturat este `ae8e9c9cb0dd6ba21f487374130ad06a69c3d1fb`.

Este o probă sanity țintită. Nu califică o livrare semnată nouă, toate rotațiile în ambele limbi, TalkBack fizic sau completarea analizei exacte în toate contextele anterior incomplete. Acestea păstrează acceptarea separată în [feedback](../../feedback/stockfish-web.md). Linkurile ediției curente identifică în continuare artefactul publicat.

## Livrare semnată 0.18.1

Ediția [0.18.1](https://github.com/crististefanita/chess/blob/fb51ed59206b7219dcd33cdb15c99f1014380ac8/release/0.18.1/reports/README.md) transportă această corecție în APK-ul de distribuție semnat, sursa `7c71dc5e13eed97193732806634c0b4adb42686e`. Proba nouă API 28 verifică 23 de aserțiuni pe pachetul de distribuție: două comparații sunt salvate înainte de force-stop, un proces nou reia de la prefix și calculează numai partea lipsă, iar agregarea finală nu lansează căutări. Navigarea și cadrul real rămân legate de jurnalele UCI originale. Proba anterioară izolată își păstrează sursa și domeniul original.

Sursa aplicației și revizia instrumentării sunt declarate separat. Corecțiile oracolului reconciliază batch-ul publicat cu jurnalul UCI exact, inclusiv la reutilizarea cache-ului; cel mai nou jurnal nu este obligatoriu cel afișat. Proba compactă acoperă indiciile Stockfish în RO/EN și restartul. Compatibilitatea rendererului YAML este un fixture explicit, distinct de intrarea Stockfish a utilizatorului. Matricea completă de rotație și vorbire rămâne în feedback.
