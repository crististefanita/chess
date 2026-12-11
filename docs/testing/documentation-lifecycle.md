# Documentation and evidence lifecycle

The guide shows how a result moves from a check into the project or the local work archive. [Writing and navigation rules](../governance/README.md)

## Purpose and authority

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Where a verified result belongs
    accDescr: A check verifies the owner guide. Evidence for a live decision goes into the project. Exploratory results stay in the local work archive.
    Source["Live source"] -->|defines| Owner["Owner guide"]
    Owner -->|names| Guard["Executable check"]
    Guard -->|records| Result["Result"]
    Result -->|supports live| Project["Project evidence"]
    Result -->|explores| Archive["Local work archive"]
```

<details>
<summary><strong>Legend — behavior and evidence</strong></summary>

- Owner guides record behavior supported by the code and its tests. Active feedback records a reproducible gap and the criterion that would close it.
- Publish evidence for a reference baseline, an active regression or an accepted change. Keep an exploratory run whose result does not support one of those decisions in the local work archive.

</details>

<details>
<summary><strong>References — ownership and evidence</strong></summary>

- [Documentation governance](../governance/README.md)
- [Release procedure](../release/README.md)
- [RAG route catalog](../../release-tools/src/main/java/ro/atf/chess/release/rag/RagRouteCatalog.java)
- [Test execution index](execution/README.md#overview)
- [LangGraph evidence review](../release/README.md#langgraph-pilot)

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

Keep dates, source fingerprints, counts and interpretation with the execution. Use the [calibration evidence index](../../artifacts/engine/calibration/README.md) for verified baselines and the [qualification procedure](../release/README.md#qualification-and-publication) for release evidence.

For an active regression, commit the smallest replayable history with the expected behavior and its executable check. Keep exploratory patches, complete logs and inconclusive comparisons in the local work archive. An archived finding returns to active feedback after fresh reproduction on the current source.

## Verification boundaries

[Documentation governance](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) checks navigation and owner structure; [paired governance](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationPairGovernanceTest.java) checks EN/RO inventory, outline and targets. Semantic translation still requires review. Component success is not Android/Web rendering, APK qualification or a playing-strength promotion.
