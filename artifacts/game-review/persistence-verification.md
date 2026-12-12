# Saved games and Game Review persistence

## Overview

The focused JVM and Web checks passed in both editions. They cover keeping a game, opening it again and continuing a review from its last saved selection or completed comparison.

| Scope | Verified behavior |
|---|---|
| Save and reopen | The selected game and moves return from storage. A failed write keeps the previous saved state. A missing or damaged archive index can be recovered. |
| Restore the report view | A compatible bookmark restores the selected move, line and step. Missing or unavailable selections use the defined fallback. |
| Resume the calculation | Only missing comparisons are requested. Completed work can build the report directly. Stale writers and refused writes preserve the last accepted journal. |

Executed 12 December 2026 on the source revisions below. The publication changes the guides and this evidence.

| Edition | Source | JVM | Web |
|---|---|---:|---:|
| English | `66c485a182c1ceeacd539a32592ce469b387d2b1` | 62 passed | 18 passed |
| Romanian | `13111ce2ef8a8cf707cdb2c148948f5e9376cdd8` | 62 passed | 18 passed |

The archive contains the Surefire case results, the Web TAP output and execution metadata for each edition. The transport omits Java runtime properties and shortens workstation paths. Test results are preserved, and the manifest binds those copies to the original files by SHA-256.

The JVM suites use controlled storage and engine inputs. The Web cases run in Node with test fixtures. Installed-device verification and signed APK acceptance have their own procedure.

[Published receipts](persistence-receipts.zip) · [Test execution](../../docs/testing/execution/README.md#overview) · [Signed Android acceptance](../../docs/testing/android/apk-review.md#android-game-review-qualification)

**SHA-256** `cef1ad0a64131abc4d16ef26badec7a493bd52bfe713cf7a9d8ac4ab9c931aeb`
