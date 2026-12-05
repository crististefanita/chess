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
flowchart LR
    accTitle: Web test selection and evidence
    accDescr: The diff selects Web checks, the runner records assertions, and LangGraph verifies the resulting receipts.
    D["Git diff"] -->|selects| R["RAG plan"]
    R -->|names| T["Node or JVM selector"]
    T -->|records| E["Extent and receipts"]
    R -->|binds| L["LangGraph review"]
    E -->|supplies| L
```

<details>
<summary><strong>Legend · Test execution and receipt review</strong></summary>

- For a Web test path, RAG cites `WebTestPackagesGovernanceTest`. The Stockfish and Pages entries also cite their own component checks.
- The JVM wrapper imports the original Node assertion values into Extent. Packaged-worker checks use the built TeaVM bundle. Rendered behavior has its own probe.
- LangGraph checks the diff, exact selectors and original receipts. [Release review](../../docs/release/README.md#langgraph-pilot)

</details>

## Local execution

```powershell
node --test web/tests/navigation/line-navigation.test.mjs
```

Use the external bundle for both the pinned WASM and packaged study workers. [Build](../README.md#build-and-verification)

```powershell
$env:J7_STOCKFISH_BUNDLE = $site
$env:J7_STUDY_WEB_SITE = $site
node --test 'web/tests/**/*.test.mjs'
```
