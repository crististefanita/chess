# Evaluarea AI în Chess Lab

## Pe scurt

[Sursele analizei](analysis-sources.md) arată unde Stockfish 19 furnizează date de deschidere memorate și unde rulează în continuare căutarea Java sau evaluarea statică nativă.

- **Politica actuală.** Adversarul, indiciul și bara de evaluare au bugete separate. Căutarea Hard din prim-plan începe cu 100.000 de noduri suplimentare și poate continua adaptiv până la 200.000. [Configurația căutării](../../chess-core/src/main/resources/match-ai.yaml)
- **Bugetele indiciului.** Căutarea ordinară are o alocație de 200.000 de noduri, inclusiv orizonturile, frontiera tactică și compararea alternativelor. Dovada forțată activată are o rezervă taxată separat, plafonată la 5.000.000 de noduri prin [coaching-proof.yaml](../../chess-core/src/main/resources/coaching-proof.yaml). Acesta nu este un plafon total de 200k pe decizie; păstrați statusul finalizării și ambii contori de lucru. [Contractul dovezii](#frontiera-dinamică-de-coaching)
- **Acceptanță.** `MatchAiGovernanceTest` și `HardAdaptivePolicyTest` verifică politicile, iar `ChessBenchmarkSuite` măsoară deciziile față de un oracol fix. Comparațiile istorice de mai jos aparțin versiunii măsurate.
- **Curse de pioni.** Evaluarea comună și confirmarea taxată a pionului exterior au propriul [contract structural și contraexemple](pawn-race.md).
- **Elo afișat.** [Contractul analizei partidei](game-review.md) definește categoriile, precizia și estimările afișate. Aplicația citește reperele de rating din configurația ediției. [Repere de rating](../../chess-core/src/main/resources/game-review.yaml)

- **Recomandări Stockfish.** Partida AI Web și Tabla de analiză folosesc același rezultat MultiPV exact legat de sursă (MultiPV 3). Oferă cel mult trei linii legale: liderul și alternative la maximum 60 cp și 50 de puncte de scor așteptat; poate rămâne și o linie cu aceeași distanță de mat. Același rezultat furnizează taburile cu mutări și redarea; schimbarea tabului nu caută din nou. [Politica proiecției](../../chess-core/src/main/java/ro/atf/chess/MatchHint.java) · [Politica furnizorului](../../web/src/main/web/stockfish-analysis.mjs) · [Contractul componentelor](../../atf-tests/src/test/java/ro/atf/chess/ExternalEngineAnalysisTest.java)

<details>
<summary><strong>Politicile și limitele căutării</strong></summary>

| Rută | Ce păstrăm în rezultat |
|---|---|
| Hard în joc | Mutarea legală, adâncimea încheiată, vizitele taxate și linia publicată. Ultimul orizont aplică [regula de stabilitate](#buget-adaptiv-în-prim-plan). |
| Finaluri de turnuri | Istoricul complet de repetare, extensia configurată și fereastra de scor la rădăcină. [Politica](../../chess-core/src/main/resources/match-ai.yaml) |
| Indiciu de coaching | Bugetul propriu și frontiera tactică. La schimbarea filei rămân împreună scorul încheiat și varianta lui. [Comparația indiciului](#comparația-selectivă-a-indiciului-și-auditul-mutărilor) |
| Bara de evaluare | Estimare separată la două semimutări și corecție limitată de la trei. [Contractul afișării](game-review.md) |

- **Ordonare.** Șahurile și replicile memorate stabilesc ordinea căutării. Scorurile și limitele provin din fereastra curentă. [Diagnostic](../testing/native-diagnostics.md)
- **Repertoriu.** Istoricul exact și starea legală selectează candidații verificați. Ordinalul salvat reproduce alegerea după restart. [Componenta de persistență](../../atf-tests/src/test/java/ro/atf/chess/OpeningVarietyTest.java)
- **Repetare.** Repetarea care oferă remiză primește scor neutru la rădăcină. A cincea apariție încheie partida. [Politică și controale](../../atf-tests/src/test/resources/repetition-regression.yaml)
- **Transpoziții.** Scorul exact, limita tipizată și indiciul de ordonare au contracte distincte. [Cache](#cache-exact-pentru-hard)

</details>

## Legalitatea poziției și ocuparea tablei

`ChessPosition` păstrează un bitboard `occupied` de tip `long`, cu un bit pentru
fiecare câmp ocupat. Verificarea legalității aplică virtual schimbările plecării,
destinației, capturii en passant și turnului de la rocadă, apoi verifică atacurile
asupra regelui în poziția rezultată, fără să construiască o poziție copil pentru fiecare
candidată. Jucarea unei mutări creează în continuare o poziție separată; ocuparea
se actualizează din valorile finale ale câmpurilor schimbate.

Măștile de raze precalculate selectează cel mai apropiat câmp ocupat din fiecare
direcție. Acea piesă stabilește dacă un atac pe rază ajunge la rege; atacurile
prin salt și pe rază urmează în continuare regulile încărcate din YAML. Ordinea
mutărilor legale, variantele YAML acceptate, alegerile promovării, rocada și
en passant își păstrează semantica. [Componente diferențiale și invariante](../testing/README.md#invariantele-legalității-poziției)

## Dezvoltarea Nimzo verificată

Folosiți repertoriul verificat pentru pozițiile exacte cu recomandare calificată. Păstrați legalitatea, culoarea la mutare și drepturile de rocadă în identitatea poziției. Auditați separat decizia adversarului și îndrumarea. [Componente Nimzo și domeniu](../../atf-tests/src/test/java/ro/atf/chess/NimzoRepertoireTest.java)

## Frontiera căutării și evaluarea schimburilor

- **Continuarea legală.** Fie `L(s)` mutările legale ale stării `s`. Pentru ținta `q`, folosiți `R(s,q) = { m ∈ L(s) | destinație(m) = q și există o piesă capturată }`.
- **Valoarea frontierei.** În șah, căutați ieșirile legale. În afara șahului, păstrați maximul dintre scorul static și scorurile negate ale copiilor eligibili. Rezultatele terminale păstrează scorurile proprii.
- **Rădăcini comparabile.** Folosiți același orizont, mod de extindere și buget. Păstrați distincte scorurile exacte și limitele și numărați numai lucrul încheiat.
- **Linia raportată.** Scorul și varianta provin din aceeași căutare. Orizontul nominal exclude vizitele suplimentare de frontieră. [Componente de frontieră](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java) · [Diagnostic Native](../testing/native-diagnostics.md)

## Buget adaptiv în prim-plan

Căutarea inițială pregătește clasamentul. Controlerul adaptiv taxează vizitele suplimentare din baza configurată de 100.000 și până la plafonul de 200.000. [Politica tipizată](../../chess-core/src/main/resources/hard-adaptive.yaml)

```mermaid
flowchart LR
    accTitle: Deciziile Native Hard într-un singur buget
    accDescr: Fiecare vizită consumă din bugetul curent. O iterație întreruptă sau neconfirmată păstrează ultimul rezultat eligibil.
    A["Rădăcini legale"] -->|extinde| B["Iterație la adâncimea h"]
    B -->|verifică| C{"Bugetul permite vizita"}
    C -->|continuă| B
    C -->|întrerupe| F["Ultimul rezultat eligibil"]
    B -->|încheie| D{"Regula de publicare"}
    D -->|acceptă| E["Scor și linie legală la h"]
    D -->|păstrează| F
```

<details>
<summary><strong>Legendă — vizite, încheiere și publicare</strong></summary>

- Controlerul poate acorda rezerva configurată cât timp stiva căutării este activă.
- O comparație încheiată furnizează un scor exact sau o limită tipizată în fereastra ei.
- La ultimul orizont, un lider schimbat cere una dintre confirmările explicite înainte de publicare.

</details>

| Decizie | Regulă |
|---|---|
| Continuarea la limita de bază | Acordați rezerva dacă orizontul minim e incomplet, regele e expus, cache-ul e rece după suficiente observații sau există o probă de schimb în curs. |
| Păstrarea lucrului | Refolosiți stiva recursivă, ordinea rădăcinilor și transpozițiile deciziei. Taxați lucrul rezervat din același buget. |
| Acceptarea unui lider final schimbat | Cereți dovada aplicabilă de [promovare](#confirmarea-promovării-prin-schimb-închis), [replică a damei](#verificarea-replicii-damei-după-captura-de-la-rădăcină) sau [pion exterior](pawn-race.md). |

[Componentele bugetului adaptiv și ale întreruperii](../../atf-tests/src/test/java/ro/atf/chess/HardAdaptivePolicyTest.java)

## Verificarea schimburilor din indiciu

Bugetul obișnuit al indiciului acoperă împreună căutarea inițială, schimburile tactice și comparația rădăcinilor. Citiți limitele din [politica partidei](../../chess-core/src/main/resources/match-ai.yaml). [Contractul îndrumării dinamice](#frontiera-dinamică-de-coaching) definește dovada taxată separat.

Poziția inițială comună și varianta evaluată identifică indiciul. Previzualizarea le păstrează pe ambele. Estimarea statică la rejucare este independentă de clasament. [Contractele indiciului](../../atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java) · [Rejucare fără mutații](../../atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java)

## Comparația selectivă a indiciului și auditul mutărilor

Păstrați liderul inițial și cel puțin o alternativă observată la alt orizont încheiat. Comparați-i la același orizont cu intrări compatibile în cache. O valoare din interiorul ferestrei inițiale poate fi exactă chiar dacă ramurile eliminate au întors limite.

La o inversare a liderului la adâncimea `h`, folosiți cel mai recent orizont par anterior eligibil.

- **`h` par.** Folosiți `h − 2`.
- **`h` impar.** Folosiți `h − 1`.
- **Confirmare neîncheiată în același mod.** Publicați rezultatul inițial la adâncimea efectivă.

Evaluați o rădăcină cu faze libere și forțate proaspete, cu aceeași poziție, perspectivă, adâncime și opțiuni. Evaluați separat prima replică și capătul variantei. [Protocol de audit](../testing/engine/hint-audit.md) · [Contractele componentei](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java)

## Prima colecție de audit mutare cu mutare

| Domeniu | Dovezi |
|---|---|
| Poziție fixă | Rădăcina aleasă, prima replică adversă și poziția finală, cu rangul mutării, istoricul și cele două căutări la rece. |
| Partide pereche | Forța de joc în ambele culori, din aceleași poziții de start. |

[Procedura de audit](../testing/engine/hint-audit.md)

## Corecția creditului italian și calibrarea Hard nativ

Creditul dintr-un orizont anterior poate nominaliza o mutare. Retrogradați o cedare de material când scorul brut încheiat iese din fereastra admisă. Păstrați schimburile echilibrate și alternativele pentru care limitele lasă verdictul deschis. [Verificarea creditului și a sacrificiilor corecte](../../atf-tests/src/test/java/ro/atf/chess/HintCreditRegressionTest.java)

Calibrați adversarul prin ruta lui efectivă de joc, în ambele culori și cu configurația fixată. Păstrați partidele neterminate distincte de remize. [Protocolul ligii](../testing/hard-ab-elo.md)

## Studiul frontierei native și auditul puzzle-urilor

Verificați apărările liniștite și schimburile neîncheiate la un orizont comun, cu un singur buget. Proba pe o rădăcină izolată explică linia, iar căutarea completă stabilește alegerea publicată. [Martorii executabili ai oracolului](../../atf-tests/src/test/java/ro/atf/chess/NativeFrontierWitnessTest.java)

Auditați problemele cu politica efectivă a adversarului. Înregistrați mutarea, adâncimea încheiată, vizitele taxate și varianta rezultată. Verificați separat plafoanele repertoriului și căutării adaptive. [Benchmarkul de probleme](../testing/engine/puzzles/hard-puzzle-study.md)

## Control la fiecare schimbare

1. Rulați suita JVM înainte de schimbare. Comparați din aceeași copie TMP, cu același executabil Stockfish și același YAML de evaluare. Păstrați raportul Extent din fiecare rulare.
2. Înregistrați poziția în care decizia a fost slabă, mutarea aleasă, replica omisă și evaluarea de referință. Folosiți aceste exemple pentru ajustarea căutării. Păstrați setul de control fix în timpul ajustării și adăugați separat poziții noi pentru verificare.
3. Comparați Basic, Advanced, Hard și prima recomandare pentru fiecare poziție. Urmăriți pierderea medie a scorului așteptat, numărul pierderilor mari și potrivirile exacte. Verificați adâncimea finalizată, nodurile suplimentare și latența. Comparați latențele pe același dispozitiv, în condiții similare.
4. La regresie, deschideți în Extent pozițiile cu pierderea cea mai mare și verificați dacă mutarea a fost depunctată din cauza orizontului, a unei egalități sau a bugetului epuizat. Mențineți pragurile în timpul experimentului și justificați separat orice revizie a setului sau a pragurilor.

```powershell
mvn @mavenRepo test '-Dtest=ChessBenchmarkSuite' "-Dchess.stockfish=$stockfish" '-Dchess.extent=target/match-ai-benchmark.html'
```

- Setați `$stockfish` la executabilul Stockfish 19. Verificarea pornește câte o căutare la adâncimea fixată în YAML pentru poziția întreagă și pentru mutarea Chess, cu un fir, 16 MiB de hash și memorie resetată între căutări. Scorul așteptat Stockfish este `W + D/2` în miimi. Diferența dintre căutări se plafonează la zero când cea restrânsă găsește o evaluare mai bună. Raportul arată și scorul UCI pentru fiecare mutare, ca să se vadă maturile sau diferențele care apar la un scor așteptat deja saturat. [Set și praguri](../../atf-tests/src/test/resources/match-ai-benchmark.yaml) · [Stockfish 19](https://github.com/official-stockfish/Stockfish/releases/tag/sf_19) · [Scorurile WDL Stockfish](https://official-stockfish.github.io/docs/stockfish-wiki/Useful-data.html)

- Scorurile acestui set măsoară alegerea unei mutări din poziții fixe. Pentru o estimare Elo, folosiți perechi de partide pe aceleași deschideri, cu culori inversate, timp fix și interval de încredere. Păstrați rezultatele partidelor separat de acest raport pe poziții.

## Liga offline

| Profil | Adâncime maximă | Noduri suplimentare ordinare |
|---|---:|---:|
| Basic | 3 | 0 |
| Advanced | 4 | 10.000 |
| Hard în prim-plan | 6, cu lider stabil | 100.000 bază, până la 200.000 adaptiv |
| Indiciu | Până la 7 semimutări ordinare; dovadă forțată la activare | 200.000 ordinare; [rezervă separată de dovadă](#frontiera-dinamică-de-coaching) |

- Guvernanța cere creșterea strictă a adâncimii și bugetului între profilurile adversarilor. Indiciul are cel puțin adâncimea Hard configurată și propria alocație plafonată. În finalurile cu turn sau damă și regi, toate nivelurile, indiciul și bara folosesc aceeași evaluare a distanței dintre regi și a spațiului regelui apărat. Testele verifică transformarea avantajului în mat cu ambele culori și conservarea perspectivei albului în afișaj.

- Protocolul ligii folosește aceleași deschideri cu ambele culori și aceleași
  bugete. O partidă neterminată contribuie cu un interval, iar Elo relativ se
  raportează împreună cu incertitudinea.

### Diagnosticul deciziei

Comparați rădăcinile legale la același orizont, buget și cache. Calculați diferența de scor așteptat prin interogări Stockfish la rece, H17/H19. Numărați comparațiile încheiate și păstrați diferența dintre o limită tipizată și un scor exact. [Procedura de diagnostic Native](../testing/native-diagnostics.md)

### Rezultatele ancorei externe

Pentru o estimare nouă, puneți motorul Native curent să joace contra unei configurații Stockfish fixate. Înghețați executabilul, nivelul, bugetul de noduri, plafonul de joc și familiile noi înainte de sesiune. Inversați culorile în fiecare pereche.

```mermaid
flowchart LR
    accTitle: Calibrarea Native Hard
    accDescr: Un lot înghețat de poziții și un plan de partide pereche verifică separat transferul deciziilor și forța de joc.
    A["Native curent și Stockfish fixat"] -->|îngheață| B["Poziții și deschideri pereche"]
    B -->|verifică| C["Auditul deciziilor la H17 și H19"]
    B -->|rulează| D["Partide pereche în ambele culori"]
    D -->|estimează| E["Elo relativ și incertitudine"]
```

<details>
<summary><strong>Legendă — decizii, partide și calibrare</strong></summary>

- Auditul măsoară completarea căutării și pierderea de scor așteptat pe aceeași poziție.
- Partidele folosesc același start în ambele culori. Intervalul reeșantionează perechi întregi.
- O partidă neterminată contribuie cu un interval de scor. Proba de observație lasă ratingul aplicației neschimbat.

</details>

| Scop | Metodă și dovezi |
|---|---|
| Înțelegerea căutării | Rețineți rădăcina aleasă, adâncimea încheiată, vizitele taxate și prima replică ce schimbă evaluarea. [Componente](../../atf-tests/src/test/java/ro/atf/chess/NativeFrontierWitnessTest.java) |
| Observarea forței curente | Păstrați rezultatele originale și raportați Elo relativ, intervalul și sensibilitatea la neterminate. [Calibrarea pereche](../testing/hard-ab-elo.md#partide-pereche-și-elo) |
| Reproducerea reperului aplicației | Folosiți ancorele versionate și recepțiile lor originale. [Fixture-ul ancorei](../../atf-tests/src/test/resources/ai-anchor-observations.yaml) · [Analiza partidei](game-review.md) |

Într-un checkout extern curat, setați calea executabilului fixat în `$stockfish` și alegeți un director de rezultate gol, `$study`. Selectorul rulează perechile configurate și scrie rezultatul lângă Extent.

```powershell
mvn -B -ntp -pl atf-tests -am test `
    '-Dtest=AiAnchorBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Dchess.stockfish=$stockfish" "-Dchess.anchor=$study/anchor.tsv" "-Dchess.extent=$study/anchor.html"
```

## Analiza partidei

- Metoda de [evaluare a unei semimutări](game-review.md#evaluarea-unei-semimutări),
  [categoriile și precizia](game-review.md#categorii-și-precizie) și
  [estimarea Elo](game-review.md#cum-se-estimează-elo) sunt explicate la owner.
  Reperele AI afișate folosesc calibrarea externă guvernată din
  [`game-review.yaml`](../../chess-core/src/main/resources/game-review.yaml).

- Indexul recunoaște 3.865 de linii ECO. Caută ultima poziție denumită, inclusiv când partida ajunge la ea prin transpoziție, și marchează mutările de carte cât timp secvența urmează un prefix cunoscut. Numele ECO provin din catalogul englezesc CC0. Pentru regenerare, descărcați fișierele `a.tsv`–`e.tsv` de la revizia indicată și rulați scriptul de import cu chess.js 1.4.0. Guvernanța reia fiecare linie UCI și compară poziția rezultată cu EPD. [Revizia catalogului](https://github.com/lichess-org/chess-openings/tree/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39) · [Scriptul de import](../../scripts/import-review-openings.cjs)

- Am verificat și o estimare Elo bazată exclusiv pe pierderea de scor la mutare. În eșantionul de 800 de partide Blitz 3+0 din ianuarie 2024, pe benzile 1200–2400, mediile lotului de calibrare au fost 74‰, 86‰, 73‰, 70‰ și 75‰. Lotul separat a dat 103‰, 77‰, 43‰, 73‰ și 54‰. Variația între benzi a dus la folosirea rezultatului contra reperului AI pentru Elo și a pierderii de scor pentru precizie și clasificare. [Arhiva Lichess](https://database.lichess.org/#standard_games) · [Game Rating pe Chess.com](https://support.chess.com/en/articles/10773754-how-is-game-rating-calculated-in-game-review)

### Indiciul pe deschiderile ligii

- Setul fix de deschideri consemnează calitatea indiciilor înainte și după verificarea repertoriului.

<details>
<summary><strong>Poziții și verificări pentru Analiza partidei</strong></summary>

Pe aceleași 12 poziții de pornire, pierderea medie a indiciului față de Stockfish la adâncimea 13 a scăzut de la 127,3‰ la 73,0‰, apoi la 23,4‰ după verificarea repertoriului. Cazurile de cel puțin 150‰ au scăzut de la cinci la două, apoi la zero. Hard are același rezultat de 23,4‰ și zero pierderi mari. În Pirc, `…Bg7` înlocuiește `…Bd7` (296‰ pierdere), iar în Benoni, `…d6` înlocuiește `…Qa5` (299‰). Ambele replici coincid cu prima alegere Stockfish în aceste poziții. Testul guvernează pierderea cumulată, cazurile mari și plafonul de noduri. [Pozițiile ligii](../../atf-tests/src/test/resources/ai-league.yaml)

</details>

## Controlul deschiderilor

- Suita fixă verifică legalitatea mutărilor predate și compară Hard și indiciul cu Stockfish pe poziții din lecții.

<details>
<summary><strong>Acoperire, praguri și scoruri pe deschideri</strong></summary>

Suita Stockfish confirmă legalitatea tuturor mutărilor predate și verifică Hard și indiciul într-o poziție din fiecare lecție. Secvențele UCI sunt fixate în YAML. Guvernanța verifică acoperirea lecțiilor, ambele culori la mutare și corespondența fiecărei secvențe cu linia predată. Extent arată mutarea Chess, mutarea Stockfish și ambele scoruri pentru fiecare caz. Porțile de calitate folosesc pierderea medie și numărul cazurilor cu o pierdere de cel puțin 150‰. [Poziții și praguri](../../atf-tests/src/test/resources/opening-ai-benchmark.yaml)

| Profil | Pierdere medie inițială | După prima extindere a lecțiilor | Cazuri ≥150‰ înainte / după |
|---|---:|---:|---:|
| Hard | 117,3‰ | 59,5‰ | 2 / 1 |
| Indiciu | 70,1‰ | 25,4‰ | 2 / 0 |

În Italiană, indiciul a trecut de la `Bd6` la `Nf6` și pierderea a coborât de la 178‰ la 0‰. În Scandinavă, a trecut de la `Nc6` la `Nf6`, cu pierdere de la 366‰ la 0‰.

</details>

### Calibrarea Hard și a barei

- Alegerea mutării și eroarea afișajului sunt măsurate separat, cu indicatori distincți.

<details>
<summary><strong>Ratinguri externe și intervale de încredere</strong></summary>

În Franceza de avans, după `5.Nf3`, Hard a trecut de la `…Qa5` la `…cxd4`. Pierderea a scăzut de la 277‰ la 21‰ față de `…Nge7` în Stockfish 19. Pe setul existent de deschideri, pierderea medie Hard a coborât de la 59,5‰ la 19,1‰ și nu au mai apărut pierderi de cel puțin 150‰. Cele șase poziții suplimentare din Franceză și Scoțiană au o pierdere medie de 39,7‰ și un maxim de 127‰.

După `1.e4 e5`, prima recomandare este `Nf3`, iar bara afișează `+0,19` față de `+1,40` anterior și `+0,43` în Stockfish 19. Pe șapte poziții suplimentare, prima calibrare a scăzut eroarea absolută medie de la 70,7 cp la 13,1 cp. Benchmarkul compară separat alegerea mutării în scor așteptat și estimarea barei în centipioni, din perspectiva albului. [Setul și porțile de calibrare](../../atf-tests/src/test/resources/opening-calibration.yaml) · [Scara Stockfish](https://official-stockfish.github.io/docs/stockfish-wiki/Useful-data.html)

Când corecția la trei semimutări inversează semnul evaluării de la două, bara caută încă un orizont cu același număr de mutări pentru ambele culori. Dacă îl termină în bugetul existent, mediază cele două rezultate cu orizont par. După `1.d4 d5 2.c4`, bara trece de la `−0,19` la `+0,19`, față de `+0,22` în Stockfish 19. Eroarea scade de la 41 la 3 cp, iar media pe cele șapte controale ajunge la 7,7 cp. După `2…e6` eroarea observată este 33 cp, iar după `2…c6` este 8 cp. După acceptarea cu `2…dxc4`, bara afișează încă `−0,60` față de `+0,21`, un caz separat de compensare a pionului.

</details>

## Recaptura la frontiera Hard

Native Hard verifică o recaptură țintită la H5 când un pion advers de pe linia a șasea relativă poate fi capturat legal atât cu un pion, cât și cu dama. Ultima captură trebuie fie să ia un pion de pe penultima lui linie și să permită recaptura cu turnul ori dama, fie să schimbe două piese ușoare și să permită recaptura cu un pion.

- **Legalitate.** Folosiți o replică legală generată pe aceeași casetă. Lăsați șahul în căutarea obișnuită.
- **Buget.** Taxați căutarea țintită din același plafon și memorați-o după caseta țintă. Publicați varianta nominală H5.
- **Dovezi.** [Comparația la orizont comun și martorii](../testing/native-diagnostics.md#schimbul-la-orizontul-nominal).

## Cache exact pentru Hard

Memorați o linie exactă folosind poziția, adâncimea rămasă, distanța de la rădăcină, obiectivul și modul de extensie. Păstrați pătratul țintă când recaptura are țintă fixată. O citire din cache consumă în continuare o vizită. [Componente de recaptură și întrerupere](../../atf-tests/src/test/java/ro/atf/chess/NativeHardQueenFileTest.java)

| Intrare | Utilizare validă |
|---|---|
| Limită inferioară | Tăiere la beta sau peste beta. |
| Limită superioară | Tăiere la alfa sau sub alfa. |
| Exactă | Refolosește scorul ferestrei complete și linia legală. |
| Întreruptă | Lasă ramura și iterația neîncheiate. |

[Componentele frontierei](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java)

### Calibrarea versiunii live

Înghețați sursa de lucru, politica efectivă și executabilul de referință. Măsurați vizitele taxate separat de timpul de execuție. Comparați căutarea fixă cu cea adaptivă înainte de a testa o schimbare de resurse în partide pereche. [Procedura curentă a ancorei](#rezultatele-ancorei-externe)

## Calibrarea Basic cu adâncime selectivă

Basic caută două semimutări în poziții obișnuite. Contra unui rege singur, folosiți încă o semimutare pentru conversia elementară cu turn sau damă. Păstrați controalele de mat și pozițiile obișnuite din familii noi la recalibrare. [Configurația căutării](../../chess-core/src/main/resources/match-ai.yaml) · [Protocolul de calibrare](#rezultatele-ancorei-externe)

## Recaptura Hard la orizont

- Schimbarea se evaluează față de mutările fixe, pragurile capitolelor și pozițiile independente.

<details>
<summary><strong>Căutarea recapturii Hard și transferul</strong></summary>

Prima probă a verificat o singură replică de recaptură pe pătratul ultimei capturi la orizont, cu nodurile scăzute din plafonul de 44.000. Pozițiile în șah păstrează evaluarea de bază, iar cache-ul include pătratul recapturii. Tehnica aplică adâncime selectivă schimburilor de material. [Căutare la adâncime variabilă](https://ijcai.org/proceedings/1983/183)

Pe zece poziții fixe, pierderea Hard a scăzut de la 45,9‰ la 2,4‰ și pierderile majore de la una la zero. Tactica a urcat de la 87/100 la 92/100. Mat în trei a coborât de la 194/200 la 193/200, iar `intermezzo-012` a coborât capitolul de la 24/24 la 23/24. Proba a încălcat pragul Intermezzo și a rămas în TMP.

Limitarea recapturii la adâncimi pare a păstrat scorurile tuturor capitolelor de referință, inclusiv 194/200 la Mat în trei și 24/24 la Intermezzo. În lotul fix Stockfish a rămas însă pierderea de 45,9‰, cu aceeași pierdere majoră. Colecția extinsă a dat 61/72 la Antrenament tactic cu Hard live, dintre care 22/24 în exercițiile noi. [Selecția publică](quest-curation.md#antrenament-tactic-și-lot-de-verificare)

Recaptura aplicată numai după ce o piesă ia una mai ieftină a trecut toate pragurile fixe. A obținut 95/100 la Tactică, 24/24 la Intermezzo și 192/200 la Mat în trei, față de 194/200 în codul live. Pe lotul fix Stockfish a păstrat 2,4‰ și zero pierderi majore. Pe 24 de poziții din 12 deschideri separate, cu ambele culori la mutare și Stockfish 19 la adâncimea 15, pierderea medie a urcat de la 53,0‰ la 68,0‰. Candidatul a îmbunătățit șase decizii, a egalat 14 și a înrăutățit patru. În Scandinavă, după `4.d4`, `…Nc6` a pierdut 399‰ față de `…Nf6`. În Siciliana clasică după `6.Bg5`, `…Nxe4` a pierdut încă 244‰ față de `…Bg4`. Candidatul rămâne în TMP.

În duelul direct, cu aceleași 12 deschideri și culori inversate, candidatul a obținut 10 victorii, 4 remize, 5 înfrângeri și 5 partide neterminate. Diferența estimată în duel este +73 Elo, cu interval 95% de la −137 la +307. Lotul independent și intervalul larg lasă creșterea Hard neconfirmată.

Restrângerea la recapturi după ultima mutare a lui Hard a trecut lotul fix, dar a crescut pierderea la 79,1‰ în cele 24 de poziții independente. Rezultatul arată că filtrul pe culoare singur nu rezolvă regresia.

</details>

## Rezolvarea quest-urilor cu obiectiv declarat

- Motorul de catalog primește obiectivul și dovedește matul împotriva tuturor apărărilor legale.

<details>
<summary><strong>Condiții de acceptare și rezultate pe obiective</strong></summary>

`HardQuestSolver` primește poziția și obiectivul. Pentru mat caută succesiv la o semimutare, trei și cinci, încearcă întâi șahurile și păstrează și mutările liniștite. O mutare de atac se dovedește numai dacă fiecare apărare legală permite continuarea. Tabela păstrează rezultatele exacte pe poziție și semimutările rămase. Plafonul este de 100.000 de noduri, iar epuizarea lui produce un rezultat distinct, fără soluție. Pentru material, aceeași evaluare minimax la trei semimutări cere o cheie unică și câștig forțat de cel puțin 200 cp. [Căutarea de dovezi în arbori de joc](https://research.tilburguniversity.edu/en/publications/proof-number-search-2/)

| Probă pe cele 200 de poziții de mat în trei | Soluții | Noduri medii | Maxim |
|---|---:|---:|---:|
| A · Hard în partidă | 194/200 | 14.446 suplimentare | 44.000 suplimentare |
| B · Dovadă, ordinea generatorului | 200/200 | 21.750 | 344.364 |
| C · Dovadă, șahuri înaintea mutărilor liniștite | 200/200 | 2.746 | 84.920 |

Comparația B/C folosește același plafon experimental de un milion de noduri. C a trecut apoi plafonul de 100.000 și a rezolvat 1.220/1.220 de quest-uri publice și 24/24 din lotul independent. Cheile YAML intră numai în aserțiune. Numărul de noduri al rezolvării și cel suplimentar al adversarului măsoară căutări diferite.

În partida Hard, oprirea la primul mat demonstrat a păstrat 194/200 la mat în trei și a redus media de la 14.446 la 9.657 de noduri suplimentare. Cele 24 de poziții independente au avut aceleași decizii, iar toate cele patru perechi de partide au avut secvențe identice, cu bilanț 3/2/3. Am integrat oprirea la dovadă ca economie de căutare. Poarta Stockfish rămâne la 45,9‰ și o pierdere majoră. Varianta cu fereastră nulă după prima ramură a obținut aceeași pierdere și a rămas în TMP. Ratingul Hard rămâne la estimarea de referință. [Protocol Fishtest](https://official-stockfish.github.io/docs/fishtest-wiki/Creating-my-first-test.html)

Rezervarea a 5.000 de noduri din bugetul de 44.000 pentru dovadă a dus la 199/200 la mat în trei. Antrenamentul a trecut de la 80/96 la 81/96, iar Tactica de la 87/100 la 86/100. Pe cele 24 de poziții independente cu istoric a ales aceleași mutări. Proba limita dovada la pozițiile primite fără istoric. A rămas în TMP. Cheia liniștită `…Nb4` din `mate3-005wy` a cerut 26.380 de noduri în căutarea de dovadă separată.

</details>

## Costul mutărilor legale și repertoriul Hard

- Controalele verifică numărul de mutări legale, paritatea alegerii și schimbările evaluării în bugetul fix.

<details>
<summary><strong>Costul căutării și verificările repertoriului</strong></summary>

Motorul păstrează pozițiile regilor când aplică o mutare. Verificarea șahului pornește de la rege, verifică atacurile scurte și se oprește la prima piesă pe fiecare rază. Direcțiile și atacurile folosesc în continuare regulile încărcate din YAML. La patru semimutări, cele patru poziții de control au produs 197.281, 4.085.603, 43.238 și 2.103.487 de continuări, identice cu Stockfish 19. Componenta verifică un subset rapid din aceleași poziții. [Poziții perft Stockfish](https://github.com/official-stockfish/Stockfish/blob/sf_19/tests/perft.sh)

Pe 48 de poziții, mutarea, adâncimea și nodurile Hard au coincis în cele patru rulări alternante. Medianele locale au fost 879 și 934 ms pentru generatorul anterior și 281 și 478 ms pentru cel actual. Percentila 95 a variat între 664 și 2.097 ms cu generatorul actual, sub sarcina rulărilor paralele. Măsurarea descrie JVM-ul local.

La 44.000 de noduri, evaluarea suplimentară a pionilor a crescut pierderea medie pe 24 de poziții independente de la 28,7‰ la 39,8‰. Adăugarea activității turnurilor și a protecției regelui a dus-o la 49,3‰. Bugetele experimentale de 110.000 și 175.000 au păstrat pierderea majoră din Siciliana cu `…e5`. Aceste variante rămân în TMP. [Model de evaluare pe faze](https://github.com/official-stockfish/Stockfish/blob/sf_14/src/evaluate.cpp)

În duelurile pe șase deschideri cu culori inversate, varianta cu pioni a avut 5 victorii, 5 înfrângeri și 2 partide neterminate. Varianta cu turnuri și protecția regelui a avut 4 victorii, 6 înfrângeri și 2 neterminate. Estimările diferenței au fost 0 Elo (−280–+280) și −58 Elo (−280–+191). [Metodologia Fishtest](https://official-stockfish.github.io/docs/fishtest-wiki/Creating-my-first-test.html)

Repertoriul Hard are șase replici noi pe poziții exacte. Stockfish 19 a ales aceeași replică la adâncimile 13, 16 și 19 pentru fiecare poziție. În Siciliana cu `…e5`, `Nxe5` a obținut la adâncimea 19 un scor așteptat de 993‰, față de 519‰ pentru `Nc3`. În Siciliana clasică, `…e6` a obținut 458‰ față de 277‰ pentru `…Bg4`. După replica de repertoriu, Hard caută continuarea cu plafonul de 44.000. [Repertoriu YAML](../../chess-core/src/main/resources/ai-repertoire.yaml)

Poarta fixă Stockfish a trecut cu 10/10 alegeri identice, pierdere medie 0‰ și zero pierderi majore. Poziția Siciliană intră în repertoriu, astfel că rezultatul măsoară și acoperirea repertoriului. Pe lotul anterior de 24 de poziții, 23 de decizii au coincis și una s-a îmbunătățit, cu pierdere medie de la 53,0‰ la 44,5‰. Lotul include Siciliana clasică din repertoriu. În cele 12 partide începute din pozițiile celor șase replici, cu culorile inversate, candidatul a obținut 6 victorii, o remiză, 3 înfrângeri și 2 partide neterminate. Estimarea diferenței este +89 Elo, cu interval de 95% de la −154 la +338. [Protocolul ancorei](#calibrarea-versiunii-live)

</details>

### Recalibrare pe cele 12 deschideri standard

- Comparația pe 12 deschideri inversează culorile și raportează intervalul alături de estimare.

<details>
<summary><strong>Schimbări controlate și rezultate independente</strong></summary>

Fiecare rând are 24 de partide cu Stockfish 19 la `UCI_Elo 1500`, un fir, 6.000 de noduri cerute pe mutare și ambele culori. Bilanțul este victorii, remize, înfrângeri și partide neterminate.

| Profil | Bilanț | Elo estimat | Interval 95% |
|---|---:|---:|---:|
| Basic | 2 / 0 / 22 / 0 | 1083 | −∞–1268 |
| Advanced | 6 / 0 / 11 / 7 | 1427 | 955–1691 |
| Hard înaintea repertoriului nou | 12 / 1 / 8 / 3 | 1558 | 1363–1755 |
| Hard cu repertoriul nou | 8 / 0 / 8 / 8 | 1500 | 1268–1780 |

Reluarea secvențelor UCI confirmă zero întâlniri cu cele șase poziții noi la mutarea lui Hard în ambele serii. Cele două estimări Hard diferă între rulările ancorei cu putere limitată. Duelul din pozițiile de repertoriu oferă măsura directă a schimbării, cu interval care include zero. [Protocolul ancorei](#calibrarea-versiunii-live)

Duelul direct pe alte 12 deschideri a dat 13 victorii, două remize, șapte înfrângeri și două partide neterminate pentru candidatul de 88.000. Diferența estimată este +89 Elo, cu intervalul 95% de la −14 la +232. Păstrăm bugetul live de 44.000 și folosim proba cu 88.000 pentru a identifica pozițiile unde căutarea selectivă poate economisi noduri.

</details>

## Captura imediată de pion în căutarea Hard

- Hard poate păstra captura imediată a unui pion când o linie completă la adâncime impară doar amână aceeași captură.

<details>
<summary><strong>Politica de captură cu pionul, liga și scorul</strong></summary>

Când adâncimea pară a clasat prima o captură imediată de pion, Hard poate păstra acel rezultat dacă linia impară preferă o mutare liniștită și abia la ultima semimutare capturează același pion. Condițiile cer material cel puțin egal în linia capturii imediate, un orizont complet pentru ambele variante și pionul prezent pe aceeași casă până la captură. Matul dovedit are prioritate. Regula se aplică în căutarea obișnuită Hard, în afara repertoriului și a căutării de final de turnuri. Cheia `hard-horizon.preserve-pawn-capture` permite dezactivarea pentru A/B. [Politica YAML](../../chess-core/src/main/resources/match-ai.yaml)

| Lot | Referință → candidat | Martor |
|---|---|---|
| Siciliana cu pion expus, două poziții de reglaj și două de verificare | `Nc3 → Nxe5` în toate cele patru poziții | Stockfish 19 a ales `Nxe5` la adâncimile 14, 17 și 19. |
| Poziții cu negrul la mutare | `Nc6 → Nxe4` într-o poziție; două capturi deja corecte se păstrează | Stockfish 19 a ales `Nxe4` la toate cele trei adâncimi. |
| Pion apărat sau damă pe c7 | Deciziile martor rămân neschimbate | La adâncimea 19, Stockfish preferă dezvoltarea. |
| Tactică în Siciliana cu …h6 și Nc3 | Hard păstrează `Nd5`; Stockfish preferă `Nxe5` | Orizontul de patru indică pierdere de material, iar următorul nu se termină în buget. |

Pe patru poziții tematice, fiecare versiune a jucat cu ambele culori contra Stockfish 19, `UCI_Elo 1500`, un fir și 6.000 de noduri cerute pe mutare. A și B au refolosit răspunsul Stockfish cât timp istoricul a coincis. Șase trasee au rămas identice. În celelalte două, B a câștigat cu albele la semimutările 41 și 39; A a rămas activă la plafonul 180 și a câștigat la 135. Bilanțurile sunt 4 / 0 / 3 / 1 pentru A și 5 / 0 / 3 / 0 pentru B. Intervalele estimărilor se suprapun.

Poarta fixă a păstrat 10/10 pentru Hard și plafonul de 44.000 de noduri suplimentare. Pe probleme fără obiectiv transmis motorului, rezultatele au rămas 500/500, 300/300, 194/200, 87/100, 80/96 și 24/24. Solverul cu obiectiv declarat a păstrat 1.220/1.220 publice și 24/24 independente. Testul comparativ al indiciului a dat aceeași abatere în A și B, 281‰ cumulat pentru indiciu și 257‰ pentru Hard pe 12 poziții. Diferența vine din Catalană, unde indiciul preferă `cxd5` cu 49‰ pierdere, față de `Nc3` cu 25‰ la Hard. [Feedback AI](../feedback/README.md)

În repetarea tematică, după restrângerea regulii la același pion și la orizontul imediat precedent, A a obținut 3 / 0 / 2 / 3 și B 5 / 0 / 2 / 1. Una dintre cele două partide câștigate în plus s-a schimbat ulterior față de poziția de pornire. Pe șase deschideri neutre cu răspunsuri comune, cele 12 trasee au coincis și fiecare variantă a obținut 7 / 0 / 3 / 2. Estimarea Hard este 1620 Elo, cu intervalul 1500–1917. Lotul neutru nu demonstrează un câștig general.

| Profil | Ultimul lot neutru | Elo estimat | Interval 95% |
|---|---:|---:|---:|
| Basic | 0 / 0 / 11 / 1 | 955 | −∞–1309 |
| Advanced | 4 / 0 / 5 / 3 | 1471 | 1083–1917 |
| Hard | 7 / 0 / 3 / 2 | 1620 | 1500–1917 |

Fiecare profil are câte 12 partide cu aceeași ancoră. Basic și Advanced folosesc seria de calibrare, iar Hard seria A/B cu răspunsuri comune. Intervalele rămân largi. Reperele afișate în aplicație provin în continuare din calibrarea guvernată. [Protocolul ancorei](#calibrarea-versiunii-live)

</details>

## Verificarea schimburilor după o captură de pion

- Verificarea schimburilor compară mutări căutate separat și este evaluată pe poziții fixe și în partide pereche.

<details>
<summary><strong>Politica de schimburi, regresii și rezultate</strong></summary>

Hard pornește de la clasamentul obișnuit. Într-o poziție cu material egal și fără șah la rădăcină, o captură de pion care conduce la trei semimutări, cu un câștig aparent de cel puțin doi pioni, poate fi verificată dacă liderul de la patru semimutări este altul și următoarea iterație nu furnizează un rezultat acceptabil. Comparația caută separat cele două mutări la aceeași adâncime, cu până la două semimutări pentru capturi, promovări și ieșiri din șah. Captura trece înainte doar dacă ambele verificări se termină, scorul ei e mai bun și linia câștigă material de cel puțin un pion. Rezerva `hard-horizon.pawn-exchange-nodes` consumă până la 7.000 din cei 44.000 de noduri suplimentare și se poate dezactiva cu valoarea zero. [Politica YAML](../../chess-core/src/main/resources/match-ai.yaml)

După `1.e4 c5 2.Nf3 h6 3.Nc3 e5`, căutarea la patru semimutări ajungea la `Nxe5 Qf6 Nxf7 Qxf7` și evalua o pierdere de material. Verificarea completă compară și alte răspunsuri. Stockfish 19, la adâncimea 20 cu mutarea forțată, a dat +241 cp pentru `Nxe5` și +37 cp pentru `Nd5`. Șase poziții de reglaj și patru dintre cele șase poziții de verificare au trecut de la o mutare diferită la `Nxe5`. Celelalte două poziții de verificare au păstrat o captură bună și au refuzat o captură de pion apărat. Martorii cu dama pe c7, calul pe c6 sau pionul pe d6 au păstrat deciziile anterioare.

În cele 16 partide tematice contra Stockfish 19 cu culori inversate, bilanțurile au fost 5 / 0 / 2 / 1 pentru A și 3 / 0 / 3 / 2 pentru B. Pe lotul neutru, bilanțurile au fost 4 / 0 / 7 / 1 pentru A și 5 / 0 / 6 / 1 pentru B. În duelul direct pe patru deschideri tematice, B a obținut 3 / 0 / 2 / 3, cu o diferență estimată de +44 Elo și interval 95% de la −338 la o limită superioară deschisă. Bilanțul este victorii, remize, înfrângeri și partide neterminate. Răspunsul Stockfish este reutilizat cât timp istoricul coincide. Rezultatele confirmă corecția deciziei de captură, iar conversia avantajului rămâne o prioritate. [Metoda perechilor](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html) · [Feedback AI](../feedback/README.md)

| Profil | Lot neutru | Stockfish 19 `UCI_Elo` | Elo estimat | Interval 95% |
|---|---:|---:|---:|---:|
| Basic | 2 / 0 / 10 / 0 | 1320 | 1040 | −∞–1200 |
| Advanced | 1 / 0 / 6 / 5 | 1500 | 1346 | −∞–1780 |
| Hard B | 5 / 0 / 6 / 1 | 1500 | 1471 | 1309–1691 |

Basic a pierdut toate cele 12 partide contra ancorei 1500. Rularea contra 1320 oferă o estimare finită. Fiecare profil are câte șase perechi, cu un fir Stockfish și 6.000 de noduri cerute pe mutare. Ratingurile depind de lot și de adversar. [Calibrarea Stockfish](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish)

</details>

## Studiul pereche nativ/indiciu și respingerea recapturii

Înregistrați decizia de joc, indiciile oferite și estimarea afișată la aceeași poziție. Evaluați fiecare prin contractul propriu și păstrați recepția originală a oracolului. O recaptură corectată local cere o decizie completă a candidatului și transfer independent înainte de promovare. [Procedura de comparație](../testing/engine/hard-hint-study.md)

## Eligibilitatea extensiei

| Condiție | Dovadă cerută |
|---|---|
| Rădăcini concurente de captură | Toate rădăcinile alese sunt capturi. Una ia un pion, iar o rădăcină care ia altă piesă permite o captură legală cu pionul și șah. |
| Varianta candidată se termină într-un schimb deschis | La orizontul inițial sau mai adânc, captura finală permite o recaptură legală conform predicatului configurat. Recalculați întreaga comparație la activare. |

Bugetul extensiei și valoarea zero vin din [politica partidei](../../chess-core/src/main/resources/match-ai.yaml). Fiecare rută aplică propriul predicat de legalitate înainte de evaluare. [Capturi concurente](../../atf-tests/src/test/java/ro/atf/chess/HintRecaptureRegressionTest.java) · [Închiderea schimbului evaluat](../../atf-tests/src/test/java/ro/atf/chess/HintQueenPieceRecaptureTest.java)

## Continuitatea variantei evaluate

După o comparație selectivă, publicați liderul cu varianta și adâncimea acelei comparații. Prefixul comun este insuficient pentru a substitui o variantă dintr-un mod anterior. Identitatea poziției, adâncimea efectivă, scorul și costul complet rămân atașate rezultatului în bec, tabla manuală, alegerea destinației și previzualizare.

Verificați continuările legale și modul exact al cache-ului înainte de schimbarea recomandării. Analiza partidei și jocul efectiv au rute de evaluare proprii. [Componente de continuitate](../../atf-tests/src/test/java/ro/atf/chess/HintQueenRecaptureTest.java) · [Dovezi și domeniu](../testing/engine/hard-hint-study.md)

## Preferința la egalitate exactă de scor

Aplicați preferința la egalitatea exactă a două valori de poziție, fără mat. Verificați trei condiții pentru apărătorul adăugat.

- Mutarea liniștită apără o piesă ușoară deja legată.
- Apărarea este legală, iar noul apărător nu poate fi capturat imediat.
- Dacă în spatele razei se află o damă, luați în calcul și legarea atacatorului.

Publicați mutarea preferată și păstrați cealaltă rădăcină în rezultatul diagnostic. [Predicat](../../chess-core/src/main/java/ro/atf/chess/HintPinSupport.java) · [Contraexemple executabile](../../atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java)

## Acoperirea și clasarea rădăcinilor

Într-o comparație defensivă cu două rădăcini, adăugați mutări eligibile și distincte în ordine.

1. Adăugați o singură dată mutarea de teorie care lipsește.
2. Adăugați cel mult o mutare liniștită legală a damei care atacă un pion neapărat și o piesă ușoară adversă. Ordonați după pionii atacați, piesele ușoare atacate și ordinea canonică.

Toate rădăcinile alese consumă același buget și sunt clasate prin căutarea evaluată. Evaluați separat rădăcina aleasă, prima replică adversă și capătul variantei. [Politica de acoperire](../../chess-core/src/main/java/ro/atf/chess/HintCandidateCoverage.java) · [Verificări de componentă](../../atf-tests/src/test/java/ro/atf/chess/HintCandidateCoverageTest.java)

## Readmiterea calificată a rădăcinilor pentru mat

1. Încheiați orizontul configurat pentru turnuri.
2. Dacă nu există mat câștigător, căutați cu prag de mat o rădăcină omisă.
3. Acceptați-o doar după confirmarea cu fereastră completă la același orizont, buget și context de repetiție. Altfel păstrați rezultatul încheiat.

Raportați orizontul care a demonstrat matul. [Martori de buget și repetiție](../../atf-tests/src/test/java/ro/atf/chess/RookRootReentryTest.java)

### Reperul calificării maturilor cu turnuri

Verificați prima alegere și fiecare apărare legală fără să transmiteți cheia problemei motorului nativ. Evaluați separat etapele de material nerezolvate și legați prima pierdere WDL confirmată independent de prefixul legal. [Benchmarkul exhaustiv de mat](../testing/engine/puzzles/hard-puzzle-study.md)

## Confirmarea promovării prin schimb închis

Când iterația mai adâncă schimbă liderul, verificați schimbul de promovare pe baza rezultatelor încheiate. Comparați ambele rădăcini la aceeași adâncime și confirmați replica adversă în bugetul inițial. Păstrați liderul anterior dacă dovada rămâne incompletă. [Verificarea promovării](../../atf-tests/src/test/java/ro/atf/chess/PromotionExchangePolicyTest.java)

## Conversia limitată a finalurilor de pioni

Derivați planurile de promovare din poziție și din replicile legale. Căutați în bugetul curent și raportați distinct dovada, remiza și întreruperea. [Algoritmul curselor de pioni](pawn-race.md) · [Proba de componentă](../../atf-tests/src/test/java/ro/atf/chess/PawnPushProofTest.java)

## Verificarea mutărilor secundare native

Hard nativ testează mutarea secundară cu fereastră nulă pentru a afla dacă îmbunătățește alfa. Dacă rezultatul rămâne în fereastra părinte, căutarea îl verifică la lățime completă înainte de a-l folosi ca valoare exactă. [Componente minimax independente](../../atf-tests/src/test/java/ro/atf/chess/HardPrincipalVariationTest.java)

| Rezultat | Tratament |
|---|---|
| În interiorul ferestrei complete | Păstrați scorul exact și continuarea lui. |
| În afara ferestrei | Păstrați limita și sensul ei. |
| Lucru întrerupt | Reveniți la ultimul rezultat eligibil. |

[Martori portabili](../../atf-tests/src/test/resources/hard-continuation-witnesses.yaml) · [Verificările frontierei](../../atf-tests/src/test/java/ro/atf/chess/TacticalFrontierCheckTest.java)

## Închiderea recapturii de pion la orizontul complet

O captură de piesă fără mat, la orizont impar, poate lăsa o recaptură legală imediată de pion nerezolvată. Confirmați captura și rădăcina concurentă în același mod înainte de a accepta un lider nou.

- Refolosiți ordonarea separat de scor. Identitatea cache-ului păstrează orizontul, modul și exactitatea.
- Taxați confirmarea din același buget. Păstrați rezultatul eligibil dacă dovada se întrerupe.
- Legați varianta evaluată și starea de mat sau remiză de comparația lor.

[Componente de recaptură](../../atf-tests/src/test/java/ro/atf/chess/FrenchRecaptureTest.java) · [Componente de cache](../../atf-tests/src/test/java/ro/atf/chess/FrontierCacheTest.java) · [Fazele portabile ale oracolului](../../atf-tests/src/test/resources/french-recapture-witnesses.yaml)

## Frontiera dinamică de coaching

Îndrumarea verifică linia propusă printr-o probă taxată separat. Rezultatul public folosește o continuare legală și dovezi încheiate la orizontul declarat. [CoachingProof](../../chess-core/src/main/java/ro/atf/chess/CoachingProof.java)

| Intrare sau rezultat | Responsabil |
|---|---|
| Activare și rezervă | [Configurația probei](../../chess-core/src/main/resources/coaching-proof.yaml) |
| Continuare legală și probă incompletă | [Componentele îndrumării](../../atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java) |
| Domeniu și stabilitate | [Domeniu](../../atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java) · [Stabilitate](../../atf-tests/src/test/java/ro/atf/chess/CoachingStabilityTest.java) |
| Evaluare independentă | [Controale ale oracolului la rece](../../atf-tests/src/test/java/ro/atf/chess/CoachingProofOracleTest.java) |

## Contrajoc liber după o linie scurtă cu șah

Când un șah liniștit eligibil conduce la o compensație materială insuficient dovedită, comparați linia cu replicile adverse libere. Păstrați candidatul și liderul anterior la același orizont și aplicați pragul de compensație.

- Păstrați ambele bilanțuri materiale, liniile comparate și motivul selecției.
- Folosiți sacrificiile confirmate și probele întrerupte ca martori.
- Păstrați recepțiile originale când citiți formate anterioare de cache.

[Componentele contrajocului](../../atf-tests/src/test/java/ro/atf/chess/FrenchCoachingTest.java)

## Oferte adverse liniștite în interiorul indiciului

Dacă o piesă oferită fără captură este luată imediat în linia propusă, verificați alternativele adverse legale în poziția respectivă. Acceptați o recomandare schimbată cu dovada completă cerută de politica îndrumării.

- Reverificați separat prima replică și continuarea.
- Păstrați ordinea de generare, istoriile originale și ofertele confirmate.
- Legați adâncimea, lucrul taxat și previzualizarea de linia evaluată.

[Componente](../../atf-tests/src/test/java/ro/atf/chess/RuyReplyTest.java) · [Comparația independentă](../../atf-tests/src/test/java/ro/atf/chess/RuyComparisonBenchmarkTest.java)

## Verificarea replicii damei după captura de la rădăcină

O captură la rădăcină poate lăsa dama expusă la sfârșitul orizontului impar. Reverificați candidatul eligibil la orizontul par configurat, cu același buget și regula de stabilitate aplicabilă.

- [Configurația](../../chess-core/src/main/resources/queen-reply-verification.yaml) stabilește activarea, faza minimă și fereastra de aspirație.
- Păstrați în dovadă replicile legale, fereastra comună și recepțiile originale ale oracolului.
- [Componenta](../../atf-tests/src/test/java/ro/atf/chess/HardQueenReplyTest.java) acoperă configurația, egalitățile exacte și recepțiile străine. [Măsurarea curentă](../testing/engine/hard-status.md#verificarea-limitată-a-replicii-damei)
