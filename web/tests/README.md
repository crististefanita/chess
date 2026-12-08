# Web test packages

## Overview

Start with the smallest check that can reproduce the behavior. Use the same input for a cross-platform comparison. [Web verification](../verification.md) · [Test strategy](../../docs/testing/README.md)

### Functional packages

| Package | Owns |
|---|---|
| [Board](board/) | Board size, replay layout and hint geometry. |
| [Match](match/) | Saved state, turn control, player rows and inline analysis. |
| [Navigation](navigation/) | Screens, menus, profile and move cursor. |
| [Review](review/) | Progress, presentation, focus and announcements. |
| [Stockfish](stockfish/) | Worker transport, evaluation, hints and pinned WASM. |
| [Study](study/) | Analysis Board, openings and puzzles. |
| [Publication](publication/) | Bundle, Pages, packaged parity and rendered probes. |
| [Support](support/) | Shared Node audit, fixtures' readers and worker adapters. |

Keep one functional owner per entry point. Keep fixtures beside the package that consumes them. Split a package at eight entries and use `support` for genuinely shared helpers.

## From a change to Extent

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Web test selection and evidence
    accDescr: Selected JVM checks can import Node assertions into Extent. LangGraph reviews original JVM receipts separately.
    D["Git diff"] -->|selects| R["RAG plan"]
    R -->|names| T["JVM selector"]
    N["Node TAP"] -->|feeds wrapper| T
    T -->|records| E["Extent"]
    T -->|produces| X["Surefire XML"]
    R -->|binds| L["LangGraph"]
    X -->|supplies| L
```

<details>
<summary><strong>Legend · Test execution and receipt review</strong></summary>

- For a Web test path, RAG cites `WebTestPackagesGovernanceTest`. The Stockfish and Pages entries also cite their own component checks.
- The JVM wrapper imports the original Node assertion values into Extent. Packaged-worker checks use the built TeaVM bundle. Rendered behavior has its own probe.
- LangGraph checks the ordered JVM plan and its original Surefire receipts. Direct Node runs and platform probes keep separate evidence. [Release review](../../docs/release/README.md#langgraph-pilot)

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [RagEvidenceReview.java](../../release-tools/src/main/java/ro/atf/chess/release/RagEvidenceReview.java)
- [NodeTapReceipt.java](../../atf-tests/src/test/java/ro/atf/chess/audit/node/NodeTapReceipt.java)
- [WebTestPackagesGovernanceTest.java](../../atf-tests/src/test/java/ro/atf/chess/WebTestPackagesGovernanceTest.java)

</details>

## Local execution

From the checkout root, run an unbundled navigation test directly. Read the Node test output for this run.

<!-- chess-pair: example -->
```powershell
node --test web/tests/navigation/line-navigation.test.mjs
```

Use the same [external Web build](../verification.md#web-engine-parity) for the real WASM and packaged study workers. The WASM test requires `J7_STOCKFISH_BUNDLE`. Study worker tests that use `J7_STUDY_WEB_SITE` skip when it is absent. Treat a skip as missing execution evidence.

<details>
<summary><strong>Run exact selections against the bundle</strong></summary>

<!-- chess-pair: example -->
```powershell
$env:J7_STOCKFISH_BUNDLE = $site
$env:J7_STUDY_WEB_SITE = $site
node --test web/tests/stockfish/stockfish-integration.test.mjs web/tests/study/lessons/study-quests-worker.test.mjs
```

</details>

- **JVM audit.** `ChessWebStockfishTransportTest#compiledPortsRunTheRealShippedEngine` reads `chess.stockfish.bundle` and passes it to Node as `J7_STOCKFISH_BUNDLE`. Extent retains the original assertion values and a bounded diagnostic on failure. [Stockfish JVM wrapper](../../atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java)
- **Rendered behavior.** Use the [Playwright procedure](../stockfish.md#rendered-stockfish-probe) for the served app, browser interaction and reload.
