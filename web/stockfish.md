# Analiza Stockfish pe Web și Android

## Migrarea cerută la Lite

Stockfish Lite furnizează analiza calculată pe Web și Android și este disponibil ca adversar opțional. Native Basic, Advanced și Hard au politici de joc și măsurători Elo proprii. [Acceptarea furnizorului](../docs/feedback/stockfish-web.md) · [A/B și Elo Native](../docs/testing/hard-ab-elo.md)

## Responsabilități

| Rută | Calcul | Proprietarul stării |
| --- | --- | --- |
| Indiciu și bară în partida AI | Stockfish Lite | Poziția și istoricul partidei Java |
| Tabla de analiză | Stockfish Lite | Linia Java de studiu și marcajul |
| Analiza calculată a deschiderii | Stockfish Lite | Prefixul exact al lecției |
| Analiza intermediară și finală | Rădăcini Lite libere și jucate | Partida Java înregistrată și dovezile validate |
| Soluția problemei și teoria redactată | Catalog și redare legală | Catalogul Java comun |
| Adversar Native | Basic, Advanced sau Hard | Politica Java a partidei |
| Adversar Stockfish Lite | Repertoriul Hard comun, apoi Lite | Partida salvată și validarea mutării legale |

Soluțiile redactate și referințele măsurate ale deschiderilor își păstrează proveniența. [Sursele analizei](../docs/board/analysis-sources.md)

## Cerere și validare

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Leagă căutarea calculată de poziția sursă
    accDescr: Java furnizează contextul exact și validează liniile legale înaintea afișării rezultatului.
    Source["Poziție selectată"] -->|leagă istoricul| Context["Context Java"]
    Context -->|solicită| Search["Căutare Lite"]
    Search -->|întoarce| Batch["Lot exact"]
    Batch -->|verifică sursa| Validate["Validare Java"]
    Validate -->|publică| View["Rezultat analiză"]
```

<details>
<summary><strong>Legendă — identitatea poziției și anulare</strong></summary>

- FEN-ul inițial și prefixul complet păstrează culoarea, drepturile, contoarele și repetițiile. Java verifică furnizorul, buildul, opțiunile, adâncimea, sursa și fiecare mutare PV.
- Analiza și mutarea adversarului au cereri proprii. Schimbarea poziției anulează cererea ei de analiză, iar rezultatele expirate lasă afișajul curent intact. Pornirea eșuată sau lipsa unei dovezi exacte face analiza Lite indisponibilă.

</details>

<details>
<summary><strong>Referințe — transport și validare</strong></summary>

- Web folosește WASM-ul fixat prin [broker](src/main/web/stockfish-broker.mjs) și [politica de analiză](src/main/web/stockfish-analysis.mjs). [Aserțiunile de transport](../atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java)
- Android folosește [StockfishCoaching](../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java), [StockfishTransport](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) și [adaptorul motorului împachetat](../android/app/src/main/java/ro/atf/chess/android/AndroidStockfish.java).

</details>

### Mutarea adversarului

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alege o mutare legală pentru tura curentă a AI-ului
    accDescr: Native urmează propria politică. Lite verifică întâi repertoriul Hard și caută o mutare fără scor când repertoriul nu are replică.
    Turn["Tura AI"] -->|selectează| Choice["Adversar salvat"]
    Choice -->|Native| Native["Politica Native"]
    Choice -->|Lite| Book["Repertoriu Hard"]
    Book -->|fără replică| Lite["Bestmove Lite"]
    Native -->|trimite| Apply["Tura curentă"]
    Book -->|are replică| Apply
    Lite -->|validează| Apply
```

<details>
<summary><strong>Legendă — mutare, context și dovezi</strong></summary>

- Repertoriul poate refolosi până la trei rădăcini măsurate, la cel mult 40 cp, pentru un istoric exact acoperit de `opening-reference.yaml`. Ordinalul salvat rotește opțiunile eligibile și păstrează alegerea după restart. Motorul adversarului rămâne același după reluare.
- În afara repertoriului, Lite întoarce un `ENGINE_BESTMOVE` fără scor. Java validează furnizorul, istoricul complet, legalitatea și tura curentă. O mutare UCI finală și legală poate fi jucată chiar dacă ultimul scor este o limită. Eroarea motorului permite reîncercarea turei.
- Păstrează contextul sursă și UCI brut pentru decizii și erori. Jocul Lite are propria calibrare și rămâne distinct de evidența Elo Native Hard.

</details>

<details>
<summary><strong>Referințe — politica adversarului și reproduceri</strong></summary>

- [Repertoriu și tură](../chess-core/src/main/java/ro/atf/chess/ChessMatch.java) · [Referința pentru istoricul exact](../chess-core/src/main/resources/opening-reference.yaml) · [Reproduceri și Elo limitat](../docs/testing/engine/calibration/lite-opponent.md)

</details>

## Scoruri, indicii și review

Ambele adaptoare cer un fir, Hash 32 MiB și 200.000 de noduri, cu limitarea forței dezactivată. Analiza liberă cere până la trei PV-uri, în limita mutărilor legale. Rădăcina jucată analizată separat și căutarea adversarului folosesc o singură PV. Păstrează distinct bugetul cerut și lucrul observat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Proiectează observațiile exacte în indicii și Analiza partidei
    accDescr: Un lot complet furnizează scorul sau liniile apropiate. Review compară rădăcinile libere și jucate la aceeași adâncime finalizată.
    Batch["Lot exact"] -->|normalizează| Score["Scorul Albului"]
    Batch -->|filtrează| Hints["Linii de indiciu"]
    Batch -->|oferă linia| Pair["Adâncime comună"]
    Played["Rădăcină jucată"] -->|se compară cu| Pair
    Pair -->|susține| Review["Analiza partidei"]
```

<details>
<summary><strong>Legendă — scor, alegerea liniei și analiză</strong></summary>

- **Bară.** Normalizează scorul culorii la mutare la perspectiva Albului, independent de orientare. Pe scara comună, +1 pion înseamnă 60%, iar +8 aproximativ 83%. Valorile finite păstrează ambele culori vizibile. Păstrează WDL brut pentru clasificare.
- **Indicii.** Folosește ultimul lot exact încheiat, cu rădăcini distincte și o singură adâncime, inclusiv după întreruperea unei iterații mai adânci. Afișează liderul și până la două alternative la cel mult 60 cp și 50 de puncte de scor așteptat, ori la aceeași distanță de mat cu același semn. O singură linie poate fi redată direct. Taburile încap pe un rând, păstrează cursoare independente și refolosesc rezultatul. Partida, Deschiderile și Tabla de analiză folosesc același bec conturat discret.
- **Analiza partidei.** Compară rădăcinile liberă și jucată la cea mai mare adâncime comună finalizată și păstrează PV-ul original și furnizorul. Consumatorii de scor exact resping `ENGINE_BESTMOVE`. Comparația cu buget limitat păstrează PV-ul observat până la capătul lui.

</details>

<details>
<summary><strong>Referințe — reguli de scor și analiză</strong></summary>

- [Filtrul liniilor de indiciu](../chess-core/src/main/java/ro/atf/chess/MatchHint.java) · [Convenții de scor și redare](../docs/board/analysis-sources.md#convențiile-scorurilor) · [Analiza unei semimutări](../docs/board/game-review.md#evaluarea-unei-semimutări)

</details>

## Analize salvate

| Stocare | Reutilizare și recuperare |
| --- | --- |
| Cache în memorie | Refolosește rezultatele complete în limita celor 64 de intrări ale cache-ului. |
| Jurnal Lite Web | Validează perechile complete liber/jucat după FEN inițial, istoric, build și opțiuni. Agregă perechile valide și încheie analiza numai când toate perechile necesare sunt valide. |
| `stockfish-work` pe Android | Salvează perechea înainte de a publica progresul. La restart reia doar lipsurile. Ramurile păstrează istoricul comun exact. Perechile străine sau corupte se recalculează. O scriere eșuată oprește finalizarea. |
| Arhivă finală și diagnostic | Păstrează furnizorul inițial al arhivelor Full sau Native până la reanalizarea explicită. Conservă separat UCI de diagnostic, până la 64 de recepții pe Android. |

[Componenta de persistență](../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java) · [Recuperarea nativă și dovezile calificate](../docs/testing/android/apk-review.md)

## Distribuție

Stockfish.js 19.0.1 este fixat la `0d5dd7944f88c817c07a26bc4fb1905d5f9c46d6`.

| Platformă | Pachet fixat și dovadă |
| --- | --- |
| Web | Loader de 28.230 de octeți și WASM de 1.845.971 de octeți, cu pini independenți. Pornirea la rece este asincronă, iar calculul rămâne local. Runtime-urile imuabile păstrează octeții publicați pentru taburile vechi. [Notificări și manifest](src/main/web/stockfish/README.md) · [Verificator de build](tools/verify-stockfish.mjs) |
| Android | `LITE_NET=yes` și `nn-61e7af4bb97d.nnue`. Verifică API 26, PIE și alinierea ELF LOAD la 16 KB pentru `arm64-v8a`, `x86_64` și `armeabi-v7a`. Păstrează arhiva originală, notificările GPL, rețeta reproductibilă și patchul nativ `uci.loop()` → `uci->loop()`. [Pachetul nativ](../android/app/src/main/assets/stockfish/README.md) · [Controlul pachetului](../android/stockfish-package.gradle) |

## Verificare

| Domeniu | Selector exact și dovadă |
| --- | --- |
| Transport Web | `ChessWebStockfishTransportTest` importă în Extent valorile originale Node așteptat/observat/verdict. Cele cinci scripturi au 60 de secunde. |
| WASM Web real | `ChessWebStockfishTransportTest#compiledPortsRunTheRealShippedEngine` are 210 secunde. Calea `chess.stockfish.bundle` ajunge neschimbată în `J7_STOCKFISH_BUNDLE`. Dacă lipsește pachetul, proba este omisă. O cale invalidă păstrează ieșirea Node originală și TAP-ul limitat. |
| Componente JVM și Android | `StockfishCoachingComponentTest`, `AndroidStockfishCoachingTest` și `ExternalEngineAnalysisTest` acoperă istoricul exact, adâncimea încheiată, liniile parțiale și cu limite, anularea, jocul independent al adversarului, WDL, PV legale și arhive invalide. |
| Proces host | `StockfishNativeTransportTest` se activează separat. Recepțiile sale dovedesc execuția pe host. |
| Recuperare nativă | `StockfishReviewPersistenceComponentTest` verifică adaptoarele reale de jurnal și preferințe cu disc și UCI simulate. Sanity-ul în două procese verifică Lite împachetat, recuperarea sufixului și analiza randată la text 1,3× pe APK-ul de sanity. |
| APK semnat și Web randat | Păstrează pornirea motorului împachetat, UCI brut, aserțiunile originale și o captură a APK-ului semnat în Extent. Păstrează separat geometria Browser MCP, inclusiv textul, rotația și redarea la dimensiunea sursei când sunt afectate. |

TeaVM țintește Java 17, iar testele rulează pe Java 21. Guvernanța portabilității respinge apelurile colecțiilor disponibile doar din Java 21 în runtime-ul comun.

[Strategia de testare](../docs/testing/README.md) · [Profiluri Web](verification.md) · [Calificarea ediției](../docs/release/README.md#calificare-și-publicare) · [Dovezi de platformă rămase](../docs/feedback/stockfish-web.md)

### Rafale UCI native lângă mat

Un consumator UCI întârziat poate primi sute de linii exacte când mai multe continuări de mat ating aceeași adâncime. Cititorul procesului nativ așteaptă când coada ajunge la 512 linii. Păstrează ordinea până la `bestmove` și se deblochează la închiderea sesiunii. Proba de componentă umple coada cu trei continuări de mat într-o mutare și verifică indiciul, ultima pereche liberă și jucată din analiză și anularea. [Proba rafalei UCI](../atf-tests/src/test/java/ro/atf/chess/StockfishProcessBurstTest.java)

### Proba Stockfish randată

Pentru [buildul Web extern](verification.md#paritatea-web-a-motorului), setați `$site` la directorul site-ului și `$chromium` la executabilul browserului. Folosiți argumentele Maven private și o cale nouă de raport. JUnit servește pachetul la o adresă loopback și lansează browserul în mod headless.

<details>
<summary><strong>Rulați indiciul, analiza și reîncărcarea în browser</strong></summary>

<!-- chess-pair: example -->
```powershell
$sourceCommit = (git rev-parse HEAD).Trim()
mvn @mavenRepo -pl atf-tests -am test '-Dtest=ChessWebStockfishPlaywrightE2e#realStockfishHintReviewAndReloadRemainUsable' '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$chromium" `
    "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.stockfish.browser.extent=$workRoot/stockfish-browser.html"
```

</details>

În Extent, consultați amprenta SHA-256 a pachetului, revizia sursei și versiunea browserului. Scenariul măsoară 390 × 844 cu text implicit, 360 × 640 la 130% și 740 × 420 la 130%. Verifică eticheta Stockfish 19 Lite și adâncimea în varianta jucabilă, furnizorul exact în analiza completă și mutarea selectată după reîncărcare. [Sursa testului Playwright](../atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishPlaywrightE2e.java)

Proba Node separată exercită WASM-ul fixat din pachet. [Verificări de pachete Node.js](tests/README.md#execuție-locală) · [Acceptanța Android semnată](../docs/testing/android/apk-review.md#calificarea-android-a-analizei-partidei)
