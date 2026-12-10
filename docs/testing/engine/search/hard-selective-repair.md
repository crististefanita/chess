# Selective Hard: corroborated continuation veto

[Open priorities](../../../feedback/hard.md) · [Original six-copy study](hard-continuation-copies.md) · [A/B and Elo contract](../../hard-ab-elo.md)

## Result and scope

```mermaid
flowchart LR
    A["Parent and challenger"] -->|compares| B
    B["Completed window"] -->|corroborates| C
    C["Independent support"] -->|publishes| D["Same-budget choice"]
```

<details>
<summary><strong>Legend — Corroborated veto</strong></summary>

- A full window must complete before it can favor the parent.
- Require a separate corroborating comparison for a veto.
- Count both proof paths within the experimental ceiling.

</details>

<details>
<summary><strong>References — code and checks</strong></summary>

- [NativeSelectedWindowTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeSelectedWindowTest.java)
- [NativeContinuationRouteTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/NativeContinuationRouteTest.java)

</details>

- **Source and allowance.** The external `veto` copy starts from the frozen playing snapshot below and caps total extra work at 3M nodes, including confirmation.
- **Frozen catalog.** The copy repairs training-056/091/096 and keeps all eight recovered keys. Across 1,238 routes frozen before the training-060 curation, first keys and complete routes are **1,222 / 1,193**, versus **1,214 / 1,188** on main and **1,222 / 1,190** on the first selective copy. All accepted first keys hold. The remaining strict route losses are the healthy alternatives in tactic-003 and training-040 and the former training-060 payoff. [Curriculum correction](../puzzles/pawn-race.md)
- **Independent controls and verdict.** The teacher checks, separate source-held-out sample and 100-pair / 200-game campaign below support this experimental policy at its declared cost. Wider veto transfer and production policy integration remain open. The source-bound campaign report and ledgers are indexed at the end of this guide.

## Cause and intervention

At a common ordinary horizon, completed full windows show repeated leader inversions. In 056 and 091 the parent wins the H5 comparison, the rejected selective root wins at H6, and the parent leads again at H7. In 096 the parent leads at H5/H6, the rejected root leads at H7, and the parent leads again at H8. These are exact results for those static horizons; exactness does not imply a tactically closed frontier.

A mandatory confirmation can lose a correct selective recovery simply because additional work is interrupted. The retained mechanism therefore keeps the last **completed** selective ranking unless:

1. A full-window comparison of parent and challenger at the next horizon completes and favors the parent.
2. A separate common-horizon forcing comparison, or an adjacent ordinary comparison, corroborates that direction.

Scores from different horizons are never averaged. Each comparison uses free legal replies. Static and forcing phases have separate caches. The forcing frontier searches legal captures/promotions and all evasions while in check; it forbids stand pat in check. Its cycle, safety or node stop is incomplete and supplies no veto. It does not claim to explore arbitrary quiet moves beyond its ordinary horizon.

The unchanged nomination has a 500k extra-node allowance. The corroborated copy declares a **3M total extra-node ceiling**, including all confirmation work. The shared H3 work retains the project's existing accounting convention and is not represented as total NPS. The original parent H6 guard, checking-parent bypass and dedicated rook path remain intact. The bypass is a retained hypothesis, not a theorem of soundness.

Before production adoption, extract the nomination and confirmation settings into an explicit policy. Govern enabled/disabled behavior, remove the unused experimental forcing switch and hidden nomination constant, and preserve main's parser safety/default-policy contracts. The external parent's duplicated YAML and wider experimental parser ceiling are study scaffolding, not an approved production interface. Keep the qualified playing behavior identical through that refactoring.

## Controlled comparisons

| Copy | Observed result | Decision |
|---|---|---|
| Original selective, 500k | +8 first keys / +2 complete routes, but three real WDL regressions | Reference for preserving recoveries. |
| Budget only, 2M | Fixes 056; still loses 091 and 096 | More computation alone is insufficient. |
| Budget only, 3M | Still loses 091/096 and drops the recovered training-036 first key; focused set 16/17 keys, 11/17 routes | Reject. The equal-ceiling control does not reproduce the corroborated mechanism's 17/17 and 13/17. |
| Mandatory next-horizon pair, 2M total | Repairs all three and passes 11 critical methods, but loses required recovered keys including tactic-073 and training-110 | Failed arm stopped early; preserve completed ledger rows without claiming a full catalog. |
| Forcing pair, 2M total | Repairs 056/091, misses 096 and loses three recovered first keys on the 17-case focus | Reject. Closing captures alone does not solve the quiet continuation. |
| Forcing plus adjacent confirmation, 2M total | Repairs the three guards but loses recovered keys, including training-026/076 | Failed arm stopped early. |
| Corroborated veto, 3M total | Keeps all eight keys, repairs the three continuations; full catalog 1,222 / 1,193; measured paired Delta Elo +204.17 | Best measured experimental playing candidate. The work increase and remaining integration/transfer gates below remain explicit. |
| Typed-bound challenger, same 3M total | Same 1,222 / 1,193 on the full catalog; all 2,219 matched contexts retain the same root, with 2.64% fewer extra nodes | Separate efficiency prototype. Focused 53-context saving is 8.28%; do not extrapolate it to general speed or inherit veto's paired Elo. [Contracts and evidence](hard-stockfish-lessons.md#first-bound-only-prototype). |

The 17-case focused comparison has 9/17 keys and 5/17 complete routes on main, 17/17 and 10/17 on original selective, and **17/17 and 13/17** on the corroborated copy. Do not report those consumed cases as independent transfer.

## Independent teacher and withheld sources

Stockfish 19 ran 18 fresh unrestricted H17/H19 phases on the three regressions, with raw UCI, exact composed history and explicitly normalized origin clocks. Each requested horizon completed. The repaired Native roots retain the teacher-confirmed wins; the old Rxc7+, Bxh2+ and Nd5 choices remain negative regression witnesses.

A separate public [Lichess puzzle batch](https://lichess.org/api) supplied 24 distinct source games after the candidate was frozen. Independent chess.js replay verified each full source PGN and solution legality. Source-game/within-batch family overlap and exact current-catalog boards were excluded before Native and teacher calls. This is a defined source-held-out sample, not a claim of exhaustive novelty across every retired archive.

All **102** H17/H19 teacher phases completed. The candidate introduced no new loss of at least 150 per-mille at both horizons. Mean H19 WDL loss was **83.44 per-mille on main** and **41.77 on both selective copies**: one corrected source position accounts for the difference. Only **one** extra confirmation activated, and its root matched original selective. This is preliminary transfer of the nomination, with too little activity to establish broad generalization of the new veto. Do not tune the engine on this sample and then keep calling it withheld.

The reused teacher driver's original completion receipt retained consumed-study boilerplate. Its raw receipt is preserved; `output/transfer-grade.json` explicitly records the corrected scope from the frozen source, actual histories, IDs and raw position commands. No phase or old verdict was relabelled as a different observation.

## Fixed paired measurement

The paired measurement covers the 3M overlay. Apply the promotion criteria to this cohort and budget.

<details>
<summary><strong>Paired measurement and uncertainty</strong></summary>

The frozen campaign completed **100 starts with both colors, 200 actual Native games**. Independent chess.js replay checked every recorded position and terminal/capped outcome with **zero audit failures**. The corroborated-veto child scored **140 wins, 18 draws, 37 losses and 5 unfinished games** against frozen main. A capped unfinished game is not a draw.

Resolved-only **Delta Elo is +204.17**, with a pair-bootstrap 95% interval of **+136.97 to +260.49**. The start pair is the sampling unit; 20,000 resamples use the declared seed. Unfinished all-loss/all-win sensitivity is **+186.25 to +209.91**, and the additional conservative bounded-pair interval is **+77.11 to +393.21**. The censored midpoint, **+197.87**, is descriptive rather than a replacement for unfinished outcomes. These intervals describe the frozen benchmark; opening-related families limit broader extrapolation. Do not add this difference to an old anchor and label the result an independently calibrated absolute Elo.

| Actual decision cost | Frozen main | Corroborated veto |
|---|---|---|
| Actual Native calls | 9,645 | 9,698 |
| Mean charged extra nodes | 95,683 | 521,245 |
| p95 charged extra nodes | 200,000 | 1,468,170 |
| Maximum charged extra nodes | 200,000 | 3,000,000 |
| Median completed depth | 5 | 6 |
| Observed search p95 | 1,714 ms | 9,217 ms |

Mean extra work is **5.45 times** the reference. This is evidence of a stronger, more expensive policy, not an equal-work algorithmic gain. The earlier equal-ceiling budget-only controls failed to reproduce its protected puzzle result, but they did not receive this match. Isolating the mechanism's playing contribution still needs its own declared A/B. Both arms exclude shared H3 under `LEGACY_EXTRA`; no exact-context replay was charged as a new search. Elapsed times include concurrent VM scheduling and interruptions, so they qualify neither serial speed, equal-time strength nor Android performance.

The source-bound `output/extent.html` retains all original failed arms alongside the successful measurement and audit; it is not an all-green promotion report. `output/paired-elo.json`, `output/league-final-audit.json`, `league/complete.json` and every PGN/Native journal remain bound to the same run. Interrupted prefixes were replayed before exact resume; no game was replaced or silently awarded a result. These rating journals lack complete Lite hints/reviews and remain excluded from learning admission.

The separate typed-bound copy was **not** the contestant. Its matched catalog choices and node saving cannot inherit this Delta Elo. Wider mechanism-active transfer and explicit production policy/default compatibility remain open before adoption. The independently corrected training-060 curriculum is separate from this playing qualification.

</details>

## Component and evidence contracts

- `NativeContinuationRouteTest` makes actual Native calls at all three retained histories; main passes, the old selective copy fails, and the new corroborated copy passes.
- `NativeSelectedWindowTest` compares full-window PVS against alpha-beta on both roots, warms the cache with fail-high and fail-low windows, reverses root order, and verifies that an empty allowance produces actual budget exhaustion. It does not freeze a bad historical evaluation as a required answer.
- `NativeMinimaxWindowTest` independently enumerates small H1-H3 trees and compares both PVS and alpha-beta against that minimax score. It checks null-window boundaries, strict parent wins versus ties and warmed-cache completion. The production leaf evaluator is shared explicitly: this establishes search arithmetic, not independent chess evaluation or playing strength. [Source-backed next-child plan](hard-stockfish-lessons.md).
- Candidate-only `CorroboratedVetoTest` rejects incomplete/tied vetoes, verifies real zero/one/ten-node interruptions and charges both completed proof frontiers. These tests accompany the external candidate until integration.
- `StudyFenContractTest` preserves standard-FEN double-push targets even when en passant is unavailable or pinned. The independent league runner initially compared a legal-EP-normalized chess.js FEN with standard FEN. The reproduced mismatch and failed attempt are retained; history-derived standard FEN now validates all six fields rather than ignoring en-passant differences.
- Existing source, history, clock, raw teacher, report and false-golden-answer guards remain in force. Failed child components and stopped catalog attempts stay visibly failed/incomplete in Extent.

Evidence root: `SAH_STUDY_ROOT`; collection `.studii/selective-repair/`. Its README indexes frozen recipes, original ATF component reports, raw teacher phases, Native ledgers, preflight failures, paired campaign and outcome bindings. Concurrent elapsed times are diagnostic; no general serial speed improvement, Android qualification, APK or release is claimed here.

The playing snapshots originate at `45b1196`. Live sync through `008b7a9` changes only `MatchEvaluation` and `PuzzleChromeLayout` in the core source tree; Native playing classes and policy resources used by the comparison remain unchanged. Recheck that boundary before any later integration; do not silently relabel a different Native baseline.
