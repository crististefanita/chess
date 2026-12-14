# Chess Lab documentation

## Overview

Find out how Chess Lab works, how to verify a change or how to review a published edition.

| I want to… | Start here |
| --- | --- |
| Understand the app | [Architecture atlas](architecture.md) |
| Explore games and puzzles | [Board and gameplay](board/README.md) |
| Understand a move or a review | [AI quality](board/ai-quality.md#checks-for-every-change) · [Game Review](board/game-review.md) |
| Review a code change | [Code quality](code-quality.md) |
| Run a check | [Test execution](testing/execution/README.md#overview) |
| Prepare or review an edition | [Release guide](release/README.md#qualification-and-publication) · [Published editions](../artifacts/releases/README.md) |
| Find open work | [Feedback](feedback/README.md) |

When behavior changes, update the guide that owns it and link the check that verifies it.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: How documentation follows a change
    accDescr: A change leads to its owner guide. The guide links a check, and an unresolved result goes to feedback.
    Change["Change"] -->|finds| Owner["Owner guide"]
    Owner -->|links| Check["Executable check"]
    Check -->|opens| Gap["Open feedback"]
```

<details>
<summary><strong>Legend — from a change to its owner</strong></summary>

- The architecture and board guides explain who owns the behavior.
- Tests support the guide's claims. An unresolved result goes to feedback with a reproducible case.

</details>

<details>
<summary><strong>References — related guides</strong></summary>

- [Chess architecture](../README.md#chess-architecture) · [Engine and adapters](../web/README.md#shared-engine-and-platform-adapters) · [ATF libraries](../lib/README.md)
- [Owner and test map](architecture.md#owner-and-test-map)
- [Puzzle catalog](board/quest-curation.md) · [Native puzzle checks](testing/engine/puzzles/hard-puzzle-study.md) · [APK review recovery](testing/android/apk-review.md)
- [Choosing a test level](testing/README.md#choosing-the-test-level) · [Extent reporting](testing/README.md#extent-reporting) · [Web guide](../web/README.md) · [Parity matrix](../web/parity.md)
- [Review with LangGraph](release/README.md#langgraph-pilot) · [Pilot commands](../release-tools/README.md#langgraph-pilot)
- [Documentation governance](governance/README.md) · [Evidence lifecycle](testing/documentation-lifecycle.md)

</details>

## Maintenance Rules

[Documentation governance](governance/README.md#maintenance-rules) owns formatting, responsibility, identity and evidence rules.

## Documentation Checks

[Commands and verification boundaries](governance/README.md#documentation-checks) identify the actual guard and what still needs human review. [Feedback lifecycle](testing/documentation-lifecycle.md) defines promotion and historical evidence.
