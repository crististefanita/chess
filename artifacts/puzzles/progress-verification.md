# Puzzle hints and progress recovery

## Overview

The focused checks cover what each hint reveals, what returns after reopening a puzzle, and when progress and points are written.

| Check | Observed behavior |
|---|---|
| Hints and explanation | The piece hint, move hint and replay are available in order. Legal destinations and promotion choices are preserved, and hints wait while the opponent is replying. |
| Resume after interruption | The chapter restores the puzzle by ID. An outstanding scripted defense resumes once. A solved puzzle restores the played finish when the saved finish can be used. |
| Progress and points | A solution earns points once. A refused write preserves the previous state. Returning after a catalog change keeps solved IDs and the chapter’s saved selection. |

Executed 12 December 2026 on the source revisions below. The publication updates the guides and attaches these receipts.

| Edition | Source | JVM | Web fixtures |
|---|---|---:|---:|
| English | `6e07ccde2fca032d1835c701984a8d6ef5d1faa1` | 36 passed | 15 passed |
| Romanian | `f1fd8fdc27e5ca3e675cad4c61be3274734dad3e` | 36 passed | 15 passed |

The freshly built TeaVM worker passed five additional cases. Its coverage includes a saved defense, an older Web save, a sample solve in each of the six chapters and independent chapter positions. The executable and test inputs are shared by both source revisions, so this check used one build.

The ZIP contains per-edition Surefire and TAP results, the compiled worker’s TAP results and execution metadata. Public copies shorten workstation paths and omit Java runtime properties. The manifest includes the original and public file hashes and the worker engine’s SHA-256.

These runs observe the JVM components, controlled Web fixtures and the compiled Web engine. Installed Android and browser rendering use the platform probes documented separately.

[Receipt archive](progress-receipts.zip) · [Puzzle verification](../../docs/testing/engine/puzzles/verification.md#puzzle-progress) · [Test execution](../../docs/testing/execution/README.md#overview)

**SHA-256** `90e36f792490a30008fa178fd003fe117338fd295fc624d4ac5336f9d841bd6c`

## Historical Android observations

The original guide records an install-over from APK 0.9.0 to 0.10.0 on API 28. Each observation applies to that installation and catalog. [Original upgrade notes](https://github.com/crististefanita/chess/blob/bf9eb9067d2aeb36640845c4e59920d4057df634/docs/testing/android/progress-upgrade.md#historical-upgrade-notes)

| Check | Observation in the original guide |
| --- | --- |
| Puzzle ID and catalog rank | `mate-008` reopened at `23/500` with two solves and 20 points. It was third in the old catalog. |
| Progress and pending defense | The saved profile retained 105 solved IDs, 1,072 points, a three-solve streak, the assisted attempt and the final move. The pending defense played on opening Mate in 3 and **Next** stayed locked until mate. |
| Completed chapter | Mate in 1 opened at `500/500` with `102/500` solved. **Next** was disabled and **Previous** opened `499/500`. |

[Current signed upgrade protocol](../../docs/testing/android/progress-upgrade.md#signed-upgrade-probe)
