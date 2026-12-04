# Verificarea problemelor

## Pe scurt

Verificați alegerile din catalog, actualizarea recompenselor și continuarea pe poziții legale fixe. Pentru ambalare și intrare reală, folosiți acceptanța Android sau Web. [Strategia de testare](../../README.md)

## Tactică și punctaj

<details>
<summary><strong>Probe și limite — Tactică și punctaj</strong></summary>

- `QuestRewardsTest` verifică seria între capitole, plafonul bonusului, restaurarea unei încercări asistate, punctajul anterior și totalurile. `TacticsCatalogTest` verifică cheia unică, lipsa matului imediat, continuitatea ID-urilor și câștigul care rezistă răspunsurilor legale la capătul liniei.
- `QuestPayoffTest` verifică reluarea etapelor, capturile, finalul alternativ și restaurarea soluțiilor vechi. YAML-ul indică proveniența pozițiilor.
- Amprenta conține cheia și câștigul de material recalculate de chess.js.

- `QuestDefenseStudyTest` verifică toate studiile din [catalogul explicațiilor](../../../../chess-core/src/main/resources/quest-defense-studies.yaml). Controlează cheia, replica legală, limba, bilanțul de pe tablă și compatibilitatea cu progresul salvat.
- Proba `measuresHardOnReviewedDefensesWithoutGivingItTheLesson` măsoară cheile și mutările ulterioare separat. La fiecare poziție fixată, motorul primește numai tabla și profilul Hard.
- Concordanța cu linia de studiu rămâne o măsurătoare, iar legalitatea și plafonul sunt aserțiuni.

Pentru explicațiile din Tactică, rulați `run-android-sanity.ps1 -TacticsExplanationOnly` cu parametrizarea ADB din [Sanity Android](../../README.md#sanity-android). Proba deschide din tablă reluarea normală pentru `tactic-002` și studiul cu replica `…Kg8` pentru `tactic-043`. Verifică navigarea, materialul afișat și păstrarea punctelor după închidere.

Publicați `android-tactics-explanation.html` cu `-Dtest=AndroidSanityPublication#publishTacticsExplanationSanity` și `-Dchess.android.receipt=<dosar>/tactics-explanation.txt`. Extent include capturile și verifică ID-ul de rulare, recepția și amprentele PNG raportate de instrumentare.

- Pentru ultima mutare din `training-069`, rulați `-TrainingFinishOnly`. `QuestPayoffTest` verifică obiectivul imediat, linia legală după `Rd8+` și punctajul unic.
- Sanity verifică accesul la explicație după șah, reluarea pe tablă, păstrarea progresului și redeschiderea explicației după rezolvare. Publicați raportul cu `-Dtest=AndroidSanityPublication#publishTrainingFinishSanity` și recepția `training-finish.txt`.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/tactics.yaml chess-core/src/main/resources/tactics.sha256
```

</details>

## Reluarea explicațiilor din puzzle

<details>
<summary><strong>Probe și limite — Reluarea explicațiilor din puzzle</strong></summary>

[QuestReplayTest](../../../../atf-tests/src/test/java/ro/atf/chess/QuestReplayTest.java)
verifică pe pozițiile din catalog semimutarea salvată în Mat în 2, fiecare
cadru în ambele direcții la Mat în 3 și premiul exact de 10 puncte.

Proba nativă păstrează verificarea comenzilor la font mărit, deschiderea după
apărarea salvată, rotația tablei, pixelii pieselor și progresul după închiderea
explicației. Inclusiv când două mutări se termină pe același pătrat, poziția
pieselor separă apărarea de cadrul final.

- Pe Android 9, la 720 × 1280 logic și 320 dpi, screenshotul UI Automation poate decupa cadrul fizic de 1080 × 1920. Proba verifică în fereastră tabla și comenzile, apoi folosește cadrul complet și verifică pe PNG toate cele patru colțuri ale tablei.
- La 1080 × 1920 nativ folosește UI Automation. Ambele runde folosesc font 1,3×.
- Recepția replayDisplay înregistrează profilul și sursa capturii. [Testul de geometrie](../../../../atf-tests/src/test/java/ro/atf/chess/ScreenCaptureGeometryTest.java)

</details>

## Progresul problemelor

<details>
<summary><strong>Probe și limite — Progresul problemelor</strong></summary>

Verificați în JVM punctajul, navigarea, progresul salvat și geometria capitolelor. Păstrați probe native pentru tablă, comenzi și starea salvată la restart.

<details>
<summary><strong>Suitele capitolelor, probe native și verificări de catalog</strong></summary>

`AppLanguagePreferenceTest` verifică selecția implicită, persistența limbii
și scrierea respinsă. `MainMenuLayoutTest` fixează **Setări** în grupul Profil.
Proba `-PuzzleUxOnly` alege ambele limbi din selector, redeschide meniul și
verifică **Deschideri** după schimbare, cu partida, profilul și progresul păstrate.

- `QuestHintTest` acoperă pașii piesă → mutare → explicație, iar
  `PuzzleExplainLayoutTest` verifică structura explicației, comenzile de 48 dp
  și spațiul rezervat pentru **Pericol**. Becul, săgeata și cartea disting cele
  trei acțiuni pe ecran. Explicația pune titlul și ieșirea în antet. Mutarea și
  dovada se derulează sub tabla fixă. Probele `-PuzzleMateReplayOnly` și
  `-PuzzleDangerOnly` păstrează verificările native ale liniei și marcajului.

- Antetul celor șase capitole afișează punctele capitolului și seria globală de la două rezolvări consecutive. Săgețile și becul stau sub tablă.
- Meniul din antet afișează opțiunile în aceeași zonă, păstrând poziția și latura tablei. **Întoarce tabla** schimbă orientarea, iar **Meniu principal** păstrează problema, semimutarea și recompensele înainte de întoarcerea la ecranul principal.
- Comanda de sistem **Înapoi** închide întâi opțiunile. Din ecranul de joc revine la **Probleme**.
- Detaliile se pot derula. Zona rezervată păstrează un rând de stare și locul pentru opțiuni, astfel încât tabla să folosească toată lățimea când încape.

| Probă | Contract urmărit |
|---|---|
| `PuzzleChromeLayoutTest` | Înălțimea scorului compact la 280/320 dp, trecerea măsurată la unul sau două rânduri și ținte de 48 dp păstrate în subsol. |
| `PuzzleChromePresentationComponentTest` | Trunchierea scorului, pictograma becului compactă și țintele de 48 dp neschimbate în adaptoarele Android/Web. |
| Sanity Android cu `-PuzzleUxOnly` | Verifică toate cele șase capitole în română și engleză. Deschide opțiunile, întoarce tabla și revine cu progresul păstrat. Controlează geometria tablei și blocarea comenzilor la limite, în timpul unei replici sau înainte de rezolvare. |

- Rulați `-PuzzleUxOnly -PuzzleLanguage ro` pe 720 × 1280 la 320 dpi și `-PuzzleUxOnly -PuzzleLanguage en` pe 1080 × 1920 la 440 dpi, ambele la font 1,3×. Publicați cele șase puncte de control ale fiecărei rulări cu `AndroidSanityPublication#publishPuzzleUxSanity`.
- Extent leagă fiecare comparație și captură încorporată de recepția nativă. Identificatorii `puzzle_options`, `puzzle_flip_board`, `puzzle_main_menu`, `puzzle_points`, `puzzle_streak`, `quest_previous` și `quest_next` permit verificarea comenzilor prin arborele de accesibilitate.

`BoardPanelLayoutTest` verifică lățimea maximă a tablei de joc și de reluare
la patru lățimi, plus o fereastră scundă și text mărit. Proba Android
`-PuzzleDangerOnly` compară partida, puzzle-ul și explicația în aceeași fereastră.

- `QuestDangerTest` verifică matul pe poziția finală, capturile în ambele culori, recaptura care anulează câștigul, patul, piesa legată și en passant. `-PuzzleDangerOnly` verifică pe Android activarea la cerere, stingerea la navigare, motivul accesibil și păstrarea punctelor.
- Publicați recepția `puzzle-danger.txt` prin `AndroidSanityPublication#publishPuzzleDangerSanity`. Extent leagă aserțiunile și capturile de aceeași rulare și același APK.

- `QuestStoreTest` folosește store-ul de producție cu preferințe în memorie. Verifică reluarea cursorului după ID în **Tactică** și **Antrenament tactic**, rezolvarea fără puncte duplicate, seria comună și totalurile separate.
- Include preferințele moștenite și retry-ul după o scriere respinsă. `QuestProgressTest` verifică următoarea problemă nerezolvată după extinderea catalogului.

- `QuestCatalogTest` verifică 1.238 de poziții publice distincte și 24 de poziții independente. `TacticsCatalogTest` verifică dovada materială a celor 114 exerciții de Antrenament tactic și a lotului independent.
- `MainMenuLayoutTest` verifică titlurile și totalurile. `ChessComponentSuite` rulează fără emulator.
- `DocumentationGovernanceTest` și `ReleaseGovernanceTest` verifică linkurile locale, versiunea și secțiunea de descărcare.

La schimbarea catalogului material, rulați verificarea cheii și a amprentei pentru fiecare capitol afectat. Verificatorul reface și liniile publicate în `payoff-line`, inclusiv răspunsurile legale după ultima mutare. Amprenta continuă să urmărească cheia și rezultatul orizontului de trei semimutări.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/training.yaml chess-core/src/main/resources/training.sha256
node scripts/verify-tactics.cjs $chessJs atf-tests/src/test/resources/tactical-transfer-holdout.yaml atf-tests/src/test/resources/tactical-transfer-holdout.sha256
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/intermezzo.yaml chess-core/src/main/resources/intermezzo.sha256
```

</details>

</details>

## Studii de puzzle cu Hard nativ

`HintCandidateCoverageTest` verifică cele patru rădăcini siciliene, scorurile brute, siguranța damei, contraexemplele, fallback-ul și bugetele mici. `StockfishFenAuditTest` verifică originea FEN, contoarele și respingerea proiecțiilor împrumutate. [Procedură, inventar și limite](hard-puzzle-study.md)

`NativeMateDefenseBenchmarkTest` recalculează offline toate problemele de mat contra tuturor apărărilor legale și reutilizează `NativeMateAudit` cu componentele țintite. [Comenzi și limite](hard-puzzle-study.md#calificare-și-pașii-următori)

Corecția ofertei acceptate din Spaniolă este protejată de `RuyReplyTest`, inclusiv
contraexemplele scandinave de transfer și admiterea legală în oglindă.
`ScotchWitnessTest` păstrează următorul martor independent de rădăcină și mat.
`RuyComparisonBenchmarkTest` și `ScotchContinuationBenchmarkTest` păstrează explicit
roșie calitatea continuărilor încă nerezolvate; nu sunt aserțiuni verzi de componentă
sau parcursuri în emulator. [Metoda auditului](learning-archive.md)

`ScotchPromotionEvidenceTest` acoperă offline promovarea liniei complete și
substituirea sursei, cu toate cele 28 de faze brute H17/H19 ale unei reparații respinse.
Reutilizează `CoachingLineEvidence` la publicarea studiului.
`ScotchReviewClassificationBenchmarkTest` adaugă clasificarea efectivă pe o mutare
la scopurile runtime nerezolvate.
[Admiterea rădăcinii și a liniei complete](learning-archive.md#admiterea-rădăcinii-și-a-liniei-complete)
