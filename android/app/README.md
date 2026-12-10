# Chess Lab Android App

## Overview

The Gradle `:app` module owns the native screens, accessibility, device persistence and Stockfish transport. Chess Core supplies the rules and shared state. [Native sources](src/main/java) · [Shared engine](../../chess-core/README.md)

## Build and verification

Choose the build according to the identity that the result must prove. Both instrumented variants run `BoardSanity` against the matching app. Gradle compiles and targets API 36 with a minimum of API 26. Shared rules and adapter behavior also have JVM components.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Select the Android variant and its evidence
    accDescr: The shared package check precedes the Android build. Choose either the isolated sanity variant or the signed release with its matching instrumentation.
    Engine["Pinned Lite package"] -->|preBuild| App["Gradle app build"]
    App -->|development| Sanity["Sanity APK pair"]
    App -->|distribution| Release["Signed APK pair"]
    Sanity -->|device probe| Dev["Sanity receipt"]
    Release -->|exact APK| Signed["Release receipt"]
```

<details>
<summary><strong>Legend — package, installed identity and test target</strong></summary>

- `verifyStockfishPackage` checks the pinned Lite manifest, network, source archive and each ABI executable before `preBuild`. Gradle preserves the executable bytes and extracts the native library on install so the adapter can launch it as a process.
- Default instrumentation targets `sanity` and installs `ro.atf.chess.android.sanity`. With `-Pj7Distribution`, instrumentation targets `release` and the app uses `ro.atf.chess.android` with the distribution signing configuration.
- Choose targeted instrumentation for rendering, input, accessibility and lifecycle. For qualification, retain the exact signed APK, matching instrumentation, source and run identity. JVM tests can verify asset and adapter contracts separately.

</details>

<details>
<summary><strong>References — build, transport and evidence</strong></summary>

- [App build](build.gradle) · [Stockfish package gate](../stockfish-package.gradle) · [Native adapter tests](../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/AndroidStockfishCoachingTest.java)
- [BoardSanity](src/androidTest/java/ro/atf/chess/android/BoardSanity.java) · [Sanity instructions](../../docs/testing/android/sanity.md) · [Release evidence](../../docs/release/README.md)

</details>
