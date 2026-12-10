# Sursele analizei și liniile selectabile

## Contractul analizei cerute

Folosește **Stockfish Lite** pentru indicii calculate, bara de evaluare, comparații și analiza partidei, intermediară sau finală. Contractul se aplică pe Android și Web, inclusiv localhost. Nivelul adversarului este independent de furnizorul analizei. Dacă lipsește rezultatul, afișează indisponibilitatea și păstrează furnizorul. [Implementare și acceptare](../feedback/stockfish-web.md)

Păstrează explicită proveniența măsurătorilor de deschidere, a soluțiilor din catalog și a analizei calculate. [Protocol de măsurare](../testing/hard-ab-elo.md)

## Domeniu

Chess Lab consumă referințe Stockfish 19 măsurate în **Deschideri**. APK și TeaVM împart reguli Java, catalog și contracte de stocare. Indiciile Web, analiza deschiderilor, tabla manuală și review-urile noi folosesc motorul WebAssembly local. Android folosește transportul Lite local pentru aceleași calcule; acceptarea platformei se raportează separat. Executabilul generatorului și YAML-ul de referință rămân o sursă distinctă. [Implementare și acceptare Android](../feedback/stockfish-web.md) · [Furnizor și validare Web](../../web/stockfish.md)

| Context | Cine calculează | Semnificație |
|---|---|---|
| Prefix cunoscut: bară și continuări recomandate | Stockfish 19, în [opening-reference.yaml](../../chess-core/src/main/resources/opening-reference.yaml) | Istoric exact, depth 16, Threads 1, Hash 16 MiB, MultiPV 3; cel mult trei rădăcini la maximum 40 cp de lider. |
| Mutarea adversarului la prefix acoperit | Aceleași rădăcini Stockfish 19 memorate, selectate de [OpeningRepertoire](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningRepertoire.java) comun | Ordinalul salvat rotește opțiunile pseudoaleator. Istoricul trebuie să coincidă; suprascrierile verificate au prioritate, iar pozițiile neacoperite păstrează teoria/căutarea existentă. Fără apel live al motorului pentru adversar. |
| Analiza calculată a deschiderii Android | [StockfishCoaching](../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java) cu istoricul lecției | Lite furnizează bara și recomandările. Datele memorate lipsă nu pot selecta Native. |
| Analiza Web a deschiderii și tablei manuale | [Motorul Stockfish local](../../web/stockfish.md) cu validatorul contextului Java | Căutare live legată de sursă; adâncimea, WDL și PV sunt distincte de referințele memorate. |
| Căi teoretice documentate | [OpeningTheory](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningTheory.java) | Până la trei continuări redactate sau ECO, fără a pretinde că fiecare este cea mai bună a motorului. |
| Indiciu AI și tabla manuală | [MatchHint](../../chess-core/src/main/java/ro/atf/chess/analysis/MatchHint.java) validează rezultatul furnizorului | Web și Android folosesc transporturile Lite fixate. Nivelul adversarului nu slăbește analiza. Sunt oferite doar alternative apropiate. |
| Analiza intermediară și finală | [GameReview](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java) validează comparațiile | [ReviewJournal](../../chess-core/src/main/java/ro/atf/chess/review/persistence/ReviewJournal.java) Native este distinct de dovezile externe. Migrarea Android păstrează identitatea furnizorului; agregarea cere date complete din aceeași sursă. |
| Estimare statică în redarea Web memorată | [HintPreview](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/HintPreview.java) | Compară pozițiile de la capete din perspectiva culorii la mutare în sursă. Delta Stockfish consemnată rămâne din perspectiva Albului. |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Offline["Stockfish 19"] -->|măsoară| Catalog["YAML deschideri"]
    Catalog -->|oferă| Reference["Linii pe prefix"]
    History["Istoric complet"] -->|solicită| Lite["Stockfish Lite"]
    Lite -->|întoarce| Journal["Analiză validată"]
    Journal -->|alimentează| Review["Analiza partidei"]
```

<details>
<summary><strong>Legendă — analiză calculată și cunoașterea catalogului</strong></summary>

- Diagrama separă analiza calculată de catalog.
- Web rulează local motorul fixat la cerere; adaptorul Android este validat față de propriii pini ai executabilului și datelor.
- Java validează redarea legală pentru ambele transporturi.
- Referințele memorate păstrează adâncimea și sursa inițială, fără a fi redenumite căutări noi.
- Verificarea Native a catalogului pe bază de dovezi este independentă de furnizorul analizei.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [opening-reference.yaml](../../chess-core/src/main/resources/opening-reference.yaml)
- [StockfishCoaching.java](../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java)
- [stockfish-broker.mjs](../../web/src/main/web/stockfish-broker.mjs)

</details>

## Convențiile scorurilor

- **Bara verticală de avantaj:** metoda Java comună `MatchEvaluation.whiteShare()` transformă scorul măsurat al albului `cp` în `0.5 + 0.5 × cp / (400 + |cp|)`. Egalitatea rămâne la 50%; +1, +3 și +8 pioni ocupă aproximativ 60%, 71% și 83%. Orice scor finit în centipioni păstrează vizibil celălalt segment. Estimările de mat și rezultatele finale păstrează capetele; remiza rămâne centrată. Web și Android folosesc aceeași proiecție în partide, deschideri și tabla de analiză. Orientarea inversează numai direcția barei. Scara vizuală nu este WDL sau probabilitate calibrată; CP, distanța de mat, WDL, PV legală și proveniența rămân intacte pentru analiză și clasificare. [Contracte executabile pentru scară și adaptoare](../../atf-tests/src/test/java/ro/atf/chess/board/EvaluationBarScaleTest.java)

- **Scorul referinței:** centipioni pentru Alb la orizontul măsurat. **Ref. Δ** este scorul prefixului curent minus cel al părintelui. Orientarea nu schimbă semnul.
- **Estimarea redării:** evaluarea statică finală minus cea inițială, din perspectiva culorii la mutare în sursă. Redarea Web memorată indică perspectiva lângă valori și afișează separat motorul de referință. Redarea calculată live folosește observația externă. [Componenta Web auditată](../../atf-tests/src/test/java/ro/atf/chess/web/study/ChessWebOpeningStudyTest.java)
- **Analiza partidei:** scorurile Native vechi la orizont egal devin pierdere în miimi, categorii și precizie conform [game-review.yaml](../../chess-core/src/main/resources/game-review.yaml). Review-urile externe păstrează WDL Stockfish la adâncime comună; același contract se aplică migrării Android. O partidă eligibilă poate adăuga estimarea ratingului potrivit politicii adversarului; schimbarea analizei nu recalibrează adversarul.
- **Dovada căutării:** lungimea PV, adâncimea încheiată și cea selectivă sunt diferite. Se înregistrează separat nodurile/timpul efectiv și plafonul cerut. Referința la depth 16 sau PV mai lungă nu măsoară Elo uman ori toate apărările viitoare; comparațiile liber/jucat cer același context, furnizor și orizont încheiat.

## Linii selectabile

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la căutarea încheiată la ramura selectată
    accDescr: Un lot MultiPV complet furnizează alternativele apropiate. Fiecare ramură își păstrează cursorul.
    Batch["MultiPV complet"] -->|filtrează| Close["Scoruri apropiate"]
    Close -->|oferă| Tabs["Maxim trei linii"]
    Tabs -->|deschide| Replay["Cursorul ramurii"]
```

<details>
<summary><strong>Legendă — lot, selectori și revenire</strong></summary>

- Web folosește ultimul lot exact și complet, la o singură adâncime încheiată. La întrerupere, păstrează acel lot și apoi filtrează alternativele apropiate.
- Arată un singur rând de selectori pentru două sau trei linii. Trunchiază vizual etichetele lungi, păstrează numele accesibile complete și țintele de 48 px CSS pe Web sau 48 dp pe Android.
- Schimbarea ramurii păstrează semimutările independente. Închiderea restabilește poziția sursă. Dialogul Android are trei ID-uri stabile, iar încărcarea referinței respinge o a patra linie.

</details>

<details>
<summary><strong>Referințe — verificări ale selecției și redării</strong></summary>

- [Broker Stockfish](../../web/src/main/web/stockfish-broker.mjs)
- [HintSelectableLinesComponentTest](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/replay/HintSelectableLinesComponentTest.java)

</details>

Componentele DOM Web verifică fiecare selector RO/EN, cursoarele păstrate, Înapoi/Înainte și o singură cerere de analiză încheiată. Randarea are dovezi separate.

## Dovezi și actualizări

Generarea referinței consemnează digestul binarului Stockfish și setările fixe. Păstrați prefixul și UCI brut în afara checkout-ului; regenerați după schimbarea lecțiilor și rulați [selecția componentelor](../testing/README.md#componente-pentru-reutilizarea-analizei). [Contractul generării](openings.md#referințe-măsurate-pentru-deschideri)

Păstrați metadatele referinței separat de estimări statice și identitatea lucrului Native pentru review. Doar comparațiile complete intră în jurnal; nepotrivirile de politică/versiune declanșează recuperarea explicită a lipsurilor. [Contractul persistenței](game-review.md#lucru-persistent-pe-fiecare-mutare)
