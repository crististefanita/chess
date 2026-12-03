# Documentation and evidence lifecycle

[Writing and navigation rules](../governance/README.md) own document shape; this guide owns the lifecycle and authority of its information.

## Purpose and authority

Use the live source to identify behavior, one owner document to state its contract, an executable guard to test it, and original evidence to record an execution. A generated report, a translated outline or an advisory RAG citation cannot replace another link in that chain.

| Information | Owner | Review question |
|---|---|---|
| Product entry and downloads | Project README | Can a user find the current game without internal test noise? |
| Stable behavior and boundaries | Architecture, board or release guide | Which source and guard implement the contract? |
| Unmet acceptance | Domain feedback | What still fails, who owns it and which observation closes it? |
| Execution and rejected experiments | Original external study or release evidence | Which source, settings, assertions and limitations support this verdict? |

## Feedback lifecycle

Before removing a ToDo, compare the live source, owner test and technical guide. Retain unmet criteria and partial acceptance. Move only reusable behavior to its normative owner; retain original evidence in its identified collection. A completed checklist or closed-status receipt does not remain an active backlog item.

The consumer-local [FeedbackLifecycleTest](../../atf-tests/src/test/java/ro/atf/chess/FeedbackLifecycleTest.java) adapts J0's lifecycle practice. It rejects explicit completed statuses/checklists in both languages and keeps source-line diagnostics. It preserves open failures and fenced examples. It does not determine whether an engine or UI defect was actually repaired.

Move source-bound Native witnesses to the [diagnostic reference](native-diagnostics.md); their original severity is not a new task ranking. Keep minimal compatibility links for retained references. Link and anchor governance must still pass after a move.

## Hard and RAG authority

Known Hard source/policy changes must cite [current priorities](../feedback/hard.md), component/transfer admission and paired Elo from the [measurement protocol](hard-ab-elo.md). Generic board checks alone are insufficient planning. [HardRagGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/HardRagGovernanceTest.java) covers real paths, deduplication, source hashes and missing-owner negatives.

RAG remains advisory: it selects guidance, not a passed test or a promoted engine. Separate move correctness, work savings, puzzle-route acceptance, independent transfer and measured Delta Elo. Preserve the actual runtime selector and Basic/Advanced parity. No new qualifying games means NOT_MEASURED; neither a wider budget nor Stockfish's rating supplies Native Elo.

Localized non-Markdown metadata also requires the EN/RO check, including Java guidance and the translated test-change registry. RAG reuses the pair gate's own localized-file inventory. [RagLocaleGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/RagLocaleGovernanceTest.java) preserves that obligation even when a file has no reviewed advisory route; ordinary shared code does not become translated code.

The shared RAG catalog owns selectors, document paths and ordered verification identifiers. Edition text supplies headings and prose with one placeholder for each identifier. Pair verification checks the bytes of the catalog and retriever in both branches. The locale checks reject missing placeholders and test that a changed owner or command breaks the pair. [Catalog](../../release-tools/src/main/java/ro/atf/chess/release/RagRouteCatalog.java) · [Catalog tests](../../atf-tests/src/test/java/ro/atf/chess/release/RagRouteCatalogTest.java)

## Evidence storage and archived paths

Builds and original measurements live under `C:\work\sah`, outside the source checkout. Each run identifies the source, dependencies, configuration, original assertions and necessary PGN/UCI data. Extent owns the human audit; separate raw files remain only when they support replay or diagnosis beyond the report.

After laboratory cleanup, an old absolute study path remains provenance, not a promise that the directory is still expanded. Consult that root's README and verified archive manifest; restore the selected original by its recorded hash. Keep the verdict and source unchanged. Replaying a historical receipt does not make it a new live experiment.

## Verification boundaries

[Documentation governance](../../atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java) checks navigation and owner structure; [paired governance](../../atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java) checks EN/RO inventory, outline and targets. Semantic translation still requires review. Component success is not Android/Web rendering, APK qualification or a playing-strength promotion.
