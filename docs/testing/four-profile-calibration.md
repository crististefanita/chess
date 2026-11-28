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

The original broad Lite MultiPV 3 collection exposed an opponent-routing failure and is excluded from Web rating. A second MultiPV 1 collection retains 20 original completed games and four exact-prefix technical continuation attempts after aligning the final `bestmove` with its own observed exact PV. Two continuations finished; two collections remain incomplete with typed unavailability. Their original prefixes and run error are retained, and no finite Lite rating is qualified. Completed Native measurements remain separately bound to their original run. No Native playing algorithm was modified by the transport correction.

## Replay and evidence

Set `SAH_STUDY_ROOT` to `C:\work\sah`. The stable entry is `.studii/active-j7-offline-evaluation/README.md`; it links the current four-profile collection and older retained studies. The collection's `ratings.json`, original game ledgers and PGNs, complete per-profile puzzle ledgers, and ATF Extent are the evidence. This guide owns the method; numerical outcomes and unresolved quality goals stay in that collection's README and the project feedback.

Run the suite after collection:

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
```

Use the repository's documented external build/classpath preparation before invoking the collector. `league`, `puzzles` and `summarize` take an external output directory, the independently pinned desktop anchor executable, and the pinned Lite JS loader. Keep compiled playing classes frozen during collection. `league-resume` is only for a documented exact-prefix technical continuation. Preserve previous plans and ledgers; never overwrite a successful result.

The import tests reject changed raw bytes, foreign run IDs and rehashed foreign phases. They replay every move and result and recompute puzzle verdicts and ratings. An audit PASS confirms those observations; it does not mean all exercises were solved, that an Elo increase was measured, or that Web/APK rendering passed.

## Opponent result alignment

An interrupted Stockfish iteration can restore an earlier final root. The opponent must use the exact PV actually observed for that final `bestmove`. A deeper cohort with another leader cannot replace it. Java and Web preserve that line's original depth and work; an absent exact line remains an error. The coaching comparison retains its own completed-cohort rules. Component counterexamples cover a restored root and a bounded or missing exact root.
