# Chess Lab 0.18.1 · Evidence

## Overview

The signed patch preserves completed Stockfish comparisons across a real process restart and aggregates the final review without extra searches. Compact Home, review and Opening navigation keep their controls visible at enlarged text.

Browse the evidence by purpose. [Acceptance](#acceptance) links the executed checks, [Provenance and offline audit](#provenance-and-offline-audit) leads to the original receipts, and [Publication](#publication) identifies the APK delivery.

## Acceptance

Download the relevant Extent HTML from GitHub and open it locally. In **TEST BODY → Assertions**, read the expected value, observed value and verdict. Open the linked execution or original receipt archive when reconciling identity or replaying the observation offline.

| Evidence | Result and scope |
|---|---|
| [Components](components.html) | 828 passed, zero failures or skips; original frozen application source. |
| [Preflight governance](governance.html) | 61 passed; document/release rules, source review and negative receipt controls. |
| [Android Game Review](android-game-review.html) | 30 original assertions, including Why and real process restoration on API 28. |
| [Signed review recovery](signed-review.html) | 23 assertions on the exact distribution APK: two committed comparisons before interruption, recovered prefix, suffix-only searches and final aggregation without new searches. |
| [Compact Stockfish analysis](android-analysis-compact.html) | 32 assertions, RO/EN at font 1.3, historical hints, maximal square, navigation and distinct-process restoration. |
| [Compact replay](android-replay-compact.html) | 12 assertions, RO/EN at font 1.3. The retained YAML renderer is explicitly seeded for compatibility; current Stockfish user entry is covered separately above. |
| [Served Web](web/served-web.html) · [HTTP manifest](web/served-web.json) | 47/47 current public files match the qualified production bundle, including worker, engine, WASM and licenses. |
| [Browser compact](web-compact.html) | 12 observations at 360 × 640 and text 130% in RO/EN; actual MCP captures, fixed navigation and no document overflow. |
| [Instrumentation negatives](android/instrumentation-components.html) | Missing or altered original native assertions cannot become PASS; current displayed hint is matched to its original validated UCI batch. |
| [Publication governance EN](publication-governance-en.html) · [RO](publication-governance-ro.html) | 34/34 passed per branch, including the real parser, current download evidence, previous comparison, exact Git review and Extent contracts. |
| [Promotion regression](governance/promotion-regression.html) · [new negatives](governance/promotion-updates.html) | 18 regression cases and 3 focused checks passed. Native row order and JSON preview formatting remain strict; changed values and reordered steps fail. |
| [Web request governance](web/web-request-governance.html) | 2 tests execute the production parser against the actual request and LF/CRLF, extra-row, duplicate and malformed-input controls. |

### Execution identities and replacement proofs

| Evidence | What it records |
|---|---|
| [Preflight execution](governance-execution.json) · [replacement proof](governance.html.proof.html) | The reviewed Git baseline, changed-test decisions and the specific replacement methods that ran. |
| [Game Review execution](game-review-execution.json) · [signed recovery execution](signed-review-execution.json) | Native phase and process identity, including the separately observed signed APK. |
| [Analysis execution](analysis-compact-execution.json) · [tool source](android/analysis-tool-source.json) · [replay execution](replay-compact-execution.json) | Compact Android collection identities and the source of the audit tooling. |
| [Web profile](web/web-profile.json) · [source equivalence](web/web-source-equivalence.json) | Browser viewport and text profile plus the relationship to the served production bundle. |
| [Publication execution](publication-governance-execution.json) · [EN proof](publication-governance-en.html.proof.html) · [RO proof](publication-governance-ro.html.proof.html) | The checked publication revisions and the comparison rows behind the Git review in each edition. |

## Provenance and offline audit

The application producer is `7c71dc5e13eed97193732806634c0b4adb42686e`. Native test-oracle and qualification-tool revisions are recorded separately in the receipts. Shared application inputs and generated target resource symbols are byte-identical. [Source continuity](source-continuity.json) · [Qualification](qualification.json) · [Build](build-artifact.json) · [Signing continuity](signing-transition.json)

The exact signed package keeps the previous certificate, version code 43, min API 26 and target API 36. [Original signed execution](signed-review-execution.json) identifies the actual installed APK and two processes. Earlier studies retain their own source and package identities and are not relabeled as this release.

- Read the self-contained Extent reports first; original captures, expected/actual values and diagnostics are embedded.
- Use the [archive inventory](receipt-archives.json) for independent offline reconciliation: [JVM XML](component-receipts.zip), [native receipts](native-receipts.zip) and [browser observations](web-receipts.zip). The APK is downloaded separately from the release asset and supplies `distribution.apk` when replaying the signed collection.
- The [GitHub release receipt](github-release.json) records the tag, source commit and published asset identity.
- [Preflight gate](preflight-gate.txt) · [Qualification gate](qualification-gate.txt) · [Release procedure](../../../docs/release/README.md). Only accepted evidence belongs in this edition.

## Publication

The live README route passed [public HTTP](public-download.json), [authenticated GitHub API](distribution-verification.json) and the [actual MCP browser download and report inspection](publication/browser-audit.html). Each complete file matches the qualified APK and passes ZIP CRC validation. [Browser receipt](publication/browser-download.json) distinguishes the observed anonymous browser from the authenticated API.

[RAG guidance](rag.txt) records affected owners. The first Pages attempt rejected an extra blank request row before deployment; the request was corrected and the real parser now has an executable governance test. The qualified static tree is unchanged. The catalog retains 0.18.0 only as an offline comparison.

[Publication execution identities](publication-governance-execution.json) retain the separate document/tool sources and replacement-proof fingerprints. [Retention](publication/retention.json) confirms one current GitHub release/tag; the previous asset and metadata remain recoverable outside the repository.

[Successful Pages run](https://github.com/crististefanita/chess/actions/runs/46317502470) deployed the same qualified static tree after the earlier provider failure and timeout. A fresh run used the final main identity; this success does not establish the cause of those earlier failures.
