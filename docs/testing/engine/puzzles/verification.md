# Verificarea problemelor

## Pe scurt

Alege testul cel mai mic care poate observa comportamentul. Folosește poziții legale fixe pentru reguli și starea salvată, iar pentru afișarea Android folosește recepții native.

```mermaid
flowchart LR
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
| [Recompense](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestRewardsTest.java) | Serie, plafon, acordarea punctelor o singură dată și totaluri distincte. |
| [Studii de explicații](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestDefenseStudyTest.java) | Mutare-cheie, apărare legală, limbă și material. Hard primește poziția și nivelul înaintea comparației cu soluția publicată. |

Amprenta capitolului acoperă mutarea-cheie și rezultatul la trei semimutări. Verificatorul rejoacă și fiecare `payoff-line` publicată, inclusiv replicile legale după ultima mutare. Setul independent rămâne în resursele de test.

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

La verificarea afișării, citește `replayDisplay` în recepția originală. La font 1,3×, sursa capturii poate diferi în funcție de profilul ecranului. Validează toate cele patru colțuri ale tablei în geometria raportată. [Geometria capturii](../../../../atf-tests/src/test/java/ro/atf/chess/board/ScreenCaptureGeometryTest.java)

La rezoluția logică 720 × 1280 și 320 dpi, proba Android 9 poate folosi cadrul complet dacă UI Automation îl decupează. La 1080 × 1920, proba poate folosi UI Automation. Ambele profiluri de referință folosesc text la 1,3×.

## Progresul problemelor

- **Stare salvată.** Reia după ID când catalogul crește, reîncearcă după o scriere respinsă și acordă punctele o singură dată. Verifică seria comună și totalurile pe capitol la nivelul stocării. [Progres](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestProgressTest.java) · [Stocare](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java)
- **Navigare.** Menține opțiunile, întoarcerea tablei și Back în spațiul disponibil. Verifică persistența limbii și dimensiunea comenzilor în componentele lor. [Limbă](../../../../atf-tests/src/test/java/ro/atf/chess/locale/AppLanguagePreferenceTest.java) · [Comenzi](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleChromeLayoutTest.java) · [Prezentare Android/Web](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleChromePresentationComponentTest.java)
- **Catalog.** Verifică unicitatea problemelor publice și păstrează setul independent separat. Consultă testul curent pentru dimensiunea colecției. [Inventarul catalogului](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestCatalogTest.java)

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
