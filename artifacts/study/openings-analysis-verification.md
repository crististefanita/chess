# Opening lessons and analysis board verification

## Overview

These checks follow an opening lesson from the catalog and a line preview from the Analysis board.

| Check | Observed behavior |
|---|---|
| Choose a lesson and a color | The same catalog works in both languages and for both sides. A legal move outside the lesson leaves the step in place. The hint and scripted reply follow the taught line. |
| Review played moves | Browsing history pauses a pending reply. **Back** preserves the current lesson step. **Play from here** starts practice from the selected position. |
| Preview a line and return | Replay has its own cursor. Closing it restores the original position, history selection and study line. A manually played alternative changes the study and preserves its source. |

Executed 12 December 2026 on the source revisions below.

| Edition | Source | JVM | Web fixtures |
|---|---|---:|---:|
| English | `86f1971851b18b32a646acab45d576b013c65711` | 39 passed | 47 passed |
| Romanian | `d35e0e877b9d16510c96c75d0ea1877d9f208ac4` | 39 passed | 47 passed |

Three probes passed on a fresh TeaVM build. They cover Opening lessons, the standalone Analysis board and analysis opened from an existing position. Both editions share the executable and test inputs, so one build served these three probes. The six changed diagrams rendered at a mobile width of 360 CSS pixels.

The ZIP contains per-edition Surefire and TAP results, the compiled worker’s output, the diagram rendering receipt and a manifest. The public copies omit Java runtime properties and shorten workstation paths. The manifest records file hashes and the compiled engine’s SHA-256.

[Receipt archive](openings-analysis-receipts.zip) · [Choose a lesson](../../docs/board/openings.md#choose-a-lesson) · [Follow a line and return](../../docs/board/README.md#follow-a-line-and-return)

**SHA-256** `9e074b62d637226efab6c655a26d2b6021b299486da11dd9df4fa313c74545da`
