# Chess Lab

Chess Lab lets you play chess against AI, solve puzzles and study openings on Android and in the browser. Shared Java code owns legal play and learning state. Calculated coaching uses Stockfish Lite on Web and Android. The deployed Web game offers Native Basic, Advanced and Hard, plus a separate Stockfish Lite opponent that uses the shared Hard repertoire before engine search. The latest signed Android APK remains 0.17.1; it does not yet include this opponent option. Platform adapters present the game, while the test and release tools make behavior and delivered artifacts auditable.

The [coaching contract](docs/feedback/stockfish-web.md) governs Stockfish hints, the evaluation bar and Game Review on both platforms. Native Hard improvement follows a separate [A/B and Elo protocol](docs/testing/hard-ab-elo.md).

[Stockfish Lite reliability and Elo calibration](docs/testing/lite-opponent.md) documents playable unscored decisions, exact coaching, the focused component suite and the bounded pilot/final measurement.

<a id="play"></a>
<a id="jocul"></a>

## Game

- [Download Chess Lab 0.17.1 APK](https://github.com/crististefanita/chess/releases/download/v0.17.1/ChessLab-0.17.1.apk)
- [Play in browser](https://crististefanita.github.io/chess/)

## Overview

<a id="overview"></a>
<a id="pe-scurt"></a>

| Area | What it provides |
|---|---|
| Play | Legal moves, AI replies, saved games and replay. |
| Study | Curated puzzles, openings, hints and position analysis. |
| Shared behavior | Java rules and YAML resources compiled for JVM, Android and the Web worker. |
| Verification | Component assertions, explicit platform probes, Extent evidence and release provenance. |

<a id="chess-architecture"></a>
<a id="arhitectura-j7"></a>

## Chess Architecture

### Shared rules, platform-owned interaction

Android and Web submit commands to the same state contract. Legal moves, catalog decisions and saved-game transitions stay in Java; each adapter owns screen interaction, local storage integration and rendering. The Lite analysis broker connects Stockfish to Java's validated analysis projection.

The browser deployment now includes the playable Stockfish Lite opponent. The published APK remains edition 0.17.1 and does not yet include this option; Android delivery requires a later signed package and platform sanity.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Android["Android UI"]
    Web["Web UI"]
    Worker["TeaVM worker"]
    Engine["chess-core<br/>rules and state"]
    Stockfish["Stockfish<br/>Web analysis"]
    Projection["Position and legal actions"]
    Android -->|submits commands| Engine
    Android -->|runs coaching separately| Stockfish
    Web -->|sends revisioned requests| Worker
    Worker -->|runs compiled engine| Engine
    Worker -->|requests analysis| Stockfish
    Stockfish -->|returns scored variants| Worker
    Engine -->|returns public projection| Projection
```

<details>
<summary>Legend — shared engine and adapter boundaries</summary>

- The diagram follows runtime commands. The Web worker contains the engine compiled with TeaVM; it does not call a remote JVM to decide legal moves.
- Java owns rules, Native AI search, catalog interpretation and save contracts. The Web broker and Android process run Stockfish Lite for coaching and the optional Stockfish opponent; Java validates its returned moves and variants. [Analysis and opponent ownership](web/stockfish.md)
- A JVM or worker assertion establishes a state transition. Native pixels, browser layout, accessibility and process restart require the corresponding platform probe. [Architecture atlas](docs/architecture.md)

</details>

| Area | Owns | Owner guide |
|---|---|---|
| [chess-core](chess-core/src/main) | Rules, positions, search, YAML catalogs and progress by stable identity. | [Board and learning](docs/board/README.md) · [AI evaluation](docs/board/ai-quality.md) |
| [android](android/app/src/main) | Menus, board, accessibility and the native persistence adapter. | [Android checks](docs/testing/README.md) |
| [web](web) | Browser UI, local storage, rules worker and Stockfish analysis integration. | [Web build and parity](web/README.md) · [Stockfish](web/stockfish.md) |
| [atf-tests](atf-tests) | JVM components, governance and publication of platform receipts. | [Test strategy](docs/testing/README.md) |
| [release-tools](release-tools/src/main) | Affected-guide selection, candidate identity, qualification and publication gates. | [Release process](docs/release/README.md) |
| Dependencies | Versioned ATF artifacts, Maven scopes and provenance. | [Local library index](lib/README.md) |

### Source composition and evidence

The [root POM](pom.xml) declares two Maven modules: `release-tools` produces the release library and CLI, and `atf-tests` consumes that artifact. Android and Web keep their own build entry points.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Source["Java engine + YAML"]
    Android["Android :app"]
    Worker["TeaVM worker"]
    Tests["atf-tests<br/>JVM"]
    Tools["release-tools"]
    Receipts["Platform receipts"]
    Extent["Extent HTML"]
    Gate["ReleaseGate"]
    Source -->|Gradle packages| Android
    Source -->|TeaVM compiles| Worker
    Source -->|Maven compiles| Tests
    Tools -->|provides its JAR| Tests
    Receipts -->|publish verified observations| Tests
    Tests -->|records assertions| Extent
    Android -->|candidate identity| Gate
    Extent -->|qualified evidence| Gate
```

<details>
<summary>Legend — builds, reports and acceptance scope</summary>

- **Gradle** declares `:app` and includes `chess-core/src/main/java` and `chess-core/src/main/resources` in the Android build.
- **Maven** declares `release-tools` and `atf-tests`; it compiles `release-tools/src/main/java` into an independent JAR. The consumer compiles `chess-core/src/main/java` and loads `chess-core/src/main/resources`.
- **ATF libraries** supply `atf-reporting` and `atf-test-kit` with `test` scope. [Test POM](atf-tests/pom.xml) · [Android Gradle](android/app/build.gradle)
- The Web build prepares the same catalog resources for TeaVM. Worker parity compares actual packaged behavior with JVM expectations; it is an explicit check, not an inference from source sharing.
- Extent records the selected assertions and imported platform evidence. Missing, foreign or incomplete receipts must not become accepted device/browser results.
- `ReleaseGate` checks the identified candidate and publication evidence. A report file by itself does not qualify a release. [Release contract](docs/release/README.md)

</details>

<a id="verification"></a>
<a id="verificare"></a>

## Verification

Use JDK 21 and Maven in an isolated study copy with its own outputs and Maven cache. This focused entry checks shared rules, suite boundaries and the documentation contract; it does not build an APK or exercise a browser.

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=ChessWebRulesComponentTest,SuiteGovernanceTest,DocumentationGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

| Layer | Establishes | Separate acceptance |
|---|---|---|
| JVM component | Rules, save transitions, catalogs and controlled projections. | Native rendering and browser behavior. |
| Governance | Source boundaries, guide links, evidence identity and publication contracts. | The actual behavior of an unexecuted journey. |
| Web parity and browser | Packaged worker behavior and observed UI on selected profiles. | Android instrumentation and device lifecycle. |
| Android sanity | Activity wiring, device interaction, captures and persistence through restart. | Broader release qualification and measured AI strength. |

Legal play and analysis correctness do not establish playing strength. Benchmarks require their declared positions, budgets and independent opponent evidence; see [AI evaluation](docs/board/ai-quality.md) and the [test strategy](docs/testing/README.md).

### A governed change

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Requirement["Changed<br/>behavior"]
    Owner["Engine or<br/>adapter owner"]
    Selection["Affected<br/>checks and guides"]
    Review["Evidence<br/>review"]
    Contract["Current<br/>contract"]
    Gap["Active<br/>feedback"]
    Requirement -->|locate| Owner
    Owner -->|trace| Selection
    Selection -->|verify| Review
    Review -->|accepted| Contract
    Review -->|gap| Gap
    Gap -->|correct| Owner
```

<details>
<summary>Legend — selection, proof and concise feedback</summary>

- RAG maps a change to affected guides and checks. Selection helps choose evidence; passing only a selection step does not prove the selected behavior.
- Review component results and the required platform receipts before updating the owning contract. Keep implementation facts and commands aligned with the live code.
- Remove fulfilled feedback items after their durable contract is documented where useful. EN/RO editions keep the same paths, examples and diagram topology.

</details>

<a id="published-release"></a>
<a id="ediția-publicată"></a>

## Published Release

- [Chess Lab 0.17.1 · release notes](https://github.com/crististefanita/chess/releases/tag/v0.17.1)

## Entry Points

<a id="entry-points"></a>
<a id="puncte-de-intrare"></a>

| Question | Owner guide |
|---|---|
| How do the engine, adapters and sessions fit together? | [Architecture atlas](docs/architecture.md) |
| How are rules, puzzles and learning state defined? | [Board and learning](docs/board/README.md) |
| Which checks and receipts establish acceptance? | [Testing strategy](docs/testing/README.md) · [Web build and parity](web/README.md) |
| How are artifacts qualified and published? | [Release process](docs/release/README.md) · [Release catalog](release/README.md) |
| Where are standards and open gaps? | [Documentation index](docs/README.md) · [Active feedback](docs/feedback/README.md) |
