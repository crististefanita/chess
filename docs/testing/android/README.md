# Android verification

## Overview

Start with the behavior that changed. Use JVM components for portable rules or adapter logic. Collect fresh Android evidence when packaging, rendering, accessibility or a real process transition is part of the contract.

| To verify | Start with | Evidence to keep |
|---|---|---|
| App packaging and API compatibility | [Android build](../../../android/app/README.md#build-and-verification) | APK identity and Gradle build or lint result. |
| Board, analysis, or TalkBack | [Android sanity](sanity.md) | Selected phases, run ID and original observations. |
| Replay size, orientation or rotation | [Replay probes](android-replay.md) | Viewport, font scale, locale, rectangles and focus or cursor state. |
| Game Review and process restart | [APK review](apk-review.md) | Candidate APK, preparation and restart receipts, and Extent report. |
| Saved progress across versions | [Signed upgrade](progress-upgrade.md) | Both APK identities and state before and after the install-over. |
| Release promotion after a UI change | [UI evidence policy](ui-promotion.md) | The scopes selected by the Git diff, with matching run identities. |

Use the [executable matrix](../../../atf-tests/test-matrix.md) for a JVM selector, the [testing strategy](../ATF_TestingStrategy.md) for the observation level and [published evidence](../../../release/README.md) for retained release results.
