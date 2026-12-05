# Chess Lab Documentation

## Overview

Start with the guide that answers your question. Verify claims about behavior against the project's sources and tests.

| Question | Guide |
|---|---|
| How do the engine, app, and tests fit together? | [Chess architecture](../README.md#chess-architecture) · [Context atlas](architecture.md) · [Engine and adapters](../web/README.md#shared-engine-and-platform-adapters) · [ATF libraries](../lib/README.md) |
| How do I keep code ownership and dependencies clear? | [Code quality contract](code-quality.md) · [Owner and test map](architecture.md#owner-and-test-map) |
| How do I play and configure puzzles? | [Board and gameplay](board/README.md) · [Catalog](board/quest-curation.md) |
| How are AI opponents measured and game reviews interpreted? | [AI protocol](board/ai-quality.md#checks-for-every-change) · [Game Review](board/game-review.md) · [APK review recovery](testing/android/apk-review.md) |
| What needs checking before a change? | [Choosing a test level](testing/README.md#choosing-the-test-level) · [Extent reporting](testing/README.md#extent-reporting) |
| How do I verify a feature on Web and APK? | [Web guide](../web/README.md) · [Parity matrix](../web/parity.md) |
| How do I orient a release review or run its tools? | [Release process](release/README.md#qualification-and-publication) · [Release tools and LangGraph](../release-tools/README.md#langgraph-pilot) · [Published releases](../release/README.md) |
| Which assumptions still need evidence? | [Feedback](feedback/README.md) |

Ordinary Hard and puzzle-goal solvers have separate evidence: [native puzzle studies](testing/engine/puzzles/hard-puzzle-study.md).

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Change["Change"] -->|finds| Guide["Owner guide"]
    Guide -->|cites| Source["Source"]
    Source -->|selects| Check["Check"]
    Check -->|updates| Guide
    Check -->|opens| Gap["Feedback"]
```

<details>
<summary><strong>Legend — find the owner before choosing evidence</strong></summary>

- This is a reading and maintenance map, not a build dependency graph.
- The owner guide connects a claim to current code and the test layer that observes it; unresolved acceptance stays in feedback.
- The module, architecture, testing and release links above lead to the detailed contracts.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [docs/governance](governance/README.md)
- [documentation-lifecycle.md](testing/documentation-lifecycle.md)

</details>

## Maintenance Rules

[Documentation governance](governance/README.md#maintenance-rules) owns formatting, responsibility, identity and evidence rules.

## Documentation Checks

[Commands and verification boundaries](governance/README.md#documentation-checks) identify the actual guard and what still needs human review. [Feedback lifecycle](testing/documentation-lifecycle.md) defines promotion and historical evidence.
