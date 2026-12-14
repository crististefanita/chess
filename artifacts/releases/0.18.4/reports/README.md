# Chess Lab 0.18.4 · Evidence

## Overview

The reports identify the signed APK, its source, and the original JVM, Android and browser executions.

| Evidence | What it verifies |
| --- | --- |
| [Components](components.html) · [Execution](governance/component-execution.json) | Component coverage of saved opening choices, the shared game rules and Web behavior. |
| [Android](android-game-review.html) · [Execution](game-review-execution.json) · [Emulator settings](android/transition-settings.txt) | Game Review on API 28 using the exact signed APK, including restoration after process restart. |
| [Browser](web/compact.html) | Menu, board, openings and Game Review at 360×640 with text at 130% in English and Romanian. |
| [Qualification](qualification.json) · [Verdict](qualification-gate.txt) · [Build](build-artifact.json) | Source revision, APK hash, signing identity and qualification result. |
| [Git review](governance/test-changes.html) · [Executed controls](governance/test-changes-proof.html) · [Preflight](governance/preflight.txt) · [EN/RO parity](governance/documentation-pair.txt) | Candidate history and verification of the two editions. |
| [Lint](android/lint.html) · [APK signature](android/apksigner.txt) · [RAG context](rag.txt) | Android build checks, signer and the checks selected for the changes. |

## Publication verification

- [GitHub release metadata](github-release.json) · [Public APK download](public-download.json) · [Authenticated download](distribution-verification.json) · [README routes on both branches](publication/readme-routes.json)

## Offline replay

- [Archive inventory](receipt-archives.json) · [Components](component-receipts.zip) · [Android](native-receipts.zip) · [Preflight](governance/preflight-receipts.zip) · [Browser](web/compact-receipts.zip)
- [Edition and signed APK](../README.md) · [Release procedure](../../../../docs/release/README.md)
