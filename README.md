# Chess Lab

Chess Lab lets you play chess against AI, solve puzzles and study openings on Android and in the browser. Shared Java code owns legal play and learning state. Calculated coaching uses Stockfish Lite on Web and Android. The deployed Web game offers Native Basic, Advanced and Hard, plus a separate Stockfish Lite opponent that uses the shared Hard repertoire before engine search. The signed Android edition 0.18.1 includes the same opponent option. Platform adapters present the game, while the test and release tools make behavior and delivered artifacts auditable.

The [coaching contract](docs/feedback/stockfish-web.md) governs Stockfish hints, the evaluation bar and Game Review on both platforms. Native Hard improvement follows a separate [A/B and Elo protocol](docs/testing/hard-ab-elo.md).

[Stockfish Lite reliability and Elo calibration](docs/testing/engine/calibration/lite-opponent.md) documents playable unscored decisions, exact coaching, the focused component suite and the bounded pilot/final measurement.

<a id="play"></a>
<a id="jocul"></a>

## Game

- [Download Chess Lab 0.18.1 APK](https://github.com/crististefanita/chess/releases/download/v0.18.1/ChessLab-0.18.1.apk)
- [Play in browser](https://crististefanita.github.io/chess/)

## At a glance

<a id="overview"></a>
<a id="pe-scurt"></a>
<a id="at-a-glance"></a>

| Area | What it provides |
|---|---|
| Play | Legal moves, AI replies, saved games and replay. |
| Study | Curated puzzles, openings, hints and position analysis. |
| Shared behavior | Java rules and YAML resources compiled for JVM, Android and the Web worker. |
| Verification | Component assertions, explicit platform probes, Extent evidence and release provenance. |

The stack below separates the delivered game from build tools and verification. Linked declarations own versions and dependency scopes.

<a id="technology-stack"></a>
<a id="tehnologii-folosite"></a>
<details>
<summary><strong>Technology stack — runtime, reporting and verification</strong></summary>

| Technology | Purpose in Chess Lab | Owner or declaration |
|---|---|---|
| Java 21 / Java 17 | JDK 21 builds the JVM tools and tests; Android and the portable Web sources target Java 17. | [Root POM](pom.xml), [Android compile options](android/app/build.gradle), [Web build](web/Build-ChessWeb.ps1) |
| Maven | Reactor: **2** modules, `release-tools` and `atf-tests`; independent release JAR (RAG / ReleaseGate) and JVM verification. | [Root POM](pom.xml), [test POM](atf-tests/pom.xml) |
| Gradle / Android SDK | Native application and instrumentation; API 26 minimum, target API 36. ADB drives explicit Android sanity. | [Android build](android/app/build.gradle), [sanity runner](scripts/run-android-sanity.ps1) |
| TeaVM | Compiles the shared Java engine into the browser worker; the game does not require a remote JVM. | [Compiler dependencies](web/tools/teavm-dependencies.xml), [build entry](web/Build-ChessWeb.ps1) |
| Stockfish Lite | Local calculated coaching and the optional Stockfish opponent; Native AI profiles keep their own search. | [Pinned Web engine](web/src/main/web/stockfish/manifest.json), [Android packaging](android/stockfish-package.gradle), [provider contract](web/stockfish.md) |
| HTML / CSS / JavaScript | Browser screens, worker messages and local persistence; WebAssembly executes the pinned Stockfish engine. | [Web sources](web/src/main/web), [platform contract](web/README.md) |
| SnakeYAML / JSON | YAML defines catalogs and policies; structured JSON carries state, provider observations and evidence. | [Catalogs](chess-core/src/main/resources), [test dependencies](atf-tests/pom.xml), [release dependencies](release-tools/pom.xml) |
| ATF Reporting / Test Kit | Reporting publishes assertions as Extent/fallback HTML; Test Kit integrates JUnit. The test consumer selects them and Governance Kit in `test` scope. The independent release validator also uses Governance Kit and neutral Core as tooling dependencies. | [Test POM](atf-tests/pom.xml), [release POM](release-tools/pom.xml), [shared mechanisms](lib/README.Governance.md), [audit adapter](atf-tests/src/test/java/ro/atf/chess/ExtentAudit.java) |
| ExtentReports / Spark | Reporting's renderer uses FreeMarker templates and Jsoup HTML inspection, through the consumed `test` dependency. | [Pinned Reporting POM](lib/atf-reporting-1.0.0-j25.pom), [Reporting adoption](lib/README.Reporting.md) |
| JUnit 5 / JUnit Platform | Component, governance and benchmark suites with explicit assertion and evidence contracts. | [Test POM](atf-tests/pom.xml), [suite owners](atf-tests/src/test/java/ro/atf/chess/suites) |
| Playwright for Java | Explicit browser interactions and rendered-Web checks, in `test` scope. Android probes use ADB/instrumentation. | [Test POM](atf-tests/pom.xml), [test strategy](docs/testing/README.md) |
| Node.js | Mock DOM/worker components, protocol tests, packaging and native assertion receipts imported into Extent. | [Web components](web/tests), [assertion bridge](web/tests/support/atf-node.mjs) |
| PowerShell | External Web builds, workspace preparation and focused Android sanity. | [Web build](web/Build-ChessWeb.ps1), [release workspace](release-tools/scripts/ReleaseWorkspace.ps1) |
| Git / GitHub Releases | Versioned source, paired documentation branches and signed APK assets with complete download verification. | [Release process](docs/release/README.md), [authenticated download verifier](release-tools/scripts/verify-authenticated-download.ps1) |
| GitHub Actions / GitHub Pages | Publishes the qualified Web commit after validating the request and static tree identity. | [Pages workflow](.github/workflows/chess-pages.yml), [publication request](web/publication.request), [Actions runs](https://github.com/crististefanita/chess/actions) |
| Markdown / Mermaid | Owner guides, architecture maps, diagrams and their legends. | [Documentation rules](docs/README.md), [architecture atlas](docs/architecture.md) |

Reporting publishes supplied evidence. Components protect their declared boundary; browser rendering and Android lifecycle acceptance belong to their explicit platform probes.

</details>

<a id="chess-architecture"></a>
<a id="arhitectura-chess"></a>

## Chess Architecture

### Shared rules, platform-owned interaction

Android and Web submit commands to the same state contract. Legal moves, catalog decisions and saved-game transitions stay in Java; each adapter owns screen interaction, local storage integration and rendering. The Lite analysis broker connects Stockfish to Java's validated analysis projection.

The published Web game and signed Android edition 0.18.1 include the playable Stockfish Lite opponent. Android qualification exercises the packaged engine and both formerly stopped positions on the exact signed APK.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Android["Android UI"]
    Web["Web UI"]
    Worker["TeaVM worker"]
    Engine["chess-core<br/>rules and state"]
    Stockfish["Stockfish Lite<br/>coaching and opponent"]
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
<summary><strong>Legend — shared engine and adapter boundaries</strong></summary>

- The diagram follows runtime commands. The Web worker contains the engine compiled with TeaVM; it does not call a remote JVM to decide legal moves.
- Java owns rules, Native AI search, catalog interpretation and save contracts. The Web broker and Android process run Stockfish Lite for coaching and the optional Stockfish opponent; Java validates its returned moves and variants. [Analysis and opponent ownership](web/stockfish.md)
- A JVM or worker assertion establishes a state transition. Native pixels, browser layout, accessibility and process restart require the corresponding platform probe. [Architecture atlas](docs/architecture.md)

</details>

<a id="module-map"></a>
<a id="harta-modulelor"></a>
<details>
<summary><strong>Module map — ownership, builds and verification</strong></summary>

Source areas and build modules have different roles. Only the two rows marked `Maven` are reactor modules; `chess-core` is a shared source tree, while Android and Web have their own build entry points.

| Area | Owns | Build and verification boundary | Owner guide |
|---|---|---|---|
| [chess-core](chess-core/src/main) | Rules, positions, search, YAML catalogs and progress by stable identity. | Shared sources compiled by all three builds; JVM components protect rules and transitions. | [Core guide](chess-core/README.md) · [Board and learning](docs/board/README.md) · [AI evaluation](docs/board/ai-quality.md) |
| [android](android/app/src/main) | Menus, board, accessibility and the native persistence adapter. | Gradle `:app`; instrumentation receipts establish observed Android behavior. | [Android build guide](android/README.md) · [App module](android/app/README.md) · [Android checks](docs/testing/README.md) |
| [web](web) | Browser UI, local storage, rules worker and Stockfish analysis integration. | TeaVM build; mock components and packaged-worker checks precede explicit browser acceptance. | [Web build and parity](web/README.md) · [Stockfish](web/stockfish.md) |
| [atf-tests](atf-tests) | JVM components, governance and publication of platform receipts. | `Maven` module; suites and imported platform assertions retain their own scope. | [Module guide](atf-tests/README.md) · [Test strategy](docs/testing/README.md) |
| [release-tools](release-tools/src/main) | Affected-guide selection, candidate identity, qualification and publication gates. | `Maven` JAR/CLI; offline governance and candidate promotion use separate evidence. | [Module guide](release-tools/README.md) · [Release process](docs/release/README.md) |
| Dependencies | Versioned ATF artifacts, Maven scopes and provenance. | Binary JAR/POM adoption; shared-library implementation stays at its producer. | [Local library index](lib/README.md) |

</details>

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
<summary><strong>Legend — builds, reports and acceptance scope</strong></summary>

- **Gradle** declares `:app` and includes `chess-core/src/main/java` and `chess-core/src/main/resources` in the Android build.
- **Maven** declares `release-tools` and `atf-tests`; it compiles `release-tools/src/main/java` into an independent JAR. The consumer compiles `chess-core/src/main/java` and loads `chess-core/src/main/resources`.
- **ATF libraries** supply `atf-reporting`, `atf-test-kit`, `atf-governance-kit` and `atf-core` with `test` scope in the test consumer. The independent release validator also uses common governance mechanisms; those dependencies do not enter game code. [Test POM](atf-tests/pom.xml) · [Release POM](release-tools/pom.xml) · [Android Gradle](android/app/build.gradle)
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
<summary><strong>Legend — selection, proof and concise feedback</strong></summary>

- RAG maps a change to affected guides and checks. Selection helps choose evidence; passing only a selection step does not prove the selected behavior.
- Review component results and the required platform receipts before updating the owning contract. Keep implementation facts and commands aligned with the live code.
- Remove fulfilled feedback items after their durable contract is documented where useful. EN/RO editions keep the same paths, examples and diagram topology.

</details>

<a id="published-release"></a>
<a id="ediția-publicată"></a>

## Published Release

- [Chess Lab 0.18.1 · release notes](https://github.com/crististefanita/chess/releases/tag/v0.18.1)

## Entry Points

<a id="entry-points"></a>
<a id="puncte-de-intrare"></a>

| Question | Owner guide |
|---|---|
| How do the engine, adapters and sessions fit together? | [Architecture atlas](docs/architecture.md) |
| How are rules, puzzles and learning state defined? | [Board and learning](docs/board/README.md) |
| Which checks and receipts establish acceptance? | [Testing strategy](docs/testing/README.md) · [Web build and parity](web/README.md) |
| How are artifacts qualified and published? | [Release process](docs/release/README.md) |
| Which artifacts are published and where can I audit them? | [Current edition and Extent reports](release/README.md) |
| Where are standards and open gaps? | [Documentation index](docs/README.md) · [Active feedback](docs/feedback/README.md) |
