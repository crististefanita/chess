# Feedback · Chess Lab

## Overview

This backlog keeps unmet criteria. Native Hard strength is the first development priority; [Hard priorities](hard.md) own its ordered steps. [RAG and documentation rules](../testing/documentation-lifecycle.md) keep navigation separate from qualification.

The [board guide](../board/README.md) owns product behavior. [Stockfish Lite](stockfish-web.md) owns calculated coaching and [platform parity](web-parity.md) owns rendered/lifecycle acceptance. Historical Native hint failures do not become Stockfish failures after changing the teacher. Use the [opening flow evidence](../board/openings.md#opening-flow-evidence) to diagnose lesson hints and replay at JVM level.

Find outstanding browser captures and platform acceptance under [Web evidence](web-parity.md#web-transport-and-evidence).

## Product verification priorities

The score out of 100 ranks the criteria by their impact on acceptance. The owning tests and evidence decide closure.

| Priority | Area | Observation | Closure Criterion |
|---|---|---|---|
| P2 | Progress · Android upgrade · **88/100** | A signed-upgrade progress probe remains outstanding. | Preserve IDs, solutions and points across upgrade and restart. |
| P2 | Puzzles · TalkBack focus in options · **82/100** | Option-focus speech evidence is still incomplete. | Capture the menu focus path in both languages; components alone do not close speech acceptance. |
| P2 | Android · predictive Back gesture · **80/100** | Cancellation and resumption still need a compatible emulator. | Verify both paths on API 33+ with original lifecycle evidence. |
| P2 | Puzzle calibration · refreshed contract counts · **78/100** | Historical four-profile puzzle counts use the canonical-route contract. The 17 audited Lite divergences did not prove any puzzle invalid, and material acceptance now admits safe noncanonical finishes. | Freeze a new complete catalog run after the payoff-aware contract, report first move/full route by chapter and profile, and compare with the immutable 0.18.1 source receipts. Replace an entry only if exact-history analysis proves its objective invalid; preserve difficulty band, provenance and regression coverage. |
| P2 | Puzzle calibration · **72/100** | Imported difficulty bands overlap. | Compare attempts and time on a separately frozen shuffled set. |

## Delivery verification

| Priority | Area | Observation | Closure Criterion |
|---|---|---|---|
| P1 | CI · hosted run · **94/100** | The [workflow](../../.github/workflows/chess-components.yml) defines two jobs with separate evidence. The first run on the integration branches still needs review. | Retain both successful jobs, the tested SHA, Extent and Surefire XML for each edition. |
| P2 | Android · current API 28 run · **87/100** | The signed 0.18.3 dossier contains the Game Review proof. Current verification requires ADB access to the reserved device. | Run [Game Review on the qualified APK](../testing/android/apk-review.md) and retain the receipt, APK digest and restart observation. |

## Diagnostic ownership

[Transferable lessons](hard-learning.md) remain open. The [Native diagnostic reference](../testing/native-diagnostics.md) retains source-bound cases without competing as a second backlog. Current criteria remain in their owners; completed repairs are explained by the technical contract and their original evidence.

Use the [test-change protocol](../testing/README.md#test-changes-against-a-git-baseline) before changing an existing test contract. A failed component, a partial receipt or a better puzzle count cannot close a playing-strength or platform criterion.
