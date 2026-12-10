# Experimental Hard A engine

## Roles and integration

`HardCandidateSearch` is an explicit experiment, separate from the existing public algorithm. `HardMaster` adds match history, the repertoire, policy and generic mate proof. The [selector](../../chess-core/src/main/resources/hard-runtime.yaml) remains `LEGACY`: neither the presence of A nor a passing mechanism report promotes it into play.

| File | Responsibility |
|---|---|
| [Master policy](../../chess-core/src/main/resources/hard-master.yaml) | Experimental reference, separate core and certificate allowances |
| [Next-candidate policy](../../chess-core/src/main/resources/hard-next.yaml) | Versioned settings and mechanisms, only for explicit comparisons |
| [Search](../../chess-core/src/main/java/ro/atf/chess/engine/hard/HardCandidateSearch.java) | Iterative alpha-beta, optional PVS, quiescence and result bounds |
| [Adapter](../../chess-core/src/main/java/ro/atf/chess/engine/hard/HardMaster.java) | Context, executable decision and complete calculation accounting |

The integration preserves `start(setup, openingChoice)` and `openingChoice()`, the `5|` checkpoint, history branching and the public repertoire. A shares the capture-order calculation with `TacticalAnalysis`. The A preset does not replace native evaluation or bonuses.

## Result contract

Scores use the side-to-move perspective. `EXACT`, `LOWER` and `UPPER` have different meanings: a bound is not an exact final score. Interruption keeps only the last completed iteration. If none exists, analysis has no score and the play adapter refuses to invent a move.

The A certificate is isolated in `HardMateCertificate`; `ForcedMateSearch` and its native API remain identical to origin/main. The AND/OR mate proof explores every defense and does not read puzzle solutions, memorized FENs or catalog IDs. Only `PROVED` replaces the core; an inconclusive attempt retains its reported cost and does not consume the separately declared core allowance.

The numeric TT retains reversible history, the counter, distance and horizon. A move suggestion without a score can be reused only after checking legality again. Changing evaluators invalidates scores from another scope. There is no implicit learning memory or unconditional transfer between games.

The application's automatic fivefold/75-move draws remain distinct from the experimental threefold/50-move claim policy. Extracting only a FEN can lose that information.

## Named tactical frontier

Schema 5 explicitly declares `quiet-tactics`. The historical schemas 1–4 and previous constructors keep `NONE`; they do not acquire a new frontier silently.

| YAML value | Policy | Bounded search behavior |
|---|---|---|
| `none` | `NONE` | Existing ordinary capture/check-evasion frontier |
| `forcing-pins` | `FORCING_PINS` | Mode 7: two quiet checks, one quiet queen-pin threat/reinforcement and the corresponding legal defensive replies |

`forcing-pins` requires a new A identity, v6 or later. The core/certificate allowances are unchanged; all extra frontier visits remain charged. The normal `HardMaster` adapter reads this named policy. A study may override the numeric mode explicitly, but that is diagnostic evidence, not qualification of the configured candidate.

`decideObserved` returns the action and its one actual search report. Only an unsearched `BOOK` action may omit the report. A completed action must match the exact PV root, horizon, total cost, stop reason and certificate. Incomplete evidence can be observed without a move, while the ordinary play adapter rejects it. This prevents a league from rerunning a different search merely to obtain a PV.

## Qualification of a search mechanism

Freeze the configured candidate identity, search policy and matched reference. Run the normal play adapter and retain its observed action, exact completed horizon, principal variation and full cost. Run diagnosis with an explicit override separately. Link the [material guard inputs](../../atf-tests/src/test/resources/hard-master-material-regressions.yaml) and mechanisms to the grade that owns them.

For tactical transfer, use both colors and positions from independent families. Keep a nearby counterexample where legality, an opponent's reply or a single tempo changes the verdict. The [operating procedure](../testing/native-diagnostics.md) describes the oracle and evidence. Use the paired run to qualify playing strength.

## Reproducible confirmation

The [confirmation harness](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationLeague.java) prepares fixed starts across opening families and matches both colors. The plan records the game cap and fingerprints the compiled classes, resources, runner, statistics and exclusions.

The opt-in [study phases](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationStudyTest.java) are:

1. `freeze` fixes the corpus, identities and copied exclusions before any engine game. Subsequent phases reject changed inputs.
2. `run` records each actual observed action once, including its completed `EXACT` score, PV and total core/certificate work. Book actions are declared separately; a missing playable result stays explicitly unavailable.
3. `replay` uses the frozen compiled snapshot to reconstruct legal histories, PVs, costs and every color pair before deriving W/D/L/unfinished, ΔElo, a 95% family-cluster interval and unfinished-game sensitivity bounds.

The [seven coverage components](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationCoverageTest.java) reject missing/foreign/duplicate pairs, truncated or altered ledgers, changed budgets, substituted corpus/exclusions and changed actual harness bytecode. They also verify deterministic freshness and SAN.

Publish the measured effect only after both phases pass with zero unavailable decisions. Report the family-cluster interval and unfinished-game sensitivity, especially when few independent families are sampled.

## Android compatibility of the new core

The new A classes keep the API26 collection contract: ordinary indexing instead of `getFirst/getLast`, `Collectors.toList()` instead of the newer stream terminal, and `HardCollections` for defensive factories. Lists and sets remain immutable; null elements and repeated set members are rejected. This integration does not rewrite the remote classes.

The Android references for [List](https://developer.android.com/reference/java/util/List) and [Set](https://developer.android.com/reference/java/util/Set) identify modern factories as API30+, while sequenced collections are newer still. The Java language version does not guarantee that those methods exist on a device.

`HardAndroidApiTest` scans the nine A classes' ASTs, excluding examples in comments/strings, and verifies the helper's semantics. This focused guard does not replace whole-application lint or Android sanity.

## Verification and strength

Core components compare with independent minimax, with and without cache, narrow/full windows and interruption. Other components preserve main's APIs, metadata and Basic/Advanced/Hard routes while the selector is LEGACY. All have ATF/Extent reporting and belong to component or governance suites.

Example from an already compiled external checkout, with JDK21 and the temporary directory/Maven repository configured under the study root:

```powershell
mvn -pl atf-tests test '-Dtest=HardCandidateSearchTest,HardCandidatePvsTest,HardMasterRemoteCompatibilityTest,SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit' "-Dchess.extent=$studyRoot/reports/master-components-new.html"
```

Use a fresh Extent path for each execution. Retain the portable evidence and disposition according to the [documentation lifecycle](../testing/documentation-lifecycle.md).

Results from an older checkout do not qualify this integration: the evaluator and public infrastructure may differ. Strength must be measured on the actual published source, with the same starts, reversed colors, explicit allowances and confidence intervals. Correctness components are not an Elo measurement.

[Feedback and promotion gates](../feedback/hard.md)