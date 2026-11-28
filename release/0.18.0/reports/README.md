# Chess Lab 0.18.0 · Evidence

## Overview

The signed Android package includes Stockfish Lite as a selectable opponent. Both original Catalan/Petroff stops now return legal moves without inventing a score. Exact coaching remains a separate contract.

## Acceptance

| Evidence | Result and scope |
|---|---|
| [Components](components.html) | 807 passed, zero skipped; shared behavior, compiled Web, real host engine and fixture negatives. |
| [Governance EN](governance.html) · [RO](governance-ro.html) | 57 and 56 passed; document/release rules, raw receipt negatives and informational Extent hierarchy. |
| [Final publication checks EN](publication-governance.html) · [RO documents](publication-documents-ro.html) | 63 and 18 passed after download evidence; selected governance repeats plus local-delivery negatives. |
| [Android Stockfish](android-stockfish.html) | 37 exact coaching checks plus 8 opponent checks on the two original contexts. |
| [Android Game Review](android-game-review.html) | 30 assertions, including a real process restart, on API 28 and the exact signed APK. |
| [Rendered reports](report-render.html) | Actual HTML opened in Chromium; screenshots and expected/actual checks remain embedded. |
| [Earlier Lite reliability/calibration](lite-reliability.html) | Supporting 53-check study; its original Web/WASM games and configuration-relative rating are not a new Android or Native Elo measurement. |

## Provenance and replay

The APK producer is `c2be15f62c0132ff4b946b44a8b16a6c428db1fd`. Component inputs are `b3b5da87dcc23d02586bcee5591864e2a872406e`; the corrected qualifier is `b55b36da4c41c089ce99bdfd68d39ecbd576fa87`. Application and native instrumentation sources are identical; later commits repair test/audit compatibility and the report reader. Original receipts keep their actual identities.

- [Qualification](qualification.json) · [Build](build-artifact.json) · [Signing continuity](signing-transition.json)
- [Game Review execution](game-review-execution.json) · [Stockfish execution](stockfish-execution.json) · [Governance execution](governance-execution.json)
- [Original receipt archives](receipt-archives.json): [XML](component-receipts.zip) and [native receipts](native-receipts.zip) are retained for independent offline replay; embedded captures are read in Extent.
- [RAG](rag.txt) · [Qualification gate](qualification-gate.txt) · [Release procedure](../../../docs/release/README.md)

## Download and retention

The main README route passed [actual Chromium download](browser-download.html), [public HTTP](public-download.json) and [authenticated API](distribution-verification.json). Each complete file matches the qualified APK; ZIP CRC is verified. [Browser receipt](browser-download.json) retains the filename and browser identity. The catalog retains this release and 0.17.1 as offline comparison; GitHub keeps the current release. Original failed attempts and working tools remain outside Git under `C:\work\sah`, in `.studii/release-0.18.0`.
