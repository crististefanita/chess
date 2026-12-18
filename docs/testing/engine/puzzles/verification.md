# Verificarea problemelor

## Pe scurt

Alege din ghidul jucătorului acțiunea de reprodus. Verifică separat identitatea problemei, poziția și punctele salvate, apoi afișarea și navigarea pe dispozitiv. [Ghidul jucătorului](../../../board/README.md#dificultate-și-progres)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alege verificarea pentru o schimbare la probleme
    accDescr: Verificările JVM observă regulile și progresul salvat. Proba Android observă aplicația instalată și furnizează recepția pentru Extent.
    A["Comportament puzzle"] -->|selectează| B["Reguli și stare"]
    B -->|verifică| C["Teste JVM"]
    A -->|selectează| D["Afișare Android"]
    D -->|capturează| E["Recepție originală"]
    E -->|publică| F["Extent"]
```

<details>
<summary><strong>Legendă — alegerea nivelului</strong></summary>

- Componentele verifică regulile, istoricul și punctajul fără dispozitiv.
- Proba Android observă afișarea și acțiunile în aplicația împachetată.
- Publicarea importă rularea originală și amprentele imaginilor.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Rejucare puzzle](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java) · [Runnerul Android](../../../../scripts/run-android-sanity.ps1) · [Publicarea recepțiilor](../../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

| Scop | Începe aici |
|---|---|
| Soluție legală, câștig material sau recompensă | [Tactică și punctaj](#tactică-și-punctaj) |
| Același cadru după închidere sau redeschidere | [Reluarea explicațiilor](#reluarea-explicațiilor-din-puzzle) |
| Progres, dimensiunea tablei sau meniul | [Progresul problemelor](#progresul-problemelor) |
| Ce găsește Hard în joc obișnuit | [Studii cu Hard nativ](#studii-de-puzzle-cu-hard-nativ) |

## Tactică și punctaj

| Verificare | Ce dovedește |
|---|---|
| [Catalog și soluție](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/TacticsCatalogTest.java) | Mutare-cheie unică, câștig material legal, ID-uri stabile și replici după linia publicată. |
| [Câștig și încercări salvate](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestPayoffTest.java) | Etape intermediare, finaluri alternative și progres restaurat. |
| [Decizia și conversia Hard nativ](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) | Compară alternativele în bugetul de noduri. Reia finalul împotriva mai multor apărări și verifică matul. |
| [Final echivalent](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestForcedPayoffTest.java) | Verifică materialul câștigat contra oricărei apărări legale și restaurează mutarea jucată. |
| [Recompense](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestRewardsTest.java) | Serie, plafon, acordarea punctelor o singură dată și totaluri distincte. |
| [Studii de explicații](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestDefenseStudyTest.java) | Mutare-cheie, apărare legală, limbă și material. Hard primește poziția și nivelul înaintea comparației cu soluția publicată. |

Amprenta capitolului acoperă mutarea-cheie și rezultatul la trei semimutări. Verificatorul independent rejoacă linia de referință și fiecare continuare verificată. Controlează toate replicile legale la final și permite o mutare pentru a recupera câștigul cerut pe o continuare. Setul independent rămâne în resursele de test.

<details>
<summary><strong>Verifică setul de date afectat</strong></summary>

Setează `$chessJs` la modulul chess.js instalat. Rulează comanda care verifică datele modificate.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/tactics.yaml chess-core/src/main/resources/tactics.sha256
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/training.yaml chess-core/src/main/resources/training.sha256
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/intermezzo.yaml chess-core/src/main/resources/intermezzo.sha256
node scripts/verify-tactics.cjs $chessJs atf-tests/src/test/resources/tactical-transfer-holdout.yaml atf-tests/src/test/resources/tactical-transfer-holdout.sha256
```

</details>

## Reluarea explicațiilor din puzzle

| Contract | Componentă |
|---|---|
| Păstrează apărarea salvată și cursorul în ambele direcții. | [Rejucare](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java) |
| Arată în ordine indiciul de piesă, mutarea și explicația. | [Etapele indiciului](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestHintTest.java) |
| Păstrează tabla pătrată, țintele de 48 dp și spațiul pentru Pericol. | [Așezarea explicației](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleExplainLayoutTest.java) · [Dimensiunea tablei](../../../../atf-tests/src/test/java/ro/atf/chess/board/BoardPanelLayoutTest.java) |
| Distinge o amenințare reală de o captură ilegală sau neutralizată. | [Pericol](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestDangerTest.java) |

<details>
<summary><strong>Verifică afișarea explicației</strong></summary>

Pentru afișarea explicației, citește recepția originală `replayDisplay` și verifică toate cele patru colțuri ale tablei. La text mărit 1,3×, proba nativă poate folosi cadrul complet când UI Automation decupează profilul logic 720 × 1280. Profilul 1080 × 1920 poate folosi UI Automation. [Geometria capturii](../../../../atf-tests/src/test/java/ro/atf/chess/board/ScreenCaptureGeometryTest.java)

</details>

## Progresul problemelor

[Reluarea după ID](../../../board/README.md#reia-o-problemă) și [salvarea progresului și punctelor](../../../board/README.md#salvarea-progresului-și-a-punctelor) descriu fluxul jucătorului. Folosește același ID și compară poziția, starea de rezolvare și punctele după redeschidere.

- **Stare salvată.** Reia după ID când catalogul crește, reîncearcă după o scriere respinsă și acordă punctele o singură dată. Verifică seria comună și totalurile pe capitol la nivelul stocării. [Progres](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestProgressTest.java) · [Stocare](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java)
- **Trasee alternative.** Redeschide exercițiul cu replica în așteptare, verifică mutarea și poziția, apoi confirmă că punctele se acordă o singură dată. Verifică același flux în motorul Web compilat. [Stocare](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java) · [Motor Web](../../../../web/tests/study/lessons/study-quests-worker.test.mjs)
- **Navigare.** Menține opțiunile, întoarcerea tablei și Back în spațiul disponibil. Verifică persistența limbii și dimensiunea comenzilor în componentele lor. [Limbă](../../../../atf-tests/src/test/java/ro/atf/chess/locale/AppLanguagePreferenceTest.java) · [Comenzi](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleChromeLayoutTest.java) · [Prezentare Android/Web](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleChromePresentationComponentTest.java)
- **Catalog.** Verifică unicitatea problemelor publice și păstrează setul independent separat. Consultă testul curent pentru dimensiunea colecției. [Inventarul catalogului](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestCatalogTest.java)

[Dovezile publicate pentru persistență](../../../../artifacts/puzzles/progress-verification.md)

<details>
<summary><strong>Alege o probă Android și publică recepția</strong></summary>

Transmite opțiunea către `scripts/run-android-sanity.ps1`. În Maven, folosește `-Dtest=AndroidSanityPublication#<metodă>` și `-Dchess.android.receipt=<cale-recepție>`. Folosește directorul original al rulării și cadrele capturate.

| Opțiune | Recepție | Metodă de publicare |
|---|---|---|
| `-TacticsExplanationOnly` | `tactics-explanation.txt` | `publishTacticsExplanationSanity` |
| `-TrainingFinishOnly` | `training-finish.txt` | `publishTrainingFinishSanity` |
| `-PuzzleMateReplayOnly` | `puzzle-mate-replay.txt` | `publishPuzzleMateReplaySanity` |
| `-PuzzleDangerOnly` | `puzzle-danger.txt` | `publishPuzzleDangerSanity` |
| `-PuzzleUxOnly` | `puzzle-ux.txt` | `publishPuzzleUxSanity` |

- Rulează proba de navigare pentru cele șase capitole în `ro` la 720 × 1280 / 320 dpi și în `en` la 1080 × 1920 / 440 dpi, ambele cu text la 1,3×. Verifică dacă meniul și rotirea păstrează geometria tablei și dacă Back închide întâi opțiunile.
- Folosește `puzzle_options`, `puzzle_flip_board`, `puzzle_main_menu`, `puzzle_points`, `puzzle_streak`, `quest_previous` și `quest_next` pentru a identifica comenzile în arborele de accesibilitate.

Extent leagă aserțiunile și amprentele capturilor de rulare și de APK. [Condiții pentru Android](../../README.md#sanity-android) · [Publicarea recepțiilor](../../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

Pentru comportamentul în browser, folosește [verificările Web](../../README.md#paritatea-web-a-motorului).

## Studii de puzzle cu Hard nativ

| Dovadă | Responsabil |
|---|---|
| Candidați legali, scoruri exacte, revenire și bugete fixe | [Acoperirea candidaților](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintCandidateCoverageTest.java) |
| Origine, contoare și prefix legal complet la oracol | [Audit FEN](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishFenAuditTest.java) |
| Hard obișnuit contra tuturor apărărilor legale la mat | [Benchmarkul de mat nativ](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeMateDefenseBenchmarkTest.java) |
| Prima mutare, continuarea completă și recepțiile respinse | [Martor negativ pentru promovare](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/material/ScotchPromotionEvidenceTest.java) |

Pagina [Starea dovezilor](../../../../artifacts/engine/calibration/status.md) urmărește prima mutare acceptată, traseul publicat complet și verificarea tuturor apărărilor legale.

Folosește [procedura de studiu](hard-puzzle-study.md) pentru înghețarea inventarului și [arhiva de învățare](learning-archive.md#admiterea-rădăcinii-și-a-liniei-complete) pentru comparațiile independente H17/H19. Benchmarkurile opționale de continuare Ruy și Scotch își consemnează propriile verdicte de calitate. [Ruy](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/RuyComparisonBenchmarkTest.java) · [Scotch](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/ScotchContinuationBenchmarkTest.java)
