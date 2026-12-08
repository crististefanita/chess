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

FEN-ul inițial și prefixul complet al mutărilor păstrează partea la mutare, drepturile, contoarele și istoricul repetițiilor. Java verifică furnizorul, buildul, opțiunile, adâncimea, sursa și fiecare mutare din PV. Brokerul Web gestionează durata cererii și reutilizarea exactă înainte ca Java să aplice rezultatul.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Rutarea unei cereri Web Stockfish prin broker
    accDescr: Validează cererea privată, reutilizează rezultatul exact din cache când există și ignoră răspunsurile lucrărilor anulate sau înlocuite.
    Worker["Cerere worker Java"] -->|normalizează| Lookup{"Rezultat în cache?"}
    Lookup -->|da| Return["Răspunde workerului"]
    Lookup -->|nu| Search["Caută cu Lite"]
    Search -->|s-a încheiat| Owner{"Aceeași cerere?"}
    Owner -->|nu| Drop["Ignoră rezultatul"]
    Owner -->|da| Cache["Verifică admiterea"]
    Cache -->|trimite| Return
    Return -->|verifică sursa| Apply["Java aplică răspunsul"]
```

<details>
<summary><strong>Legendă — proprietarul cererii, cache și validare finală</strong></summary>

- ID-ul cererii aparține unui worker. Brokerul consumă mesajele Stockfish private înaintea interfeței. Anularea sau oprirea workerului elimină lucrarea acestuia și oprește căutarea. Un răspuns întârziat al unei lucrări eliminate nu ajunge în Java.
- Fiecare client păstrează până la 64 de rezultate în cache. Cheia leagă furnizorul și buildul, istoricul și rădăcina exacte, bugetul, MultiPV, mutarea forțată sau adâncimea și scopul cererii. Cache-ul cere un rezultat încheiat, complet și exact pentru acea sursă. Un rezultat nou poate ajunge în Java chiar dacă nu este reutilizabil. Java decide dacă îl poate folosi.
- Căutările de coaching și cele ale adversarului au scopuri distincte. Pornirea eșuată sau analiza exactă incompletă este raportată ca indisponibilă. Android furnizează același contract Java de analiză prin adaptorul de proces UCI nativ.

</details>

<details>
<summary><strong>Referințe — rutarea cererilor și validarea</strong></summary>

- [Brokerul Web](src/main/web/stockfish-broker.mjs) · [Politica de analiză](src/main/web/stockfish-analysis.mjs) · [Testele brokerului](tests/stockfish/stockfish-broker.test.mjs) · [Aserțiunile transportului](../atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java)
- [StockfishCoaching](../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java) · [StockfishTransport](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) · [Adaptorul motorului împachetat](../android/app/src/main/java/ro/atf/chess/android/AndroidStockfish.java)

</details>

### Mutarea adversarului

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alege o mutare legală pentru tura curentă a AI-ului
    accDescr: Native urmează propria politică. Lite verifică întâi repertoriul Hard și caută o mutare fără scor când repertoriul nu are replică.
    Choice["Adversar"] -->|Native| Native["Native"]
    Choice -->|Lite| Book["Carte Hard"]
    Book -->|fără mutare| Lite["bestmove"]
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
    Batch["Lot"] -->|scor| Score["Alb"]
    Batch -->|filtrează| Hints["Indicii"]
    Batch -->|răd. liberă| Pair["Pereche"]
    Played["Răd. jucată"] -->|la fel de adânc| Pair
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

- **Transport Web.** `ChessWebStockfishTransportTest` importă în Extent valorile originale Node pentru așteptări, observații și verdicte. Fiecare dintre cele cinci scripturi are 60 de secunde.
- **WASM Web real.** Rulează `compiledPortsRunTheRealShippedEngine` din aceeași clasă. Are 210 secunde și transmite `chess.stockfish.bundle` neschimbat în `J7_STOCKFISH_BUNDLE`. Lipsa pachetului omite execuția. O intrare invalidă păstrează ieșirea Node originală și TAP-ul limitat.
- **JVM și Android.** `StockfishCoachingComponentTest`, `AndroidStockfishCoachingTest` și `ExternalEngineAnalysisTest` acoperă istoricul exact, adâncimea încheiată, liniile parțiale și cu limite, anularea, jocul independent al adversarului, WDL, PV legale și arhive invalide.
- **Proces host.** Activează separat `StockfishNativeTransportTest` și păstrează recepțiile de pe host.
- **Recuperare nativă.** `StockfishReviewPersistenceComponentTest` verifică adaptoarele reale de jurnal și preferințe cu disc și UCI simulate. Sanity-ul în două procese observă Lite împachetat, recuperarea sufixului și analiza randată la 1,3× pe APK-ul de sanity.
- **APK semnat și Web randat.** Păstrează pornirea motorului împachetat, UCI brut, aserțiunile originale și o captură a APK-ului semnat în Extent. Păstrează separat geometria Browser MCP pentru text, rotație și redarea la dimensiunea sursei când sunt afectate.

TeaVM țintește Java 17, iar testele rulează pe Java 21. Guvernanța portabilității respinge apelurile colecțiilor disponibile doar din Java 21 în runtime-ul comun.

[Strategia de testare](../docs/testing/README.md) · [Profiluri Web](verification.md) · [Calificarea ediției](../docs/release/README.md#calificare-și-publicare) · [Dovezi de platformă rămase](../docs/feedback/stockfish-web.md)

### Rafale UCI native lângă mat

Cititorul procesului și consumatorul căutării rulează independent. O rafală aproape de mat poate umple coada înainte ca ultimul `bestmove` să ajungă la consumator.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: Citirea sau anularea unei rafale UCI native
    accDescr: Cititorul păstrează fiecare linie când coada se umple. Căutarea acceptă un lot exact complet sau se oprește la închiderea sesiunii.
    participant Engine as Motor nativ
    participant Pipe as Cititor și coadă FIFO
    participant Search as Consumatorul căutării
    Engine->>Pipe: Emite linii info exacte și bestmove
    Note over Pipe: Cititorul așteaptă la 512 linii în coadă
    alt Căutarea continuă
        loop Cât timp căutarea golește coada
            Pipe-->>Search: Livrează liniile în ordinea sosirii
        end
        Search->>Search: Validează bestmove și lotul complet
    else Sesiunea se închide
        Search->>Pipe: Închide și întrerupe cititorul
        Pipe-->>Search: Refuză alte rezultate pe canalul închis
    end
```

<details>
<summary><strong>Legendă — coadă plină și finalizare exactă</strong></summary>

- Coada blochează cititorul și păstrează liniile UCI mai vechi. Când căutarea consumă o linie, cititorul poate continua până la livrarea lui `bestmove`.
- Un indiciu poate folosi un lot exact complet, la o singură adâncime și cu rădăcini distincte. Scorurile cu limită sau rangurile lipsă nu completează lotul. Și `bestmove` trebuie să aibă o PV exactă înainte de terminarea căutării.
- Închiderea întrerupe cititorul blocat și programează `stop` și `quit`. O căutare anulată nu poate publica un indiciu. Proba trimite linii deterministe prin transportul real al procesului Java.

</details>

<details>
<summary><strong>Referințe — ciclul de viață al procesului și regresia</strong></summary>

- [StockfishTransport.java](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) · [StockfishProcessBurstTest.java](../atf-tests/src/test/java/ro/atf/chess/StockfishProcessBurstTest.java)

</details>

| Caz | Ce observă testul de componentă |
|---|---|
| Mat într-o mutare | Trei rădăcini distincte ale indiciului la ultima adâncime completă și perechea exactă finală liber/jucat la adâncime comună. |
| Mat în două și trei mutări | Coada plină, toate cele trei rădăcini MultiPV, adâncimea și distanța cu semn până la mat, plus varianta principală legală completă pentru fiecare poziție. |
| Închidere cu coada plină | Cititorul se oprește, iar căutarea anulată nu publică niciun indiciu. |

Proba furnizează rafale UCI deterministe prin interfața Java a procesului. Rapoartele publicate păstrează separat recepțiile de componentă și cele pentru APK-ul semnat. [Proba rafalei UCI](../atf-tests/src/test/java/ro/atf/chess/StockfishProcessBurstTest.java) · [Transportul nativ](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) · [Dovezile 0.18.3](../release/0.18.3/reports/README.md)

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
