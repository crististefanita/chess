# Stockfish Lite: joc fiabil și calibrare Elo limitată

Dosar istoric preluat din ghidul publicat. Pentru comportamentul și metoda întreținute, consultați [ghidul](../../../docs/testing/engine/calibration/lite-opponent.md).

[Strategia de testare](../../../docs/testing/README.md) · [Contractul furnizorului](../../../web/stockfish.md) · [Lucrări deschise](../../../docs/feedback/stockfish-web.md)

## Jocul și evaluarea sunt contracte separate

```mermaid
flowchart LR
    A["Furnizor Lite fixat"] -->|returnează| B["Bestmove legal"]
    A -->|analizează| C["Analiză exactă"]
    B -->|consemnează| D["Recepții distincte"]
    C -->|consemnează| D
```

<details>
<summary><strong>Legendă — Joc și evaluare</strong></summary>

- Contractul adversarului verifică mutarea legală și contextul.
- Indiciile cer o observație exactă și o linie legală.
- Arhivează UCI original pentru reușită și eșec.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [LiteOpponentLeague](../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentLeague.java)
- [LiteOpponentRating](../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentRating.java)
- [ChessWebStockfishTransportTest](../../../atf-tests/src/test/java/ro/atf/chess/web/stockfish/ChessWebStockfishTransportTest.java)

</details>

La limita de noduri, UCI poate încheia o căutare cu bestmove legal, dar ultimul scor este doar limită inferioară. Checkpointurile Catalană/Petroff reproduc la 200.000. Condiția de PV exact pentru adversar oprea incorect ambele jocuri cu No exact PV.

Căutarea adversarului produce acum ENGINE_BESTMOVE: furnizor, identitatea poziției/istoricului și mutarea legală reală, fără adâncime/scor/linii evaluate. Java validează contextul și legalitatea. Web folosește aceeași limită tipizată; Android, transportul comun. Repertoriul Hard are prioritate; eroarea furnizorului nu alege adversar Native de rezervă.

Indiciile, bara și Game Review cer în continuare observații exacte, legale, legate de sursă și adâncimea completă potrivită. Decizia fără scor nu poate deveni analiză evaluată. Corecția nu completează automat analiza anterior incompletă.

Deciziile și erorile păstrează UCI original. La eroare se păstrează întregul context înaintea închiderii transportului. Android salvează atomic în jurnal limitat; Web atașează cererea și rezultatul brut. O componentă sau procesul gazdă nu dovedesc randarea/executabilul Android.

Celulele aserțiunilor Extent au previzualizare compactă. Checks.evidence publică întreg contextul, eroarea/UCI, rezultatele, PGN și metadatele ratingului în corpuri ATF distincte, fiecare limitat explicit la 8 MiB. Previzualizarea corpurilor originale este dezactivată, cea a aserțiunilor rămâne. Observația nu ține loc de aserțiune; corpul fără aserțiuni eșuează. Guvernanța verifică finalul unei observații de 40.000 caractere și cazul fără aserțiuni.

## Suită de componente reproductibilă

stockfish-opponent-stops.json păstrează ambele checkpointuri și ieșirile observate. Componentele reproduc erorile, resping bestmove ilegal/vechi, păstrează schimbul de coaching eșuat și resping scoruri exacte inventate. Proba Web compilată execută aceleași cazuri cu WASM fixat și validare Java.

<details>
<summary><strong>Rulează componentele Lite reproductibile</strong></summary>

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=LiteOpponentSuite' `
  "-Dchess.stockfish.bundle=$site" "-Dchess.extent=$report"
```

</details>

$site este buildul Web extern calificat. Fără el, proba compilată este omisă explicit. LiteOpponentSuite importă valorile originale Node în ATF Extent; numărul TAP sau lipsa aserțiunilor nu califică rularea. Acoperă și coaching strict, izolarea furnizorilor, matematica ratingului și negativele politicii.

Importul celor patru profiluri, obiectivele de calitate explicit nerezolvate și importul ligii Lite sunt audituri etichetate benchmark. Se execută explicit sau prin suitele lor; o colecție istorică absentă nu produce componente de produs omise la calificare. CalibrationSuiteSelectionTest descoperă planurile JUnit reale și protejează ambele limite. Probele Web compilat/proces gazdă păstrează intrări explicite.

Cadrele istorice de învățare își păstrează checkpointul și amprenta canonică. Mapperul citește setup-ul Native/numele implicit fără producător inventat; câmpurile moderne explicite sunt validate și contribuie la identitate. Componentele resping motor null/necunoscut și înlocuirea Native istoric cu Lite. Contractul meniului Android verifică toate patru opțiunile în ordinea consumată. Sunt corecții de compatibilitate ale auditului/testelor; algoritmii de joc rămân neschimbați.

## Regresie Android semnată

Cititorul de calificare urmărește ierarhia reală caz/fază din Extent. Cardurile informative rămân în corpul documentat; titlurile lor nu pot crea alt caz sau altă fază. Probele negative de guvernanță resping corpurile fără aserțiuni evaluate, inclusiv rapoartele cu aserțiuni doar în pregătire sau marcaj de aserțiune escapat. Mulțimea cazurilor Surefire originale trebuie să coincidă exact cu raportul randat.

Sanity-ul motorului inclus păstrează cele 37 aserțiuni de coaching și adaugă opt aserțiuni separate pentru adversar, din aceleași două fixture-uri. Octeții Android/componentă trebuie să coincidă. Importul respinge context/transcript schimbat, scor inventat și verdict original eșuat. Extent păstrează întregul rezultat brut; decizia de joc nu califică evaluarea exactă.

## Calibrare nesaturată, maximum 100 jocuri

[Politica YAML](../../../atf-tests/src/test/resources/lite-opponent-calibration.yaml) fixează plafonul, nodurile pilotului, ancora, familiile, prefixele și bootstrapul înainte de joc. [LiteOpponentLeague](../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentLeague.java) colectează într-un director extern nou sub `SAH_STUDY_ROOT`, cu clasele de joc înghețate.

- Pilot: două familii, ambele culori, pentru fiecare buget predeclarat al ancorei. Dacă niciun scor rezolvat nu intră în interval, se folosește fallbackul declarat. Toate încercările intră în același plafon.
- Se alege ancora pilot cea mai apropiată de 50%; neterminatele rămân separate. Rezultatele finale nu schimbă ancora.
- Finalul folosește alte etichete și prefixe declarate, ambele culori. Etichetele pot avea același start. rating-clusters.json le grupează după primele două semimutări reale din plan, fără rezultate. Intervalul reeșantionează clusterele corelate cu ponderile lor reale; nu tratează prefixele repetate drept familii independente. API-ul obișnuit cu ponderi egale păstrează garda strictă de eșantionare.
- Fiecare joc păstrează registrul legal complet, observațiile, comenzile ancorei, PGN și rezultat. La plafon rămâne neterminat, fără adjudecare artificială ca remiză.
- Estimarea este relativă la configurația Stockfish 19 desktop și nodurile sale; nu este Elo uman/FIDE, echivalență Full sau ΔElo Native. Saturarea păstrează rezultatul infinit/indisponibil și limita sa.

Dacă ancora rămâne nepotrivită după pilot, opriți prospectiv și păstrați toate încercările/prefixele. Colecția exploratorie întreagă este exclusă din estimarea redesenată. Înghețați noua politică înaintea jocului, excludeți familiile încercate și taxați tentativele anterioare în plafonul comun. README-ul colecției deține numerele și rezultatele; nu agregați configurații diferite într-un rating favorabil.

Excluderea etichetei de deschidere nu dovedește poziție nouă. Calibrarea măsoară configurația fixă pe lotul declarat; învățarea tactică pe familii noi cere excluderea canonică/sursă din [evaluarea Native A/B](../../../docs/testing/hard-ab-elo.md).

Pentru audit adăugați -Dchess.liteLeague=$collection. Importul reia mutările, PGN, rezultatele, excluderea pilotului și recalculează ratingul/intervalul/sensibilitatea. Negativele resping registre/faze străine chiar cu hash recalculat.

Rezumatul curent este rating-clustered.json. rating.json al producătorului vechi păstrează ajustarea nominală originală și nu este suprascris. LiteOpponentRating plan derivă clusterele, summarize calculează analiza corectată cu clase identificate separat. Niciun pas nu schimbă mutările sau motorul înghețat.

Calibrarea finală păstrată are 40 de partide: 13 victorii, 9 remize, 8 înfrângeri și 10 neterminate, contra Stockfish 19 desktop la UCI_Elo 3190 / 4M noduri solicitate. Lite păstrează repertoriul și politica de 200k. Performanța pe partidele încheiate este 3248, cu anvelopă descriptivă 95% pe clustere/cenzurare de 3101–3411 și sensibilitate toate-pierdute/toate-câștigate pentru neterminate de 3146–3327. Etichetele deschiderilor provin din trei clustere inițiale corelate; fiecare pilot și încercare întreruptă intră în totalul de 98 de partide începute. Colecția originală și `rating-clustered.json` corectat rămân sub `.studii/lite-opponent` în `SAH_STUDY_ROOT`. Rezultatul relativ la configurație nu dovedește execuția Android, Elo uman sau progres pentru Native Hard.

## Dovezi și livrare

Configurează `SAH_STUDY_ROOT` cu directorul extern al studiilor. Urmați [contractul admiterii în arhivă](../../../docs/testing/engine/puzzles/learning-archive.md) pentru a localiza colecția cu sursă verificată prin README-ul său extern; corecția curentă este în .studii/lite-opponent. Extent include expected/actual și verdictele. Registrele PGN/UCI originale rămân separat pentru reluare independentă; compilările temporare nu devin studii permanente.

Pentru fiecare ediție, construiți și semnați sursa integrată, rulați sanity limitat și verificați descărcarea README→asset prin RAG. [Ediția 0.18.0](https://github.com/crististefanita/chess/blob/c83becefe66fb81f0841cd1edf3f96f44ed67959/release/0.18.0/reports/README.md) păstrează calificarea APK-ului semnat exact: 807 componente și 75 aserțiuni native, inclusiv ambele contexte anterior blocate. Domeniile execuțiilor originale rămân distincte de studiul anterior de calibrare.
