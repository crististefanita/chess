# AI Evaluation in Chess Lab

## Overview

[Analysis sources](analysis-sources.md) identifies where Stockfish 19 supplies stored opening data and where native Java search or static evaluation still runs.

- **Current policy.** Opponent, hint and evaluation-bar work have separate budgets. Hard foreground search starts with 100,000 additional nodes and can continue adaptively to 200,000. [Search configuration](../../chess-core/src/main/resources/match-ai.yaml)
- **Hint budgets.** Ordinary hint search has a 200,000-node allowance, including its horizons, tactical frontier and comparison allocation. A triggered forcing proof has a separately charged reserve capped at 5,000,000 nodes by [coaching-proof.yaml](../../chess-core/src/main/resources/coaching-proof.yaml). This is not a total 200k decision cap; retain the completion status and both work counters. [Proof contract](#dynamic-coaching-frontier)
- **Acceptance.** `MatchAiGovernanceTest` and `HardAdaptivePolicyTest` check the policies and `ChessBenchmarkSuite` measures decisions against a fixed oracle. Historical comparisons below belong to the measured version.
- **Pawn races.** The shared evaluation and charged outside-pawn confirmation have their own [structural contract and counterexamples](pawn-race.md).
- **Displayed Elo.** The [Game Review contract](game-review.md) defines grades, accuracy, and the displayed estimates. The app reads its rating anchors from the release configuration. [Rating anchors](../../chess-core/src/main/resources/game-review.yaml)
- **Stockfish recommendations.** The Web AI game and Analysis board use the same exact, source-bound Stockfish MultiPV result (MultiPV 3). They offer at most three legal lines: the best line remains, and a centipawn alternative is shown only within 60 cp and 50 expected-score points; an equal mate-distance line can also remain. The same result drives the selectable move-labeled tabs and replay; changing tabs does not search again. [Projection policy](../../chess-core/src/main/java/ro/atf/chess/MatchHint.java) · [Provider policy](../../web/src/main/web/stockfish-analysis.mjs) · [Component contract](../../atf-tests/src/test/java/ro/atf/chess/ExternalEngineAnalysisTest.java)

<details>
<summary><strong>Current search policies and bounds</strong></summary>

| Route | Keep with the result |
|---|---|
| Foreground Hard | Legal root, completed depth, charged visits and the reported line. The final horizon uses the [stability rule](#adaptive-foreground-budget). |
| Rook endings | Full repetition history, configured extension and root score window. [Policy](../../chess-core/src/main/resources/match-ai.yaml) |
| Coaching hint | Its own budget and tactical frontier. Retain the completed score and the matching variation when switching tabs. [Hint comparison](#selective-hint-comparison-and-move-by-move-audit) |
| Evaluation bar | A separate two-ply estimate and bounded correction from three plies. [Display contract](game-review.md) |

- **Ordering.** Checks and prior replies affect the order of work. Scores and bounds come from the current search window. [Diagnostics](../testing/native-diagnostics.md)
- **Repertoire.** Exact history and legal state select verified candidates. A saved game ordinal reproduces its choice after restart. [Persistence component](../../atf-tests/src/test/java/ro/atf/chess/OpeningVarietyTest.java)
- **Repetition.** A repeat that offers a draw receives a neutral root score. The fifth occurrence ends the actual game. [Policy and controls](../../atf-tests/src/test/resources/repetition-regression.yaml)
- **Transpositions.** Exact scores, typed bounds and ordering hints retain distinct contracts. [Cache](#exact-cache-for-hard)

</details>

## Position legality and occupancy

`ChessPosition` keeps an `occupied` long bitboard with one bit per occupied
square. Legality checks apply virtual changes to the origin, destination,
en passant capture and castling rook, then test attacks on the king
without constructing a child position for every candidate. Playing a move
still creates a separate position; occupancy is updated from the final values
of the changed squares.

Precomputed ray masks select the nearest occupied square in each direction.
That blocker determines whether a sliding attack reaches the king; leap and
ray attacks still follow the movement rules loaded from YAML. Legal-move order,
accepted YAML variants, promotion choices, castling and en passant retain their
existing semantics. [Differential components and invariants](../testing/README.md#position-legality-invariants)

## Verified Nimzo development

Use verified repertoire entries for exact positions that already carry a qualified recommendation. Keep move legality, active color and castling rights in the position identity. Keep the actual opponent and coaching routes separate when auditing a recommendation. [Nimzo and scope components](../../atf-tests/src/test/java/ro/atf/chess/NimzoRepertoireTest.java)

## Search frontier and exchange evaluation

- **Legal continuation.** Let `L(s)` be the legal moves at state `s`. For target `q`, use `R(s,q) = { m ∈ L(s) | destination(m) = q and victim(s,m) exists }`.
- **Frontier value.** In check, search legal evasions. Outside check, keep the maximum of the static score and the negated scores of eligible children. Terminal outcomes keep their own scores.
- **Comparable roots.** Use the same horizon, extension mode and budget. Keep exact values and bounds distinct, and count only completed work.
- **Reported line.** The score and variation come from the same search. Its nominal horizon does not include extra frontier visits. [Frontier components](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java) · [Native diagnostics](../testing/native-diagnostics.md)

## Adaptive foreground budget

The initial search prepares the ranking. The adaptive controller charges later visits against the configured base of 100,000 and maximum of 200,000. [Typed policy](../../chess-core/src/main/resources/hard-adaptive.yaml)

```mermaid
flowchart LR
    accTitle: Native Hard decisions under one allowance
    accDescr: Every additional visit uses the current allowance. An interrupted or unqualified deeper result falls back to the last eligible result.
    A["Legal root set"] -->|expands| B["Iteration at depth h"]
    B -->|checks| C{"Budget allows the visit"}
    C -->|continues| B
    C -->|interrupts| F["Last eligible result"]
    B -->|completes| D{"Publication rule"}
    D -->|accepts| E["Score and legal line at h"]
    D -->|retains| F
```

<details>
<summary><strong>Legend — visits, completion and publication</strong></summary>

- The controller may grant the configured reserve while the search stack is still active.
- A completed comparison supplies an exact score or a typed bound under its own window.
- At the final horizon, a changed leader needs one of the explicit confirmation routes before publication.

</details>

| Decision | Rule |
|---|---|
| Continue at the base limit | Grant the reserve if the minimum horizon is unfinished, the king is exposed, the cache is cold after enough observations or an exchange proof is pending. |
| Keep work | Retain the recursive stack, root order and transpositions of this decision. Charge reserved work to the same allowance. |
| Accept a changed final leader | Require the applicable [promotion](#closed-promotion-confirmation), [queen reply](#capture-root-queen-reply-verification) or [outside-pawn](pawn-race.md) proof. |

[Adaptive and interruption components](../../atf-tests/src/test/java/ro/atf/chess/HardAdaptivePolicyTest.java)

## Hint exchange verification

The ordinary hint allowance covers the seed, tactical exchanges and root comparison together. Read the typed limits in [the match policy](../../chess-core/src/main/resources/match-ai.yaml). The [dynamic coaching contract](#dynamic-coaching-frontier) defines its separately charged proof.

A shared starting position and the completed scored variation identify the hint. The preview preserves both. A static replay estimate is independent of the ranking. [Hint contracts](../../atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java) · [Read-only replay](../../atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java)

## Selective hint comparison and move-by-move audit

Keep the seed leader and at least one challenger observed at another completed horizon. Compare them on one horizon with compatible cache entries. A value inside the original window can be exact even when discarded children returned bounds.

For a reversal at comparison depth `h`, use the latest eligible earlier even horizon.

- **Even `h`.** Use `h − 2`.
- **Odd `h`.** Use `h − 1`.
- **No completed confirmation in the same mode.** Publish the seed result at its actual depth.

Assess a root using fresh free and forced oracle phases on the same position, perspective, depth and options. Grade the first reply and endpoint separately. [Audit protocol](../testing/engine/hint-audit.md) · [Component contracts](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java)

## First move-by-move collection

| Scope | Evidence |
|---|---|
| Fixed position | Chosen root, first opposing reply and endpoint, with played rank, original history and both cold oracle phases. |
| Paired games | Playing strength across both colors on shared starts. |

[Audit procedure](../testing/engine/hint-audit.md)

## Italian credit correction and native Hard calibration

Earlier-horizon credit can nominate a candidate. Demote a material offer when its raw completed score leaves the admissible window. Keep balanced exchanges and challengers whose bounds leave the outcome open. [Credit and sound-sacrifice checks](../../atf-tests/src/test/java/ro/atf/chess/HintCreditRegressionTest.java)

Calibrate the foreground opponent through the actual playing route and pair both colors under a fixed configuration. Keep unfinished outcomes visible and separate from draws. [League protocol](../testing/hard-ab-elo.md)

## Native frontier study and quest audit

Check for quiet defenses and unfinished exchanges at a common horizon under one shared allowance. An isolated root probe explains a line, and the complete search determines the published choice. [Executable oracle witnesses](../../atf-tests/src/test/java/ro/atf/chess/NativeFrontierWitnessTest.java)

Use the actual opponent policy to audit exercise choices. Track each selected move, its completed depth, charged visits and the resulting variation. Check the configured repertoire and adaptive ceilings independently. [Exercise benchmark](../testing/engine/puzzles/hard-puzzle-study.md)

## Checks for every change

1. Run the JVM suite before making the change. Compare from the same TMP checkout, with the same Stockfish executable and evaluation YAML. Keep the Extent report from each run.
2. Record the position where the decision was weak, the move chosen, the missed reply, and the reference evaluation. Use these examples to tune the search. Keep the control set fixed during tuning and add new positions separately for verification.
3. Compare Basic, Advanced, Hard, and the first recommendation for each position. Track average expected-score loss, the count of large losses, and exact matches. Check the completed depth, additional nodes, and latency. Compare latency on the same device under similar conditions.
4. When a regression occurs, open the positions with the greatest losses in Extent and check whether the move lost points because of the horizon, a tie, or an exhausted budget. Keep thresholds fixed during the experiment and justify any revision to the set or thresholds separately.

```powershell
mvn @mavenRepo test '-Dtest=ChessBenchmarkSuite' "-Dchess.stockfish=$stockfish" '-Dchess.extent=target/match-ai-benchmark.html'
```

- Set `$stockfish` to the Stockfish 19 executable. The check starts one search at the depth fixed in YAML for the full position and another for the Chess move, with one thread, 16 MiB of hash, and memory reset between searches. The Stockfish expected score is `W + D/2` per thousand. The difference between searches is floored at zero when the restricted search finds a better evaluation. The report also shows the UCI score for each move to expose mates or differences when the expected score is already saturated. [Set and thresholds](../../atf-tests/src/test/resources/match-ai-benchmark.yaml) · [Stockfish 19](https://github.com/official-stockfish/Stockfish/releases/tag/sf_19) · [Stockfish WDL scores](https://official-stockfish.github.io/docs/stockfish-wiki/Useful-data.html)

- These set scores measure move choice in fixed positions. For an Elo estimate, use game pairs from the same openings with reversed colors, fixed time, and a confidence interval. Keep game results separate from this position report.

## Offline league

| Profile | Maximum depth | Ordinary additional nodes |
|---|---:|---:|
| Basic | 3 | 0 |
| Advanced | 4 | 10,000 |
| Hard foreground | 6, with a stable leader | 100,000 base, up to 200,000 adaptively |
| Hint | Up to 7 ordinary plies; forcing proof when triggered | 200,000 ordinary; [separate proof reserve](#dynamic-coaching-frontier) |

- Governance requires strictly increasing depth and budget across opponent profiles. The hint uses at least Hard's configured depth and its own bounded allowance. In king-and-rook or king-and-queen endgames, all levels, the hint, and the bar use the same evaluation of the distance between the kings and the defending king's space. Tests verify conversion of the advantage into checkmate with both colors and preservation of White's perspective on the display.

- The league protocol uses the same openings with both colors and the same
  budgets. An unfinished game contributes an interval, and relative Elo is
  reported with its uncertainty.

### Decision diagnostics

Compare legal roots under the same horizon, allowance and cache. Use cold Stockfish queries at H17/H19 to compare expected scores. Record completed root comparisons and distinguish a typed bound from an exact score. [Native diagnostic procedure](../testing/native-diagnostics.md)

### External anchor results

For a fresh estimate, play the current Native runtime against a pinned Stockfish configuration. Freeze the binary, strength setting, node allowance, game cap and new opening families before starting. Reverse colors within each pair.

```mermaid
flowchart LR
    accTitle: Native Hard calibration
    accDescr: A frozen position set and a paired game plan answer separate questions about decision transfer and playing strength.
    A["Current Native and pinned Stockfish"] -->|freezes| B["Positions and opening pairs"]
    B -->|checks| C["H17 and H19 decision audit"]
    B -->|plays| D["Paired games in both colors"]
    D -->|estimates| E["Relative Elo and uncertainty"]
```

<details>
<summary><strong>Legend — decisions, games and calibration</strong></summary>

- The position audit measures search completion and expected-score loss on the same board.
- Games pair both colors of the same start. The interval resamples whole opening pairs.
- An unfinished game contributes a score range. An observational run leaves the app rating unchanged.

</details>

| Need | Method and evidence |
|---|---|
| Understand the search | Record the chosen root, completed depth, charged visits and the first materially different reply. [Components](../../atf-tests/src/test/java/ro/atf/chess/NativeFrontierWitnessTest.java) |
| Observe playing strength | Retain original game results and report relative Elo, confidence interval and unfinished sensitivity. [Paired calibration](../testing/hard-ab-elo.md#paired-games-and-elo) |
| Reproduce the app reference | Use the checked-in anchors and their original receipts. [Anchor fixture](../../atf-tests/src/test/resources/ai-anchor-observations.yaml) · [Game Review](game-review.md) |

In a clean external checkout, set the path to the pinned binary in `$stockfish` and use an empty output directory `$study`. The selector replays the configured pairs and writes the result beside Extent.

```powershell
mvn -B -ntp -pl atf-tests -am test `
    '-Dtest=AiAnchorBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Dchess.stockfish=$stockfish" "-Dchess.anchor=$study/anchor.tsv" "-Dchess.extent=$study/anchor.html"
```

## Game review

- The [method for evaluating a ply](game-review.md#evaluating-a-ply),
  the [categories and accuracy](game-review.md#grades-and-accuracy), and
  the [Elo estimate](game-review.md#how-elo-is-estimated) are explained in their
  owning document. Displayed AI benchmarks use the governed external calibration in
  [`game-review.yaml`](../../chess-core/src/main/resources/game-review.yaml).

- The index recognizes 3,865 ECO lines. It looks for the last named position, including when a game reaches it by transposition, and marks book moves for as long as the sequence follows a known prefix. ECO names come from the English CC0 catalog. To regenerate it, download `a.tsv`–`e.tsv` from the specified revision and run the import script with chess.js 1.4.0. Governance replays every UCI line and checks its resulting position against the EPD. [Catalog revision](https://github.com/lichess-org/chess-openings/tree/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39) · [Import script](../../scripts/import-review-openings.cjs)

- We also checked an Elo estimate based exclusively on move score loss. In the sample of 800 Blitz 3+0 games from January 2024 across the 1200–2400 bands, calibration-set averages were 74‰, 86‰, 73‰, 70‰, and 75‰. The separate set gave 103‰, 77‰, 43‰, 73‰, and 54‰. Variation across bands led us to use the result against the AI benchmark for Elo and score loss for accuracy and classification. [Lichess archive](https://database.lichess.org/#standard_games) · [Game Rating on Chess.com](https://support.chess.com/en/articles/10773754-how-is-game-rating-calculated-in-game-review)

### Hints on league openings

- The fixed opening set records hint quality before and after repertoire verification.

<details>
<summary><strong>Game Review positions and checks</strong></summary>

On the same 12 starting positions, the average hint loss against Stockfish at depth 13 fell from 127.3‰ to 73.0‰ and then to 23.4‰ after checking the repertoire. Cases of at least 150‰ fell from five to two and then to zero. Hard has the same result of 23.4‰ and zero large losses. In the Pirc, `…Bg7` replaces `…Bd7` (296‰ loss), and in the Benoni, `…d6` replaces `…Qa5` (299‰). Both replies match Stockfish's first choice in these positions. The test governs total loss, large-loss cases, and the node cap. [League positions](../../atf-tests/src/test/resources/ai-league.yaml)

</details>

## Opening checks

- The fixed suite verifies legal taught moves and compares Hard and the hint against Stockfish in positions from the lessons.

<details>
<summary><strong>Opening coverage, gates, and observed scores</strong></summary>

The Stockfish suite confirms the legality of all taught moves and checks Hard and the hint in one position from each lesson. The UCI sequences are pinned in YAML. Governance checks lesson coverage, both colors to move, and whether every sequence matches the taught line. Extent shows the Chess and Stockfish moves and both scores for each case. Quality gates use average loss and the number of cases with a loss of at least 150‰. [Positions and thresholds](../../atf-tests/src/test/resources/opening-ai-benchmark.yaml)

| Profile | Initial average loss | After the first expansion of the lessons | Cases ≥150‰ before / after |
|---|---:|---:|---:|
| Hard | 117.3‰ | 59.5‰ | 2 / 1 |
| Hint | 70.1‰ | 25.4‰ | 2 / 0 |

In the Italian Game, the hint changed from `Bd6` to `Nf6`, and loss fell from 178‰ to 0‰. In the Scandinavian, it changed from `Nc6` to `Nf6`, with loss falling from 366‰ to 0‰.

</details>

### Calibrating Hard and the evaluation bar

- Move choice and display error are measured separately with distinct metrics.

<details>
<summary><strong>External ratings and confidence bounds</strong></summary>

In the Advance French after `5.Nf3`, Hard switched from `…Qa5` to `…cxd4`. Loss dropped from 277‰ to 21‰ relative to Stockfish 19's `…Nge7`. Across the existing openings set, Hard's average loss fell from 59.5‰ to 19.1‰ and every loss was below 150‰. The six extra French and Scotch positions have an average loss of 39.7‰ and a maximum of 127‰.

After `1.e4 e5`, the first recommendation is `Nf3`, and the bar shows `+0.19`, compared with `+1.40` previously and `+0.43` in Stockfish 19. On seven additional positions, the first calibration lowered mean absolute error from 70.7 cp to 13.1 cp. The benchmark compares move choice in expected score and the bar estimate in centipawns separately, from White's perspective. [Calibration set and gates](../../atf-tests/src/test/resources/opening-calibration.yaml) · [Stockfish scale](https://official-stockfish.github.io/docs/stockfish-wiki/Useful-data.html)

When the three-ply correction reverses the sign of the two-ply evaluation, the bar searches another horizon with the same number of moves for both colors. If it completes within the existing budget, it averages the two even-horizon results. After `1.d4 d5 2.c4`, the bar changes from `−0.19` to `+0.19`, compared with `+0.22` in Stockfish 19. Error falls from 41 to 3 cp, and the average across the seven checks reaches 7.7 cp. The observed error is 33 cp after `2…e6` and 8 cp after `2…c6`. After accepting the gambit with `2…dxc4`, the bar still shows `−0.60` versus `+0.21`, a separate case of pawn compensation.

</details>

## Recapture at the Hard frontier

Native Hard verifies a targeted recapture at H5 when a pawn and a queen can both legally capture the same opposing pawn on its relative sixth rank. The last capture must either take a pawn on its penultimate rank and allow a rook or queen to recapture, or exchange minor pieces and allow a pawn to recapture.

- **Legality.** Use a generated legal reply on the same square. Keep check in the ordinary search path.
- **Accounting.** Charge the targeted search to the same allowance and cache it by target square. Publish the nominal variation at H5.
- **Evidence.** [Common-horizon comparison and controls](../testing/native-diagnostics.md#exchange-at-the-nominal-horizon).

## Exact cache for Hard

Cache an exact line under the position, remaining depth, distance from the root, objective and active extension mode. Preserve the target square for a targeted recapture. A cached visit still consumes one visit. [Recapture and interruption components](../../atf-tests/src/test/java/ro/atf/chess/NativeHardQueenFileTest.java)

| Entry | Valid use |
|---|---|
| Lower bound | Cut at or above beta. |
| Upper bound | Cut at or below alpha. |
| Exact | Reuse the full-window score and legal line. |
| Interrupted | Leave the branch and its iteration incomplete. |

[Frontier components](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java)

### Live-version calibration

Freeze the working source, effective search policy and reference binary. Measure charged work independently of wall time. Compare fixed and adaptive search before testing a resource change in paired games. [Current anchor procedure](#external-anchor-results)

## Calibrating Basic with selective depth

Basic uses two plies in ordinary positions. Against a bare king, allow a third ply for elementary rook or queen conversion. Keep both mating controls and ordinary positions from new families when recalibrating. [Search configuration](../../chess-core/src/main/resources/match-ai.yaml) · [Calibration protocol](#external-anchor-results)

## Hard recapture at the horizon

- The change is evaluated against fixed moves, chapter floors, and independent positions.

<details>
<summary><strong>Hard recapture search and transfer</strong></summary>

The first check tried a single recapture on the square of the last capture at the search horizon, charging nodes against the 44,000 cap. Positions in check retain the baseline evaluation, and the cache includes the recapture square. The technique applies selective depth to material exchanges. [Variable-depth search](https://ijcai.org/proceedings/1983/183)

Across ten fixed positions, Hard loss fell from 45.9‰ to 2.4‰ and large losses from one to zero. Tactics rose from 87/100 to 92/100. Mate in 3 dropped from 194/200 to 193/200, and `intermezzo-012` dropped the chapter from 24/24 to 23/24. The check breached the Intermezzo threshold and stayed in TMP.

Limiting the recapture to even depths preserved all baseline chapter scores, including 194/200 in Mate in 3 and 24/24 in Intermezzo. In the fixed Stockfish set, loss remained 45.9‰ with the same large loss. The expanded collection yielded 61/72 in Tactical Training with live Hard, including 22/24 on the new exercises. [Public selection](quest-curation.md#tactical-training-and-verification-set)

Recapture only after a piece takes a less valuable one met all fixed thresholds. It scored 95/100 in Tactics, 24/24 in Intermezzo, and 192/200 in Mate in 3, versus 194/200 in the live code. On the fixed Stockfish set it kept 2.4‰ and zero large losses. Across 24 positions from 12 separate openings, with both colors to move and Stockfish 19 at depth 15, average loss increased from 53.0‰ to 68.0‰. The candidate improved six decisions, tied in 14, and worsened four. In the Scandinavian after `4.d4`, `…Nc6` lost 399‰ relative to `…Nf6`. In the Classical Sicilian after `6.Bg5`, `…Nxe4` lost another 244‰ relative to `…Bg4`. The candidate stays in TMP.

In the head-to-head using the same 12 openings with reversed colors, the candidate recorded 10 wins, 4 draws, 5 losses, and 5 unfinished games. Its estimated head-to-head difference is +73 Elo, with a 95% interval from −137 to +307. The independent set and wide interval leave the improvement to Hard unconfirmed.

Restricting the search to recaptures after Hard's last move passed the fixed set, but raised loss to 79.1‰ across the 24 independent positions. The regression persists with a color filter alone.

</details>

## Solving puzzles with a declared objective

- The catalog solver receives the objective and proves mate against all legal defenses.

<details>
<summary><strong>Acceptance conditions and objective results</strong></summary>

`HardQuestSolver` receives the position and the objective. For mate it searches at one, three, and five plies in succession, tries checks first, and retains quiet moves. An attacking move is proved only if every legal defense allows the continuation. The table holds exact results for the position and plies remaining. The cap is 100,000 nodes, and exhausting it produces a distinct result without a solution. For material, the same three-ply minimax evaluation requires a unique key move and a forced gain of at least 200 cp. [Proof search in game trees](https://research.tilburguniversity.edu/en/publications/proof-number-search-2/)

| Check across the 200 mate-in-three positions | Solutions | Average nodes | Maximum |
|---|---:|---:|---:|
| A · Hard in a game | 194/200 | 14,446 additional | 44,000 additional |
| B · Proof, generator order | 200/200 | 21,750 | 344,364 |
| C · Proof, checks before quiet moves | 200/200 | 2,746 | 84,920 |

The B/C comparison uses the same experimental cap of one million nodes. C then passed under the 100,000 cap and solved 1,220/1,220 public puzzles and 24/24 from the independent set. YAML keys enter only the assertion. Solver nodes and the opponent's additional nodes count different searches.

In Hard games, stopping at the first proved mate kept 194/200 in Mate in 3 and reduced the average from 14,446 to 9,657 additional nodes. The 24 independent positions yielded the same choices, and all four game pairs produced identical sequences, with a 3/2/3 record. We integrated stopping on proof to reduce search work. The Stockfish gate remains at 45.9‰ with one large loss. The variant with a null window after the first branch produced the same loss and stayed in TMP. Hard's rating remains at the baseline estimate. [Fishtest protocol](https://official-stockfish.github.io/docs/fishtest-wiki/Creating-my-first-test.html)

Reserving 5,000 nodes of the 44,000-node budget for proof led to 199/200 in Mate in 3. Training moved from 80/96 to 81/96, and Tactics from 87/100 to 86/100. Across the 24 independent positions with history it chose the same moves. The check limited proof to positions received without history. It stayed in TMP. The quiet key `…Nb4` in `mate3-005wy` required 26,380 nodes in the separate proof search.

</details>

## Legal-move cost and the Hard repertoire

- The controls verify legal move counts, choice parity, and evaluation changes under the fixed budget.

<details>
<summary><strong>Search cost and repertoire checks</strong></summary>

The engine retains king positions when applying a move. Check detection starts from the king, checks short-range attacks, and stops at the first piece along each ray. Directions and attacks still use the rules loaded from YAML. At four plies, the four control positions produced 197,281, 4,085,603, 43,238, and 2,103,487 continuations, matching Stockfish 19. The component test checks a quick subset of the same positions. [Stockfish perft positions](https://github.com/official-stockfish/Stockfish/blob/sf_19/tests/perft.sh)

Across 48 positions, Hard's move, depth, and nodes matched in all four alternating runs. Local medians were 879 and 934 ms for the previous generator and 281 and 478 ms for the current one. With the current generator, the 95th percentile ranged from 664 to 2,097 ms under the load of parallel runs. The measurement describes the local JVM.

At 44,000 nodes, additional pawn evaluation raised average loss across 24 independent positions from 28.7‰ to 39.8‰. Adding rook activity and king safety raised it to 49.3‰. Experimental budgets of 110,000 and 175,000 retained the major loss in the Sicilian with `…e5`. These variants stay in TMP. [Phase-based evaluation model](https://github.com/official-stockfish/Stockfish/blob/sf_14/src/evaluate.cpp)

In head-to-head games on six openings with reversed colors, the pawn variant recorded 5 wins, 5 losses, and 2 unfinished games. The rook and king-safety variant recorded 4 wins, 6 losses, and 2 unfinished games. The estimated differences were 0 Elo (−280–+280) and −58 Elo (−280–+191). [Fishtest methodology](https://official-stockfish.github.io/docs/fishtest-wiki/Creating-my-first-test.html)

The Hard repertoire has six new replies for exact positions. Stockfish 19 chose the same reply at depths 13, 16, and 19 for each position. In the Sicilian with `…e5`, `Nxe5` scored an expected 993‰ at depth 19 versus 519‰ for `Nc3`. In the Classical Sicilian, `…e6` scored 458‰ versus 277‰ for `…Bg4`. After the repertoire reply, Hard searches the continuation under the 44,000 cap. [YAML repertoire](../../chess-core/src/main/resources/ai-repertoire.yaml)

The fixed Stockfish gate passed with 10/10 exact matches, average loss of 0‰, and zero large losses. The Sicilian position is in the repertoire, so the result also measures repertoire coverage. On the previous set of 24 positions, 23 choices matched and one improved, with average loss dropping from 53.0‰ to 44.5‰. The set includes the Classical Sicilian covered by the repertoire. Across the 12 games started from the six reply positions with reversed colors, the candidate recorded 6 wins, one draw, 3 losses, and 2 unfinished games. The estimated difference is +89 Elo, with a 95% interval from −154 to +338. [Anchor protocol](#live-version-calibration)

</details>

### Recalibration on the 12 standard openings

- The 12-opening comparison reverses colors and reports the interval alongside the estimate.

<details>
<summary><strong>Controlled changes and independent results</strong></summary>

Each row covers 24 games against Stockfish 19 at `UCI_Elo 1500`, one thread, 6,000 requested nodes per move, and both colors. The record gives wins, draws, losses, and unfinished games.

| Profile | Record | Estimated Elo | 95% interval |
|---|---:|---:|---:|
| Basic | 2 / 0 / 22 / 0 | 1083 | −∞–1268 |
| Advanced | 6 / 0 / 11 / 7 | 1427 | 955–1691 |
| Hard before the new repertoire | 12 / 1 / 8 / 3 | 1558 | 1363–1755 |
| Hard with the new repertoire | 8 / 0 / 8 / 8 | 1500 | 1268–1780 |

Replaying the UCI sequences confirms that Hard encountered zero of the six new positions on its turn in either series. The two Hard estimates vary across the limited-strength anchor runs. The head-to-head started from repertoire positions offers a direct measurement of the change, with an interval that includes zero. [Anchor protocol](#live-version-calibration)

The head-to-head on 12 other openings gave the 88,000-node candidate 13 wins, two draws, seven losses, and two unfinished games. The estimated difference is +89 Elo, with a 95% interval from −14 to +232. We keep the live budget at 44,000 and use the 88,000-node check to identify positions where selective search can save nodes.

</details>

## Immediate pawn captures in Hard search

- Hard can retain an immediate pawn capture when a complete odd-depth line only defers the same capture.

<details>
<summary><strong>Pawn-capture policy, league, and score</strong></summary>

When the even depth ranks an immediate pawn capture first, Hard can keep that result if the odd-depth line favors a quiet move and only captures the same pawn on the final ply. The conditions require at least equal material along the immediate-capture line, a complete horizon for both variations, and the pawn remaining on the same square until it is captured. A proved mate takes precedence. The rule applies in ordinary Hard search outside the repertoire and the rook-endgame search. The `hard-horizon.preserve-pawn-capture` key lets you disable it for A/B tests. [YAML policy](../../chess-core/src/main/resources/match-ai.yaml)

| Set | Baseline → candidate | Control |
|---|---|---|
| Sicilian with an exposed pawn, two tuning positions and two validation positions | `Nc3 → Nxe5` in all four positions | Stockfish 19 chose `Nxe5` at depths 14, 17, and 19. |
| Black-to-move positions | `Nc6 → Nxe4` in one position, with two already-correct captures preserved | Stockfish 19 chose `Nxe4` at all three depths. |
| Defended pawn or queen on c7 | Control choices are unchanged | At depth 19, Stockfish favors development. |
| Sicilian tactic with …h6 and Nc3 | Hard keeps `Nd5`, while Stockfish prefers `Nxe5` | The four-ply horizon indicates material loss, and the next horizon does not finish within budget. |

On four thematic positions, each version played both colors against Stockfish 19 at `UCI_Elo 1500`, one thread, and 6,000 requested nodes per move. A and B reused the Stockfish reply for as long as their histories matched. Six game paths stayed identical. In the other two, B won as White at plies 41 and 39. A remained active at the 180-ply cap and won at 135, respectively. The records are 4 / 0 / 3 / 1 for A and 5 / 0 / 3 / 0 for B. The estimate intervals overlap.

The fixed gate kept Hard at 10/10 and the cap at 44,000 additional nodes. On puzzles without an objective passed to the engine, results remained 500/500, 300/300, 194/200, 87/100, 80/96, and 24/24. The declared-objective solver stayed at 1,220/1,220 public puzzles and 24/24 independent puzzles. The hint comparison had the same discrepancy in A and B, 281‰ aggregate for the hint and 257‰ for Hard over 12 positions. The difference comes from the Catalan, where the hint prefers `cxd5` with a 49‰ loss, versus `Nc3` with 25‰ for Hard. [AI feedback](../feedback/README.md)

In the thematic rerun, after restricting the rule to the same pawn and the immediately preceding horizon, A scored 3 / 0 / 2 / 3 and B scored 5 / 0 / 2 / 1. One of the two extra wins later diverged from the initial position. On six neutral openings with shared replies, all 12 game paths matched, and each variant scored 7 / 0 / 3 / 2. Hard's estimate is 1620 Elo with an interval of 1500–1917. The neutral set gives insufficient evidence of a general improvement.

| Profile | Latest neutral set | Estimated Elo | 95% interval |
|---|---:|---:|---:|
| Basic | 0 / 0 / 11 / 1 | 955 | −∞–1309 |
| Advanced | 4 / 0 / 5 / 3 | 1471 | 1083–1917 |
| Hard | 7 / 0 / 3 / 2 | 1620 | 1500–1917 |

Each profile has 12 games against the same anchor. Basic and Advanced use the calibration series, and Hard uses the A/B series with shared replies. Intervals remain wide. The benchmarks displayed in the app still come from the governed calibration. [Anchor protocol](#live-version-calibration)

</details>

## Checking exchanges after a pawn capture

- The exchange check compares independently searched moves and is assessed on fixed positions and paired games.

<details>
<summary><strong>Exchange policy, regressions, and results</strong></summary>

Hard starts with the normal ranking. In a position with equal material and no check at the root, it can check a pawn capture that leads at three plies with an apparent gain of at least two pawns when a different move leads at four plies and the next iteration provides no acceptable result. The comparison searches the two moves separately at the same depth, with up to two plies for captures, promotions, and escapes from check. The capture moves ahead only when both checks complete, its score is better, and the line gains at least one pawn of material. The `hard-horizon.pawn-exchange-nodes` reserve uses up to 7,000 of the 44,000 additional nodes. Set it to zero to disable it. [YAML policy](../../chess-core/src/main/resources/match-ai.yaml)

After `1.e4 c5 2.Nf3 h6 3.Nc3 e5`, the four-ply search reached `Nxe5 Qf6 Nxf7 Qxf7` and evaluated a material loss. The complete check compares other replies too. Stockfish 19, at depth 20 with the move forced, gave +241 cp for `Nxe5` and +37 cp for `Nd5`. Six tuning positions and four of the six validation positions changed from another move to `Nxe5`. The other two validation positions preserved a good capture and rejected a capture of a defended pawn. Controls with the queen on c7, the knight on c6, or the pawn on d6 retained their previous decisions.

In 16 thematic games against Stockfish 19 with colors reversed, A scored 5 / 0 / 2 / 1 and B scored 3 / 0 / 3 / 2. On the neutral set, A scored 4 / 0 / 7 / 1 and B scored 5 / 0 / 6 / 1. In the head-to-head over four thematic openings, B scored 3 / 0 / 2 / 3, with an estimated difference of +44 Elo and a 95% interval from −338 to an open upper bound. The record gives wins, draws, losses, and unfinished games. The Stockfish reply is reused while game histories match. The results confirm the correction to the capture decision, and converting the advantage remains a priority. [Paired method](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html) · [AI feedback](../feedback/README.md)

| Profile | Neutral set | Stockfish 19 `UCI_Elo` | Estimated Elo | 95% interval |
|---|---:|---:|---:|---:|
| Basic | 2 / 0 / 10 / 0 | 1320 | 1040 | −∞–1200 |
| Advanced | 1 / 0 / 6 / 5 | 1500 | 1346 | −∞–1780 |
| Hard B | 5 / 0 / 6 / 1 | 1500 | 1471 | 1309–1691 |

Basic lost all 12 games against the 1500 anchor. The run against 1320 gives a finite estimate. Each profile has six pairs, with one Stockfish thread and 6,000 requested nodes per move. Ratings depend on the set and opponent. [Stockfish calibration](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish)

</details>

## Paired native/hint study and recapture rejection

Record the foreground decision, offered hints and displayed estimate at the same checkpoint. Grade each through its own contract and retain the original oracle receipt. A local recapture improvement requires a full candidate decision and independent transfer before promotion. [Comparison procedure](../testing/engine/hard-hint-study.md)

## Extension eligibility

| Trigger | Required proof |
|---|---|
| Competing capture roots | All selected roots are captures. One captures a pawn and a root taking another piece admits a legal checking pawn capture. |
| A candidate line ends in an open exchange | At or beyond the seed horizon, the ending capture admits a legal recapture under the configured predicate. Recompute the whole comparison on activation. |

The extension allowance and its zero setting come from [the match policy](../../chess-core/src/main/resources/match-ai.yaml). Each route applies its own legality predicate before scoring. [Competing captures](../../atf-tests/src/test/java/ro/atf/chess/HintRecaptureRegressionTest.java) · [Closing the scored exchange](../../atf-tests/src/test/java/ro/atf/chess/HintQueenPieceRecaptureTest.java)

## Scored line continuity

After a selective comparison, publish the leader with the variation and depth from that comparison. A shared prefix is insufficient to substitute a variation from an earlier mode. Position identity, actual completed depth, score and total work remain attached to the result across the bulb, manual board, destination tap and preview.

Verify legal continuations and the exact cache mode before replacing a recommendation. Review and foreground play own their own evaluation routes. [Continuity components](../../atf-tests/src/test/java/ro/atf/chess/HintQueenRecaptureTest.java) · [Evidence and scope](../testing/engine/hard-hint-study.md)

## Preference on exact score ties

Apply the preference only when two non-mating values are exactly equal. Verify the added defender against three criteria.

- The quiet move defends a minor that is already pinned.
- The added defense is legal and the new defender cannot be captured immediately.
- When the piece behind the ray is a queen, account for any pin on the attacker.

Publish the preferred move and retain the other root in the diagnostic result. [Predicate](../../chess-core/src/main/java/ro/atf/chess/HintPinSupport.java) · [Component counterexamples](../../atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java)

## Root coverage and ranking

For a two-root defensive comparison, add eligible, distinct moves in order.

1. Add the missing theory root once.
2. Add up to one legal quiet queen move pressuring an undefended pawn and an opposing minor. Rank by affected pawns, then affected minors, then canonical move order.

All selected roots consume the same comparison budget and are ranked by the scored search. Grade the selected root, first opposing reply and endpoint separately. [Coverage policy](../../chess-core/src/main/java/ro/atf/chess/HintCandidateCoverage.java) · [Component checks](../../atf-tests/src/test/java/ro/atf/chess/HintCandidateCoverageTest.java)

## Qualified rook mate readmission

1. Finish the configured rook horizon.
2. If a winning mate is absent, use a narrow mate threshold to nominate an omitted root.
3. Accept it only after full-window confirmation at the same proof horizon with the same allowance and repetition context. Otherwise retain the finished result.

Report the horizon that proved the mate. [Budget boundary and repetition controls](../../atf-tests/src/test/java/ro/atf/chess/RookRootReentryTest.java)

### Rook-mate qualification baseline

Check the first choice and every legal defense without supplying the quest key to native play. Grade unresolved material stages separately and keep the first independently verified WDL loss attached to its legal prefix. [Exhaustive mate benchmark](../testing/engine/puzzles/hard-puzzle-study.md)

## Closed promotion confirmation

When a deeper iteration changes the leader, verify the promotion exchange from completed search evidence. Check both roots to the same depth and confirm the opponent’s reply within the original allowance. Preserve the incumbent on incomplete evidence. [Promotion verification](../../atf-tests/src/test/java/ro/atf/chess/PromotionExchangePolicyTest.java)

## Bounded pawn-ending conversion

Derive promotion plans from the board and legal replies. Search under the current budget and report proof, draw and interruption separately. [Pawn race algorithm](pawn-race.md) · [Component proof](../../atf-tests/src/test/java/ro/atf/chess/PawnPushProofTest.java)

## Native secondary-move verification

Native Hard uses a null window to test whether a secondary move can improve alpha. An improvement inside the parent window is re-searched at full width before it supplies an exact value. [Independent minimax components](../../atf-tests/src/test/java/ro/atf/chess/HardPrincipalVariationTest.java)

| Result | Treatment |
|---|---|
| Inside the full window | Keep the exact score and its own continuation. |
| Outside the window | Keep the bound and its direction. |
| Interrupted work | Return to the last eligible result. |

[Portable witnesses](../../atf-tests/src/test/resources/hard-continuation-witnesses.yaml) · [Frontier quality checks](../../atf-tests/src/test/java/ro/atf/chess/TacticalFrontierCheckTest.java)

## Closing a pawn recapture at the completed horizon

A non-mating piece capture at an odd horizon can leave an immediate legal pawn recapture unresolved. Confirm the capture and the competing root in the same mode before accepting a new leader.

- Reuse ordering hints separately from scores. Cache identity keeps horizon, mode and exactness.
- Charge confirmation to the shared budget. If the search stops before proof, keep the eligible result.
- Keep the scored PV and the mate or draw status attached to their own comparison.

[Recapture components](../../atf-tests/src/test/java/ro/atf/chess/FrenchRecaptureTest.java) · [Cache components](../../atf-tests/src/test/java/ro/atf/chess/FrontierCacheTest.java) · [Portable oracle phases](../../atf-tests/src/test/resources/french-recapture-witnesses.yaml)

## Dynamic coaching frontier

Coaching verifies a proposed line through a separately charged proof. The public result uses a legal continuation and completed evidence at the declared horizon. [CoachingProof](../../chess-core/src/main/java/ro/atf/chess/CoachingProof.java)

| Input or result | Owner |
|---|---|
| Trigger and reserve | [Proof configuration](../../chess-core/src/main/resources/coaching-proof.yaml) |
| Legal continuation and incomplete proof | [Coaching components](../../atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java) |
| Scope and stability | [Scope](../../atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java) · [Stability](../../atf-tests/src/test/java/ro/atf/chess/CoachingStabilityTest.java) |
| Independent evaluation | [Cold oracle controls](../../atf-tests/src/test/java/ro/atf/chess/CoachingProofOracleTest.java) |

## Free counterplay after a short checking line

When an eligible quiet check ends in unsupported material compensation, compare the scored line against free opposing replies. Keep the candidate and the incumbent at a common horizon and preserve the applicable compensation threshold.

- Keep both material ledgers, all compared lines and the selection reason with the result.
- Use known sound sacrifices and interrupted proofs as counterexamples.
- Preserve the original receipts when reading earlier analysis cache formats.

[Counterplay components](../../atf-tests/src/test/java/ro/atf/chess/FrenchCoachingTest.java)

## Quiet opposing offers inside a hint

If a quiet non-pawn offer is immediately captured in the proposed line, verify legal opposing alternatives at that point. Accept a different recommendation only with complete evidence under the coaching policy.

- Recheck the first reply and the later continuation independently.
- Preserve generation order, original histories and the known sound offers.
- Keep selected depth, work counters and preview bound to the scored line.

[Components](../../atf-tests/src/test/java/ro/atf/chess/RuyReplyTest.java) · [Independent comparison](../../atf-tests/src/test/java/ro/atf/chess/RuyComparisonBenchmarkTest.java)

## Capture-root queen-reply verification

A root capture can leave an exposed queen at the end of the odd horizon. Recheck the eligible candidate at the configured even horizon, with the same node allowance and the applicable stability guard.

- The [configuration](../../chess-core/src/main/resources/queen-reply-verification.yaml) sets activation, minimum phase and the aspiration window.
- Proofs retain actual legal replies, the common score window and original oracle receipts.
- The [component](../../atf-tests/src/test/java/ro/atf/chess/HardQueenReplyTest.java) covers configuration, exact ties and foreign receipts. [Current measurement](../testing/engine/hard-status.md#bounded-queen-reply-verification)
