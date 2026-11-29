# Four playing profiles: calibration and puzzle replay

[Testing strategy](README.md) · [Previous Native baseline](current-profile-calibration.md) · [Open priorities](../feedback/hard.md)

## What is measured

The product choices are **Basic**, **Advanced**, **Hard** and **Stockfish Lite**. The first three use the Native Java opponent. Stockfish Lite uses the shared Hard repertoire followed by the pinned Lite WASM engine at 200,000 requested nodes, one thread, 32 MiB hash and MultiPV 1. Its identity is `STOCKFISH_LITE`; saved checkpoints retain this engine independently of the historical `HARD` difficulty field. Calculated coaching keeps its separate MultiPV 3 policy.

The offline collector is [FourProfileMeasurement](../../atf-tests/src/test/java/ro/atf/chess/FourProfileMeasurement.java). The [calibration suite](../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) combines rating mathematics, negative receipt controls, catalog contracts and original Node assertions imported into ATF Extent. It does not run Android or browser rendering.

## Frozen diagnostic design

- Twelve existing opening families, one pair with reversed colors per family and profile: 96 games in the qualified roster. These families have been studied previously and are not independent transfer.
- Native profiles face desktop Stockfish 19 configured at UCI_Elo 1500; Lite faces UCI_Elo 2600. Both anchors request 6,000 nodes, one thread and 16 MiB hash. Different anchors and a bounded engine configuration preclude a human/FIDE interpretation or a direct candidate Delta Elo claim.
- Games still active at 220 total plies remain unfinished. Every original decision, UCI exchange, checkpoint and PGN is retained before fitting. A technical continuation retains its exact prefix, settings and disclosed new anchor session; it never selects a more favorable restart.
- The performance point uses resolved games only. Report the family-block bootstrap envelope and the all-loss/all-win unfinished sensitivity. Zero losses or zero wins can produce infinite estimates. A saturated small sample does not justify inventing a finite rating.
- Every public puzzle is attempted without passing its ID, key or objective into the opponent. Only after the decision is captured is it checked against the catalog. Record the first accepted move and completion of the whole authored route separately. Stop at the first unaccepted stage; do not silently inject a reference move and claim complete solving.
- Ordinary puzzle solving is not all-free-defense proof. A strong alternative to an authored material key can be marked unaccepted; independent oracle classification is required before calling it a chess error.

The original broad Lite MultiPV 3 collection exposed an opponent-routing failure and is excluded from Web rating. A second MultiPV 1 collection retains 20 original completed games and four exact-prefix technical continuation attempts. Two continuations finished; two collections remain incomplete with typed unavailability. Their original prefixes and run error remain unchanged. The [opponent decision repair and separate calibration](lite-opponent.md) handle the reproduced missing-exact-PV cases; those new observations do not overwrite or complete the old run. No Native playing algorithm was modified.

## Replay and evidence

Set `SAH_STUDY_ROOT` to `C:\work\sah`. The stable entry is `.studii/active-j7-offline-evaluation/README.md`; it links the current four-profile collection and older retained studies. The collection's `ratings.json`, original game ledgers and PGNs, complete per-profile puzzle ledgers, and ATF Extent are the evidence. This guide owns the method; numerical outcomes and unresolved quality goals stay in that collection's README and the project feedback.

Run the suite after collection:

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
```

Use the repository's documented external build/classpath preparation before invoking the collector. `league`, `puzzles` and `summarize` take an external output directory, the independently pinned desktop anchor executable, and the pinned Lite JS loader. Keep compiled playing classes frozen during collection. `league-resume` is only for a documented exact-prefix technical continuation. Preserve previous plans and ledgers; never overwrite a successful result.

The import tests reject changed raw bytes, foreign run IDs and rehashed foreign phases. They replay every move and result and recompute puzzle verdicts and ratings. An audit PASS confirms those observations; it does not mean all exercises were solved, that an Elo increase was measured, or that Web/APK rendering passed.

The current refresh is retained separately under `C:\work\sah\.studii\capture-profile\measurement`, linked by the active evaluation index. Its frozen collector preserves the ordinary product players and all 1,238 authored exercises per profile. The predeclared roster is 96 games, twelve color pairs per profile, on the previously consumed families. Native profiles retain the 1500/6k anchor; Lite uses the previously selected 3190/4M anchor to avoid the old saturated comparison. These are separate relative configurations, not a common human Elo scale or candidate gain. Retain the collector adaptation, source/class identities, original outcomes, unresolved-game sensitivity and structural-family interval alongside the results. Never merge the fresh cohort with an earlier estimate.

The completed refresh exposes a saturated Basic sample and substantial Lite censoring. An all-loss or all-win maximum-likelihood estimate is not a finite rating, and a degenerate bootstrap must not be presented as a reliable confidence interval. Keep the original mathematical output for replay while reporting the estimate as unavailable. Future cohorts need a disjoint pilot with anchor and censoring eligibility fixed before final outcomes. A finite point from a small resolved subset remains diagnostic; neither the cap nor an unfinished outcome may be relabeled after seeing the score.

## Separate anchor refresh

[AnchorCalibration](../../atf-tests/src/test/java/ro/atf/chess/AnchorCalibration.java) collects Basic and Lite without changing either player. Its test-only [YAML policy](../../atf-tests/src/test/resources/anchor-refresh.yaml) counts every pilot, fallback and final attempt against the same ceiling of 100 games. The two pilot branches are structurally excluded from the final cohort. Anchor selection sees only pilot outcomes: require at least 75% resolved games and a resolved score from 20% to 80%. Draws are useful pilot information; an all-draw pilot does not imply that a larger final cohort has zero uncertainty. A declared fallback is tried once; an ineligible pilot cannot silently supply a final anchor.

The final roster has twelve Basic and twenty-six Lite color pairs, sampled deterministically from the authored opening catalog. Related labels are grouped by their first two actual plies; they are not independent families. The 400-ply cap is fixed before collection and never converted to a draw. A smaller requested anchor budget changes the measurement conditions, not the player's strength or certified human Elo. Retain reported UCI nodes as well, since the engine may exceed a request while finishing an iteration. Final data does not participate in choosing the anchor, and is never pooled with the pilot or older differently configured cohorts.

Run [AnchorCalibrationSuite](../../atf-tests/src/test/java/ro/atf/chess/suites/AnchorCalibrationSuite.java) with `-Dchess.anchorRefresh=<external-games-directory>` and an external `chess.extent` path. It replays the full original decision history, binds the selected anchor and opening to the frozen plan, rejects foreign phases, changed bytes and invented counts, and recalculates selection, rating and censoring. Extent embeds outcomes, full final PGNs and calculation inputs. Raw per-move UCI/native ledgers remain separate because they support machine replay and exceed a concise human report. An integrity PASS is separate from finite, sufficiently resolved statistical evidence. New results live under `SAH_STUDY_ROOT/.studii/anchor-refresh`, alongside the protocol and source/class identities.

The collector checks the actual JS/WASM bytes and license assets against the product manifest before starting a new run; a provider label alone is insufficient. Component negatives substitute the loader and WASM independently. Prepare the verified classpath and dependencies as described above, then use a fresh external directory:

```powershell
java -cp $classpath ro.atf.chess.AnchorCalibration $evidence $anchor $lite
mvn -o -B -ntp -pl atf-tests test '-Dtest=AnchorCalibrationSuite' `
  "-Dchess.anchorRefresh=$evidence" "-Dchess.extent=$report" `
  "-DargLine=-Djava.io.tmpdir=$scratch"
```

Keep `$scratch` beneath `SAH_STUDY_ROOT`. These are calibration PGNs, not automatically admitted learning games: maximum coaching after every ply and full Game Review have their own admission contract. [Stockfish's rating interpretation](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish) explains why an anchor label does not certify human Elo under arbitrary budgets.

The optional fourth collector argument imports a sealed pilot instead of replaying it. This requires an explicit rule amendment before **any** final game, the original source/run identity, a complete file digest manifest and all attempted receipts. Original capped and operationally interrupted diagnostics still count against 100. The selected settings use only the initial pilot, not unused fallback outcomes. Imported attempts and new final games retain separate run IDs and recomputed accounting. The final audit still rejects a zero-width bootstrap or an early final stop; allowing pilot draws does not weaken either rule.

During a frozen measurement, reuse already verified dependencies with a module-only build. The root bootstrap reinstalls private ATF JARs; on Windows it can collide with readers in another measurement JVM. Do not stop unrelated measurements or bypass missing dependencies. A fresh dependency setup must finish first or use a populated isolated repository; the build-reader improvement remains an open infrastructure item.

### Measured separate cohort

With the unchanged 0.18.0 playing core, the separate refresh retains 20 original pilot/diagnostic attempts and 76 final games: **96 attempts total**, including one explicitly stopped unused diagnostic. The rule correction allowing pilot draws was recorded before any final game; all original receipts remain sealed. Basic faces Stockfish 19 at nominal 1320/1,024 requested nodes and finishes 3 wins, 1 draw, 20 losses: relative point **1,013**, family-cluster 95% interval **723–1,218**. Lite faces nominal 3190/250,000 requested nodes and finishes 20 wins, 24 draws, 5 losses, 3 unfinished: point **3,300**, interval **3,221–3,411**, unfinished sensitivity **3,272–3,315**.

Lite censoring falls from 13/24 to 3/52; its descriptive interval width falls from 818 to 190 points. These are different anchor/cap conditions, not a measured engine gain or a shared human scale; app references remain unchanged. Both final intervals are finite and pass the declared resolved-fraction rule. The collection under `SAH_STUDY_ROOT/.studii/anchor-refresh` owns the complete PGNs, 16,335 played plies, 15,663 original decision records, independent chess.js replay, ATF Extent and publication identities. This closes the saturation/censoring measurement gap; it does not close Native playing-quality priorities.

## Opponent result contract

An interrupted Stockfish iteration can restore an earlier root or finish with a bound-only root. Opponent turns use the actual legal UCI `bestmove`, bound to full history and provider, as an unscored `ENGINE_BESTMOVE`. They never borrow another root's score or invent a completed depth. Hints and Game Review retain strict exact-observation rules and reject this unscored payload. The Catalan/Petroff fixtures and compiled Web runtime cover both former stops. [Contract and replay](lite-opponent.md)
