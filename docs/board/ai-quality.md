# AI Evaluation in Chess Lab

## Overview

Each route owns its budget, search result and evidence. Use the linked owner for the active implementation. [Analysis sources](analysis-sources.md)

| Area | Start here |
|---|---|
| Native play and the adaptive reserve | [Engine and search](#engine-and-search) |
| Repertoire and objective proofs | [Opening lessons and puzzles](#opening-lessons-and-puzzles) |
| Stockfish analysis and offline Native hints | [Hints and review](#hints-and-review) |
| Stockfish audit, Elo, Extent and LangGraph | [Evidence and qualification](#evidence-and-qualification) |

- **Current policy.** Hard foreground play starts with 100,000 additional nodes and can reach 200,000. [Search configuration](../../chess-core/src/main/resources/hard-adaptive.yaml)
- **Hint budgets.** Ordinary Native study work has 200,000 nodes. Triggered tactical proof has a separate reserve of up to 5,000,000 nodes and its own completion status. [coaching-proof.yaml](../../chess-core/src/main/resources/coaching-proof.yaml)
- **Displayed Elo.** Game Review reads governed release anchors. A new observational duel records relative strength with its uncertainty. [Rating anchors](../../chess-core/src/main/resources/game-review.yaml) · [Game Review](game-review.md)

## Engine and search

Position history determines legal repetition and continues to matter after a cache hit. The fifth occurrence ends the actual game. [Repetition controls](../../atf-tests/src/test/resources/repetition-regression.yaml)

### Position legality and occupancy

`ChessPosition` uses an occupancy bitboard. A legality check projects the square changes for the move onto that bitboard, then tests attacks on the king.

- Play constructs a new position and updates occupancy from the final square values.
- The nearest blocker on each ray determines whether a sliding attack reaches the king.
- Differential tests cover move order, promotion, castling, en passant and YAML movement rules. [Position invariants](../testing/README.md#position-legality-invariants)

### Search frontier and exchange evaluation

- **Legal continuation.** Let `L(s)` be the legal moves at state `s`. For target `q`, use `R(s,q) = { m ∈ L(s) | destination(m) = q and victim(s,m) exists }`.
- **Frontier value.** In check, search legal evasions. Outside check, keep the maximum of the static score and the negated scores of eligible children. Terminal outcomes keep their own scores.
- **Comparable roots.** Use the same horizon, extension mode and budget. Separate exact scores from bounds. Count roots only after completion and charge visits from interrupted work as well.
- **Reported line.** The score and variation come from the same search. Its nominal horizon does not include extra frontier visits. [Frontier components](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java) · [Native diagnostics](../testing/native-diagnostics.md)

### Adaptive foreground budget

The initial search prepares the ranking. The adaptive controller charges later visits against the configured base of 100,000 and maximum of 200,000. [Typed policy](../../chess-core/src/main/resources/hard-adaptive.yaml)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Native Hard decisions under one allowance
    accDescr: Every additional visit uses the current allowance. An interrupted or unqualified deeper result falls back to the last eligible result.
    Roots["Legal roots"] -->|starts| Iteration["Depth h"]
    Iteration -->|checks| Budget{"Budget?"}
    Budget -->|continues| Iteration
    Budget -->|interrupts| Last["Last result"]
    Iteration -->|finishes| Rule{"Eligible?"}
    Rule -->|publishes| Score["Score and line"]
    Rule -->|retains| Last
```

<details>
<summary><strong>Legend — visits, completion and publication</strong></summary>

- The controller may grant the configured reserve while the search stack is still active.
- A completed comparison supplies an exact score or a typed bound under its own window.
- At the final horizon, a changed leader needs one of the explicit confirmation routes before publication.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [match-ai.yaml](../../chess-core/src/main/resources/match-ai.yaml)
- [AiDocumentationBudgetTest.java](../../atf-tests/src/test/java/ro/atf/chess/governance/source/AiDocumentationBudgetTest.java)

</details>

| Decision | Rule |
|---|---|
| Continue at the base limit | Grant the reserve if the minimum horizon is unfinished, the king is exposed, the cache is cold after enough observations or an exchange proof is pending. |
| Keep work | Retain the recursive stack, root order and transpositions of this decision. Charge reserved work to the same allowance. |
| Accept a changed final leader | Require the applicable [promotion](#closed-promotion-confirmation), [queen reply](#capture-root-queen-reply-verification) or [outside-pawn](pawn-race.md) proof. |

[Adaptive and interruption components](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/HardAdaptivePolicyTest.java)

### Recapture at the Hard frontier

The root guard is eligible when a pawn and a queen can legally capture the **same opposing pawn** on its relative sixth rank. If `P(s)` and `Q(s)` are the target squares of those legal captures, eligibility requires `P(s) ∩ Q(s) ≠ ∅`.

- Inspect the last capture for a rook or queen recapture after taking a pawn on its penultimate rank, or a pawn recapture after a minor-piece exchange.
- Charge the extra reply to the existing budget. Keep the nominal H5 line and store exact recapture values separately by target square.
- Compare positions at the same horizon, then verify the roots the normal search actually publishes. [Executable frontier witnesses](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeDutchFrontierTest.java) · [Stockfish 19 search](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp)

### Exact cache for Hard

Cache an exact line under the position, remaining depth, distance from the root, objective and active extension mode. Preserve the target square for a targeted recapture. A cached visit still consumes one visit. [Recapture and interruption components](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardQueenFileTest.java)

| Entry | Valid use |
|---|---|
| Lower bound | Cut at or above beta. |
| Upper bound | Cut at or below alpha. |
| Exact | Reuse the full-window score and legal line. |
| Interrupted | Leave the branch and its iteration incomplete. |

[Frontier components](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java)

### Calibrating Basic with selective depth

Basic uses two plies in ordinary positions. Against a bare king, allow a third ply for elementary rook or queen conversion. Keep both mating controls and ordinary positions from new families when recalibrating. [Search configuration](../../chess-core/src/main/resources/match-ai.yaml) · [Calibration protocol](#external-anchor-results)

### Hard recapture at the horizon

The frontier audit records the ordinary horizon and the legal recapture allowance independently. Keep the accepted chapter scores and check newly frozen families before qualifying a change. [Native diagnostics](../testing/native-diagnostics.md) · [Puzzle gates](../testing/engine/puzzles/hard-puzzle-study.md)

### Immediate pawn captures in Hard search

An even horizon can retain its immediate pawn capture if the next complete odd horizon defers capture of the same pawn. The pawn must stay on the same square, and the immediate line must retain at least equal material. A proved mate takes precedence. [Horizon configuration](../../chess-core/src/main/resources/match-ai.yaml)

### Checking exchanges after a pawn capture

For competing roots, verify the pawn exchange from complete comparisons at a common depth. Admit the capture only when it wins the comparison and proves the material gain within the configured reserve. [Horizon configuration](../../chess-core/src/main/resources/match-ai.yaml)

### Qualified rook mate readmission

1. Finish the configured rook horizon.
2. If a winning mate is absent, use a narrow mate threshold to nominate an omitted root.
3. Accept it only after full-window confirmation at the same proof horizon with the same allowance and repetition context. Otherwise retain the finished result.

Report the horizon that proved the mate. [Budget boundary and repetition controls](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/RookRootReentryTest.java)

#### Rook-mate qualification baseline

Check the first choice and every legal defense without supplying the quest key to native play. Grade unresolved material stages separately and keep the first independently verified WDL loss attached to its legal prefix. [Exhaustive mate benchmark](../testing/engine/puzzles/hard-puzzle-study.md)

### Closed promotion confirmation

When a deeper iteration changes the leader, verify the promotion exchange from completed search evidence. Check both roots to the same depth and confirm the opponent’s reply within the original allowance. Preserve the incumbent on incomplete evidence. [Promotion verification](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PromotionExchangePolicyTest.java)

### Bounded pawn-ending conversion

Derive promotion plans from the board and legal replies. Search under the current budget and report proof, draw and interruption separately. [Pawn race algorithm](pawn-race.md) · [Component proof](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PawnPushProofTest.java)

### Native secondary-move verification

With principal variation search enabled, a secondary move first probes a null window. A full-width search follows only when the probe improves alpha inside the current window. [Independent minimax components](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/HardPrincipalVariationTest.java)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Verifying a secondary move
    accDescr: The null window tests whether the move can improve alpha. Only an in-window improvement gets a full-width search.
    Move["Secondary move"] -->|probes| Narrow["Null window"]
    Narrow -->|inside window| Full["Full-width search"]
    Narrow -->|outside window| Bound["Typed bound"]
    Full -->|completes| Score["Score and PV"]
    Full -->|interrupts| Last["Last eligible result"]
    Narrow -->|interrupts| Last
```

<details>
<summary><strong>Legend — Verifying a secondary move</strong></summary>

- A probe at or below α supplies an upper bound. A probe at or above β supplies a lower bound.
- An improvement strictly between α and β goes through a full-width search. Keep the score, bound status and principal variation together.
- If the iteration runs out of budget, retain the last eligible result.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Search implementation](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java)
- [Minimax and bound checks](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/HardPrincipalVariationTest.java)

</details>

[Portable witnesses](../../atf-tests/src/test/resources/hard-continuation-witnesses.yaml) · [Frontier quality checks](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/TacticalFrontierCheckTest.java)

### Closing a pawn recapture at the completed horizon

A non-mating piece capture at an odd horizon can leave an immediate legal pawn recapture unresolved. Confirm the capture and the competing root in the same mode before accepting a new leader.

- Reuse ordering hints separately from scores. Cache identity keeps horizon, mode and exactness.
- Charge confirmation to the shared budget. If the search stops before proof, keep the eligible result.
- Keep the scored PV and the mate or draw status attached to their own comparison.

[Recapture components](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/FrenchRecaptureTest.java) · [Cache components](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/FrontierCacheTest.java) · [Portable oracle phases](../../atf-tests/src/test/resources/french-recapture-witnesses.yaml)

### Capture-root queen-reply verification

A root capture can leave an exposed queen at the end of the odd horizon. Recheck the eligible candidate at the configured even horizon, with the same node allowance and the applicable stability guard.

- The [configuration](../../chess-core/src/main/resources/queen-reply-verification.yaml) sets activation, minimum phase and the aspiration window.
- Proofs retain actual legal replies, the common score window and original oracle receipts.
- The [component](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/HardQueenReplyTest.java) covers configuration, exact ties and foreign receipts. [Verification evidence](../../artifacts/engine/calibration/hard-studies.md#bounded-queen-reply-verification)

## Opening lessons and puzzles

### Verified Nimzo development

Use verified repertoire entries for exact positions that already carry a qualified recommendation. Keep move legality, active color and castling rights in the position identity. Keep the actual opponent and coaching routes separate when auditing a recommendation. [Nimzo and scope components](../../atf-tests/src/test/java/ro/atf/chess/opening/book/NimzoRepertoireTest.java)

### Opening checks

Replay each taught UCI sequence and verify the resulting position and side to move. The opening benchmark records the Hard choice, the hint recommendation and the Stockfish scores. [Opening cases and thresholds](../../atf-tests/src/test/resources/opening-ai-benchmark.yaml)

### Legal-move cost and the Hard repertoire

Verify legal generation with differential components and retain the chosen root, depth and nodes during performance comparisons. The repertoire uses exact legal positions and recent context. [Position invariants](../testing/README.md#position-legality-invariants) · [Repertoire YAML](../../chess-core/src/main/resources/ai-repertoire.yaml)

### Solving puzzles with a declared objective

| Objective | Check |
|---|---|
| Mate in one, two or three moves | `HardQuestSolver` checks all legal defenses at horizons of 1, 3 or 5 plies. It reports budget exhaustion as a separate outcome. |
| Material | A three-ply search requires one best line, a horizon ending and at least 200 cp of material gain. |

The ordinary Hard benchmark records the move before consulting the objective or key. Each route keeps its own node count and verdict. [Puzzle benchmarks](../testing/engine/puzzles/hard-puzzle-study.md)

## Hints and review

Use the full FEN and move history for either route. Keep provider, options, reached depth and verified line with the result.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Product analysis and Native studies
    accDescr: The same legal context can feed different providers. Each route keeps its own completed result.
    Context["FEN and full history"] -->|analyzes| Lite["Stockfish Lite"]
    Lite -->|supplies| UI["Hint, bar, review"]
    Context -->|replays| Native["Native hint study"]
    Native -->|validates| Audit["Native proof record"]
```

<details>
<summary><strong>Legend — Product analysis and Native studies</strong></summary>

- Calculated Web and Android analysis uses Stockfish Lite. A failed or incomplete result keeps its unavailable status.
- The Native route below describes offline hint studies and tactical proof. Its counters and score model belong to that route.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Stockfish coaching](../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java)
- [Coaching component checks](../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishCoachingComponentTest.java)
- [Native hint audit](../testing/engine/hint-audit.md)

</details>

For product hints, the MultiPV projection offers up to three legal lines. Alternatives must lie within both **60 cp** and **50 WDL expected-score points**, or have the same mate distance. Changing tabs reuses the result for that context. [Projection](../../chess-core/src/main/java/ro/atf/chess/analysis/MatchHint.java) · [Provider contract](../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/ExternalEngineAnalysisTest.java)

### Hint exchange verification

The Native hint budget covers the seed, tactical exchanges and root comparison. The triggered proof uses its own reserve. [Match policy](../../chess-core/src/main/resources/match-ai.yaml) · [Dynamic proof](#dynamic-coaching-frontier)

- **Scored result.** Retain the source position, completed depth, score and legal PV. [Hint contracts](../../atf-tests/src/test/java/ro/atf/chess/analysis/MatchHintTest.java)
- **Preview.** Replay the recorded line. A static replay estimate is an auxiliary value. [Read-only replay](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintPreviewTest.java)

### Selective hint comparison and move-by-move audit

Keep the seed leader and at least one challenger from another completed horizon. Compare them at one depth with compatible cache entries.

| If the leader changes | Verify at |
|---|---|
| Even depth `h` | `h − 2` |
| Odd depth `h` | `h − 1` |
| Confirmation incomplete in the same mode | Publish the seed at its actual depth. |

For a referee comparison, keep the same position, perspective, depth and options. Grade the root, first reply and endpoint separately. [Audit protocol](../testing/engine/hint-audit.md) · [Component contracts](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java)

### Italian credit correction and native Hard calibration

Earlier-horizon credit can nominate a candidate. Demote a material offer when its raw completed score leaves the admissible window. Keep balanced exchanges and challengers whose bounds leave the outcome open. [Credit and sound-sacrifice checks](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintCreditRegressionTest.java)

Calibrate the foreground opponent through the actual playing route and pair both colors under a fixed configuration. Keep unfinished outcomes visible and separate from draws. [League protocol](../testing/hard-ab-elo.md)

### Game review

Game Review owns the classification, accuracy and displayed Elo. The ECO index resolves transpositions to the last named position and accepts a book move while the recorded prefix matches. [Review contract](game-review.md) · [Opening import](../../scripts/import-review-openings.cjs)

#### Hints on league openings

Run the same starting positions through the hint route and retain the legal lines, charged nodes and oracle scores. [League positions](../../atf-tests/src/test/resources/ai-league.yaml)

#### Calibrating Hard and the evaluation bar

Measure expected-score loss for the choice and absolute centipawn error for the bar as separate quantities. Report the bar from White’s perspective and retain the position-level receipt. [Calibration set](../../atf-tests/src/test/resources/opening-calibration.yaml)

### Paired native/hint study and recapture rejection

Record the foreground decision, offered hints and displayed estimate at the same checkpoint. Grade each through its own contract and retain the original oracle receipt. A local recapture improvement requires a full candidate decision and independent transfer before promotion. [Comparison procedure](../testing/engine/hard-hint-study.md)

### Extension eligibility

| Trigger | Required proof |
|---|---|
| Competing capture roots | All selected roots are captures. One captures a pawn and a root taking another piece admits a legal checking pawn capture. |
| A candidate line ends in an open exchange | At or beyond the seed horizon, the ending capture admits a legal recapture under the configured predicate. Recompute the whole comparison on activation. |

The extension allowance and its zero setting come from [the match policy](../../chess-core/src/main/resources/match-ai.yaml). Each route applies its own legality predicate before scoring. [Competing captures](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintRecaptureRegressionTest.java) · [Closing the scored exchange](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintQueenPieceRecaptureTest.java)

### Scored line continuity

After a selective comparison, publish its own leader, variation and completed depth. Keep the following together across the bulb, manual board, destination tap and preview.

- Exact position and cache mode.
- Legal PV, score, completed depth and charged work.

Review and foreground play retain their own evaluation routes. [Continuity components](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintQueenRecaptureTest.java) · [Evidence and scope](../testing/engine/hard-hint-study.md)

### Preference on exact score ties

Apply the preference only when two non-mating values are exactly equal. Verify the added defender against three criteria.

- The quiet move defends a minor that is already pinned.
- The added defense is legal and the new defender cannot be captured immediately.
- When the piece behind the ray is a queen, account for any pin on the attacker.

Publish the preferred move and retain the other root in the diagnostic result. [Predicate](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/HintPinSupport.java) · [Component counterexamples](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintPinSupportTest.java)

### Root coverage and ranking

For a two-root defensive comparison, add eligible, distinct moves in order.

1. Add the missing theory root once.
2. Add up to one legal quiet queen move pressuring an undefended pawn and an opposing minor. Rank by affected pawns, then affected minors, then canonical move order.

All selected roots consume the same comparison budget and are ranked by the scored search. Grade the selected root, first opposing reply and endpoint separately. [Coverage policy](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/HintCandidateCoverage.java) · [Component checks](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintCandidateCoverageTest.java)

### Dynamic coaching frontier

The Native hint study can trigger a separately charged tactical proof. An incomplete proof records its status and publishes no scored continuation. [CoachingProof](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/CoachingProof.java)

| Input or result | Owner |
|---|---|
| Trigger and reserve | [Proof configuration](../../chess-core/src/main/resources/coaching-proof.yaml) |
| Legal continuation and incomplete proof | [Coaching components](../../atf-tests/src/test/java/ro/atf/chess/engine/analysis/CoachingProofTest.java) |
| Scope and stability | [Scope](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/CoachingScopeTest.java) · [Stability](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/CoachingStabilityTest.java) |
| Independent evaluation | [Cold oracle controls](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/CoachingProofOracleTest.java) |

### Free counterplay after a short checking line

When an eligible quiet check ends in unsupported material compensation, compare the scored line against free opposing replies. Keep the candidate and the incumbent at a common horizon and preserve the applicable compensation threshold.

- Keep both material ledgers, all compared lines and the selection reason with the result.
- Use known sound sacrifices and interrupted proofs as counterexamples.
- Preserve the original receipts when reading earlier analysis cache formats.

[Counterplay components](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/FrenchCoachingTest.java)

### Quiet opposing offers inside a hint

If a quiet non-pawn offer is immediately captured in the proposed line, verify legal opposing alternatives at that point. Accept a different recommendation only with complete evidence under the coaching policy.

- Recheck the first reply and the later continuation independently.
- Preserve generation order, original histories and the known sound offers.
- Keep selected depth, work counters and preview bound to the scored line.

[Components](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/RuyReplyTest.java) · [Independent comparison](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/RuyComparisonBenchmarkTest.java)

## Evidence and qualification

### Checks for every change

Freeze the revision, effective budgets, cache, source histories and Stockfish settings. Select the smallest check that can observe the changed decision.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Native Hard qualification
    accDescr: Reproducible position evidence precedes a paired match. The diagram shows Native Hard measurement.
    Inputs["Frozen inputs"] -->|replays| Native["Native choices"]
    Native -->|compares| Oracle["H17 and H19"]
    Oracle -->|qualifies| Pair["Paired games"]
    Oracle -->|records| Proof["Evidence"]
    Pair -->|reports| Proof
```

<details>
<summary><strong>Legend — position and paired-match evidence</strong></summary>

- Native decisions retain legal roots, completed depth, charged visits and the reported line.
- The position gate checks new families and keeps the frozen rook controls. Qualifying results may enter paired games.
- Record the position verdict and paired outcome with their original evidence. See the separate release-review route below.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [match-ai-benchmark.yaml](../../atf-tests/src/test/resources/match-ai-benchmark.yaml)
- [hard-ab-elo.md](../testing/hard-ab-elo.md)

</details>

| Check | Evidence owner |
|---|---|
| General fixed positions | [Benchmark selector and YAML](../../atf-tests/src/test/resources/match-ai-benchmark.yaml) |
| Native at a shared horizon | [Fixed/adaptive diagnostics and forced roots](../testing/native-diagnostics.md) |
| Playing strength | [Paired protocol and unfinished outcomes](../testing/hard-ab-elo.md#paired-games-and-elo) |
| Diff and receipt review | [LangGraph pilot](../release/README.md#langgraph-pilot) |

Use a clean external build. For the fixed-position benchmark, set `$stockfish` to the pinned executable and `$report` to a new Extent path.

<details>
<summary><strong>Run the fixed-position benchmark</strong></summary>

```powershell
mvn @mavenRepo -pl atf-tests -am test '-Dtest=MatchAiBenchmarkTest' `
  '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.stockfish=$stockfish" "-Dchess.extent=$report"
```

</details>

Expected score is `E = W + D/2` in permille. Compare forced roots at a common completed depth. Keep raw UCI score and mate type when WDL saturates. [Stockfish UCI](https://official-stockfish.github.io/docs/stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html)

### Offline league

| Profile | Native horizon | Additional nodes |
|---|---|---:|
| Basic | H2 in ordinary positions, up to H3 in elementary endings | 0 |
| Advanced | H4 | 10,000 |
| Hard foreground | Up to H6 with a stable leader, plus the conditional rook extension | 100,000–200,000 adaptively |
| Hint | Offline Native reference, up to H7 ordinary | 200,000 ordinary and a separate [proof reserve](#dynamic-coaching-frontier) |

`AiLeagueBenchmarkTest` plays Basic, Advanced and Hard from the same opening prefixes with colors reversed. It reports W/D/L/U and the paired interval. Unfinished games retain their own status at the cap. [League benchmark](../../atf-tests/src/test/java/ro/atf/chess/calibration/league/AiLeagueBenchmarkTest.java)

The Native conversion tests cover elementary rook and queen endings for both colors. The product bar reports the Stockfish result from White’s perspective.

#### Decision diagnostics

Compare legal roots under the same horizon, allowance and cache. Use cold Stockfish queries at H17/H19 to compare expected scores. Record completed root comparisons and distinguish a typed bound from an exact score. [Native diagnostic procedure](../testing/native-diagnostics.md)

#### External anchor results

Freeze the Stockfish binary, strength, node request and game cap before playing opening pairs. Report the anchor-relative estimate with its paired interval and sensitivity to unfinished games.

- **Displayed rating.** [Original anchor fixture](../../atf-tests/src/test/resources/ai-anchor-observations.yaml) · [Game Review rating model](game-review.md)
- **Candidate strength.** [Paired calibration protocol](../testing/hard-ab-elo.md#paired-games-and-elo)
- **Fresh anchor run.** `AiAnchorBenchmarkTest` plays both colors against the configured Stockfish. It checks each result by replaying the recorded checkpoint and writes a new TSV with Extent. [Anchor benchmark](../../atf-tests/src/test/java/ro/atf/chess/calibration/anchor/AiAnchorBenchmarkTest.java)

#### Live-version calibration

Freeze the working source, effective search policy and reference binary. Measure charged work independently of wall time. Compare fixed and adaptive search before testing a resource change in paired games. [Current anchor procedure](#external-anchor-results)

#### Recalibration on the 12 standard openings

Reuse the same openings and reverse colors within each pair. A comparison can measure a repertoire change only on starts that actually reach an affected position. [Anchor procedure](#live-version-calibration)

### First move-by-move collection

Store the played root, the first opposing reply and the endpoint separately. Keep the legal history, played rank and both cold Stockfish receipts. [Move-by-move procedure](../testing/engine/hint-audit.md)

### Native frontier study and quest audit

Check for quiet defenses and unfinished exchanges at a common horizon under one shared allowance. An isolated root probe explains a line, and the complete search determines the published choice. [Executable oracle witnesses](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierWitnessTest.java)

Use the actual opponent policy to audit exercise choices. Track each selected move, its completed depth, charged visits and the resulting variation. Check the configured repertoire and adaptive ceilings independently. [Exercise benchmark](../testing/engine/puzzles/hard-puzzle-study.md)
