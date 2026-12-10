# Hard selectiv: veto coroborat pentru continuare

[Priorități deschise](../../../feedback/hard.md) · [Studiul celor șase copii](hard-continuation-copies.md) · [Contract A/B și Elo](../../hard-ab-elo.md)

## Rezultat și domeniu

```mermaid
flowchart LR
    A["Părinte și alternativă"] -->|compară| B
    B["Fereastră completă"] -->|confirmă| C
    C["Confirmare separată"] -->|publică| D["Alegere în buget"]
```

<details>
<summary><strong>Legendă — Veto cu confirmare separată</strong></summary>

- Fereastra completă trebuie închisă înainte să favorizeze părintele.
- Veto-ul cere o comparație separată care susține aceeași direcție.
- Ambele dovezi consumă din plafonul experimental.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [NativeSelectedWindowTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeSelectedWindowTest.java)
- [NativeContinuationRouteTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/NativeContinuationRouteTest.java)

</details>

- **Sursă și buget.** Varianta externă `veto` pornește din instantaneul de joc indicat la final și limitează lucrul suplimentar total la 3M de noduri, inclusiv confirmarea.
- **Catalog înghețat.** Varianta repară training-056/091/096 și păstrează toate cele opt chei recuperate. Pe 1.238 de trasee fixate înaintea corecției training-060, obține **1.222 chei / 1.193 trasee**, față de **1.214 / 1.188** pe main și **1.222 / 1.190** la primul selectiv. Toate cheile acceptate se păstrează. Celelalte pierderi de traseu sunt alternativele sănătoase din tactic-003 și training-040 și vechiul deznodământ training-060. [Corecția curriculumului](../puzzles/pawn-race.md)
- **Controale independente și verdict.** Verificările Stockfish, lotul separat după sursă și campania de 100 de perechi / 200 de partide de mai jos susțin politica experimentală la costul declarat. Transferul mai larg al veto-ului și integrarea politicii în producție rămân deschise. Raportul campaniei, legat de sursă, și registrele sunt indexate la finalul ghidului.

## Cauză și intervenție

Ferestrele complete la același orizont arată inversări: în 056/091 părintele conduce la H5, selectivul respins la H6, apoi părintele la H7; în 096 părintele conduce H5/H6, rădăcina respinsă H7, apoi părintele H8. Sunt scoruri exacte ale acelor orizonturi statice, nu frontieră tactic închisă.

Confirmarea obligatorie poate pierde o recuperare corectă doar prin întrerupere. Mecanismul păstrează ultima clasare selectivă **încheiată**, cu excepția cazului când:

1. Comparația completă părinte–challenger la orizontul următor se încheie în favoarea părintelui.
2. O comparație forțată separată la orizont comun sau una obișnuită adiacentă confirmă direcția.

Scorurile unor orizonturi diferite nu se mediază. Replicile sunt libere. Fazele statice/forțate au cache distinct; frontiera forțată caută capturi/promovări și toate evadările din șah, fără stand pat în șah. Oprirea de ciclu, siguranță sau buget este incompletă și nu dă veto. Nu promite mutări liniștite arbitrare dincolo de orizont.

Nominalizarea păstrează 500k noduri suplimentare; copilul coroborat declară **3M total**, cu toate confirmările. H3 comun păstrează contabilizarea existentă și nu reprezintă NPS total. Garda H6, excepția părintelui cu șah și calea turnului rămân. Excepția este ipoteză păstrată, nu teoremă.

Înainte de producție, extrageți politica explicită de nominalizare/confirmare. Guvernați activarea/dezactivarea, eliminați switchul forțat nefolosit și constanta ascunsă, păstrați siguranța parserului și politica implicită main. YAML-ul duplicat și plafonul parserului experimental sunt infrastructură de studiu, nu interfață aprobată. Refactorizarea trebuie să păstreze jocul calificat.

## Comparații controlate

| Copie | Rezultat observat | Decizie |
|---|---|---|
| Selectiv inițial, 500k | +8 chei/+2 trasee, dar trei regresii WDL reale | Reper pentru recuperări. |
| Doar buget, 2M | Repară 056; pierde 091/096 | Calculul suplimentar singur este insuficient. |
| Doar buget, 3M | Pierde 091/096 și cheia recuperată training-036; 16/17 chei, 11/17 trasee | Respins; nu reproduce 17/17 și 13/17 ale mecanismului coroborat. |
| Pereche obligatorie la orizontul următor, 2M total | Repară trei și trece 11 metode critice, dar pierde tactic-073/training-110 | Oprit devreme; păstrați registrul fără catalog complet pretins. |
| Pereche forțată, 2M total | Repară 056/091, ratează 096 și trei chei recuperate | Respins; capturile nu închid continuarea liniștită. |
| Forțată plus confirmare adiacentă, 2M total | Repară martorii, pierde training-026/076 recuperate | Oprit devreme. |
| Veto coroborat, 3M total | Opt chei păstrate, trei continuări reparate; catalog 1.222/1.193; ΔElo +204,17 | Cel mai bun candidat experimental măsurat; costul și porțile de integrare rămân explicite. |
| Challenger cu limite tipizate, 3M total | Același 1.222/1.193; toate 2.219 rădăcini identice, −2,64% noduri | Prototip separat de eficiență. Lotul de 53 economisește 8,28%; nu extrapolați viteza sau Elo. [Contracte și dovezi](hard-stockfish-lessons.md#primul-prototip-cu-limite). |

Lotul consumat de 17 are main 9/17 chei și 5/17 trasee, selectiv inițial 17/17 și 10/17, coroborat **17/17 și 13/17**. Nu este transfer independent.

## Profesor independent și surse excluse

Stockfish 19 a executat 18 faze H17/H19 fără limitare de forță pe cele trei regresii, cu UCI, istoric și ceasuri normalizate explicit. Toate au terminat; rădăcinile reparate păstrează victoriile, iar Rxc7+, Bxh2+, Nd5 rămân martori negativi.

Un lot public [Lichess](https://lichess.org/api) a furnizat 24 de partide distincte după înghețarea candidatului. chess.js a verificat PGN-ul complet și legalitatea soluțiilor. Suprapunerile de partidă/familie în lot și pozițiile exacte din catalog au fost excluse înaintea apelurilor. Noutatea este definită astfel, nu față de fiecare arhivă retrasă.

Toate cele **102 faze H17/H19** s-au încheiat. Nu apare o pierdere nouă ≥150‰ la ambele orizonturi. Media H19: **83,44‰ main**, **41,77‰ ambele copii selective**, diferență provenită dintr-o poziție. O singură confirmare suplimentară s-a activat, cu aceeași rădăcină ca selectivul inițial. Este transfer preliminar al nominalizării, insuficient pentru generalizarea veto-ului. Lotul folosit la reglaj nu mai este independent.

Driverul profesorului avea formulare moștenită despre studiu consumat. Recepția brută este păstrată; output/transfer-grade.json corectează explicit domeniul prin sursa înghețată, istorice, ID-uri și comenzi reale. Nu redenumește faze sau verdicte.

## Măsurare pereche fixată

Măsurarea pereche include profilul experimental 3M. Aplică criteriile de promovare acestui lot și buget.

<details>
<summary><strong>Măsurarea pereche și incertitudinea</strong></summary>

Campania a încheiat **100 starturi cu ambele culori, 200 jocuri Native reale**. chess.js a rejucat toate pozițiile și rezultatele/cazurile plafonate: zero erori de audit. Copilul are **140 victorii, 18 remize, 37 înfrângeri, 5 neterminate** contra main înghețat. Neterminata nu devine remiză.

ΔElo doar pe rezultate încheiate este **+204,17**, IC bootstrap pe perechi 95% **+136,97…+260,49**, 20.000 reeșantionări cu seed declarat. Sensibilitatea neterminatelor: **+186,25…+209,91**; interval conservator suplimentar **+77,11…+393,21**. Mijlocul cenzurat **+197,87** este descriptiv. Familiile înrudite limitează extrapolarea. Nu adăugați diferența la o ancoră veche ca rating absolut recalibrat.

| Costul deciziei reale | Main înghețat | Veto coroborat |
|---|---|---|
| Apeluri Native reale | 9.645 | 9.698 |
| Media nodurilor suplimentare | 95.683 | 521.245 |
| p95 noduri suplimentare | 200.000 | 1.468.170 |
| Maxim noduri suplimentare | 200.000 | 3.000.000 |
| Mediana adâncimii încheiate | 5 | 6 |
| p95 observat al căutării | 1.714 ms | 9.217 ms |

Lucrul mediu este **5,45×** reperul: politică mai puternică și mai scumpă, nu câștig la lucru egal. Controalele doar-buget cu același plafon nu reproduc problemele protejate, dar nu au jucat acest meci. Contribuția mecanismului cere A/B separat. Ambele exclud H3 comun în LEGACY_EXTRA; reluarea exactă nu este taxată drept căutare nouă. Timpii includ concurența VM și întreruperi; nu califică viteza serială, forța la timp egal sau Android.

output/extent.html păstrează brațele eșuate și meciul reușit; nu este promovare complet verde. paired-elo.json, league-final-audit.json, league/complete.json și toate PGN/registrele aparțin aceleiași rulări. Prefixele au fost rejucate înaintea reluării exacte; nicio partidă nu a fost înlocuită sau adjudecată. Fără toate indiciile Lite/Review, sunt excluse din învățare.

Copilul cu limite tipizate **nu a jucat**. Alegerile identice și economia de noduri nu moștenesc ΔElo. Transferul cu mecanism activ și compatibilitatea politicii implicite rămân deschise. Corecția training-060 este distinctă.

</details>

## Contracte de componente și dovezi

- NativeContinuationRouteTest face apeluri reale în trei istorice: main trece, vechiul selectiv pierde, coroboratul trece.
- NativeSelectedWindowTest compară PVS complet cu alpha-beta pe ambele rădăcini, încălzește limite fail-high/fail-low, inversează ordinea și verifică epuizarea cu buget gol; nu fixează o evaluare istorică greșită drept adevăr.
- NativeMinimaxWindowTest enumeră independent arbori H1–H3 și compară PVS/alpha-beta, limitele ferestrei nule, câștig strict/egalitate și cache cald. Evaluatorul frunzei este declarat comun: aritmetică de căutare, nu evaluare independentă sau Elo. [Plan din surse](hard-stockfish-lessons.md).
- CorroboratedVetoTest, doar în candidat, respinge veto incomplet/egal, verifică întreruperi reale la zero/unu/zece noduri și taxează ambele frontiere încheiate.
- StudyFenContractTest păstrează ținta standard FEN de dublu pas chiar fără en passant legal. Mismatchul inițial al normalizării chess.js și tentativa eșuată sunt păstrate; FEN-ul derivat din istoric verifică toate șase câmpurile.
- Se păstrează controalele de sursă, istoric, ceas, profesor brut, raport și răspuns fals de referință. Testele eșuate și cataloagele oprite rămân vizibile.

Rădăcină `SAH_STUDY_ROOT`; colecție .studii/selective-repair/. README indexează rețetele, componentele originale, profesorul, registrele, eșecurile și legăturile rezultatelor. Timpii concurenți sunt diagnostici; nu pretindem viteză serială generală, Android, APK sau release.

Snapshoturile pornesc din 45b1196. Sync până la 008b7a9 schimbă doar MatchEvaluation/PuzzleChromeLayout în core; clasele și politicile Native comparate sunt identice. Recontrolați limita înainte de integrare; nu redenumiți un alt reper.
