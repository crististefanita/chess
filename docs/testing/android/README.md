# Android verification

## Overview

Start with the behavior that changed. Use JVM components for portable rules or adapter logic. Use the installed app when packaging, rendering, accessibility or a real process transition is part of the contract.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Choose JVM or installed Android evidence
    accDescr: JVM components exercise portable behavior. The installed APK produces original device receipts.
    Change["Change"] -->|logic| JVM["JVM"]
    Change -->|device| APK["APK"]
    JVM -->|tests| JUnit["JUnit"]
    APK -->|records| Receipt["Receipt"]
```

<details>
<summary><strong>Legend — choose the observation boundary</strong></summary>

- The JVM can exercise the Android adapter's Stockfish routing and its UCI process transport without an emulator.
- Instrumentation observes the installed build, captures the screen and proves lifecycle transitions with process IDs.
- The Extent publisher checks and imports original receipts. Release qualification binds those receipts to the signed candidate and run ID.

</details>

<details>
<summary><strong>References — adapter, runner and publisher</strong></summary>

- [AndroidStockfishCoachingTest](../../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/AndroidStockfishCoachingTest.java)
- [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java)
- [AndroidSanityPublication](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

## Choose an Android guide

| Guide | Evidence to keep |
|---|---|
| 📦 [Android build](../../../android/app/README.md#build-and-verification) | APK identity and Gradle build or lint result. |
| 🧪 [Android sanity](sanity.md) | Selected phases, run ID and original observations for the board, analysis or TalkBack. |
| 📐 [Replay probes](android-replay.md) | Viewport, font scale, locale, rectangles and focus or cursor state. |
| ♟️ [APK Game Review](apk-review.md) | Candidate APK, preparation and restart receipts, captures and Extent report. |
| 🔄 [Signed upgrade](progress-upgrade.md) | Both APK identities and state before and after the install-over. |
| 🛡️ [UI evidence policy](ui-promotion.md) | Scopes selected by the Git diff and matching run identities for promotion. |

Use the [executable matrix](../../../atf-tests/test-matrix.md) for a JVM selector, the [testing strategy](../ATF_TestingStrategy.md) for the observation level and [published evidence](../../../artifacts/releases/README.md) for retained release results.
