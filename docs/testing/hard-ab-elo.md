# Native Hard: controlled improvement and Elo

## Purpose and ownership

Measure the Java opponent with a frozen comparison. Stockfish Lite provides calculated coaching on Web and Android. A separately pinned desktop Stockfish process can judge a played move or serve as a rating anchor. Each observation keeps its own provider and purpose. [Coaching contract](../feedback/stockfish-web.md) · [Current priorities](../feedback/hard.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Eligibility for Hard comparisons
    accDescr: Component evidence determines whether a legal candidate moves to transfer or remains diagnostic.
    A["Frozen parent"] -->|qualifies| B["Comparable arms"]
    B -->|checks| C["Component checks"]
    C -->|passes| D["Independent transfer"]
    D -->|confirms| E["Paired comparison"]
    C -->|quality FAIL| F["Diagnostic only"]
```

<details>
<summary><strong>Legend — Eligibility for Hard comparisons</strong></summary>

- Arms inherit the same source assumptions, history and accounting. Identify the one change under test.
- Components protect legality, bounds and receipts. Check independent families and conversion before admitting a promotion match.
- A legal candidate with a tactical quality failure can enter a separately labelled diagnostic match.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [HardMoveAudit](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/evidence/HardMoveAudit.java)
- [NativeMinimaxWindowTest](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java)
- [HardQuestTransferBenchmarkTest](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardQuestTransferBenchmarkTest.java)

</details>

## Freeze the real parent

Read the public selector in `hard-runtime.yaml`. The current value is `LEGACY`. Keep experimental adapters and their policy IDs explicit. A repertoire change starts a new baseline. [Runtime settings](../../chess-core/src/main/resources/hard-runtime.yaml)

| Freeze before the first run | Record |
|---|---|
| Source and build | Commit, local diff, source and class hashes, Java version and actual adapter |
| Play policy | YAML and repertoire digests, cache capacity, node limit and accounting mode |
| Comparison | Starts, family membership, both colors, limits and stopping rule |

| Arm | Change | Evidence |
|---|---|---|
| Parent | Frozen public opponent | Reproducible move, depth and cost |
| A · speed | One exact implementation change | Ordered legal moves, perft and search parity. Compare allocation, CPU and wall time in at least four warmed serial JVM forks with alternating arm order. |
| B · strength | One search or evaluation mechanism | Legal bounds, counterexamples, independent transfer and conversion, then a direct paired match |
| Budget study | Fixed, adaptive or equal-time configuration | Keep the regimes separate. Freeze any adaptive trigger before holdout and charge verification, forcing and resumed work. |

Give a combined change its own arm after the individual experiments. `LEGACY_EXTRA` excludes shared initial H3 work. State total work only when it was measured. Report p95 for matched states and, when adaptive, for decisions that actually used the extension. [Budget definition](../board/ai-quality.md#adaptive-foreground-budget)

## Components before large campaigns

| Question | Smallest useful check |
|---|---|
| Did search semantics change? | Compare exact scores and EXACT/LOWER/UPPER bounds with exhaustive minimax. Exercise interrupted searches and cold, warm and disabled cache. |
| Is the frontier legal? | Cover checks, pins, discovered attacks, en passant, castling, draws, mate distance and promotions. Resolve legal check evasions or confirm mate. An unfinished forcing line cannot supply an exact value. |
| Can work be reused? | Bind turn, history, rights, clocks, policy and remaining depth. Validate the bound in the current window. |
| Do other levels behave the same? | Compare Basic and Advanced decisions, completed depth and nodes. Keep differences explicit when either level is in scope. |

An exact refactor earns a speed claim from repeatable measurements and parity. A separate equal-time experiment measures any strength from spending the saved time.

## Puzzle and game evidence

Freeze study, validation and final holdout families before oracle scoring and tuning. Keep each source game, its transpositions and color mirrors in one partition. Count a consulted miss in regression.

For puzzles report the first move, full line, alternative defenses and conversion separately. Preserve rule state in Syzygy checks. A reusable YAML lesson includes a general condition, the best defense, a counterexample and evidence from excluded families.

<details>
<summary><strong>Evidence to retain for an audited playing and coaching study</strong></summary>

| Record | Bound to the same legal pre-move history |
|---|---|
| Native move | Run, game and ply, initial FEN and full prefix, actor, selector, completed depth, charged work and decision |
| Coaching | Pre-move Lite observation and raw UCI, provider/build/network identity, options, reached depth, nodes, score, WDL and legal PV |
| Independent oracle | Free and forced played-root searches at the same completed horizon. Keep raw centipawns or mate values when WDL saturates. |
| Completion | Actual executed move and final review when the study claims complete coaching. Record missing observations explicitly. |

Call `analyzeBot` once for the observed Native decision and retain its original report. On Native turns the executed move matches the audited choice. A Native analysis on the other actor's turn is a shadow. A later search is a separate observation.

</details>

Use expected score `E = W + D/2` in per mille for the same referee and side to move. Loss is `max(0, E(free) − E(played))`. Keep both WDL values even if the free and forced searches choose the same move. Keep completed depth, selective depth and PV length as separate fields. [Stockfish's UCI definitions](https://official-stockfish.github.io/docs/stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html)

Group first verified losses by mechanism, frequency and cumulative WDL loss. After three unsuccessful variants of the same mechanism, revisit the cause and evidence before tuning again.

## Separate correctness, diagnosis and promotion

| Disposition | Evidence |
|---|---|
| Blocked | Illegal move, rule failure, corrupt bound or invalid receipt |
| Diagnostic only | Legal candidate with a tactical quality failure. Preserve that failure beside any game result. |
| Eligible for promotion comparison | Critical controls and accepted stages preserved, independent transfer and conversion passed |
| Promote, reject or inconclusive | Judge the direct paired match against the frozen criteria and report the resource cost. |

A fresh anchor measurement describes the configured opponent. Candidate improvement requires a direct match with its frozen parent.

## Paired games and Elo

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Paired rating from the candidate perspective
    accDescr: Each start is replayed with reversed colors. The resolved point and unfinished sensitivity are calculated separately.
    A["Frozen start"] -->|plays| B["Color-reversed pair"]
    B -->|estimates| C["Resolved ΔElo"]
    B -->|bounds| D["Unfinished envelope"]
    C -->|reports| E["Reported result"]
    D -->|reports| E
```

<details>
<summary><strong>Legend — Paired rating from the candidate perspective</strong></summary>

- Keep both color legs together. Group related starts by declared family when estimating family-level sensitivity.
- The resolved estimate uses games with a result. The envelope gives unfinished games their all-loss and all-win extremes.
- Report counts, intervals and censoring with the estimate. Preserve unbounded endpoints.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [PairedElo](../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/PairedElo.java)
- [PairedEloResolvedTest](../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/PairedEloResolvedTest.java)
- [NativeHardPairedExchangeTest](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardPairedExchangeTest.java)

</details>

Use both colors from the same start. The initial full candidate–parent comparison is planned around 100 new pairs, with a smaller predeclared pilot permitted. Freeze the practical effect threshold and confirmatory stopping rule before scoring. Size any independent confirmation from the pilot uncertainty. [Fishtest statistical methods](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html)

| Measurement | What it compares |
|---|---|
| Direct candidate–parent | Two source-pinned Native variants under a declared resource policy |
| Internal profile league | Basic, Advanced and Hard under the configured `AiLeagueBenchmarkTest` roster |
| External calibration | Each measured revision against the same pinned Stockfish configuration. State executable, network, options, requested and observed work and hardware. |

### Rating completed games and capped games

| Quantity | Population | Calculation |
|---|---|---|
| Resolved point | Games with a rule-derived result | `p = (W + D/2)/(W + D + L)` |
| Unfinished sensitivity | All games in the frozen roster | `p_low = (W + D/2)/N` and `p_high = (W + D/2 + U)/N`, where `N = W + D + L + U` |
| Resolved 95% interval | Paired starts | Resample whole pairs and recompute the resolved ratio. Discard resamples with zero completed games. |
| Broader uncertainty | Paired starts or declared families | Recompute both unfinished bounds per resample. The lower 2.5% and upper 97.5% quantiles form the envelope. |

Transform any score `p` with `400 log10(p/(1-p))`. Scores of 0 and 1 map to infinite endpoints. `PairedElo.estimateResolved` needs at least two starts with one or more completed games each. An insufficient resolved sample is `NOT_MEASURED` in the paired candidate report.

Report W/D/L/U, resolved ΔElo and its 95% interval, and the unfinished sensitivity separately. If a midpoint over unfinished bounds is retained, label it as descriptive. Keep equal-node, adaptive and equal-time measurements distinct. Anchor-relative points apply to the pinned control. [Stockfish's paired match model](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html#engine-match-modeling)

## Auditable result and decision

Publish the original expected, actual and verdict rows in Extent. Bind evidence to source, run and history. Retain the study index, complete PGNs and replayable decision journal under the external `SAH_STUDY_ROOT`; keep raw referee or coaching records needed to reproduce the claim. [League receipt controls](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/league/HardLeagueAuditTest.java)

Record the parent and candidate, the single change, regression and transfer verdicts, conversion, W/D/L/U, ΔElo with uncertainty or `NOT_MEASURED`, charged work and p95. State the decision and the criterion that determined it. The release workflow owns APK qualification.
