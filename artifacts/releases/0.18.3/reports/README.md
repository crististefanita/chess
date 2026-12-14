# Chess Lab 0.18.3 · Evidence

## Overview

These reports identify the signed APK, its source and the original test executions. Open the Extent HTML to inspect expected values, observations and verdicts.

| Evidence | What it verifies |
| --- | --- |
| [Components](components.html) · [Execution](governance/component-execution.json) · [GitHub Actions](https://github.com/crististefanita/chess/actions/runs/48136346407) | 891 JVM cases, including mate in one, two and three, cancellation during a burst and full review persistence. |
| [Android](android-game-review.html) · [Execution](game-review-execution.json) · [Emulator settings](android/transition-settings.txt) | 30 assertions on API 28 and the exact signed APK, including process restart. |
| [Qualification](qualification.json) · [Verdict](qualification-gate.txt) · [Build](build-artifact.json) | Source, APK hash, run identity and qualification results. |
| [RAG](rag.txt) · [Plan](governance/rag-plan.yaml) · [Candidate](governance/rag-candidate.json) · [Reconciliation](governance/rag-evidence.txt) | Exact selectors and original suite receipts linked to the signed candidate. |
| [Executed change controls](governance/test-changes-proof.html) · [Git review](governance/test-changes.html) · [Preflight](governance/preflight.txt) · [EN/RO parity](governance/documentation-pair.txt) | Required suites, changed files and paired candidate documentation. |
| [Lint](android/lint.html) · [APK signature](android/apksigner.txt) · [Signer continuity](android/signing-continuity.json) | Android build checks and the certificate carried forward from 0.18.2. |

## Publication verification

- [GitHub release metadata](github-release.json) records the tag, asset ID and APK digest.
- [Public HTTP](public-download.json) · [Authenticated API](distribution-verification.json) · [README routes on main and main_RO](publication/readme-routes.json).

## Offline replay

- [Archive inventory](receipt-archives.json) · [Components](component-receipts.zip) · [Android](native-receipts.zip) · [Preflight](governance/preflight-receipts.zip) · [RAG](governance/rag-receipts.zip)
- [Edition and signed APK](../README.md) · [Release procedure](../../../../docs/release/README.md)
