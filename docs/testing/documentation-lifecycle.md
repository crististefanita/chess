# Documentation and evidence lifecycle

[Writing and navigation rules](../governance/README.md) own document shape; this guide owns the lifecycle and authority of its information.

## Purpose and authority

Use the live source to identify behavior, one owner document to state its contract, an executable guard to test it, and original evidence to record an execution. A generated report, a translated outline or an advisory RAG citation cannot replace another link in that chain.

| Information | Owner | Review question |
|---|---|---|
| Product entry and downloads | Project README | Can a user find the current game without internal test noise? |
| Stable behavior and boundaries | Architecture, board or release guide | Which source and guard implement the contract? |
| Unmet acceptance | Domain feedback | What still fails, who owns it and which observation closes it? |
| Execution and rejected experiments | Portable project fixture or release evidence | Which source, settings, assertions and limitations support this verdict? |

## Feedback lifecycle

Before removing a ToDo, compare the live source, owner test and technical guide. Retain unmet criteria and partial acceptance. Move only reusable behavior to its normative owner; retain original evidence in its identified collection. A completed checklist or closed-status receipt does not remain an active backlog item.

The consumer-local [FeedbackLifecycleTest](../../atf-tests/src/test/java/ro/atf/chess/FeedbackLifecycleTest.java) adapts J0's lifecycle practice. It rejects explicit completed statuses/checklists in both languages and keeps source-line diagnostics. It preserves open failures and fenced examples. It does not determine whether an engine or UI defect was actually repaired.

Keep the [Native diagnostic procedure](native-diagnostics.md) independent of any run. Put case IDs, raw lines, node counts and verdicts in the owning test data. Link to that test from an open acceptance criterion.

## Hard and RAG authority

Known Hard source/policy changes must cite [current priorities](../feedback/hard.md), component/transfer admission and paired Elo from the [measurement protocol](hard-ab-elo.md). Generic board checks alone are insufficient planning. [HardRagGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/HardRagGovernanceTest.java) covers real paths, deduplication, source hashes and missing-owner negatives.

RAG remains advisory: it selects guidance, not a passed test or a promoted engine. Separate move correctness, work savings, puzzle-route acceptance, independent transfer and measured Delta Elo. Preserve the actual runtime selector and Basic/Advanced parity. No new qualifying games means NOT_MEASURED; neither a wider budget nor Stockfish's rating supplies Native Elo.

Localized non-Markdown metadata also requires the EN/RO check, including Java guidance and the translated test-change registry. RAG reuses the pair gate's own localized-file inventory. [RagLocaleGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/RagLocaleGovernanceTest.java) preserves that obligation even when a file has no reviewed advisory route; ordinary shared code does not become translated code.

The shared RAG catalog owns selectors, document paths and ordered verification identifiers. Edition text supplies headings and prose with one placeholder for each identifier. Pair verification checks the bytes of the catalog and retriever in both branches. The locale checks reject missing placeholders and test that a changed owner or command breaks the pair. [Catalog](../../release-tools/src/main/java/ro/atf/chess/release/RagRouteCatalog.java) · [Catalog tests](../../atf-tests/src/test/java/ro/atf/chess/release/RagRouteCatalogTest.java)

The optional [LangGraph pilot](../../release-tools/README.md#langgraph-pilot) reviews the exact JVM selection and original Surefire receipts. Qualification governs APK and platform evidence. A planning result leaves open criteria with their owners.

## Evidence storage and archived paths

The local laboratory stages builds and collects PGN, UCI and Extent while a result is under review. To open a live issue, commit the smallest replayable history, expected behavior, counterexample and oracle receipt or pinned project report. Any qualified release evidence follows the release catalog.

Use local archives for recovery and historical comparison. A new task needs reproduction on current source. Record its executable selector in the project owner before treating the finding as an open regression.

## Verification boundaries

[Documentation governance](../../atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java) checks navigation and owner structure; [paired governance](../../atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java) checks EN/RO inventory, outline and targets. Semantic translation still requires review. Component success is not Android/Web rendering, APK qualification or a playing-strength promotion.
