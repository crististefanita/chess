# Four playing profiles: calibration and puzzle replay

Historical record retained from the published guide. For the maintained behavior and method, see [the guide](../../../docs/testing/engine/calibration/four-profile-calibration.md).

[Testing strategy](../../../docs/testing/README.md) · [Previous Native baseline](native-baseline.md) · [Open priorities](../../../docs/feedback/hard.md)

## What is measured

```mermaid
flowchart LR
    A["Four player profiles"] -->|uses| B
    B["Frozen starts"] -->|faces| C
    C["Own Stockfish anchor"] -->|audits| D["Replay and verdict"]
```

<details>
<summary><strong>Legend — Four-profile comparison</strong></summary>

- The configured anchors for Native and Lite differ.
- Offline replay binds decisions to the original source and start.
- A saturated sample has no finite estimate.

</details>

<details>
<summary><strong>References — code and checks</strong></summary>

- [FourProfileMeasurement](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java)
- [FourProfileEvidenceTest](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileEvidenceTest.java)
- [FourProfileQualityGoalsTest](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileQualityGoalsTest.java)

</details>

The product choices are **Basic**, **Advanced**, **Hard** and **Stockfish Lite**. The first three use the Native Java opponent. Stockfish Lite uses the shared Hard repertoire followed by the pinned Lite WASM engine at 200,000 requested nodes, one thread, 32 MiB hash and MultiPV 1. Its identity is `STOCKFISH_LITE`; saved checkpoints retain this engine independently of the historical `HARD` difficulty field. Calculated coaching keeps its separate MultiPV 3 policy.

The offline collector is [FourProfileMeasurement](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java). The [calibration suite](../../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) combines rating mathematics, negative receipt controls, catalog contracts and original Node assertions imported into ATF Extent. It does not run Android or browser rendering.

## Frozen diagnostic design

- Twelve existing opening families, one pair with reversed colors per family and profile: 96 games in the qualified roster. These families have been studied previously and are not independent transfer.
- Native profiles face desktop Stockfish 19 configured at UCI_Elo 1500; Lite faces UCI_Elo 2600. Both anchors request 6,000 nodes, one thread and 16 MiB hash. Different anchors and a bounded engine configuration preclude a human/FIDE interpretation or a direct candidate Delta Elo claim.
- Games still active at 220 total plies remain unfinished. Every original decision, UCI exchange, checkpoint and PGN is retained before fitting. A technical continuation retains its exact prefix, settings and disclosed new anchor session; it never selects a more favorable restart.
- The performance point uses resolved games only. Report the family-block bootstrap envelope and the all-loss/all-win unfinished sensitivity. Zero losses or zero wins can produce infinite estimates. A saturated small sample does not justify inventing a finite rating.
- Every public puzzle is attempted without passing its ID, key or objective into the opponent. Only after the decision is captured is it checked against the catalog. Record the first accepted move and completion of the whole authored route separately. Stop at the first unaccepted stage; do not silently inject a reference move and claim complete solving.
- Ordinary puzzle solving is not all-free-defense proof. A strong alternative to an authored material key can be marked unaccepted; independent oracle classification is required before calling it a chess error.

The original broad Lite MultiPV 3 collection exposed an opponent-routing failure and is excluded from Web rating. A second MultiPV 1 collection retains 20 original completed games and four exact-prefix technical continuation attempts. Two continuations finished; two collections remain incomplete with typed unavailability. Their original prefixes and run error remain unchanged. The [opponent decision repair and separate calibration](lite-opponent.md) handle the reproduced missing-exact-PV cases; those new observations do not overwrite or complete the old run. No Native playing algorithm was modified.

## Replay and evidence

Set `SAH_STUDY_ROOT` to the external study directory. Follow the [archive admission contract](../../../docs/testing/engine/puzzles/learning-archive.md) to locate the source-qualified collection through its external README. The collection's `ratings.json`, original game ledgers and PGNs, complete per-profile puzzle ledgers, and ATF Extent are the evidence. This guide owns the method; numerical outcomes and unresolved quality goals stay in that collection's README and the project feedback.

Run the suite after collection:

<details>
<summary><strong>Run the four-profile calibration</strong></summary>

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
```

</details>

Use the repository's documented external build/classpath preparation before invoking the collector. `league`, `puzzles` and `summarize` take an external output directory, the independently pinned desktop anchor executable, and the pinned Lite JS loader. Keep compiled playing classes frozen during collection. `league-resume` is only for a documented exact-prefix technical continuation. Preserve previous plans and ledgers; never overwrite a successful result.

The import tests reject changed raw bytes, foreign run IDs and rehashed foreign phases. They replay every move and result and recompute puzzle verdicts and ratings. An audit PASS confirms those observations; it does not mean all exercises were solved, that an Elo increase was measured, or that Web/APK rendering passed.

The **historical 0.18.0 refresh** is retained separately under `SAH_STUDY_ROOT/.studii/capture-profile/measurement`, linked by the evaluation index. That cohort used its then-frozen 1500/6k Native and 3190/4M Lite anchors. It is not the current 0.18.1 measurement and must not be merged with later evidence.

### Current 0.18.1 source run

The 0.18.1 cohort is a pinned reference selected by the source commit below. Replay its original receipts to recover the observed values. When the playing sources change, freeze a new cohort before using those values as current performance.

<details>
<summary><strong>Pinned cohort and follow-up checks</strong></summary>

The source-qualified refresh from 2026-12-01 uses published `main` commit `17c402eed06f59a5c120376dbbd4b02c20092790`. Its complete raw receipts, per-profile puzzle ledgers, file identities and reports are in `SAH_STUDY_ROOT/.studii/four-profile-source-run-20261201/README.md`, outside the source checkout. The roster is 96 games: 12 previously consumed opening families, each played with reversed colors for all four profiles. Native players face Stockfish 19 at nominal UCI_Elo 1500/6,000 nodes; Stockfish Lite faces the same executable at nominal 2600/6,000 nodes while using the pinned Lite WASM player at 200,000 requested nodes. These are separate anchor configurations, not a common human Elo scale.

| Profile | Resolved W/D/L | Unfinished | Anchor-relative point | 95% family interval |
|---|---:|---:|---:|---:|
| Basic | 1 / 0 / 22 | 1 | 963 | −∞…1,268 |
| Advanced | 8 / 0 / 14 | 2 | 1,403 | 1,220…1,589 |
| Hard | 9 / 1 / 7 | 7 | 1,541 | 1,268…1,780 |
| Stockfish Lite | 24 / 0 / 0 | 0 | saturated | no finite estimate |

The 24/24 Lite wins show that its selected anchor is too weak to produce a finite estimate. Do not report infinity as a meaningful rating or compare it directly with Native Hard. Hard's point estimate is close to the prior 1,553 reference; its broad interval and 7/24 unfinished games do not establish an increase. Treat all four points as diagnostic only.

The same commit attempted the full 1,238-item authored catalog per profile. First-move acceptance and full canonical-route completion are distinct measures:

| Profile | First move accepted | Full route completed |
|---|---:|---:|
| Basic | 853 / 1,238 | 772 / 1,238 |
| Advanced | 1,114 / 1,238 | 1,066 / 1,238 |
| Hard | 1,214 / 1,238 | 1,187 / 1,238 |
| Stockfish Lite | 1,236 / 1,238 | 1,221 / 1,238 |

Puzzle attempts use the ordinary player decision before reading the authored key, then follow only the catalog's canonical defense and stop at the first missed stage. They do not prove best play against every legal defense. Hard missed the first authored move in 24 cases (5 tactics, 19 training); Lite found the catalog move in 23 of those 24. This is a frozen diagnostic cohort for transferable pattern work, not permission to add ID-to-move lookup rules.

A follow-up audited all **17 Lite catalog-route divergences** from that run against Stockfish 19 using each receipt's exact FEN and move prefix (depth 14, MultiPV 4, one thread, Hash 128 MiB). The authored move appeared in the engine's top three for 16/17. At depth 18, Stockfish ranks `tactic-056`'s authored move first (+524 cp, WDL 1000/0/0); it scores `training-007`'s authored defense as winning (+269 cp, WDL 1000/0/0) but ranks it sixth behind a stronger move. Neither result proves that any puzzle is unsolvable. No catalog entry was removed, and the original **1,221/1,238** figure remains the canonical-route score from the frozen source run. The updated component contract accepts a root alternative only when its immediate net material gain reaches the authored positive target and the target survives every legal reply; it preserves the authored intermediate line otherwise. The targeted result and raw UCI are retained at `SAH_STUDY_ROOT/.studii/puzzle-oracle-feedback-20261201/README.md`. A fresh profile puzzle run is required before reporting new acceptance counts.

The [`FourProfileCalibrationSuite`](../../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) passed 69 checks, with 0 failures/errors and 2 optional native checks skipped. It replayed all 96 match histories and recomputed every puzzle verdict/rating. The separate current-main regression collection is `SAH_STUDY_ROOT/.studii/four-profile-source-run-20261201/reports/current-main-regressions.html`; its historical run recorded seven open quality assertions across King's Indian, Scotch, Ruy Lopez comparison and Review navigation, while its 18 documentation-governance assertions passed. The Review inset assertion is closed by the shared header insets and focused `NavigationGovernanceTest`; the full historical matrix has not been rerun. The default `ChessJvmSuite` now runs component and governance checks only; externally backed benchmark probes are explicitly gated and belong to `ChessBenchmarkSuite`. After updating the live feedback and strategy, a final 23-check documentation/RAG run also passed; its Extent is `SAH_STUDY_ROOT/.studii/four-profile-source-run-20261201/reports/final-documentation-governance.html`. The broad default JVM suite was stopped during the long UI-promotion gate and is **not** a full-suite PASS. The checked-in test report should always name this distinction.

The historical 0.18.0 refresh exposed a saturated Basic sample and substantial Lite censoring. An all-loss or all-win maximum-likelihood estimate is not a finite rating, and a degenerate bootstrap must not be presented as a reliable confidence interval. Keep the original mathematical output for replay while reporting the estimate as unavailable. Future cohorts need a disjoint pilot with anchor and censoring eligibility fixed before final outcomes. A finite point from a small resolved subset remains diagnostic; neither the cap nor an unfinished outcome may be relabeled after seeing the score.

</details>

## Separate anchor refresh

[AnchorCalibration](../../../atf-tests/src/test/java/ro/atf/chess/calibration/anchor/AnchorCalibration.java) collects Basic and Lite without changing either player. Its test-only [YAML policy](../../../atf-tests/src/test/resources/anchor-refresh.yaml) counts every pilot, fallback and final attempt against the same ceiling of 100 games. The two pilot branches are structurally excluded from the final cohort. Anchor selection sees only pilot outcomes: require at least 75% resolved games and a resolved score from 20% to 80%. Draws are useful pilot information; an all-draw pilot does not imply that a larger final cohort has zero uncertainty. A declared fallback is tried once; an ineligible pilot cannot silently supply a final anchor.

The final roster has twelve Basic and twenty-six Lite color pairs, sampled deterministically from the authored opening catalog. Related labels are grouped by their first two actual plies; they are not independent families. The 400-ply cap is fixed before collection and never converted to a draw. A smaller requested anchor budget changes the measurement conditions, not the player's strength or certified human Elo. Retain reported UCI nodes as well, since the engine may exceed a request while finishing an iteration. Final data does not participate in choosing the anchor, and is never pooled with the pilot or older differently configured cohorts.

Run [AnchorCalibrationSuite](../../../atf-tests/src/test/java/ro/atf/chess/suites/AnchorCalibrationSuite.java) with `-Dchess.anchorRefresh=<external-games-directory>` and an external `chess.extent` path. It replays the full original decision history, binds the selected anchor and opening to the frozen plan, rejects foreign phases, changed bytes and invented counts, and recalculates selection, rating and censoring. Extent embeds outcomes, full final PGNs and calculation inputs. Raw per-move UCI/native ledgers remain separate because they support machine replay and exceed a concise human report. An integrity PASS is separate from finite, sufficiently resolved statistical evidence. New results live under `SAH_STUDY_ROOT/.studii/anchor-refresh`, alongside the protocol and source/class identities.

The collector checks the actual JS/WASM bytes and license assets against the product manifest before starting a new run; a provider label alone is insufficient. Component negatives substitute the loader and WASM independently. Prepare the verified classpath and dependencies as described above, then use a fresh external directory:

<details>
<summary><strong>Refresh the independent anchor</strong></summary>

```powershell
java -cp $classpath ro.atf.chess.calibration.anchor.AnchorCalibration $evidence $anchor $lite
mvn -o -B -ntp -pl atf-tests test '-Dtest=AnchorCalibrationSuite' `
  "-Dchess.anchorRefresh=$evidence" "-Dchess.extent=$report" `
  "-DargLine=-Djava.io.tmpdir=$scratch"
```

</details>

Keep `$scratch` beneath `SAH_STUDY_ROOT`. These are calibration PGNs, not automatically admitted learning games: maximum coaching after every ply and full Game Review have their own admission contract. [Stockfish's rating interpretation](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish) explains why an anchor label does not certify human Elo under arbitrary budgets.

The optional fourth collector argument imports a sealed pilot instead of replaying it. This requires an explicit rule amendment before **any** final game, the original source/run identity, a complete file digest manifest and all attempted receipts. Original capped and operationally interrupted diagnostics still count against 100. The selected settings use only the initial pilot, not unused fallback outcomes. Imported attempts and new final games retain separate run IDs and recomputed accounting. The final audit still rejects a zero-width bootstrap or an early final stop; allowing pilot draws does not weaken either rule.

During a frozen measurement, reuse already verified dependencies with a module-only build. The root bootstrap reinstalls private ATF JARs; on Windows it can collide with readers in another measurement JVM. Do not stop unrelated measurements or bypass missing dependencies. A fresh dependency setup must finish first or use a populated isolated repository; the build-reader improvement remains an open infrastructure item.

### Measured separate cohort

With the unchanged 0.18.0 playing core, the separate refresh retains 20 original pilot/diagnostic attempts and 76 final games: **96 attempts total**, including one explicitly stopped unused diagnostic. The rule correction allowing pilot draws was recorded before any final game; all original receipts remain sealed. Basic faces Stockfish 19 at nominal 1320/1,024 requested nodes and finishes 3 wins, 1 draw, 20 losses: relative point **1,013**, family-cluster 95% interval **723–1,218**. Lite faces nominal 3190/250,000 requested nodes and finishes 20 wins, 24 draws, 5 losses, 3 unfinished: point **3,300**, interval **3,221–3,411**, unfinished sensitivity **3,272–3,315**.

Lite censoring falls from 13/24 to 3/52; its descriptive interval width falls from 818 to 190 points. These are different anchor/cap conditions, not a measured engine gain or a shared human scale; app references remain unchanged. Both final intervals are finite and pass the declared resolved-fraction rule. The collection under `SAH_STUDY_ROOT/.studii/anchor-refresh` owns the complete PGNs, 16,335 played plies, 15,663 original decision records, independent chess.js replay, ATF Extent and publication identities. This closes the saturation/censoring measurement gap; it does not close Native playing-quality priorities.

## Opponent result contract

An interrupted Stockfish iteration can restore an earlier root or finish with a bound-only root. Opponent turns use the actual legal UCI `bestmove`, bound to full history and provider, as an unscored `ENGINE_BESTMOVE`. They never borrow another root's score or invent a completed depth. Hints and Game Review retain strict exact-observation rules and reject this unscored payload. The Catalan/Petroff fixtures and compiled Web runtime cover both former stops. [Contract and replay](lite-opponent.md)
