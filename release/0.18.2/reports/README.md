# Chess Lab 0.18.2 · Evidence

## Overview

The checks below bind the signed APK to its source and original receipts. Download the Extent HTML to inspect expected values, observations and verdicts.

| Evidence | What it verifies |
| --- | --- |
| [Components](components.html) | 887 JVM cases, with original suite receipts and the Web bundle built from the same source. |
| [Android](android-game-review.html) | 30 assertions on API 28 and the exact signed APK, including a process restart. |
| [Compact Web EN and RO](web/compact.html) · [Receipts](web/compact-receipts.zip) | Menu, board, opening navigation and review at 360 × 640 and 130% text. |
| [Qualification](qualification.json) · [Verdict](qualification-gate.txt) · [Build](build-artifact.json) | Commit, signed APK, run identity and results. |
| [Publication](github-release.json) · [Public HTTP](public-download.json) · [Authenticated API](distribution-verification.json) | Asset identity, download route and integrity of the complete binary. |
| [RAG](rag.txt) · [Plan](governance/rag-plan.yaml) · [Evidence](governance/rag-evidence.txt) · [LangGraph](governance/langgraph-resume.json) | Selected checks, exact execution and reconciled original suite receipts. |
| [Git review](governance/test-changes.html) · [Version test](governance/test-changes-proof.html) · [Preflight](governance/preflight.txt) | The four version files and required checks. |
| [Lint](android/lint.html) · [Signing continuity](android/signing-continuity.json) · [Android execution](game-review-execution.json) | API compatibility, certificate and original execution evidence. |
| [GitHub Actions execution](https://github.com/crististefanita/chess/actions/runs/47799475399) · [Receipt](governance/component-execution.json) | The complete suite ran on GitHub Actions against the signed APK producer commit. |

## Publication verification

- [README routes on main and main_RO](publication/readme-routes.json), the [authenticated API download](distribution-verification.json), and the [Browser MCP download](publication/browser-download.json) confirm the same complete APK.
- [EN/RO parity](governance/documentation-pair.txt) · [EN governance](governance/documentation-en.html) · [RO governance](governance/documentation-ro.html).
- [Retention](publication/retention.json) records the current GitHub release and the archived preceding APK.

## Offline replay

Use the [inventory](receipt-archives.json) and original receipt archives. Download the APK from the [edition page](../README.md). The [release procedure](../../../docs/release/README.md) describes the verification order.

- [Components](component-receipts.zip) · [Android](native-receipts.zip) · [Preflight](governance/preflight-receipts.zip) · [RAG](governance/rag-receipts.zip)
