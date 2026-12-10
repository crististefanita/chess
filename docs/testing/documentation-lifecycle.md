# Documentation and evidence lifecycle

[Writing and navigation rules](../governance/README.md) own document shape; this guide owns the lifecycle and authority of its information.

## Purpose and authority

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From source behavior to execution evidence
    accDescr: An owner records the behavior. Tests verify the contract and emit evidence. RAG points to guidance.
    Source["Live source"] -->|defines| Owner["Owner guide"]
    Rag["Advisory RAG"] -->|cites| Owner
    Owner -->|names| Guard["Executable check"]
    Guard -->|records| Evidence["Original receipt"]
```

<details>
<summary><strong>Legend — who owns each claim</strong></summary>

- The main README owns access and downloads. Stable behavior belongs in the architecture, board or release guide.
- Domain feedback keeps the open acceptance criterion and its owner.
- A project fixture or edition dossier keeps the original execution, including a rejected experiment where it explains the verdict.

</details>

<details>
<summary><strong>References — ownership and evidence</strong></summary>

- [Documentation governance](../governance/README.md)
- [Release procedure](../release/README.md)
- [RAG route catalog](../../release-tools/src/main/java/ro/atf/chess/release/rag/RagRouteCatalog.java)

</details>

## Working copies and synchronization

1. Identify the integration branch and base commit for each edition. Reserve the synchronization checkout for reconciliation and use a dedicated copy for each parallel change and its checks.
2. Compare claims with the source in the reviewed copy. Give each run its own build, Maven and evidence directories. The publication catalog identifies the APK by commit and digest. Record the version or state of the working copy separately.
3. Review the diff against the recorded base and verify the EN/RO pair before synchronization. Carry over the reviewed files and retain historical receipts with their original runs. [Edition checks](../release/README.md#bilingual-documentation)

## Feedback lifecycle

1. Compare the live source, the owner test and the technical guide.
2. Keep unmet criteria and partial acceptance in active feedback. Move confirmed reusable behavior into its owner. Remove completed checklist entries and archive the original receipts.
3. Put case IDs, lines, node counts and verdicts in the owning test data. From open feedback, link the executable case and keep the procedure reusable. [Native diagnostics](native-diagnostics.md)

[FeedbackLifecycleTest](../../atf-tests/src/test/java/ro/atf/chess/governance/feedback/FeedbackLifecycleTest.java) rejects explicit closed statuses and completed checklists in EN and RO. It preserves open failures, fenced examples and source-line diagnostics. Reproduce the behavior to establish closure.

## Hard and RAG authority

- **Hard selection.** Cite current priorities, component and transfer admission, and paired Elo before generic board guidance. Preserve the actual runtime selector and Basic/Advanced parity. [Hard feedback](../feedback/hard.md) · [Measurement protocol](hard-ab-elo.md) · [HardRagGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardRagGovernanceTest.java)
- **Separate verdicts.** Track move correctness, work saved, puzzle-route acceptance, independent transfer and measured Elo separately. Report `NOT_MEASURED` until qualified games supply Native Elo evidence.
- **EN/RO.** The shared catalog owns paths, selectors and ordered verification IDs. Edition text owns headings and localized prose. Pair review compares catalog and retriever bytes and includes localized Java guidance and the test-change registry, even for an unmapped advisory route. [Locale checks](../../atf-tests/src/test/java/ro/atf/chess/release/rag/RagLocaleGovernanceTest.java) · [Catalog tests](../../atf-tests/src/test/java/ro/atf/chess/release/rag/RagRouteCatalogTest.java)
- **Advisory evidence.** The optional LangGraph pilot compares the exact JVM plan and original Surefire receipts. APK and platform qualification use their own gates. [LangGraph pilot](../../release-tools/README.md#langgraph-pilot)

## Evidence storage and archived paths

Keep the date, source fingerprints, counts and interpretation of an execution with its evidence. The project guide explains the method and links to the [calibration evidence index](../../artifacts/engine/calibration/README.md).

The local laboratory stages builds and collects PGN, UCI and Extent while a result is under review. To open a live issue, commit the smallest replayable history, expected behavior, counterexample and oracle receipt or pinned project report. Any qualified release evidence follows the release catalog.

Use local archives for recovery and historical comparison. A new task needs reproduction on current source. Record its executable selector in the project owner before treating the finding as an open regression.

## Verification boundaries

[Documentation governance](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) checks navigation and owner structure; [paired governance](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationPairGovernanceTest.java) checks EN/RO inventory, outline and targets. Semantic translation still requires review. Component success is not Android/Web rendering, APK qualification or a playing-strength promotion.
