# Registrul schimbărilor de teste

## Pe scurt

Chess deține controalele pentru schimbările testelor și ale calificării sale. [Registrul YAML local](../testing/test-changes.yaml) este sursa executabilă. ATF J0 întreține biblioteca de guvernanță comună și controalele ei. [Governance Kit](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) · [Registrul J0](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md)

## Revizuirea unei schimbări

| Etapă | Ce se verifică | Sursă |
|---|---|---|
| Identificarea diff-ului | Alegeți un strămoș explicit prin SHA-ul Git complet. Verificați commiturile, indexul și fișierele de lucru, inclusiv căile protejate neadăugate sau ignorate. | [Domeniul Git](../../release-tools/src/main/java/ro/atf/chess/release/GitTestChanges.java) |
| Declararea controlului | Asociați fiecărei căi protejate existente și afectate un singur control pentru baza respectivă. Adăugările independente intră în suita care le deține. O redenumire se tratează ca ștergere și adăugare. | [Registrul local](../testing/test-changes.yaml) |
| Executarea probei | Alegeți cea mai mică metodă JUnit care păstrează contractul și detectează regresia. Salvați raportul Extent al reviziei și raportul separat al probei pe căi noi în afara checkout-ului. | [Comanda de execuție](../testing/README.md#schimbarea-testelor-față-de-o-bază-git) |
| Calificarea candidatului | Legați recepția de candidatul Git curat și de baza distinctă. Folosiți ghidul de release pentru restul dovezilor de calificare. | [Verificarea de release](../release/README.md#calificare-și-publicare) |

Verificați o bază nouă pe propriul ei diff protejat. Păstrați rezultatul original cu sursele și selectorii care l-au produs. O bază care include deja schimbarea nu cere o intrare nouă pentru ea.

```mermaid
flowchart LR
    accTitle: Revizuirea unei schimbări de test protejate
    accDescr: Diff-ul Git selectează controlul local. Proba JUnit produce rapoartele Extent și recepția de revizuire a candidatului.
    Diff["Bază Git și diff protejat"] -->|selectează| Control["Control YAML local"]
    Control -->|identifică| Method["Metodă JUnit exactă"]
    Method -->|produce| Extent["Probă Extent originală"]
    Extent -->|susține| Release["Calificarea candidatului"]
```

<details>
<summary><strong>Legendă — diff, control și probă</strong></summary>

- Baza și calea exactă determină controlul eligibil.
- Metoda JUnit protejează regula și consemnează aserțiunile în Extent.
- Calificarea candidatului folosește recepția de revizuire alături de celelalte dovezi cerute pentru release.

</details>

## Controale înregistrate

Cele mai recente intrări se deschid individual. Intrările anterioare sunt grupate la finalul registrului. După editarea [sursei YAML locale](../testing/test-changes.yaml), regenerați pagina cu [scriptul registrului](../../scripts/render-test-change-register.cjs).

```powershell
node scripts/render-test-change-register.cjs
node scripts/render-test-change-register.cjs --check
```

<!-- test-change-register:start -->

<details>
<summary><strong>CHESS-NATIVE-HARD-ALEKHINE-ORACLE</strong></summary>

```yaml
testChanges:
  - id: CHESS-NATIVE-HARD-ALEKHINE-ORACLE
    base: "6f82d5d790de28d6df18d3b5ad0fa6d079b4a959"
    from: atf-tests/src/test/java/ro/atf/chess/HardLearningWitnesses.java
    replacement: atf-tests/src/test/java/ro/atf/chess/NativeHardDiagnosticTest.java
    test: ro.atf.chess.NativeHardDiagnosticTest#alekhineReceiptRequiresTheExactPositionAndBothQualityOracles
    contract: "Retain the original loss and reject unknown or foreign alternatives while grading independently measured choices at H17 and H19."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-PROMOTION-GUIDE-OWNER</strong></summary>

```yaml
testChanges:
  - id: CHESS-PROMOTION-GUIDE-OWNER
    base: "64887826e8619ad1964368a1c86e0c3f0b66bc15"
    from: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    test: ro.atf.chess.UiPromotionGateTest#authenticatedAdapterRequiresAdmissionBeforeNetworkUse
    contract: "Require the same preflight order and verify the actual citation to the relocated Android promotion guide."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-BOLD-MARKDOWN-DIAGRAMS</strong></summary>

```yaml
testChanges:
  - id: CHESS-BOLD-MARKDOWN-DIAGRAMS
    base: "64887826e8619ad1964368a1c86e0c3f0b66bc15"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.governance.documentation.MarkdownDiagramGovernanceTest#typeCheckingPreservesTheExistingEdgeAndLegendRequirements
    contract: "Use a canonical bold title in the fixture and retain the independent edge, type, and legend checks."
    allowDelete: false
```

</details>

<details>
<summary><strong>Controale anterioare</strong></summary>

```yaml
testChanges:
  - id: CHESS-DOCUMENTATION-GROUP-SIZE
    base: "53ca065c05be70b4c1ce95f10fae47dea0e7b01e"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#documentationStaysInSmallIndexedGroups
    contract: "Check indexed groups and the maximum of eight entries over the relocated documentation tree."
    allowDelete: false

  - id: CHESS-STRATEGY-VISIBLE-PROSE
    base: "26ab88917ce255e90b71b7905937c228f6f88735"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#testingAndGovernanceGuidesKeepBriefVisibleProse
    contract: "Keep both orientation guides readable using the shared Governance Kit prose diagnostics."
    allowDelete: false

  - id: CHESS-PUBLISHED-EVIDENCE-NAVIGATION
    base: "60df29a270e1e15b33364b191c49fd78bfadb4c5"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#publishedEditionIndexesEveryRetainedEvidenceFile
    contract: "Check current edition navigation and reject unindexed evidence files without modifying frozen release reports."
    allowDelete: false

  - id: CHESS-OPENING-FLOW-DOCUMENTATION
    base: "1fd4f2729a3bee2fe1b4765fbebeb4f956141cc2"
    from: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    test: ro.atf.chess.GameFlowDocumentationGovernanceTest#theOpeningGuideNamesTheSmallHintAndReplayComparisons
    contract: "Check the three paired opening selectors and their literal Extent assertions in the owning methods."
    allowDelete: false

  - id: CHESS-OPENING-REPLAY-ISOLATED-PROOF
    base: "1fd4f2729a3bee2fe1b4765fbebeb4f956141cc2"
    from: atf-tests/src/test/java/ro/atf/chess/OpeningLessonTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningLessonTest.java
    test: ro.atf.chess.OpeningLessonTest#reviewingPausesPendingRepliesAndReplayingStartsAtTheSelectedPosition
    contract: "Retain the pending-reply assertions and verify replay from a nonzero ply on a minimal lesson fixture."
    allowDelete: false

  - id: CHESS-PUZZLE-FLOW-DOCUMENTATION
    base: "1ccf5c74e45182d8bb1788b26d7420daf5f7f6dc"
    from: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    test: ro.atf.chess.GameFlowDocumentationGovernanceTest#thePuzzleGuideNamesTheSmallHintAndNextComparisons
    contract: "Verifică pașii problemelor, selectorii de componentă și etichetele exacte Extent prin guvernanța existentă a ghidului."
    allowDelete: false

  - id: CHESS-PUZZLE-NEXT-ISOLATED-PROOF
    base: "1ccf5c74e45182d8bb1788b26d7420daf5f7f6dc"
    from: atf-tests/src/test/java/ro/atf/chess/QuestProgressTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/QuestProgressTest.java
    test: ro.atf.chess.QuestProgressTest#unlocksNextOnlyForTheCurrentSolve
    contract: "Verifică deblocarea prin patru ID-uri, inclusiv o rezolvare din alt capitol și blocarea la următoarea problemă."
    allowDelete: false

  - id: CHESS-MATCH-STORE-ARCHIVE-RECOVERY
    base: "c6627ec8b012b07f9fcc9f3c9a82524d55723206"
    from: atf-tests/src/test/java/ro/atf/chess/MatchStoreRecoveryTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchStoreRecoveryTest.java
    test: ro.atf.chess.MatchStoreRecoveryTest#reopensPortableArchivesWhenTheIndexIsMissingOrDamaged
    contract: "Verifică recuperarea arhivei portabile după coruperea indexului, păstrarea intrărilor și repetarea scrierii cu limita de retenție."
    allowDelete: false

  - id: CHESS-MATCH-STORE-ARCHIVE-KEY-SNAPSHOT
    base: "c6627ec8b012b07f9fcc9f3c9a82524d55723206"
    from: atf-tests/src/test/java/ro/atf/chess/MemoryPreferences.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchStoreRecoveryTest.java
    test: ro.atf.chess.MatchStoreRecoveryTest#aRejectedArchiveRepairPreservesAllResultsForRetry
    contract: "Citește snapshotul cheilor de preferințe la listarea și reîncercarea unei arhive cu index ilizibil."
    allowDelete: false

  - id: CHESS-MATCH-STORE-COVERAGE-PROFILE
    base: "4cd2851282c9298f94510720b3d3ac943a0c6ad8"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchStoreCoverageGovernanceTest.java
    test: ro.atf.chess.MatchStoreCoverageGovernanceTest#checkedInProfileKeepsThePersistenceMeasureOptInAndOwned
    contract: "Păstrează suita implicită și guvernează lotul MatchStore opțional, clasa exactă, datele proaspete și pragul de acoperire."
    allowDelete: false

  - id: CHESS-STOCKFISH-NODE-LIFECYCLE
    base: "de51c176db58504ff265628da5c5f1e550d318f1"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java
    test: ro.atf.chess.ChessWebStockfishTransportTest#nativeNodeAssertionsAreAuditableInExtent
    contract: "Keep the original Stockfish case inventory, JVM selectors, optional bundle guard, deadlines, TAP rows and original process outcomes."
    allowDelete: false

  - id: CHESS-NODE-INVOCATION-CONFIG
    base: "de51c176db58504ff265628da5c5f1e550d318f1"
    from: atf-tests/src/test/java/ro/atf/chess/audit/node/NodeComponentRun.java
    replacement: atf-tests/src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java
    test: ro.atf.chess.audit.node.NodeComponentRunTest#preparesOrderedScriptsAndPreservesTheOptionalBundleArgument
    contract: "Pass ordered script arguments and the optional bundle value verbatim while the run ID and redirected output stay owned by the shared runner."
    allowDelete: false

  - id: CHESS-NODE-OPTIONAL-INPUT-COMPONENT
    base: "de51c176db58504ff265628da5c5f1e550d318f1"
    from: atf-tests/src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java
    test: ro.atf.chess.audit.node.NodeComponentRunTest#preparesOrderedScriptsAndPreservesTheOptionalBundleArgument
    contract: "Keep a direct component check for ordered scripts, optional environment, run identity and capture."
    allowDelete: false

  - id: CHESS-NODE-LIFECYCLE-LAYOUT
    base: "642edd8a0bd9898d78a5b0136ba8176e61b9d4cc"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisLayoutTest.java
    test: ro.atf.chess.ChessWebAnalysisLayoutTest#analysisKeepsItsBoardAndControlsTogether
    contract: "Keep the original Node layout case inventory, selector and Extent verdict with shared deadline and cleanup."
    allowDelete: false

  - id: CHESS-NODE-LIFECYCLE-PAGES
    base: "642edd8a0bd9898d78a5b0136ba8176e61b9d4cc"
    from: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    test: ro.atf.chess.PagesWorkflowComponentTest#actualDeploymentScriptBindsTheUploadAndFailsClosedWithoutPublishingFalseSuccess
    contract: "Keep the original Node Pages case inventory, selector and Extent verdict with shared deadline and cleanup."
    allowDelete: false

  - id: CHESS-NODE-LIFECYCLE-BAR
    base: "642edd8a0bd9898d78a5b0136ba8176e61b9d4cc"
    from: atf-tests/src/test/java/ro/atf/chess/EvaluationBarScaleTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/EvaluationBarScaleTest.java
    test: ro.atf.chess.EvaluationBarScaleTest#renderedWebTrackPreservesTheScaleAndOrientationWithAuditedAssertions
    contract: "Preserve the evaluation bar's real Node component, exact selector, TAP assertions and original PASS and FAIL rows under the shared lifecycle."
    allowDelete: false

  - id: CHESS-EVALUATION-TERMINAL-SHIFT-LEFT
    base: "642edd8a0bd9898d78a5b0136ba8176e61b9d4cc"
    from: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    test: ro.atf.chess.MatchEvaluationTest#terminalScaleRejectsAnActiveGameAndCentersEachDraw
    contract: "Verify directly that an active game cannot reach the terminal scale and each finalized draw centers the track."
    allowDelete: false

  - id: CHESS-NODE-RECEIPT-TRANSPORT
    base: "721ba445e97d911461fc6a69a18728cd28e87bbc"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java
    test: ro.atf.chess.ChessWebStockfishTransportTest#refusesForeignEmptyAndReplacedReceipts
    contract: "Keep original case selectors, TAP rows, process outcomes and optional evidence while moving the receipt reader into its audit package."
    allowDelete: false

  - id: CHESS-NODE-RECEIPT-LAYOUT
    base: "721ba445e97d911461fc6a69a18728cd28e87bbc"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisLayoutTest.java
    test: ro.atf.chess.ChessWebAnalysisLayoutTest#analysisKeepsItsBoardAndControlsTogether
    contract: "Keep original case selectors, TAP rows, process outcomes and optional evidence while moving the receipt reader into its audit package."
    allowDelete: false

  - id: CHESS-NODE-RECEIPT-BAR
    base: "721ba445e97d911461fc6a69a18728cd28e87bbc"
    from: atf-tests/src/test/java/ro/atf/chess/EvaluationBarScaleTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/EvaluationBarScaleTest.java
    test: ro.atf.chess.EvaluationBarScaleTest#renderedWebTrackPreservesTheScaleAndOrientationWithAuditedAssertions
    contract: "Keep original case selectors, TAP rows, process outcomes and optional evidence while moving the receipt reader into its audit package."
    allowDelete: false

  - id: CHESS-NODE-RECEIPT-PAGES
    base: "721ba445e97d911461fc6a69a18728cd28e87bbc"
    from: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    test: ro.atf.chess.PagesWorkflowComponentTest#actualDeploymentScriptBindsTheUploadAndFailsClosedWithoutPublishingFalseSuccess
    contract: "Keep original case selectors, TAP rows, process outcomes and optional evidence while moving the receipt reader into its audit package."
    allowDelete: false

  - id: CHESS-PAGES-UNIT-DIAGNOSTICS
    base: "c8ea197d0bdb2300cecc729f04edb21ec552d540"
    from: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    test: ro.atf.chess.PagesWorkflowComponentTest#actualDeploymentScriptBindsTheUploadAndFailsClosedWithoutPublishingFalseSuccess
    contract: "Keep exact upload identity, pins, timeouts and cancellation. Execute direct Node policy tests and admit their original assertion rows into Extent, with bounded and secret-safe failure details."
    allowDelete: false

  - id: CHESS-AUDIT-EXTRACTION-01
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/Checks.java
    replacement: atf-tests/src/test/java/ro/atf/chess/audit/contract/AuditApiComponentTest.java
    test: ro.atf.chess.audit.contract.AuditApiComponentTest#recordsComparisonsRejectionsAndOriginalVerdicts
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: false

  - id: CHESS-AUDIT-EXTRACTION-02
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/ExtentAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ExtentGovernanceTest.java
    test: ro.atf.chess.ExtentGovernanceTest#extentReflectsRealJUnitOutcomesAndKeepsTheAssertionRows
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: false

  - id: CHESS-AUDIT-EXTRACTION-03
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/MarkdownVisualContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.governance.documentation.MarkdownDiagramGovernanceTest#typeCheckingPreservesTheExistingEdgeAndLegendRequirements
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: true

  - id: CHESS-AUDIT-EXTRACTION-04
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/DiagramLegendContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#rejectsEmptyOrStructurallyIncompleteLegends
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: true

  - id: CHESS-AUDIT-EXTRACTION-05
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/MarkdownDiagramGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.governance.documentation.MarkdownDiagramGovernanceTest#supportedDiagramsRetainTheirExplainedExecutableContent
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: true

  - id: CHESS-AUDIT-EXTRACTION-06
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/DiagramLegendContractTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#rejectsProseTablesAndCodeAtTheirActualSourceLine
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: true

  - id: CHESS-AUDIT-EXTRACTION-07
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#currentDocumentationResolvesEveryLocalTargetAndHeading
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: false

  - id: CHESS-AUDIT-EXTRACTION-08
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationRoutingTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationRoutingTest.java
    test: ro.atf.chess.DocumentationRoutingTest#diagramChangesSelectTheSameGuardAsTheProjectScan
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: false

  - id: CHESS-AUDIT-EXTRACTION-09
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: false

  - id: CHESS-AUDIT-EXTRACTION-10
    base: "3bfdf5a73482058d378d025bb34101dcd6a82465"
    from: atf-tests/src/test/java/ro/atf/chess/TestChangeProof.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AuditBoundaryGovernanceTest.java
    test: ro.atf.chess.AuditBoundaryGovernanceTest#replacementProofCanUseAPublicAuditConsumer
    contract: "Păstrați aserțiunile și ciclul Extent la extragerea API-ului de audit și a guvernanței diagramelor; păstrați cele douăsprezece metode în suita primară unică și verificați eșecurile și dovada înlocuirii prin ambele API-uri."
    allowDelete: false

  - id: CHESS-SCHEMATIC-DIAGRAM-LEGENDS
    base: "43078942be5c82993bd04dd6ca58f76a774b3be8"
    from: atf-tests/src/test/java/ro/atf/chess/MarkdownDiagramGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.MarkdownDiagramGovernanceTest#supportedDiagramsRetainTheirExplainedExecutableContent
    contract: "Întăriți fixture-urile valide prin bullets de responsabilitate; păstrați tipurile, conținutul, etichetele și legendele adiacente. Adăugați negative independente pentru legende goale, neînchise, imbricate și în proză, cu linia sursei."
    allowDelete: false

  - id: CHESS-AUTOMATION-STACK-OWNERS
    base: "3055e956a94b0207352e50ac441591c5a5196ab5"
    from: atf-tests/src/test/java/ro/atf/chess/ReadmeStackGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReadmeStackGovernanceTest.java
    test: ro.atf.chess.ReadmeStackGovernanceTest#rootStackAndOwnerMapAgreeWithTheActualBuildDeclarations
    contract: "Documentează PowerShell, Git/Releases și Actions/Pages din sursele reale; respinge tehnologiile omise și înlocuirea ownerilor pentru workflow, cerere sau livrare, păstrând toate controalele de build și dependențe."
    allowDelete: false

  - id: CHESS-DOCUMENTATION-PROJECT-NAME
    base: "d62bbf01ed7fda8611c149a1ab5b88a33593bb76"
    from: atf-tests/src/test/java/ro/atf/chess/ProjectDocumentationIdentityTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ProjectDocumentationIdentityTest.java
    test: ro.atf.chess.ProjectDocumentationIdentityTest#activeGuidesUseTheCurrentRepositoryIdentity
    contract: "Ghidurile curente folosesc chess sau Chess Lab în text, rute și ancore; resping vechile nume de depozit și etichetele de proiect, păstrând identificatorii opaci de semnare și dovezile imuabile."
    allowDelete: false

  - id: CHESS-LIB-PROVENANCE-LOCATION
    base: "de5324e6900685ff2c5526ada0dfd297739fd2ab"
    from: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    test: ro.atf.chess.PlatformLibraryProvenanceTest#publishedPairsKeepTheProducerBytes
    contract: "Păstrează un singur manifest în lib și respinge o copie la rădăcina proiectului; menține verificările SHA-256 ale celor zece fișiere și ale POM-urilor incluse."
    allowDelete: false

  - id: CHESS-LIB-PROVENANCE-RAG
    base: "de5324e6900685ff2c5526ada0dfd297739fd2ab"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#libraryPackagingMetadataRoutesToItsLocalAuditOwner
    contract: "Dirijează manifestul din lib către guvernanța bibliotecilor și proveniența binară și semnalează vechea cale de la rădăcină pentru revizuire, fără citări depășite."
    allowDelete: false

  - id: CHESS-0181-PROMOTION-ROW-REVIEW
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    test: ro.atf.chess.UiPromotionGateTest#nativeScalarArraysReconcileWithoutAcceptingChangedValues
    contract: "Păstrează toate controalele negative ale admiterii și adaugă ordinea rândurilor native originale și reconcilierea previzualizării JSON scalare; respinge valorile și spațierea textului liber schimbate fără rescrierea recepțiilor native."
    allowDelete: false

  - id: CHESS-0181-COMPACT-QUALIFICATION-IDENTITY
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidNativeRunIdentityTest.java
    test: ro.atf.chess.AndroidNativeRunIdentityTest#signedScopesShareOnlyAnExplicitValidatedRunAndStandaloneProbesStayFresh
    contract: "Allow explicitly qualified signed compact scopes to preserve the same original run as Game Review, while standalone probes retain fresh IDs and malformed IDs fail before instrumentation."
    allowDelete: false

  - id: CHESS-0181-VERSION-POM-XML
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    test: ro.atf.chess.ReleaseVersionIdentityTest#candidateMetadataAgreesAcrossTheReactorAndAndroid
    contract: "Align the patch version across Maven and Android and preserve monotonic package upgrade metadata; retain existing suites, dependencies and signing policy."
    allowDelete: false

  - id: CHESS-0181-VERSION-RELEASE-TOOLS-POM-XML
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: release-tools/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    test: ro.atf.chess.ReleaseVersionIdentityTest#candidateMetadataAgreesAcrossTheReactorAndAndroid
    contract: "Align the patch version across Maven and Android and preserve monotonic package upgrade metadata; retain existing suites, dependencies and signing policy."
    allowDelete: false

  - id: CHESS-0181-VERSION-ATF-TESTS-POM-XML
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    test: ro.atf.chess.ReleaseVersionIdentityTest#candidateMetadataAgreesAcrossTheReactorAndAndroid
    contract: "Align the patch version across Maven and Android and preserve monotonic package upgrade metadata; retain existing suites, dependencies and signing policy."
    allowDelete: false

  - id: CHESS-0181-VERSION-ANDROID-APP-BUILD-GRADLE
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    test: ro.atf.chess.ReleaseVersionIdentityTest#candidateMetadataAgreesAcrossTheReactorAndAndroid
    contract: "Align the patch version across Maven and Android and preserve monotonic package upgrade metadata; retain existing suites, dependencies and signing policy."
    allowDelete: false

  - id: CHESS-APK-REVIEW-DURABLE-ROUTING
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidStockfishCoachingTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidStockfishCoachingTest.java
    test: ro.atf.chess.AndroidStockfishCoachingTest#coachingRoutesCannotFallBackToTheNativeOpponentKernel
    contract: "Require the stable game ID and durable external adapter; retain native-fallback, opponent-isolation and cancellation guards."
    allowDelete: false

  - id: CHESS-APK-REVIEW-RESTART-NATIVE
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReviewParityEvidenceTest.java
    test: ro.atf.chess.AndroidReviewParityEvidenceTest#missingOrRewrittenNativeAssertionsCannotBecomeAPass
    contract: "Add isolated Stockfish review collection/restart phases without replacing legacy native scenarios; require original assertions, history, UCI, APK, process identity and screenshot before Extent PASS."
    allowDelete: false

  - id: CHESS-PAGES-EXACT-RECEIPT
    base: "ba517de143c320a245bf19fd1b2d1fadbd02b4f2"
    from: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    test: ro.atf.chess.PagesWorkflowComponentTest#actualDeploymentScriptBindsTheUploadAndFailsClosedWithoutPublishingFalseSuccess
    contract: "Use the exact current upload ID with validated run identity, OIDC, bounded status polling and cancellation; preserve immutable static evidence"
    allowDelete: false

  - id: CHESS-GRADUAL-EVALUATION-1
    base: "2804e02aecac6ba809eb0ba4b29711cc28791bd9"
    from: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    test: ro.atf.chess.MatchEvaluationTest#mapsEvaluationToTheBarWithEqualAndTerminalPositions
    contract: "Use a shared gradual visual advantage scale; preserve raw engine scores, WDL, perspective and terminal outcomes"
    allowDelete: false

  - id: CHESS-GRADUAL-EVALUATION-2
    base: "2804e02aecac6ba809eb0ba4b29711cc28791bd9"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidStockfishCoachingTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidStockfishCoachingTest.java
    test: ro.atf.chess.AndroidStockfishCoachingTest#barUsesTheSharedAdvantageScaleAndPreservesObservedWdl
    contract: "Use a shared gradual visual advantage scale; preserve raw engine scores, WDL, perspective and terminal outcomes"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-1
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-2
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-3
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-4
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: atf-tests/src/test/java/ro/atf/chess/ProjectDocumentationIdentityTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ProjectDocumentationIdentityTest.java
    test: ro.atf.chess.ProjectDocumentationIdentityTest#activeGuidesUseTheCurrentRepositoryIdentity
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-5
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: atf-tests/src/test/java/ro/atf/chess/PublishedReleaseArchiveTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PublishedReleaseArchiveTest.java
    test: ro.atf.chess.PublishedReleaseArchiveTest#ragSelectsLocalDeliveryVerificationForPublicationChanges
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-6
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#signingRecoveryUsesTheProtectedIdentityAndExplicitlyGatesRotation
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-7
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#projectSigningRecordIsRelativeAndContainsNoPlaintextPassword
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: false

  - id: CHESS-RELEASE-MODULE-8
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: scripts/Initialize-J7Signing.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: true

  - id: CHESS-RELEASE-MODULE-9
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: scripts/verify-signing-continuity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: true

  - id: CHESS-RELEASE-MODULE-10
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: scripts/verify-authenticated-download.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: true

  - id: CHESS-RELEASE-MODULE-11
    base: "f33838dfd83d839f68fee860dc74c93904c5bb4c"
    from: scripts/sync-published-release.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Extrage JAR-ul de release și adaptoarele; păstrează identitatea, dovezile imuabile și independența buildurilor jocului"
    allowDelete: true

  - id: CHESS-LOCAL-RELEASE-DELIVERY
    base: "74b52690af33b241acd67393b095c2de161bb532"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#ragRetrievesOnlyAffectedGuidanceAndVerifiesTheAnchor
    contract: "Păstrează downloadul final din README și adaugă livrarea locală verificată obligatorie drept pasul nouă"
    allowDelete: false

  - id: CHESS-LIVE-DOC-RO
    base: "2c25cdbc38f5edd17008829dffca38a8d12a07c7"
    from: atf-tests/src/test/java/ro/atf/chess/HardDocumentationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HardDocumentationTest.java
    test: ro.atf.chess.HardDocumentationTest#currentFeedbackRoutesToTheOrderedProcessAndSeparateCoachingOwner
    contract: "Păstrează regresiile originale și adaugă controalele live de documentație și identitate a arhivei"
    allowDelete: false

  - id: CHESS-LIVE-AUDIT-RO
    base: "2c25cdbc38f5edd17008829dffca38a8d12a07c7"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    test: ro.atf.chess.LearningGameAuditTest#optionalNativeMetadataPreservesLegacyBytesAndNewObservations
    contract: "Păstrează regresiile originale și adaugă controalele live de documentație și identitate a arhivei"
    allowDelete: false

  - id: CHESS-DISTINCT-COHORT-1-RO
    base: "2c25cdbc38f5edd17008829dffca38a8d12a07c7"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Păstrează lotul complet anterior cu rădăcini distincte când orizontul nou repetă o mutare; califică APK-ul corectat"
    allowDelete: false

  - id: CHESS-DISTINCT-COHORT-2-RO
    base: "2c25cdbc38f5edd17008829dffca38a8d12a07c7"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Păstrează lotul complet anterior cu rădăcini distincte când orizontul nou repetă o mutare; califică APK-ul corectat"
    allowDelete: false

  - id: CHESS-DISTINCT-COHORT-3-RO
    base: "2c25cdbc38f5edd17008829dffca38a8d12a07c7"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Păstrează lotul complet anterior cu rădăcini distincte când orizontul nou repetă o mutare; califică APK-ul corectat"
    allowDelete: false

  - id: CHESS-DISTINCT-COHORT-4-RO
    base: "2c25cdbc38f5edd17008829dffca38a8d12a07c7"
    from: atf-tests/src/test/java/ro/atf/chess/StockfishCoachingComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/StockfishCoachingComponentTest.java
    test: ro.atf.chess.StockfishCoachingComponentTest#completedRoundsDoNotMixWithPartialOrBoundedHorizons
    contract: "Păstrează lotul complet anterior cu rădăcini distincte când orizontul nou repetă o mutare; califică APK-ul corectat"
    allowDelete: false

  - id: CHESS-LITE-ANALYSIS-INVENTORY-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    test: ro.atf.chess.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-ANDROID-CONFIG-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-ROOT-POM-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-TEST-POM-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-NATIVE-PROBE-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidStockfishSanityEvidenceTest.java
    test: ro.atf.chess.AndroidStockfishSanityEvidenceTest#rawUciMustRetainTheSameHistoricalPositionBudgetRootAndExactOutput
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-PROOF-BOUNDARY-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#androidConsumersKeepUnavailableExternalEvidenceDistinctFromGameOver
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-REPLAY-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/HintReplayPresentationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintReplayPresentationTest.java
    test: ro.atf.chess.HintReplayPresentationTest#calculatedAndTheoryHintsShareTheFullscreenNativeAdapter
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-AUDIT-CODEC-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    test: ro.atf.chess.LearningGameAuditTest#optionalNativeMetadataPreservesLegacyBytesAndNewObservations
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-AUDIT-FIXTURE-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    test: ro.atf.chess.LearningGameAuditTest#optionalNativeMetadataPreservesLegacyBytesAndNewObservations
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-NAVIGATION-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/NavigationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/NavigationGovernanceTest.java
    test: ro.atf.chess.NavigationGovernanceTest#androidMatchHistoryUsesTheExternalOwnerAndReleasesItOnClose
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-OPENING-REFERENCE-ROOTS-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/OpeningReferenceComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningReferenceComponentTest.java
    test: ro.atf.chess.OpeningReferenceComponentTest#opponentRootsAreTheStoredCloseStockfishLinesForThatExactHistory
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-OPENING-VARIETY-ROOTS-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/OpeningVarietyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningVarietyTest.java
    test: ro.atf.chess.OpeningVarietyTest#coveredOpponentChoicesRotateOnlyAmongMeasuredStockfishRoots
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-TEAVM-JAVA17-COLLECTION-API-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/TeaVmPortabilityGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/TeaVmPortabilityGovernanceTest.java
    test: ro.atf.chess.TeaVmPortabilityGovernanceTest#governanceRejectsCollectionMethodsOutsideTheTeaVmJava17Target
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-STOCKFISH-RAG-ROUTES-RO
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#ragRoutesWebStockfishChangesToPinnedEngineEvidence
    contract: "Păstrează contractul acceptat și verifică independent analiza Stockfish Lite, metadatele originale și izolarea adversarului nativ"
    allowDelete: false

  - id: CHESS-LITE-RO-BASELINE-35
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/Checks.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java
    test: ro.atf.chess.ChessWebStockfishTransportTest#compiledPortsRunTheRealShippedEngine
    contract: "Păstrează verificările originale și reconcilierea lor cu inventarul suitei și dovezile sursei compilate"
    allowDelete: false

  - id: CHESS-LITE-RO-BASELINE-38
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebParityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    test: ro.atf.chess.MatchAnalysisParityTest#nativeModelProjectsTheDisplayedMatchFrame
    contract: "Păstrează verificările originale și reconcilierea lor cu inventarul suitei și dovezile sursei compilate"
    allowDelete: false

  - id: CHESS-LITE-RO-BASELINE-41
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    test: ro.atf.chess.ChessWebStudyShellTest#sharedBoardWorksWithMockControls
    contract: "Păstrează verificările originale și reconcilierea lor cu inventarul suitei și dovezile sursei compilate"
    allowDelete: false

  - id: CHESS-LITE-RO-BASELINE-53
    base: "e0a4faa433881475066b9cb75f3e060bcf57d751"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Păstrează verificările originale și reconcilierea lor cu inventarul suitei și dovezile sursei compilate"
    allowDelete: false

  - id: CHESS-MATCH-OPENING-FIXTURE-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    test: ro.atf.chess.MatchAnalysisParityTest#nativeModelProjectsTheDisplayedMatchFrame
    contract: "Pornește fiecare caz comun nativ/Web cu deschiderea declarată și păstrează verificările checkpointului, analizei și redării"
    allowDelete: false

  - id: CHESS-MATCH-OPENING-DATA-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/src/test/resources/match-analysis-cases.json
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    test: ro.atf.chess.MatchAnalysisParityTest#nativeModelProjectsTheDisplayedMatchFrame
    contract: "Declară explicit proveniența deschiderii, păstrând fiecare cadru așteptat independent"
    allowDelete: false

  - id: CHESS-SIGNER-CERTIFICATE-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#committedProjectCertificateMatchesPublishedIdentityAndRejectsTampering
    contract: "Păstrează certificatul proiectului egal cu manifestul și semnatarul APK-ului publicat; respinge certificatul sau manifestul substituit"
    allowDelete: false

  - id: CHESS-0162-ANDROID-VERSION-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Crește versiunea de corecție fără schimbarea SDK-ului, semnării sau limitei surselor comune"
    allowDelete: false

  - id: CHESS-0162-ROOT-POM-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Aliniază reactorul JVM cu ediția Android de corecție"
    allowDelete: false

  - id: CHESS-0162-TEST-POM-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Păstrează suita auditabilă la aceeași ediție de corecție ca APK-ul"
    allowDelete: false

  - id: CHESS-MENU-RUN-RUNNER-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ExtentGovernanceTest.java
    test: ro.atf.chess.ExtentGovernanceTest#nativeMenuRejectsMissingOrSubstitutedRunIdentity
    contract: "Leagă fazele native Saved și Finished de un singur ID generat și respinge marcajele lipsă sau substituite"
    allowDelete: false

  - id: CHESS-MENU-RUN-PUBLICATION-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ExtentGovernanceTest.java
    test: ro.atf.chess.ExtentGovernanceTest#nativeMenuRejectsMissingOrSubstitutedRunIdentity
    contract: "Cere marcajul nativ, identitatea execuției și rularea comună a meniurilor înainte de PASS în Extent"
    allowDelete: false

  - id: CHESS-MENU-RUN-NEGATIVE-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/src/test/java/ro/atf/chess/ExtentGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ExtentGovernanceTest.java
    test: ro.atf.chess.ExtentGovernanceTest#nativeMenuRejectsMissingOrSubstitutedRunIdentity
    contract: "Păstrează recepțiile negative și cauzele lor vizibile când ID-ul meniului lipsește sau este substituit"
    allowDelete: false

  - id: CHESS-MATCH-HISTORY-NATIVE-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchHistorySelectionTest.java
    test: ro.atf.chess.MatchHistorySelectionTest#sharedFixturesDescribeOnlyTheMoveProducingTheSelectedPosition
    contract: "Folosește eticheta mutării curente la pregătirea jocului AI și păstrează fiecare copil selectat în istoricul tablei de analiză"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "The reopened match analyzes its live position with the hint hidden"

  - id: CHESS-REVIEW-HEADER-FOCUS-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewFocusPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/NavigationGovernanceTest.java
    test: ro.atf.chess.NavigationGovernanceTest#titleAndBackFollowTheOpeningHeaderWithoutReplacingContextualMenus
    contract: "Păstrează recepția de focus și cere titlul Analizei pe întreaga lățime lângă Înapoi la text mărit"
    allowDelete: false

  - id: CHESS-REVIEW-HEADER-GOVERNANCE-RO
    base: "0a2d5b1487d9652aade04ea7903c304376e3acc2"
    from: atf-tests/src/test/java/ro/atf/chess/NavigationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/NavigationGovernanceTest.java
    test: ro.atf.chess.NavigationGovernanceTest#titleAndBackFollowTheOpeningHeaderWithoutReplacingContextualMenus
    contract: "Păstrează contractul comun al antetului și leagă lățimea Review Web de marginea inițială nativă"
    allowDelete: false

  - id: CHESS-OPENING-LANDSCAPE-NATIVE-RO
    base: "fe21dbac4cbdbd8741e42cc12a30efae14c79acf"
    from: atf-tests/src/test/java/ro/atf/chess/OpeningLessonTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningLessonTest.java
    test: ro.atf.chess.OpeningLessonTest#lessonBoardUsesLogicalProfilesAndFitsAfterLabelsAtEnlargedText
    contract: "Păstrează profilurile native portret și larg; adaugă încadrarea tablei și a celor două etichete în peisaj compact"
    allowDelete: false

  - id: CHESS-OPENING-LANDSCAPE-WEB-RO
    base: "fe21dbac4cbdbd8741e42cc12a30efae14c79acf"
    from: atf-tests/src/test/java/ro/atf/chess/BoardSizingGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/BoardSizingGovernanceTest.java
    test: ro.atf.chess.BoardSizingGovernanceTest#compactLandscapeOpeningUsesTheNativeBreakpointAndAnInternalDetailsScroller
    contract: "Păstrează proprietarul unic al dimensionării și cere pragul nativ și derularea internă pentru lecția Web alăturată"
    allowDelete: false

  - id: CHESS-OPENING-LANDSCAPE-SUITE-RO
    base: "fe21dbac4cbdbd8741e42cc12a30efae14c79acf"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Descoperă proba unică de browser pentru peisaj compact numai la intrarea explicită E2E"
    allowDelete: false

  - id: CHESS-WEB-PLAYWRIGHT-POM-RO
    base: "19567f248ed143975740c144211b534bf5bb017c"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Păstrează dependența browserului numai pentru teste și proba reală în afara suitelor offline"
    allowDelete: false

  - id: CHESS-WEB-PLAYWRIGHT-SUITES-RO
    base: "19567f248ed143975740c144211b534bf5bb017c"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Descoperă proba Playwright la intrarea explicită pentru browser și păstrează o singură suită primară pentru fiecare metodă offline"
    allowDelete: false

  - id: CHESS-ANALYSIS-CAPTURE-INVENTORY-RO
    base: "7e9eba6520e595abd706bd284c992bd831ff199a"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    test: ro.atf.chess.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser
    contract: "Păstrează fiecare aserțiune inventariată anterior pentru tabla Web de analiză și cere noul caz de componentă pentru capturile semimutării selectate și golirea redării"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-NATIVE-EN
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Mating Back restores the source window and board"

  - id: J7-ENLARGED-REPLAY-PUBLICATION-EN
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#signedIdentityRequiresTheInstalledBytesAndMatchingRealSigner
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-EN
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/capture/FramebufferProjection.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-CONTROL-EN
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-RUNNER-EN
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-NATIVE-RO
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Mating Back restores the source window and board"

  - id: J7-ENLARGED-REPLAY-PUBLICATION-RO
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#signedIdentityRequiresTheInstalledBytesAndMatchingRealSigner
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-RO
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/capture/FramebufferProjection.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-CONTROL-RO
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-RUNNER-RO
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-NATIVE-SOURCE-REPLAY-EN
    base: "529975c0f5b573a4cb53fec66a5f0ca7143864c6"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidSourceReplayReceiptTest.java
    test: ro.atf.chess.AndroidSourceReplayReceiptTest#requiresEachNativeGeometryAssertionAndTheActualProfile
    contract: "Retain existing native probes, update both source-side dialog calls and require twenty source, navigation, branch, return and viewport assertions in a dedicated native phase"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "AI hint reveal preserves the source board rectangle"

  - id: J7-NATIVE-SOURCE-REPORT-EN
    base: "529975c0f5b573a4cb53fec66a5f0ca7143864c6"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidSourceReplayReceiptTest.java
    test: ro.atf.chess.AndroidSourceReplayReceiptTest#requiresEachNativeGeometryAssertionAndTheActualProfile
    contract: "Retain every previous native publisher and fail closed for missing, substituted or duplicate replay assertions and incorrect profile metadata before publishing the six native runs"
    allowDelete: false

  - id: J7-NATIVE-SOURCE-RUNNER-EN
    base: "529975c0f5b573a4cb53fec66a5f0ca7143864c6"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidSourceReplayReceiptTest.java
    test: ro.atf.chess.AndroidSourceReplayReceiptTest#requiresEachNativeGeometryAssertionAndTheActualProfile
    contract: "Retain all existing phases, shared lease and cleanup; add a focused EN/RO three-profile replay phase with twenty mandatory checks and restore the original display in finally"
    allowDelete: false

  - id: J7-NATIVE-SOURCE-REPLAY-RO
    base: "1d0c2c92f44790e2be6221ef7a6b1295f5e9a7ad"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidSourceReplayReceiptTest.java
    test: ro.atf.chess.AndroidSourceReplayReceiptTest#requiresEachNativeGeometryAssertionAndTheActualProfile
    contract: "Retain existing native probes, update both source-side dialog calls and require twenty source, navigation, branch, return and viewport assertions in a dedicated native phase"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "AI hint reveal preserves the source board rectangle"

  - id: J7-NATIVE-SOURCE-REPORT-RO
    base: "1d0c2c92f44790e2be6221ef7a6b1295f5e9a7ad"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidSourceReplayReceiptTest.java
    test: ro.atf.chess.AndroidSourceReplayReceiptTest#requiresEachNativeGeometryAssertionAndTheActualProfile
    contract: "Retain every previous native publisher and fail closed for missing, substituted or duplicate replay assertions and incorrect profile metadata before publishing the six native runs"
    allowDelete: false

  - id: J7-NATIVE-SOURCE-RUNNER-RO
    base: "1d0c2c92f44790e2be6221ef7a6b1295f5e9a7ad"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidSourceReplayReceiptTest.java
    test: ro.atf.chess.AndroidSourceReplayReceiptTest#requiresEachNativeGeometryAssertionAndTheActualProfile
    contract: "Retain all existing phases, shared lease and cleanup; add a focused EN/RO three-profile replay phase with twenty mandatory checks and restore the original display in finally"
    allowDelete: false

  - id: J7-REPLAY-SOURCE-EN
    base: "aecf2b013fd4d49fc63395593ca00f0e70a828d1"
    from: atf-tests/src/test/java/ro/atf/chess/HintReplayPresentationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReplayBoardLayoutTest.java
    test: ro.atf.chess.ReplayBoardLayoutTest#nativeOwnersPassTheMeasuredBoardAtTheTimeOfOpening
    contract: "Retain legal replay, independent branches and shared native surface checks; require actual source geometry at opening for calculated, theory and mating previews"
    allowDelete: false

  - id: J7-REPLAY-VIEWPORT-EN
    base: "aecf2b013fd4d49fc63395593ca00f0e70a828d1"
    from: atf-tests/src/test/java/ro/atf/chess/BoardSizingGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/BoardSizingGovernanceTest.java
    test: ro.atf.chess.BoardSizingGovernanceTest#explanationsScrollInsideTheViewportWithoutSqueezingTheSquare
    contract: "Keep the Analysis reference and 48 px controls; replace document growth with an internal explanation viewport, without a second height reduction of the square"
    allowDelete: false

  - id: J7-REPLAY-COMPONENTS-EN
    base: "aecf2b013fd4d49fc63395593ca00f0e70a828d1"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    test: ro.atf.chess.ChessWebStudyShellTest#replayChromeKeepsFixedSlots
    contract: "Retain every route, worker and publication probe; add Extent-backed checks for fixed replay chrome, stable hint and continuation slots and compact metadata"
    allowDelete: false

  - id: J7-REPLAY-SOURCE-RO
    base: "e67811de29a4ac97c918099ce6612d0f9def0538"
    from: atf-tests/src/test/java/ro/atf/chess/HintReplayPresentationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReplayBoardLayoutTest.java
    test: ro.atf.chess.ReplayBoardLayoutTest#nativeOwnersPassTheMeasuredBoardAtTheTimeOfOpening
    contract: "Retain legal replay, independent branches and shared native surface checks; require actual source geometry at opening for calculated, theory and mating previews"
    allowDelete: false

  - id: J7-REPLAY-VIEWPORT-RO
    base: "e67811de29a4ac97c918099ce6612d0f9def0538"
    from: atf-tests/src/test/java/ro/atf/chess/BoardSizingGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/BoardSizingGovernanceTest.java
    test: ro.atf.chess.BoardSizingGovernanceTest#explanationsScrollInsideTheViewportWithoutSqueezingTheSquare
    contract: "Keep the Analysis reference and 48 px controls; replace document growth with an internal explanation viewport, without a second height reduction of the square"
    allowDelete: false

  - id: J7-REPLAY-COMPONENTS-RO
    base: "e67811de29a4ac97c918099ce6612d0f9def0538"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    test: ro.atf.chess.ChessWebStudyShellTest#replayChromeKeepsFixedSlots
    contract: "Retain every route, worker and publication probe; add Extent-backed checks for fixed replay chrome, stable hint and continuation slots and compact metadata"
    allowDelete: false

  - id: J7-HOME-SETTINGS-LAYOUT
    base: "d08d487dc463d5321da6a4691123c808dfd73406"
    from: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    test: ro.atf.chess.MainMenuLayoutTest#gameListsFollowThePuzzleMenuAndKeepBackOutsideTheScroll
    contract: "Keep the home groups and add the localized Settings control beside Profile"
    allowDelete: false

  - id: J7-MATCH-TOOLBAR-NATIVE
    base: "d08d487dc463d5321da6a4691123c808dfd73406"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchControlsTest.java
    test: ro.atf.chess.MatchControlsTest#offersOnlySafeCommandsWhileBrowsingHistory
    contract: "Keep menu availability in JVM and preserve the native game actions, app language switch and fixed puzzle replay"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Cancelling resignation preserves the saved game"

  - id: J7-REVIEW-ENTRYPOINT
    base: "2ab8ef4ff2bedc7835736c4bb0b3e359a44664fb"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Keep the JVM suite inventory exhaustive and run the explicit Git review only with its declared base"
    allowDelete: false

  - id: J7-PUZZLE-REPLAY-NATIVE-SCOPE
    base: "2ab8ef4ff2bedc7835736c4bb0b3e359a44664fb"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/QuestReplayTest.java
    test: ro.atf.chess.QuestReplayTest#preservesCatalogReplayCheckpointsAndTheAward
    contract: "Prove the exact stored cursor, bidirectional replay and award in the JVM and keep native controls, pixels and persistence"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Mate in two opens after the saved defense and reaches the actual mating square"

  - id: J7-PUZZLE-REPLAY-CAPTURE-SOURCE
    base: "2ab8ef4ff2bedc7835736c4bb0b3e359a44664fb"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/ScreenCaptureGeometryTest.java
    test: ro.atf.chess.ScreenCaptureGeometryTest#rejectsTheApi28CropAndAcceptsTheCompleteFramebuffer
    contract: "Use the same framebuffer geometry in Android instrumentation and the JVM for the patch release"
    allowDelete: false

  - id: J7-RELEASE-ROOT-POM
    base: "2ab8ef4ff2bedc7835736c4bb0b3e359a44664fb"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the reactor patch version while retaining the documented Maven tasks and modules"
    allowDelete: false

  - id: J7-RELEASE-TESTS-POM
    base: "2ab8ef4ff2bedc7835736c4bb0b3e359a44664fb"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Use the matching Maven parent version and retain the documented test source boundaries"
    allowDelete: false

  - id: J7-PUZZLE-CHROME-NATIVE
    base: "6f86ffe92ecaf0b4934d5b90b18889fefec78984"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeLayoutTest.java
    test: ro.atf.chess.PuzzleChromeLayoutTest#maximizesTheSquareOnBothPortraitProfilesWithRomanianText
    contract: "Preserve fixed board geometry offline and exercise the new native controls across all six chapters"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "The Romanian bulb names its next action at each step and fits in a short window"

  - id: J7-PUZZLE-CHROME-RUNNER
    base: "6f86ffe92ecaf0b4934d5b90b18889fefec78984"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeLayoutTest.java
    test: ro.atf.chess.PuzzleChromeLayoutTest#maximizesTheSquareOnBothPortraitProfilesWithRomanianText
    contract: "Retain both display profiles and publish a separate receipt with six capture hashes"
    allowDelete: false

  - id: J7-PUZZLE-CHROME-REPORT
    base: "6f86ffe92ecaf0b4934d5b90b18889fefec78984"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#puzzleUxRequiresAllSixBoundNativeCaptures
    contract: "Prove all six distinct native captures and reject substitution"
    allowDelete: false

  - id: J7-PUZZLE-CHROME-RECEIPT
    base: "6f86ffe92ecaf0b4934d5b90b18889fefec78984"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#puzzleUxRequiresAllSixBoundNativeCaptures
    contract: "Retain the native provenance oracle and exercise the new puzzle capture scope"
    allowDelete: false

  - id: J7-0143-ANDROID-VERSION
    base: "6f86ffe92ecaf0b4934d5b90b18889fefec78984"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the patch version and retain the documented Gradle and Maven boundaries"
    allowDelete: false

  - id: J7-0143-MAVEN-VERSION
    base: "6f86ffe92ecaf0b4934d5b90b18889fefec78984"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the patch version and retain the documented Gradle and Maven boundaries"
    allowDelete: false

  - id: J7-0143-TESTS-VERSION
    base: "6f86ffe92ecaf0b4934d5b90b18889fefec78984"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the patch version and retain the documented Gradle and Maven boundaries"
    allowDelete: false

  - id: J7-0144-ANDROID-VERSION
    base: "d08d487dc463d5321da6a4691123c808dfd73406"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the patch version and retain the documented Gradle and Maven boundaries"
    allowDelete: false

  - id: J7-0144-MAVEN-VERSION
    base: "d08d487dc463d5321da6a4691123c808dfd73406"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the patch version and retain the documented Gradle and Maven boundaries"
    allowDelete: false

  - id: J7-0144-TESTS-VERSION
    base: "d08d487dc463d5321da6a4691123c808dfd73406"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the patch version and retain the documented Gradle and Maven boundaries"
    allowDelete: false

  - id: J7-0145-ANDROID-VERSION
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the Android patch version with the documented build and SDK boundaries"
    allowDelete: false

  - id: J7-0145-MAVEN-VERSION
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the Maven reactor patch version with the documented module structure"
    allowDelete: false

  - id: J7-0145-TESTS-VERSION
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Keep the matching Maven parent and the documented test source boundaries"
    allowDelete: false

  - id: J7-0145-HINT-PREVIEW
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java
    test: ro.atf.chess.HintPreviewTest#extendsTheSicilianCaptureThroughTheBestImmediateDefence
    contract: "Replay the legal defence and compare both endpoint evaluations from one perspective"
    allowDelete: false

  - id: J7-0145-HINT-COMPARISON
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    test: ro.atf.chess.HintComparisonTest#keepsTheLeaderWhenCyclingAndRejectsAStaleHistoricalFrame
    contract: "Keep the displayed move tied to the selected recommendation and reject the wrong historical position"
    allowDelete: false

  - id: J7-0145-HINT-COUNT
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    test: ro.atf.chess.MatchHintTest#fillsOnlyTheSlotsEarnedByTheDefendedPosition
    contract: "Prove one to three variants, with optional branches subject to the defended score window"
    allowDelete: false

  - id: J7-0145-HINT-POLICY
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    test: ro.atf.chess.MatchAiGovernanceTest#rejectsAnOverlongHintListOrSearchWeakerThanHard
    contract: "Reject a fourth suggestion and retain the coaching search-budget guard"
    allowDelete: false

  - id: J7-0145-HINT-NATIVE
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java
    test: ro.atf.chess.HintPreviewTest#extendsTheSicilianCaptureThroughTheBestImmediateDefence
    contract: "Move exact line checks to JVM and retain the signed native final frame and return to history"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "The suggested line and its navigation are visible with a fixed preview board"

  - id: J7-0145-ARCHIVED-IDENTITY
    base: "d3d66f611773997059849ed17b9966add87acedc"
    from: atf-tests/src/test/java/ro/atf/chess/ArchivedReleaseEvidence.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#archivedHintsRejectChangedReportsCapturesAndForeignPhases
    contract: "Verify raw phases and exact embedded captures for the published hint report and attest the Git review"
    allowDelete: false

  - id: J7-OPENING-LESSONS
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: atf-tests/src/test/java/ro/atf/chess/OpeningCatalogTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningCatalogTest.java
    test: ro.atf.chess.OpeningCatalogTest#newLessonsMatchThePinnedOpeningIndexAtTheirStudyPosition
    contract: "Preserve selectable lesson IDs and verify each new line against the pinned ECO index"
    allowDelete: false

  - id: J7-OPENING-CHECKPOINTS
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: atf-tests/src/test/resources/opening-ai-benchmark.yaml
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    test: ro.atf.chess.MatchAiGovernanceTest#frozenOpeningCorpusCoversTheLiveCatalogWithBothColors
    contract: "Keep the frozen positions for existing lessons and add one distinct checkpoint for each new lesson"
    allowDelete: false

  - id: J7-0150-THEORY-NATIVE
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningTheoryTest.java
    test: ro.atf.chess.OpeningTheoryTest#switchesToTheEngineAtARealExitAndRestoresTheoryFromHistory
    contract: "Prove theory exit and return in the JVM, then audit native caption colors and read saved puzzle totals on their own screens"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Returning to theory shows the opening label below the same board"

  - id: J7-0150-THEORY-PUBLISHER
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#rejectsManualReceiptWithNoOpeningLabelAssertion
    contract: "Require the audited theory caption alongside matching APK, run and screenshot"
    allowDelete: false

  - id: J7-0150-THEORY-RECEIPTS
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#rejectsManualReceiptWithNoOpeningLabelAssertion
    contract: "Reproduce missing theory evidence with a correctly hashed raw receipt"
    allowDelete: false

  - id: J7-0150-ANDROID-VERSION
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the release identity and preserve the documented Android build boundaries"
    allowDelete: false

  - id: J7-0150-MAVEN-VERSION
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the reactor minor version and preserve the documented module structure"
    allowDelete: false

  - id: J7-0150-TESTS-VERSION
    base: "34f8d68dd6c4edfdcac7c1a313a951ba4e896e30"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Keep the matching Maven parent and the documented test sources"
    allowDelete: false

  - id: J7-BOARD-SANITY-RECEIPT
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#rendersAllPrepareChecksAndRejectsIncompleteDuplicateOrSubstitutedReceipts
    contract: "Render all 58 prepare assertions and reject missing rows, duplicated IDs, substituted titles and foreign phase receipts"
    allowDelete: false

  - id: J7-BOARD-SANITY-PUBLISHER
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#rendersAllPrepareChecksAndRejectsIncompleteDuplicateOrSubstitutedReceipts
    contract: "Bind each prepare assertion ID to its native title and require one shared run ID across all five restart phases"
    allowDelete: false

  - id: J7-BOARD-SANITY-RUNNER
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#rendersAllPrepareChecksAndRejectsIncompleteDuplicateOrSubstitutedReceipts
    contract: "Pass the same runner-created identity to each general instrumentation phase and to the Extent publisher"
    allowDelete: false

  - id: J7-THEORY-PATHS-NATIVE
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningTheoryTest.java
    test: ro.atf.chess.OpeningTheoryTest#recomputesFromAllTheoryAfterMovesOutsideTheVisiblePaths
    contract: "Recompute paths from the full catalog after an unlisted move and exercise the rendered shortlist and full replay on Android"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "A move outside the first three theory paths renews the shortlist on the manual board"

  - id: J7-THEORY-PATHS-COMPONENT
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: atf-tests/src/test/java/ro/atf/chess/OpeningTheoryTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningTheoryTest.java
    test: ro.atf.chess.OpeningTheoryTest#keepsThreeFullYamlPathsEvenWhenTheyStartWithTheSameMove
    contract: "Keep distinct full continuations even when paths start with the same move"
    allowDelete: false

  - id: J7-0151-ANDROID-VERSION
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the Android patch and preserve the documented build"
    allowDelete: false

  - id: J7-0151-MAVEN-VERSION
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Match the Maven reactor and documented source boundaries to the candidate"
    allowDelete: false

  - id: J7-0151-TESTS-VERSION
    base: "86d4d35cd53cb184ec0f2e5c64cebf408c59b14c"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Match the test module to the candidate Maven parent"
    allowDelete: false

  - id: J7-ANALYSIS-REPLAY-NATIVE
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewLayoutTest.java
    test: ro.atf.chess.GameReviewLayoutTest#fitsTheBranchPickerAndReplayControlsInCompactFullscreenWindows
    contract: "Check replay geometry in the JVM and retain native fullscreen, branch, restart and archived return evidence"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Why names the mating queen on h4 for the archived g4 blunder"

  - id: J7-ANALYSIS-REPLAY-LAYOUT
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/src/test/java/ro/atf/chess/GameReviewLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewLayoutTest.java
    test: ro.atf.chess.GameReviewLayoutTest#fitsTheBranchPickerAndReplayControlsInCompactFullscreenWindows
    contract: "Reserve the square, fixed branch controls and scrollable explanation in both orientations"
    allowDelete: false

  - id: J7-ANALYSIS-REPLAY-STATE
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/src/test/java/ro/atf/chess/GameReviewTimelineTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewTimelineTest.java
    test: ro.atf.chess.GameReviewTimelineTest#restoresAnOpenExplanationBranchAndReturnsToTheRecordedMoveOnClose
    contract: "Keep the snapshot and close at the selected recorded move without mutating history"
    allowDelete: false

  - id: J7-ANALYSIS-REPLAY-BOOKMARK
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/src/test/java/ro/atf/chess/MatchStoreTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchStoreTest.java
    test: ro.atf.chess.MatchStoreTest#savesTheExplanationPanelInHistoryAndReadsLegacyBookmarks
    contract: "Persist the open state and preserve the older bookmark format"
    allowDelete: false

  - id: J7-ANALYSIS-REPLAY-THEORY
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/src/test/java/ro/atf/chess/OpeningTheoryTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpeningTheoryTest.java
    test: ro.atf.chess.OpeningTheoryTest#rebranchesFromSicilianToFrenchAndHandsOffOutsideTheBook
    contract: "Verify an independent theory branch, stale hint rejection and engine handoff"
    allowDelete: false

  - id: J7-SHARED-REPLAY-RAG
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#sharedReplayRoutesToBothSignedAndroidScopesAndTheirComponents
    contract: "Cite both signed native scopes and relevant JVM coverage for an isolated shared replay change"
    allowDelete: false

  - id: J7-0152-ANDROID-VERSION
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the signed patch while retaining the documented app and build"
    allowDelete: false

  - id: J7-0152-MAVEN-VERSION
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Align the reactor version with the app and the documented modules"
    allowDelete: false

  - id: J7-0152-TESTS-VERSION
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Retain the Maven parent and test source boundaries"
    allowDelete: false

  - id: J7-REPLAY-COMPACT-REPORT
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#compactReplayRequiresBothLocalesAndNativeCaptures
    contract: "Require both compact replay locales and their exact native captures in Extent"
    allowDelete: false

  - id: J7-REPLAY-COMPACT-RECEIPT
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#compactReplayRequiresBothLocalesAndNativeCaptures
    contract: "Reject missing or substituted evidence from the two compact replay phases"
    allowDelete: false

  - id: J7-REPLAY-COMPACT-RUNNER
    base: "d3975b2bd40627df22669e2485e8c1b6e6fb9c06"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#compactReplayRequiresBothLocalesAndNativeCaptures
    contract: "Retain the distribution identity and exercise both locales at the exact compact profile"
    allowDelete: false

  - id: J7-WEB-PARITY-SUITE-ENTRY
    base: "9d3454f7eb9f512ed7cd39f8408a052be498abd4"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Keep browser publications explicit and component suites independent"
    allowDelete: false

  - id: J7-WEB-README-LINK
    base: "9d3454f7eb9f512ed7cd39f8408a052be498abd4"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#onlinePlayFollowsTheApkAndKeepsTheCanonicalDownloadPair
    contract: "Verify online play follows the qualified APK and belongs to the same repository"
    allowDelete: false

  - id: J7-BOT-ANDROID-PROBE
    base: "9d3454f7eb9f512ed7cd39f8408a052be498abd4"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#pendingBotReportRequiresTheExactHistoryAssertion
    contract: "Retain a native restart proof for a pending bot turn"
    allowDelete: false

  - id: J7-BOT-ANDROID-RUNNER
    base: "9d3454f7eb9f512ed7cd39f8408a052be498abd4"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#pendingBotReportRequiresTheExactHistoryAssertion
    contract: "Bind the pending-bot phases to the same APK and separate processes"
    allowDelete: false

  - id: J7-BOT-ANDROID-PUBLICATION
    base: "9d3454f7eb9f512ed7cd39f8408a052be498abd4"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#pendingBotReportRequiresTheExactHistoryAssertion
    contract: "Require the exact history and one-reply assertions in Extent"
    allowDelete: false

  - id: J7-BOT-ANDROID-RECEIPT
    base: "9d3454f7eb9f512ed7cd39f8408a052be498abd4"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java
    test: ro.atf.chess.AndroidReceiptTest#pendingBotReportRequiresTheExactHistoryAssertion
    contract: "Reject substituted or incomplete pending-bot evidence"
    allowDelete: false

  - id: J7-LEDGER-BROWSER-SUITE
    base: "adb526b422ef6bb1c1f9eb305921d8b5a6f040f1"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Keep the ledger browser evidence outside the JVM component suite"
    allowDelete: false

  - id: J7-LEDGER-NATIVE-STORE
    base: "adb526b422ef6bb1c1f9eb305921d8b5a6f040f1"
    from: atf-tests/src/test/java/ro/atf/chess/MatchStoreTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchStoreTest.java
    test: ro.atf.chess.MatchStoreTest#migratesMixedLegacySlotsOnceWhileKeepingDamagedEntriesOutOfBothMenus
    contract: "Keep mixed legacy migration and list separation covered in both adapters"
    allowDelete: false

  - id: J7-ARCHIVE-REVIEW-BROWSER-SUITE
    base: "25a8114d7345b7c845066cc603449859675d213a"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Run browser archive receipts separately while covering ownership and restoration in the component suite"
    allowDelete: false

  - id: J7-ARCHIVE-REVIEW-CONTINUATION-SUITE
    base: "5b60e75ae5c34fba61083ba6ba2b5bc561aaaaa7"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Run Edge continuation evidence separately from deterministic continuation component tests"
    allowDelete: false

  - id: J7-WEB-GRAPH-SUITE
    base: "ecc2ff0ffd5cfe5a586243b2554661e1bf14a49b"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Keep graph browser evidence outside deterministic component discovery"
    allowDelete: false

  - id: J7-WEB-GRAPH-FRAME
    base: "ecc2ff0ffd5cfe5a586243b2554661e1bf14a49b"
    from: atf-tests/src/test/java/ro/atf/chess/WebEvidencePublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewGraphParityTest.java
    test: ro.atf.chess.GameReviewGraphParityTest#browserEvidenceRequiresTheDimensionsDeclaredForEachImage
    contract: "Require exact compact and tablet screenshot dimensions without launching a device"
    allowDelete: false

  - id: J7-WEB-GRAPH-RATING
    base: "ecc2ff0ffd5cfe5a586243b2554661e1bf14a49b"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebArchiveReviewsPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewGraphParityTest.java
    test: ro.atf.chess.GameReviewGraphParityTest#playbackAndRatedReviewKeepTheSameAnalysisCurve
    contract: "Preserve the common evaluation curve and apply the native rating to an eligible finished AI game"
    allowDelete: false

  - id: J7-WEB-FOCUS-SUITES
    base: "03f43eda1c610cd6d59ada3f01390bdeaf5175c2"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Discover offline Web focus components and real browser evidence at their explicit entry points"
    allowDelete: false

  - id: J7-WEB-PLAY-LINK
    base: "03f43eda1c610cd6d59ada3f01390bdeaf5175c2"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#mainReadmeShowsOneDirectPlayLinkBelowTheApk
    contract: "Show the single canonical online play link with the approved label"
    allowDelete: false

  - id: J7-WEB-FOCUS-FIXTURE
    base: "03f43eda1c610cd6d59ada3f01390bdeaf5175c2"
    from: atf-tests/src/test/java/ro/atf/chess/GameReviewSessionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewSessionTest.java
    test: ro.atf.chess.GameReviewSessionTest#archivedExplanationResumesTheExactBranchAndReturnsToTheOriginalMove
    contract: "Preserve history and branch restoration while exporting the native-position browser focus fixture"
    allowDelete: false

  - id: J7-REVIEW-A11Y-SUITES
    base: "e1b3edcb159c7f0e3fb9345dca17a88b7ee6c5c5"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Keep browser accessibility evidence outside the offline and native suite selections"
    allowDelete: false

  - id: J7-REVIEW-A11Y-NODE
    base: "e1b3edcb159c7f0e3fb9345dca17a88b7ee6c5c5"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewFocusComponents.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewAccessibilityTest.java
    test: ro.atf.chess.ChessWebReviewAccessibilityTest#announcementPolicyRunsWithoutABrowserOrEmulator
    contract: "Check localized text and one announcement channel per committed review action offline"
    allowDelete: true

  - id: J7-REVIEW-A11Y-ANDROID
    base: "e1b3edcb159c7f0e3fb9345dca17a88b7ee6c5c5"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewSessionTest.java
    test: ro.atf.chess.GameReviewSessionTest#archivedExplanationResumesTheExactBranchAndReturnsToTheOriginalMove
    contract: "Keep recorded position and branch restoration covered offline alongside the native focus and speech entry"
    allowDelete: false

  - id: J7-REVIEW-A11Y-FOCUS-EVIDENCE
    base: "e1b3edcb159c7f0e3fb9345dca17a88b7ee6c5c5"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewFocusPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewAccessibilityTest.java
    test: ro.atf.chess.ChessWebReviewAccessibilityTest#announcementPolicyRunsWithoutABrowserOrEmulator
    contract: "Keep localized graph position spoken through the committed accessibility channel"
    allowDelete: false

  - id: J7-REVIEW-TALKBACK-PUBLISHER
    base: "e1b3edcb159c7f0e3fb9345dca17a88b7ee6c5c5"
    from: atf-tests/src/test/java/ro/atf/chess/TalkBackPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewSpeechEvidenceTest.java
    test: ro.atf.chess.GameReviewSpeechEvidenceTest#usesOnlyAudioAcceptedInTheCurrentProbeWindow
    contract: "Bind the Game Review speech report to both native locales and accepted TalkBack audio in each action window"
    allowDelete: false

  - id: J7-REVIEW-SPEECH-PROBE
    base: "df3509a36403d850f14aa7a24ec938ac6c4bab6e"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewGraphLayoutTest.java
    test: ro.atf.chess.GameReviewGraphLayoutTest#selectedPointKeepsThePositionAndWhiteScoreTogether
    contract: "Keep the position and the White score verifiable offline while Android observes focus and speech"
    allowDelete: false

  - id: J7-REVIEW-GRAPH-SELECTION
    base: "df3509a36403d850f14aa7a24ec938ac6c4bab6e"
    from: atf-tests/src/test/java/ro/atf/chess/GameReviewGraphLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewGraphLayoutTest.java
    test: ro.atf.chess.GameReviewGraphLayoutTest#selectedPointKeepsThePositionAndWhiteScoreTogether
    contract: "Preserve graph geometry coverage and prove the same clamped point supplies the localized score"
    allowDelete: false

  - id: J7-REVIEW-WEB-SPEECH-PROJECTION
    base: "df3509a36403d850f14aa7a24ec938ac6c4bab6e"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewAccessibilityTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewAccessibilityTest.java
    test: ro.atf.chess.ChessWebReviewAccessibilityTest#announcementPolicyRunsWithoutABrowserOrEmulator
    contract: "Prove a single localized native range value for each committed position with mocked controls"
    allowDelete: false

  - id: J7-REVIEW-WEB-SPEECH-RECEIPT
    base: "df3509a36403d850f14aa7a24ec938ac6c4bab6e"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewAccessibilityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebReviewAccessibilityTest.java
    test: ro.atf.chess.ChessWebReviewAccessibilityTest#announcementPolicyRunsWithoutABrowserOrEmulator
    contract: "Verify single-value semantics in components while the browser publisher preserves real focus and range events"
    allowDelete: false

  - id: J7-STUDY-WEB-ARROW
    base: "4d186cdf43101d14aefc1902d9eebbc12e5956b3"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    test: ro.atf.chess.ChessWebStudyShellTest#sharedBoardWorksWithMockControls
    contract: "Keep board and keyboard contracts and verify native cue geometry and labels in both orientations"
    allowDelete: false

  - id: J7-STUDY-WEB-PUZZLE-CONTROLS
    base: "4d186cdf43101d14aefc1902d9eebbc12e5956b3"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebQuestStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebQuestStudyTest.java
    test: ro.atf.chess.ChessWebQuestStudyTest#puzzleUiUsesNativeChaptersAndPersistsScriptedReplies
    contract: "Keep progress and reply coverage and verify menu focus, guidance, scoring and replay controls"
    allowDelete: false

  - id: J7-STUDY-WEB-OPENING-CAPTION
    base: "4d186cdf43101d14aefc1902d9eebbc12e5956b3"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Keep lesson and reply coverage and verify full captions, focus restoration and the leading evaluation meter"
    allowDelete: false

  - id: J7-STUDY-WEB-ANALYSIS-HISTORY
    base: "4d186cdf43101d14aefc1902d9eebbc12e5956b3"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    test: ro.atf.chess.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser
    contract: "Keep position and evaluation coverage and verify native toolbar order and scrolling to the chosen move"
    allowDelete: false

  - id: J7-STUDY-MCP-EVIDENCE-SUITE
    base: "24783b56f61390a05e01c6c8b961c9328b59c734"
    from: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java
    test: ro.atf.chess.SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit
    contract: "Discover Study screenshots only in the explicit browser publisher and keep offline component evidence in the primary suites"
    allowDelete: false

  - id: J7-STUDY-MCP-ROUTE-HISTORY
    base: "24783b56f61390a05e01c6c8b961c9328b59c734"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    test: ro.atf.chess.ChessWebStudyShellTest#sharedBoardWorksWithMockControls
    contract: "Keep board controls and cue evidence, including Study deep links and browser Back and Forward"
    allowDelete: false

  - id: J7-0153-ANDROID-VERSION
    base: "8868f129a8db9a5d6131493c34c329f92832c004"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#releaseCatalogKeepsTheCurrentAndOneComparisonVersion
    contract: "Bind the signed app version and version code to the release catalog"
    allowDelete: false

  - id: J7-0153-MAVEN-VERSION
    base: "8868f129a8db9a5d6131493c34c329f92832c004"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the reactor version while retaining the documented Maven module"
    allowDelete: false

  - id: J7-0153-TESTS-VERSION
    base: "8868f129a8db9a5d6131493c34c329f92832c004"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Use the matching parent version and retain the documented test source boundaries"
    allowDelete: false

  - id: J7-0153-WEB-COMPACT-BOARD-EVIDENCE
    base: "8868f129a8db9a5d6131493c34c329f92832c004"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebStudyShellTest.java
    test: ro.atf.chess.ChessWebStudyShellTest#sharedBoardWorksWithMockControls
    contract: "Keep the exact audit inventory and include the compact AI board width observation"
    allowDelete: false

  - id: J7-0153-NATIVE-GRAPH-EVIDENCE
    base: "8868f129a8db9a5d6131493c34c329f92832c004"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameReviewGraphParityTest.java
    test: ro.atf.chess.GameReviewGraphParityTest#longGameTouchesSelectTheNativeRecordedPositionAndReviewRow
    contract: "Keep the visible graph and real touch selection while the screen reader node exposes focus without a generic click"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Graph and arrow navigation synchronize the selected move, hide the opening and keep the board anchored"

  - id: CHESS-EN-DOCUMENTATION-ROUTES
    base: "019d979ccf7e0ea0f5e30a900f8017d5a52c08ce"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeKeepsAnArchitectureMapAndDirectRoutes
    contract: "Preserve documentation ownership and release, testing, and feedback routes under the English headings"
    allowDelete: false

  - id: CHESS-EN-DIAGRAM-LEGEND
    base: "019d979ccf7e0ea0f5e30a900f8017d5a52c08ce"
    from: atf-tests/src/test/java/ro/atf/chess/MarkdownVisualContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#authoredGuidesKeepPortableMarkdownAndExplainedDiagrams
    contract: "Keep labeled diagrams and their adjacent collapsed legends after translation"
    allowDelete: false

  - id: CHESS-EN-RELEASE-README
    base: "019d979ccf7e0ea0f5e30a900f8017d5a52c08ce"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#readmeKeepsTheDownloadSectionFirstAndRejectsOtherApkRoutes
    contract: "Verify the same canonical APK and Web routes in English and archived Romanian READMEs"
    allowDelete: false

  - id: CHESS-EN-GIT-REVIEW-ROUTE
    base: "019d979ccf7e0ea0f5e30a900f8017d5a52c08ce"
    from: atf-tests/src/test/java/ro/atf/chess/TestChangePolicyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/TestChangePolicyTest.java
    test: ro.atf.chess.TestChangePolicyTest#ragCitesTheReviewProcessForCoverageChanges
    contract: "Keep the RAG route to the explicit Git review and preflight under the English heading"
    allowDelete: false

  - id: J7-UI-PARITY-SHELL-EN
    base: "71d122d833406381aab6d1d08ddd09407edb9b12"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebShellTest.java
    test: ro.atf.chess.ChessWebShellTest#homeAndArtworkFollowAndroidWithoutEmulator
    contract: "Retain APK menu order, RO/EN labels, profile, navigation and artwork, relocating import recovery away from Home and removing duplicate game controls"
    allowDelete: false

  - id: J7-UI-PARITY-ANALYSIS-EN
    base: "71d122d833406381aab6d1d08ddd09407edb9b12"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    test: ro.atf.chess.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser
    contract: "Retain all analysis, hint, theory, replay and recovery cases, adding anchored menu and focus coverage"
    allowDelete: false

  - id: J7-UI-PARITY-SHELL-RO
    base: "805c3480fd06d8630b710ec3628b62db83e63868"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebShellTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebShellTest.java
    test: ro.atf.chess.ChessWebShellTest#homeAndArtworkFollowAndroidWithoutEmulator
    contract: "Retain APK menu order, RO/EN labels, profile, navigation and artwork, relocating import recovery away from Home and removing duplicate game controls"
    allowDelete: false

  - id: J7-UI-PARITY-ANALYSIS-RO
    base: "805c3480fd06d8630b710ec3628b62db83e63868"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    test: ro.atf.chess.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser
    contract: "Retain all analysis, hint, theory, replay and recovery cases, adding anchored menu and focus coverage"
    allowDelete: false

  - id: J7-HINT-SCORED-COMPARISON-EN
    base: "b00045273fc8a70577973685cf5ea8c55c8f4858"
    from: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    test: ro.atf.chess.HintComparisonTest#usesOneVerifiedOrderForTheBulbDialogAndTapInThreeOpenings
    contract: "Preserve the scored recommendation across bulb, comparison, preview and destination tap, at one nominal horizon with a bounded tactical frontier and Stockfish-supported opening snapshots"
    allowDelete: false

  - id: J7-HINT-SCORED-REPLAY-EN
    base: "b00045273fc8a70577973685cf5ea8c55c8f4858"
    from: atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java
    test: ro.atf.chess.HintPreviewTest#replaysTheScoredSicilianRecaptureWithoutAddingAnUnscoredMove
    contract: "Keep the Sicilian queen recapture and its negative Black-perspective estimate in the complete scored line, without adding an unscored replay move"
    allowDelete: false

  - id: J7-HINT-SCORED-ORDERING-EN
    base: "b00045273fc8a70577973685cf5ea8c55c8f4858"
    from: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    test: ro.atf.chess.MatchAiGovernanceTest#hardCheckOrderingIsBoundedAndGovernedByYaml
    contract: "Retain the exact YAML ordering bonus and rejection of invalid ordering settings while the strongest hint shares Hard ordering"
    allowDelete: false

  - id: J7-HINT-SCORED-ALTERNATIVES-EN
    base: "b00045273fc8a70577973685cf5ea8c55c8f4858"
    from: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    test: ro.atf.chess.MatchHintTest#preservesTheRecalculatedAlternativesWithoutSacrificingAMinorPieceAfterE4
    contract: "Replace the formerly accepted losing e4 projection with fully recalculated material-preserving alternatives, retaining hidden evaluation, ordered reveal and exact legal tap semantics"
    allowDelete: false

  - id: J7-HINT-SCORED-THEORY-EN
    base: "b00045273fc8a70577973685cf5ea8c55c8f4858"
    from: atf-tests/src/test/java/ro/atf/chess/MatchSetupTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchSetupTest.java
    test: ro.atf.chess.MatchSetupTest#hardFollowsDocumentedTheoryAndKeepsItsIndependentSearchControl
    contract: "Follow documented French and Scandinavian continuations while retaining the independent searched move, completed confirmation and configured node ceiling when theory is bypassed"
    allowDelete: false

  - id: J7-HINT-SCORED-SHARED-FIXTURE-EN
    base: "b00045273fc8a70577973685cf5ea8c55c8f4858"
    from: atf-tests/src/test/resources/match-analysis-cases.json
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    test: ro.atf.chess.MatchAnalysisParityTest#nativeModelProjectsTheDisplayedMatchFrame
    contract: "Update the shared Nc3 replay and off-book recommendation snapshots with Stockfish evidence, retaining JVM-worker setup, history, small White advantage, manual-board parity, mate and stored-checkpoint contracts"
    allowDelete: false

  - id: J7-HINT-SCORED-COMPARISON-RO
    base: "8a90947be9e57135221216c183b060fb3b0a8285"
    from: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    test: ro.atf.chess.HintComparisonTest#usesOneVerifiedOrderForTheBulbDialogAndTapInThreeOpenings
    contract: "Preserve the scored recommendation across bulb, comparison, preview and destination tap, at one nominal horizon with a bounded tactical frontier and Stockfish-supported opening snapshots"
    allowDelete: false

  - id: J7-HINT-SCORED-REPLAY-RO
    base: "8a90947be9e57135221216c183b060fb3b0a8285"
    from: atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java
    test: ro.atf.chess.HintPreviewTest#replaysTheScoredSicilianRecaptureWithoutAddingAnUnscoredMove
    contract: "Keep the Sicilian queen recapture and its negative Black-perspective estimate in the complete scored line, without adding an unscored replay move"
    allowDelete: false

  - id: J7-HINT-SCORED-ORDERING-RO
    base: "8a90947be9e57135221216c183b060fb3b0a8285"
    from: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    test: ro.atf.chess.MatchAiGovernanceTest#hardCheckOrderingIsBoundedAndGovernedByYaml
    contract: "Retain the exact YAML ordering bonus and rejection of invalid ordering settings while the strongest hint shares Hard ordering"
    allowDelete: false

  - id: J7-HINT-SCORED-ALTERNATIVES-RO
    base: "8a90947be9e57135221216c183b060fb3b0a8285"
    from: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    test: ro.atf.chess.MatchHintTest#preservesTheRecalculatedAlternativesWithoutSacrificingAMinorPieceAfterE4
    contract: "Replace the formerly accepted losing e4 projection with fully recalculated material-preserving alternatives, retaining hidden evaluation, ordered reveal and exact legal tap semantics"
    allowDelete: false

  - id: J7-HINT-SCORED-THEORY-RO
    base: "8a90947be9e57135221216c183b060fb3b0a8285"
    from: atf-tests/src/test/java/ro/atf/chess/MatchSetupTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchSetupTest.java
    test: ro.atf.chess.MatchSetupTest#hardFollowsDocumentedTheoryAndKeepsItsIndependentSearchControl
    contract: "Follow documented French and Scandinavian continuations while retaining the independent searched move, completed confirmation and configured node ceiling when theory is bypassed"
    allowDelete: false

  - id: J7-HINT-SCORED-SHARED-FIXTURE-RO
    base: "8a90947be9e57135221216c183b060fb3b0a8285"
    from: atf-tests/src/test/resources/match-analysis-cases.json
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    test: ro.atf.chess.MatchAnalysisParityTest#nativeModelProjectsTheDisplayedMatchFrame
    contract: "Update the shared Nc3 replay and off-book recommendation snapshots with Stockfish evidence, retaining JVM-worker setup, history, small White advantage, manual-board parity, mate and stored-checkpoint contracts"
    allowDelete: false

  - id: J7-0160-ANDROID-VERSION-EN-LIVE
    base: "2e4f22ddb8809e1d8eb9d79d77c7c225840b64d6"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the candidate version while preserving the documented Android and Maven build boundaries"
    allowDelete: false

  - id: J7-0160-ROOT-POM-EN-LIVE
    base: "2e4f22ddb8809e1d8eb9d79d77c7c225840b64d6"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the candidate version while preserving the documented Android and Maven build boundaries"
    allowDelete: false

  - id: J7-0160-TESTS-POM-EN-LIVE
    base: "2e4f22ddb8809e1d8eb9d79d77c7c225840b64d6"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the candidate version while preserving the documented Android and Maven build boundaries"
    allowDelete: false

  - id: J7-0160-ANDROID-VERSION-RO-LIVE
    base: "19d85c4ef2bac6704269dfb01bde422af560bc3e"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the candidate version while preserving the documented Android and Maven build boundaries"
    allowDelete: false

  - id: J7-0160-ROOT-POM-RO-LIVE
    base: "19d85c4ef2bac6704269dfb01bde422af560bc3e"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the candidate version while preserving the documented Android and Maven build boundaries"
    allowDelete: false

  - id: J7-0160-TESTS-POM-RO-LIVE
    base: "19d85c4ef2bac6704269dfb01bde422af560bc3e"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance the candidate version while preserving the documented Android and Maven build boundaries"
    allowDelete: false

  - id: J7-HINT-AUDIT-FRONTIER-EN
    base: "a58e0c6b58413d7dd23b933f0d65641833128285"
    from: atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java
    test: ro.atf.chess.HintFrontierTest#closeOpeningChallengersReceiveACompletedCommonHorizon
    contract: "Require the Sicilian and Caro central moves to exclude inferior roots at one completed comparison horizon within 200,000 total nodes, retaining sacrifice, cache-bound, previous-even-horizon and verification-cap controls"
    allowDelete: false

  - id: J7-HINT-AUDIT-COMPARISON-EN
    base: "a58e0c6b58413d7dd23b933f0d65641833128285"
    from: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    test: ro.atf.chess.HintComparisonTest#usesOneVerifiedOrderForTheBulbDialogAndTapInThreeOpenings
    contract: "Keep bulb, dialog, scored replay and destination tap on the same verified move, accept the repaired Caro central break and report the actual completed selection horizon"
    allowDelete: false

  - id: J7-HINT-AUDIT-MATERIAL-EN
    base: "a58e0c6b58413d7dd23b933f0d65641833128285"
    from: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    test: ro.atf.chess.MatchHintTest#preservesTheRecalculatedAlternativesWithoutSacrificingAMinorPieceAfterE4
    contract: "Verify reported material against the exact legal capture and recapture sequence while preserving ordered reveal, hidden evaluation, legal destination taps and the exclusion of the refuted Nc2 sacrifice"
    allowDelete: false

  - id: J7-HINT-AUDIT-FRONTIER-RO
    base: "fde1dc976e4aaf9e7675f589a34175d0b91db482"
    from: atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java
    test: ro.atf.chess.HintFrontierTest#closeOpeningChallengersReceiveACompletedCommonHorizon
    contract: "Require the Sicilian and Caro central moves to exclude inferior roots at one completed comparison horizon within 200,000 total nodes, retaining sacrifice, cache-bound, previous-even-horizon and verification-cap controls"
    allowDelete: false

  - id: J7-HINT-AUDIT-COMPARISON-RO
    base: "fde1dc976e4aaf9e7675f589a34175d0b91db482"
    from: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java
    test: ro.atf.chess.HintComparisonTest#usesOneVerifiedOrderForTheBulbDialogAndTapInThreeOpenings
    contract: "Keep bulb, dialog, scored replay and destination tap on the same verified move, accept the repaired Caro central break and report the actual completed selection horizon"
    allowDelete: false

  - id: J7-HINT-AUDIT-MATERIAL-RO
    base: "fde1dc976e4aaf9e7675f589a34175d0b91db482"
    from: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java
    test: ro.atf.chess.MatchHintTest#preservesTheRecalculatedAlternativesWithoutSacrificingAMinorPieceAfterE4
    contract: "Verify reported material against the exact legal capture and recapture sequence while preserving ordered reveal, hidden evaluation, legal destination taps and the exclusion of the refuted Nc2 sacrifice"
    allowDelete: false

  - id: J7-HINT-AUDIT-EVALUATION-EN
    base: "a58e0c6b58413d7dd23b933f0d65641833128285"
    from: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    test: ro.atf.chess.MatchEvaluationTest#positionEstimateSettlesTheOpeningWithoutChangingTheSuggestion
    contract: "Retain the independent calibrated opening estimate and the unchanged exact hint during evaluation, updating the equivalent Nc3 snapshot only with separate Stockfish support"
    allowDelete: false

  - id: J7-HINT-AUDIT-PARITY-EN
    base: "a58e0c6b58413d7dd23b933f0d65641833128285"
    from: atf-tests/src/test/resources/match-analysis-cases.json
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    test: ro.atf.chess.MatchAnalysisParityTest#nativeModelProjectsTheDisplayedMatchFrame
    contract: "Update the sound Nc3 opening snapshot while preserving the exact scored continuation, small White advantage, displayed historical board and native-worker/manual-board parity"
    allowDelete: false

  - id: J7-HINT-AUDIT-EVALUATION-RO
    base: "fde1dc976e4aaf9e7675f589a34175d0b91db482"
    from: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchEvaluationTest.java
    test: ro.atf.chess.MatchEvaluationTest#positionEstimateSettlesTheOpeningWithoutChangingTheSuggestion
    contract: "Retain the independent calibrated opening estimate and the unchanged exact hint during evaluation, updating the equivalent Nc3 snapshot only with separate Stockfish support"
    allowDelete: false

  - id: J7-HINT-AUDIT-PARITY-RO
    base: "fde1dc976e4aaf9e7675f589a34175d0b91db482"
    from: atf-tests/src/test/resources/match-analysis-cases.json
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAnalysisParityTest.java
    test: ro.atf.chess.MatchAnalysisParityTest#nativeModelProjectsTheDisplayedMatchFrame
    contract: "Update the sound Nc3 opening snapshot while preserving the exact scored continuation, small White advantage, displayed historical board and native-worker/manual-board parity"
    allowDelete: false

  - id: J7-NATIVE-QUEST-BUDGET-AUDIT
    base: "6d1498686addf53005f294102868b420e49fc045"
    from: atf-tests/src/test/java/ro/atf/chess/HardQuestTransferBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HardQuestAuditTest.java
    test: ro.atf.chess.HardQuestAuditTest#adaptiveAndRepertoireAllowancesRemainDistinctAndStrict
    contract: "Retain frozen accuracy floors and objective-blind native Hard choices; enforce separate repertoire and adaptive ceilings with over-limit negatives"
    allowDelete: false

  - id: J7-HINT-RECAPTURE-SCHEMA
    base: "e70058747d428329eca86b48dca8142e9d241d47"
    from: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchAiGovernanceTest.java
    test: ro.atf.chess.MatchAiGovernanceTest#hardExactTranspositionCacheIsBoundedAndScalesWithTheHardNodeBudget
    contract: "Advance the typed hint schema to include bounded recapture verification while retaining all exact-cache capacity, scaling and rejection assertions"
    allowDelete: false

  - id: J7-HINT-FOUR-ROOTS-EN
    base: "02207179ac47b0ba7ec6f8d5afcb8a6b01464d99"
    from: atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintCandidateCoverageTest.java
    test: ro.atf.chess.HintCandidateCoverageTest#comparesAllFourSicilianRootsAtOneCompletedHorizonAndOneCeiling
    contract: "Retain both raw knight scores, the qualified public leader, history and shared UI identity while extending the diagnostic comparison to theory and queen pressure within one 200k ceiling"
    allowDelete: false

  - id: J7-FEN-ORACLE-EN
    base: "02207179ac47b0ba7ec6f8d5afcb8a6b01464d99"
    from: atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/StockfishFenAuditTest.java
    test: ro.atf.chess.StockfishFenAuditTest#supportsExplicitFenOriginsWithoutBorrowingAStartPositionPhase
    contract: "Retain strict start-position oracle validation and add explicit FEN origin, clocks, full prefix, raw command and cross-origin projection rejection for puzzle studies"
    allowDelete: false

  - id: J7-HINT-FOUR-ROOTS-RO
    base: "eb4ce0134bcd6d68b85f16d678ef0a8f783ed372"
    from: atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintCandidateCoverageTest.java
    test: ro.atf.chess.HintCandidateCoverageTest#comparesAllFourSicilianRootsAtOneCompletedHorizonAndOneCeiling
    contract: "Retain both raw knight scores, the qualified public leader, history and shared UI identity while extending the diagnostic comparison to theory and queen pressure within one 200k ceiling"
    allowDelete: false

  - id: J7-FEN-ORACLE-RO
    base: "eb4ce0134bcd6d68b85f16d678ef0a8f783ed372"
    from: atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/StockfishFenAuditTest.java
    test: ro.atf.chess.StockfishFenAuditTest#supportsExplicitFenOriginsWithoutBorrowingAStartPositionPhase
    contract: "Retain strict start-position oracle validation and add explicit FEN origin, clocks, full prefix, raw command and cross-origin projection rejection for puzzle studies"
    allowDelete: false

  - id: J7-PROMOTION-POLICY-RECEIPT-EN
    base: "bbe7ed7adf85742d89d8a8ef5fb47608b48de5c8"
    from: atf-tests/src/test/java/ro/atf/chess/HardPuzzleStudyBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PromotionExchangePolicyTest.java
    test: ro.atf.chess.PromotionExchangePolicyTest#yamlRejectsCaseLookupsUnknownModesAndInvalidThresholds
    contract: "Preserve all complete-catalog identities, legal PVs, budget checks and the separate unsolved-quality verdict; additionally bind the current producer to its loaded promotion policy and reject untyped lookup fields"
    allowDelete: false

  - id: J7-PROMOTION-POLICY-RECEIPT-RO
    base: "737d8a3e8e31d18708b5076d7b69917fa7357684"
    from: atf-tests/src/test/java/ro/atf/chess/HardPuzzleStudyBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PromotionExchangePolicyTest.java
    test: ro.atf.chess.PromotionExchangePolicyTest#yamlRejectsCaseLookupsUnknownModesAndInvalidThresholds
    contract: "Preserve all complete-catalog identities, legal PVs, budget checks and the separate unsolved-quality verdict; additionally bind the current producer to its loaded promotion policy and reject untyped lookup fields"
    allowDelete: false

  - id: J7-PAWN-PROOF-AUDIT-EN
    base: "e3e620cd9ec89f2ceefab49c123d4fbe4639e664"
    from: atf-tests/src/test/java/ro/atf/chess/HardQuestAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PawnPushProofTest.java
    test: ro.atf.chess.PawnPushProofTest#auditRejectsRemovedForeignOrModifiedProofs
    contract: "Preserve original native allowance, legal-PV, material and selection checks; additionally replay source-bound winning plans and reject missing certificates, foreign history, changed defense coverage, strategy, score and work while retaining old non-proof JSON"
    allowDelete: false

  - id: J7-PAWN-PROOF-POLICY-EN
    base: "e3e620cd9ec89f2ceefab49c123d4fbe4639e664"
    from: atf-tests/src/test/java/ro/atf/chess/HardPuzzleStudyBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PawnPushProofTest.java
    test: ro.atf.chess.PawnPushProofTest#yamlOwnsOnlyStructuralProofLimits
    contract: "Preserve every complete-catalog receipt and the separate incomplete-quality verdict; bind the loaded pawn policy and preserve typed source-bound certificates without adding curriculum lookups or relaxing accuracy floors"
    allowDelete: false

  - id: J7-PAWN-PROOF-AUDIT-RO
    base: "d7d516652e5986bae7b33c8e1ea29960a83b1826"
    from: atf-tests/src/test/java/ro/atf/chess/HardQuestAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PawnPushProofTest.java
    test: ro.atf.chess.PawnPushProofTest#auditRejectsRemovedForeignOrModifiedProofs
    contract: "Preserve original native allowance, legal-PV, material and selection checks; additionally replay source-bound winning plans and reject missing certificates, foreign history, changed defense coverage, strategy, score and work while retaining old non-proof JSON"
    allowDelete: false

  - id: J7-PAWN-PROOF-POLICY-RO
    base: "d7d516652e5986bae7b33c8e1ea29960a83b1826"
    from: atf-tests/src/test/java/ro/atf/chess/HardPuzzleStudyBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PawnPushProofTest.java
    test: ro.atf.chess.PawnPushProofTest#yamlOwnsOnlyStructuralProofLimits
    contract: "Preserve every complete-catalog receipt and the separate incomplete-quality verdict; bind the loaded pawn policy and preserve typed source-bound certificates without adding curriculum lookups or relaxing accuracy floors"
    allowDelete: false

  - id: J7-LEARNING-ADMISSION-EN
    base: "9f4fff37908936b2a187f463dc90a7b4f036ddb5"
    from: atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGame.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    test: ro.atf.chess.LearningGameAuditTest#bothColorsRequireTheirOwnMaximumHintBeforePlaying
    contract: "Reuse the unchanged hint legality, horizon, material and node checks; require pre-move Hard and an explicitly requested maximum public hint for every actual White and Black move"
    allowDelete: false

  - id: J7-LEARNING-ADMISSION-RO
    base: "5e620bebad8163dc9fb7788a62d59256e44515de"
    from: atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGame.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    test: ro.atf.chess.LearningGameAuditTest#bothColorsRequireTheirOwnMaximumHintBeforePlaying
    contract: "Reuse the unchanged hint legality, horizon, material and node checks; require pre-move Hard and an explicitly requested maximum public hint for every actual White and Black move"
    allowDelete: false

  - id: J7-QUEEN-CHAIN-EN
    base: "87e9d8c81daa9462413e40db98d507721a4191a6"
    from: atf-tests/src/test/java/ro/atf/chess/HintQueenPieceRecaptureTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintQueenPieceRecaptureTest.java
    test: ro.atf.chess.HintQueenPieceRecaptureTest#theQueenExchangeMustFinishBeforeJudgingTheBishopOffer
    contract: "Preserve Caro, legal recaptures, warm/cold caches and the sound queen mate; add the full queen exchange and reject restoration of an unresolved seed"
    allowDelete: false

  - id: J7-NATIVE-LOSS-WITNESSES-EN
    base: "87e9d8c81daa9462413e40db98d507721a4191a6"
    from: atf-tests/src/test/java/ro/atf/chess/LearningArchiveBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HardLearningWitnessTest.java
    test: ro.atf.chess.HardLearningWitnessTest#permanentLossesRetainTheirCompleteLegalContextAndRawTeacher
    contract: "Preserve all existing archive and hypothetical-ply checks; add a separate native quality verdict with portable source-bound oracle witnesses, leaving unresolved quality failures visible"
    allowDelete: false

  - id: J7-HINT-CENTER-EN
    base: "48292c53df6ba51a9158633c8cf7bdd372fc3e48"
    from: atf-tests/src/test/java/ro/atf/chess/HintArrowTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintArrowTest.java
    test: ro.atf.chess.HintArrowTest#webSvgAndReviewCanvasKeepTheNativeGeometry
    contract: "Retain every scale, orientation, measured-cell, invalid-geometry and native-adapter check; move only the destination clearance to twelve percent and execute matching SVG and Canvas coordinates"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-EN-1
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGame.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-EN-2
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/HintAuditSession.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-EN-3
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/HintAuditSessionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-EN-4
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-RO-1
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGame.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-RO-2
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/HintAuditSession.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-RO-3
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/HintAuditSessionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-RECEIPT-RO-4
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#retainsActualReserveWorkAndHistoricalReceiptShapes
    contract: "Retain every existing assertion and collection phase; preserve the separately charged forcing receipt, reject incomplete or foreign work, and keep legacy null-free receipt shapes"
    allowDelete: false

  - id: J7-COACHING-SCOPE-EN-HINTFRONTIERTEST
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-SCOPE-EN-HINTPINSUPPORTTEST
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-SCOPE-EN-HINTCANDIDATECOVERAGETEST
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/HintCandidateCoverageTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-SCOPE-EN-AIOPENINGREGRESSIONTEST
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/AiOpeningRegressionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-SCOPE-RO-HINTFRONTIERTEST
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-SCOPE-RO-HINTPINSUPPORTTEST
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-SCOPE-RO-HINTCANDIDATECOVERAGETEST
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/HintCandidateCoverageTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-SCOPE-RO-AIOPENINGREGRESSIONTEST
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/AiOpeningRegressionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java
    test: ro.atf.chess.CoachingScopeTest#closedFrontiersPreserveEligibilityAndTheTruthOfTheNewScores
    contract: "Retain every test method, legal PV, root coverage, scope and eligibility check; replace obsolete unclosed numeric scores with actual completed reserve scores, independently protect Nbd7 with twelve cold teacher phases, and never label the retained local score as the stronger comparison"
    allowDelete: false

  - id: J7-COACHING-CREDIT-EN
    base: "975139ec679367789c964c28200f291c7e6f62a5"
    from: atf-tests/src/test/java/ro/atf/chess/HintCreditRegressionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintCreditRegressionTest.java
    test: ro.atf.chess.HintCreditRegressionTest#historicalCreditCannotReintroduceTheRefutedItalianBishopOffer
    contract: "Retain every move, sacrifice, history and budget assertion; preserve both exact challenger scores in the charged confirmation when an unsupported reversal cannot honestly be displayed as a weaker comparison"
    allowDelete: false

  - id: J7-COACHING-CREDIT-RO
    base: "fb7d21feec4f21973b290c29ab7facb762e23fcd"
    from: atf-tests/src/test/java/ro/atf/chess/HintCreditRegressionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HintCreditRegressionTest.java
    test: ro.atf.chess.HintCreditRegressionTest#historicalCreditCannotReintroduceTheRefutedItalianBishopOffer
    contract: "Retain every move, sacrifice, history and budget assertion; preserve both exact challenger scores in the charged confirmation when an unsupported reversal cannot honestly be displayed as a weaker comparison"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-EN-FRENCHRECAPTURETEST
    base: "95a5f6648a5631908b1eae7208309b1f3fedeb65"
    from: atf-tests/src/test/java/ro/atf/chess/FrenchRecaptureTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FrenchCoachingTest.java
    test: ro.atf.chess.FrenchCoachingTest#bothCoachesRejectTheRefutedCheckWithFreeRepliesInBothColors
    contract: "Retain all existing assertions and independent thresholds; move the two repaired French quality goals into components, retain complete free-reply proof and preserve legacy v2 bytes and JSON shape"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-EN-LEARNINGGAMEAUDIT
    base: "95a5f6648a5631908b1eae7208309b1f3fedeb65"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FrenchCoachingTest.java
    test: ro.atf.chess.FrenchCoachingTest#counterplaySurvivesRestartAndTheActualV2ReceiptKeepsItsShape
    contract: "Retain all existing assertions and independent thresholds; move the two repaired French quality goals into components, retain complete free-reply proof and preserve legacy v2 bytes and JSON shape"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-RO-FRENCHRECAPTURETEST
    base: "fa4e6b321532f956b16853862b3502eee1db4802"
    from: atf-tests/src/test/java/ro/atf/chess/FrenchRecaptureTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FrenchCoachingTest.java
    test: ro.atf.chess.FrenchCoachingTest#bothCoachesRejectTheRefutedCheckWithFreeRepliesInBothColors
    contract: "Retain all existing assertions and independent thresholds; move the two repaired French quality goals into components, retain complete free-reply proof and preserve legacy v2 bytes and JSON shape"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-RO-LEARNINGGAMEAUDIT
    base: "fa4e6b321532f956b16853862b3502eee1db4802"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FrenchCoachingTest.java
    test: ro.atf.chess.FrenchCoachingTest#counterplaySurvivesRestartAndTheActualV2ReceiptKeepsItsShape
    contract: "Retain all existing assertions and independent thresholds; move the two repaired French quality goals into components, retain complete free-reply proof and preserve legacy v2 bytes and JSON shape"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-EN-POSTGAME-INVENTORY
    base: "95a5f6648a5631908b1eae7208309b1f3fedeb65"
    from: atf-tests/src/test/java/ro/atf/chess/LearningPostgameBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    test: ro.atf.chess.LearningReviewAuditTest#recordedCaseInventoryRejectsMissingDuplicatedOrInventedControlTails
    contract: "Keep all per-move, raw oracle, tail, recapture and quality assertions; require exactly one sound-sacrifice control when that case was actually collected and zero otherwise, rejecting invented or duplicated controls without fabricating a game in a new-opening corpus"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-RO-POSTGAME-INVENTORY
    base: "fa4e6b321532f956b16853862b3502eee1db4802"
    from: atf-tests/src/test/java/ro/atf/chess/LearningPostgameBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    test: ro.atf.chess.LearningReviewAuditTest#recordedCaseInventoryRejectsMissingDuplicatedOrInventedControlTails
    contract: "Keep all per-move, raw oracle, tail, recapture and quality assertions; require exactly one sound-sacrifice control when that case was actually collected and zero otherwise, rejecting invented or duplicated controls without fabricating a game in a new-opening corpus"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-EN-LEARNINGREVIEWAUDIT
    base: "95a5f6648a5631908b1eae7208309b1f3fedeb65"
    from: atf-tests/src/test/java/ro/atf/chess/LearningReviewAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    test: ro.atf.chess.LearningReviewAuditTest#recordedCaseInventoryRejectsMissingDuplicatedOrInventedControlTails
    contract: "Keep all existing review, receipt and independent quality assertions; reject invented, missing and duplicated sacrifice controls using the actual collected case inventory"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-EN-LEARNINGREVIEWAUDITTEST
    base: "95a5f6648a5631908b1eae7208309b1f3fedeb65"
    from: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    test: ro.atf.chess.LearningReviewAuditTest#recordedCaseInventoryRejectsMissingDuplicatedOrInventedControlTails
    contract: "Keep all existing review, receipt and independent quality assertions; reject invented, missing and duplicated sacrifice controls using the actual collected case inventory"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-RO-LEARNINGREVIEWAUDIT
    base: "fa4e6b321532f956b16853862b3502eee1db4802"
    from: atf-tests/src/test/java/ro/atf/chess/LearningReviewAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    test: ro.atf.chess.LearningReviewAuditTest#recordedCaseInventoryRejectsMissingDuplicatedOrInventedControlTails
    contract: "Keep all existing review, receipt and independent quality assertions; reject invented, missing and duplicated sacrifice controls using the actual collected case inventory"
    allowDelete: false

  - id: J7-FREE-COUNTERPLAY-RO-LEARNINGREVIEWAUDITTEST
    base: "fa4e6b321532f956b16853862b3502eee1db4802"
    from: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningReviewAuditTest.java
    test: ro.atf.chess.LearningReviewAuditTest#recordedCaseInventoryRejectsMissingDuplicatedOrInventedControlTails
    contract: "Keep all existing review, receipt and independent quality assertions; reject invented, missing and duplicated sacrifice controls using the actual collected case inventory"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-NATIVE-EN-LIVE
    base: "54e08eae7336207e42605ca0b159b82e9f966519"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Mating Back restores the source window and board"

  - id: J7-ENLARGED-REPLAY-PUBLICATION-EN-LIVE
    base: "54e08eae7336207e42605ca0b159b82e9f966519"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#signedIdentityRequiresTheInstalledBytesAndMatchingRealSigner
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-EN-LIVE
    base: "54e08eae7336207e42605ca0b159b82e9f966519"
    from: atf-tests/src/test/java/ro/atf/chess/capture/FramebufferProjection.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-CONTROL-EN-LIVE
    base: "54e08eae7336207e42605ca0b159b82e9f966519"
    from: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-RUNNER-EN-LIVE
    base: "54e08eae7336207e42605ca0b159b82e9f966519"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-NATIVE-RO-LIVE
    base: "b68336108f85c731f1d68168c04f2efb887bde84"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Mating Back restores the source window and board"

  - id: J7-ENLARGED-REPLAY-PUBLICATION-RO-LIVE
    base: "b68336108f85c731f1d68168c04f2efb887bde84"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#signedIdentityRequiresTheInstalledBytesAndMatchingRealSigner
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-RO-LIVE
    base: "b68336108f85c731f1d68168c04f2efb887bde84"
    from: atf-tests/src/test/java/ro/atf/chess/capture/FramebufferProjection.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-PROJECTION-CONTROL-RO-LIVE
    base: "b68336108f85c731f1d68168c04f2efb887bde84"
    from: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/FramebufferProjectionTest.java
    test: ro.atf.chess.FramebufferProjectionTest#quarterTurnRequiresTheObservedRotationAndUncroppedPhysicalFrame
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-ENLARGED-REPLAY-RUNNER-RO-LIVE
    base: "b68336108f85c731f1d68168c04f2efb887bde84"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/SignedSourceReplayReceiptTest.java
    test: ro.atf.chess.SignedSourceReplayReceiptTest#enlargedProfilesRequirePhysicalRotationAndEveryBackAssertion
    contract: "Retain all previous source geometry, cursor, capture and profile controls; add exact font 1.3, observed 90-degree rotation, Back window focus, verified full framebuffer and separate signed APK identity admission"
    allowDelete: false

  - id: J7-OPEN-REPLAY-ROTATION-NATIVE-EN
    base: "c7bfd9ef2780ed2d38c73c1228f3a417b87467cf"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpenReplayRotationReceiptTest.java
    test: ro.atf.chess.OpenReplayRotationReceiptTest#requiresEveryRecreationAndTheExactEnlargedProfile
    contract: "Preserve every preceding replay oracle; require both real Activity recreations, all branch cursors, original source history, font 1.3 and signed receipt/capture identity in both locales"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Rotation never changes saved game history"

  - id: J7-OPEN-REPLAY-ROTATION-PUBLICATION-EN
    base: "c7bfd9ef2780ed2d38c73c1228f3a417b87467cf"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpenReplayRotationReceiptTest.java
    test: ro.atf.chess.OpenReplayRotationReceiptTest#requiresEveryRecreationAndTheExactEnlargedProfile
    contract: "Preserve every preceding replay oracle; require both real Activity recreations, all branch cursors, original source history, font 1.3 and signed receipt/capture identity in both locales"
    allowDelete: false

  - id: J7-OPEN-REPLAY-ROTATION-RUNNER-EN
    base: "c7bfd9ef2780ed2d38c73c1228f3a417b87467cf"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/OpenReplayRotationReceiptTest.java
    test: ro.atf.chess.OpenReplayRotationReceiptTest#requiresEveryRecreationAndTheExactEnlargedProfile
    contract: "Preserve every preceding replay oracle; require both real Activity recreations, all branch cursors, original source history, font 1.3 and signed receipt/capture identity in both locales"
    allowDelete: false

  - id: J7-OPEN-REPLAY-ROTATION-NATIVE-RO
    base: "36b23932e8b1fa2771fa83c2414e74cb013d4d08"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpenReplayRotationReceiptTest.java
    test: ro.atf.chess.OpenReplayRotationReceiptTest#requiresEveryRecreationAndTheExactEnlargedProfile
    contract: "Preserve every preceding replay oracle; require both real Activity recreations, all branch cursors, original source history, font 1.3 and signed receipt/capture identity in both locales"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Rotation never changes saved game history"

  - id: J7-OPEN-REPLAY-ROTATION-PUBLICATION-RO
    base: "36b23932e8b1fa2771fa83c2414e74cb013d4d08"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/OpenReplayRotationReceiptTest.java
    test: ro.atf.chess.OpenReplayRotationReceiptTest#requiresEveryRecreationAndTheExactEnlargedProfile
    contract: "Preserve every preceding replay oracle; require both real Activity recreations, all branch cursors, original source history, font 1.3 and signed receipt/capture identity in both locales"
    allowDelete: false

  - id: J7-OPEN-REPLAY-ROTATION-RUNNER-RO
    base: "36b23932e8b1fa2771fa83c2414e74cb013d4d08"
    from: scripts/run-android-sanity.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/OpenReplayRotationReceiptTest.java
    test: ro.atf.chess.OpenReplayRotationReceiptTest#requiresEveryRecreationAndTheExactEnlargedProfile
    contract: "Preserve every preceding replay oracle; require both real Activity recreations, all branch cursors, original source history, font 1.3 and signed receipt/capture identity in both locales"
    allowDelete: false

  - id: J7-CHROME-MAINMENULAYOUTTEST-JAVA-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiChromeParityTest.java
    test: ro.atf.chess.UiChromeParityTest#sharedProfilesKeepTheRailCenteredAndMenusAtTheirTrigger
    contract: "Preserve six chapters, every replay control, all game rows and Back visibility; relocate Back beside the title and retain actual native image checks with shared geometry and contextual destinations"
    allowDelete: false

  - id: J7-CHROME-PUZZLEEXPLAINLAYOUTTEST-JAVA-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java
    test: ro.atf.chess.PuzzleExplainLayoutTest#keepsTheFullWidthReplayBodyBetweenTheHeaderAndTheFixedControls
    contract: "Preserve six chapters, every replay control, all game rows and Back visibility; relocate Back beside the title and retain actual native image checks with shared geometry and contextual destinations"
    allowDelete: false

  - id: J7-CHROME-BOARDSANITY-JAVA-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiChromeParityTest.java
    test: ro.atf.chess.UiChromeParityTest#sharedProfilesKeepTheRailCenteredAndMenusAtTheirTrigger
    contract: "Preserve six chapters, every replay control, all game rows and Back visibility; relocate Back beside the title and retain actual native image checks with shared geometry and contextual destinations"
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "The last game shows its title, moves and local time with Back visible"

  - id: J7-CHROME-RELEASE-ANDROID-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#releaseCatalogKeepsTheCurrentAndOneComparisonVersion
    contract: "Advance only the patch metadata; preserve the source boundaries, test selection and SDK contract and keep the published link separate until promotion"
    allowDelete: false

  - id: J7-CHROME-RELEASE-ROOT-POM-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance only the patch metadata; preserve the source boundaries, test selection and SDK contract and keep the published link separate until promotion"
    allowDelete: false

  - id: J7-CHROME-RELEASE-TEST-POM-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#projectReadmeArchitectureMatchesTheExecutableBuild
    contract: "Advance only the patch metadata; preserve the source boundaries, test selection and SDK contract and keep the published link separate until promotion"
    allowDelete: false

  - id: J7-CHROME-TOOLBAR-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: atf-tests/src/test/java/ro/atf/chess/MatchToolbarResourcesTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchToolbarResourcesTest.java
    test: ro.atf.chess.MatchToolbarResourcesTest#sharesOneRowAndLetsLocalizedAutomationWrapInsideTheRemainingWidth
    contract: "Keep the three-line glyph, localized checked action and minimum 48 dp touch target while admitting the shared header and enlarged text"
    allowDelete: false

  - id: J7-CHROME-PUZZLE-STATUS-RO
    base: "81b306e114fead9a9699e7c9c999a7fad2fd2e74"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeResourcesTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeResourcesTest.java
    test: ro.atf.chess.PuzzleChromeResourcesTest#exposesStableLocalizedPuzzleOptionsAndNavigation
    contract: "Retain all original IDs and localized actions; add an explicit status target so native pixel evidence checks the first explanation line"
    allowDelete: false

  - id: CHESS-DOCUMENTATION-ARCHITECTURE-RO
    base: "1c8f36b664f0e5bf51d0115a275938c2efd8378b"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#documentedArchitectureRejectsMissingSourcesExtraModulesAndScopeDrift
    contract: "Redenumeste doar titlul arhitecturii proiectului in Chess; pastreaza topologia executabila, rutele catre owneri si toate cazurile negative pentru surse, module si scope."
    allowDelete: false

  - id: CHESS-DIAGRAM-CONTENT-RO
    base: "11c200c7934a1d72e100c1a5e6ea4fd79f43aabe"
    from: atf-tests/src/test/java/ro/atf/chess/MarkdownVisualContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.MarkdownDiagramGovernanceTest#typeCheckingPreservesTheExistingEdgeAndLegendRequirements
    contract: "Preserve every existing fence, presentation, orientation, semantic edge and adjacent legend rule; additionally reject unknown Mermaid kinds and diagrams without executable content"
    allowDelete: false

  - id: CHESS-NATIVE-MODELS-RO
    base: "036916e48af26c7f0a2ec2db02ab8d4b307892ec"
    from: atf-tests/src/test/java/ro/atf/chess/HardPuzzleStudyBenchmarkTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/NativeModelAuditTest.java
    test: ro.atf.chess.NativeModelAuditTest#rejectsMissingOrForeignModelsAndActualClocks
    contract: "Retain every original policy, digest, context, work, canonical acceptance and all-solved check; additionally reject missing, different or extended selective-model snapshots and stale actual native clocks without rewriting legacy receipts"
    allowDelete: false

  - id: CHESS-PORTABLE-WEB-CONTRACT-RO
    base: "036916e48af26c7f0a2ec2db02ab8d4b307892ec"
    from: atf-tests/src/test/java/ro/atf/chess/UiChromeParityTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiChromeParityTest.java
    test: ro.atf.chess.UiChromeParityTest#generatedWebPolicyAndExecutableAdapterUseTheSameCases
    contract: "Keep generation from the actual Java contract, byte-identical Web policy and all five executable adapter assertions; resolve the loaded class location rather than assuming Maven output inside the checkout"
    allowDelete: false

  - id: CHESS-EDITION-SHARED-FILES-RO
    base: "25e935b64ba285cd5b079a93bf3eb58915b8e5a1"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    test: ro.atf.chess.DocumentationPairGovernanceTest#pairedGateRejectsInventoryStructureLinksAndEvidenceDrift
    contract: "Păstrează negativele Markdown și dovezi de ediție; respinge sursa comună schimbată sau lipsă, cu excepții doar pentru guvernanța localizată declarată"
    allowDelete: false

  - id: CHESS-COACHING-QUIET-TAIL-RO
    base: "25e935b64ba285cd5b079a93bf3eb58915b8e5a1"
    from: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java
    test: ro.atf.chess.CoachingProofTest#aQuietPieceOfferIsClosedThroughTheVisiblePawnCaptureInHintAndReview
    contract: "Păstrează dovezile existente și adaugă aceeași regresie EN pentru oferta liniștită, captura vizibilă, recaptură și linia completă în indiciu și analiză"
    allowDelete: false

  - id: CHESS-OPENING-READY-NATIVE-RO
    base: "cd64ef4030bb005c719fd1bc643ab332a60ac3d2"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Present the first recommendation with its score, as requested; retain the native score-prefix, lesson-step, geometry, alternative and destination comparisons. The component controller adds single-result and stale-response checks without claiming native execution."
    allowDelete: false
    nativePath: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    nativeProbe: "Optional AI evaluates the current position without advancing the lesson"

  - id: CHESS-OPENING-READY-COMPONENT-RO
    base: "cd64ef4030bb005c719fd1bc643ab332a60ac3d2"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Preserve all nine existing opening cases and require six additional observable RO/EN, single-request, cue, late-result and failure cases in the audited Node receipt."
    allowDelete: false

  - id: CHESS-OPENING-REFERENCE-JVM-RO
    base: "347a9f3339a37ee5b72a0dcdcc748df3f908d421"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Preserve all 15 existing controller cases and add measured-reference provenance, White delta and no-extra-request checks in EN and RO"
    allowDelete: false

  - id: CHESS-REFERENCE-TABS-RO
    base: "0d67f96e9a31444665d1dccd37365ecb8fdb8047"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Preserve every preceding controller case and require six RO/EN one-to-three-line tab selection, cursor and no-repeat-analysis comparisons"
    allowDelete: false

  - id: CHESS-OPENING-REPLAY-SIZE-RO
    base: "7d0be1a50ae1cdab3dbab9f34d871ed8d992a29c"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Keep all 23 preceding controller cases and lesson sizing guards; add two EN/RO source-width capture and ordinary-dialog isolation cases, allowing the wider frame only inside the scoped replay"
    allowDelete: false

  - id: CHESS-OPENING-HINT-ROW-RO
    base: "d23457a240dd09ee0904dd728c22e31a319f1e56"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Preserve all 25 audited opening controller cases and add the replay-only one-row contract for three equal-width hint selectors at four source widths, without changing wrapping elsewhere"
    allowDelete: false

  - id: CHESS-LITE-ANDROID-RELEASE-1
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidOpponentEvidenceTest.java
    test: ro.atf.chess.AndroidOpponentEvidenceTest#acceptsBothUnscoredNativeDecisionsAndRejectsSubstitution
    contract: "Preserve the 37 exact coaching checks and add separately verified original opponent receipts; no invented score or native fallback"
    allowDelete: false

  - id: CHESS-LITE-ANDROID-RELEASE-2
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidOpponentEvidenceTest.java
    test: ro.atf.chess.AndroidOpponentEvidenceTest#acceptsBothUnscoredNativeDecisionsAndRejectsSubstitution
    contract: "Preserve the 37 exact coaching checks and add separately verified original opponent receipts; no invented score or native fallback"
    allowDelete: false

  - id: CHESS-LITE-ANDROID-RELEASE-3
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidOpponentEvidenceTest.java
    test: ro.atf.chess.AndroidOpponentEvidenceTest#acceptsBothUnscoredNativeDecisionsAndRejectsSubstitution
    contract: "Preserve the 37 exact coaching checks and add separately verified original opponent receipts; no invented score or native fallback"
    allowDelete: false

  - id: CHESS-LITE-ANDROID-RELEASE-4
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidStockfishSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AndroidOpponentEvidenceTest.java
    test: ro.atf.chess.AndroidOpponentEvidenceTest#acceptsBothUnscoredNativeDecisionsAndRejectsSubstitution
    contract: "Preserve the 37 exact coaching checks and add separately verified original opponent receipts; no invented score or native fallback"
    allowDelete: false

  - id: CHESS-LITE-ANDROID-RELEASE-5
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: android/app/build.gradle
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Align release version without changing test selection, API floor, signing or module isolation"
    allowDelete: false

  - id: CHESS-LITE-ANDROID-RELEASE-6
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: release-tools/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Align release version without changing test selection, API floor, signing or module isolation"
    allowDelete: false

  - id: CHESS-CALIBRATION-SCOPE-1
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/FourProfileEvidenceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CalibrationSuiteSelectionTest.java
    test: ro.atf.chess.CalibrationSuiteSelectionTest#measurementImportsStayExplicitWhileReleaseComponentsRetainProductContracts
    contract: "Keep optional measured campaigns and known-failing quality goals in explicit audit suites, without skipping or weakening product components"
    allowDelete: false

  - id: CHESS-CALIBRATION-SCOPE-2
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/FourProfileQualityGoalsTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CalibrationSuiteSelectionTest.java
    test: ro.atf.chess.CalibrationSuiteSelectionTest#measurementImportsStayExplicitWhileReleaseComponentsRetainProductContracts
    contract: "Keep optional measured campaigns and known-failing quality goals in explicit audit suites, without skipping or weakening product components"
    allowDelete: false

  - id: CHESS-CALIBRATION-SCOPE-3
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/LiteLeagueEvidenceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/CalibrationSuiteSelectionTest.java
    test: ro.atf.chess.CalibrationSuiteSelectionTest#measurementImportsStayExplicitWhileReleaseComponentsRetainProductContracts
    contract: "Keep optional measured campaigns and known-failing quality goals in explicit audit suites, without skipping or weakening product components"
    allowDelete: false

  - id: CHESS-LITE-LEGACY-AUDIT-1
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    test: ro.atf.chess.LearningGameAuditTest#versionedSetupsPreserveLegacyDefaultsAndExplicitEngineIdentity
    contract: "Preserve pinned legacy receipt hashes and explicit engine identity while testing all four actual opponent choices"
    allowDelete: false

  - id: CHESS-LITE-LEGACY-AUDIT-2
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java
    test: ro.atf.chess.LearningGameAuditTest#versionedSetupsPreserveLegacyDefaultsAndExplicitEngineIdentity
    contract: "Preserve pinned legacy receipt hashes and explicit engine identity while testing all four actual opponent choices"
    allowDelete: false

  - id: CHESS-LITE-EXTENT-OBSERVATIONS
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#componentReportsKeepInformationalEvidenceWithoutLosingAssertionRequirements
    contract: "Păstrează dovezile informative complete în faza reală; respinge corpurile fără aserțiuni chiar dacă pregătirea sau marcajul escapat imită aserțiuni"
    allowDelete: false

  - id: CHESS-LITE-LEGACY-AUDIT-3
    base: "3ed38cbcb231980cd27aeb526332c5291387a8c0"
    from: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    test: ro.atf.chess.MainMenuLayoutTest#theTwoDropdownsPresentChoicesInTheOrderTheMatchConsumesThem
    contract: "Preserve pinned legacy receipt hashes and explicit engine identity while testing all four actual opponent choices"
    allowDelete: false

  - id: CHESS-PREFLIGHT-RESULTS
    base: "1e21ab65af6e84acea4a10f237f8ad49cec0a1e2"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#preflightRejectsInventedCountsAndHiddenCaseFailures
    contract: "Păstrează controalele originale pentru lipsă/eșec/Git; cere cazuri reale de guvernanță cu identitate și lucru generat al semnării în afara studiilor retrase."
    allowDelete: false

  - id: CHESS-PREFLIGHT-IDENTITY
    base: "1e21ab65af6e84acea4a10f237f8ad49cec0a1e2"
    from: atf-tests/src/test/java/ro/atf/chess/TestChangePolicyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#preflightRejectsForeignMissingAndDuplicateIdentities
    contract: "Păstrează controalele originale pentru lipsă/eșec/Git; cere cazuri reale de guvernanță cu identitate și lucru generat al semnării în afara studiilor retrase."
    allowDelete: false

  - id: CHESS-PREFLIGHT-MODULE
    base: "1e21ab65af6e84acea4a10f237f8ad49cec0a1e2"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Păstrează controalele originale pentru lipsă/eșec/Git; cere cazuri reale de guvernanță cu identitate și lucru generat al semnării în afara studiilor retrase."
    allowDelete: false

  - id: CHESS-PREFLIGHT-SIGNING-WORK
    base: "1e21ab65af6e84acea4a10f237f8ad49cec0a1e2"
    from: release-tools/scripts/Initialize-J7Signing.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Păstrează controalele originale pentru lipsă/eșec/Git; cere cazuri reale de guvernanță cu identitate și lucru generat al semnării în afara studiilor retrase."
    allowDelete: false

  - id: CHESS-UI-PROMOTION-RAW-VERIFY
    base: "2cba36e7fc93948d97cac8c4b99f94a3cc37e616"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    test: ro.atf.chess.UiPromotionGateTest#oldRawOnlyCommandsCannotPromoteAndExistingGuardsRemain
    contract: "Preserve every existing raw component/native assertion guard under evidence-only verification; require reviewed-diff UI admission for qualification and publication."
    allowDelete: false

  - id: CHESS-UI-PROMOTION-DOWNLOAD
    base: "2cba36e7fc93948d97cac8c4b99f94a3cc37e616"
    from: release-tools/scripts/verify-authenticated-download.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    test: ro.atf.chess.UiPromotionGateTest#authenticatedAdapterRequiresAdmissionBeforeNetworkUse
    contract: "Require the same promotion request before credential/network access and at final authenticated publication; preserve full download and identity validation."
    allowDelete: false

  - id: CHESS-UI-PROMOTION-COMPACT-PUBLISHER
    base: "2cba36e7fc93948d97cac8c4b99f94a3cc37e616"
    from: atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    test: ro.atf.chess.UiPromotionGateTest#profileAndRawAssertionsMustMatchTheRenderedReport
    contract: "Bind shared-run compact Extent identities to original receipt bytes, preserving native rows, capture checks and legacy noncompact report contracts."
    allowDelete: false

  - id: CHESS-0181-COMPACT-HOME
    base: "3beb744c55c829179c8f96881e551978e900dbfe"
    from: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    test: ro.atf.chess.MainMenuLayoutTest#compactWebHomeKeepsEnlargedTextAndAccessibleTargets
    contract: "Preserve all Android home contracts and enlarged text; constrain compact Web spacing without clipping actions or reducing touch targets."
    allowDelete: false

  - id: CHESS-GOVKIT-BOOTSTRAP
    base: "42c813267360c157d08ae50c1ad703a464c423e3"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    test: ro.atf.chess.PlatformLibraryProvenanceTest#publishedPairsKeepTheProducerBytes
    contract: "Bootstrap only original published pairs and verify their physical bytes and coordinates using shared governance."
    allowDelete: false

  - id: CHESS-GOVKIT-TEST-SCOPE
    base: "42c813267360c157d08ae50c1ad703a464c423e3"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    test: ro.atf.chess.PlatformLibraryProvenanceTest#governanceKitIsTestScopedAndRejectsMismatchedPublication
    contract: "Select Governance Kit g3 and Core c6 in test scope and reject wrong metadata or a mismatched loaded archive."
    allowDelete: false

  - id: CHESS-GOVKIT-PROVENANCE
    base: "42c813267360c157d08ae50c1ad703a464c423e3"
    from: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    test: ro.atf.chess.PlatformLibraryProvenanceTest#publishedPairsKeepTheProducerBytes
    contract: "Preserve the exact delivered inventory, producer digests and embedded POM bytes with the shared publication verifier."
    allowDelete: false

  - id: CHESS-GOVKIT-AUDIT-BOUNDARY
    base: "42c813267360c157d08ae50c1ad703a464c423e3"
    from: atf-tests/src/test/java/ro/atf/chess/AuditBoundaryGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/AuditBoundaryGovernanceTest.java
    test: ro.atf.chess.AuditBoundaryGovernanceTest#auditAndDiagramPackagesDoNotImportRootTests
    contract: "Preserve the inventory and package dependency policy while parsing the required Java sources with the shared syntax analyzer."
    allowDelete: false

  - id: CHESS-GOVKIT-ARCHITECTURE-DOCS
    base: "42c813267360c157d08ae50c1ad703a464c423e3"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#documentedArchitectureRejectsMissingSourcesExtraModulesAndScopeDrift
    contract: "Check every direct ATF dependency against the architecture summary and preserve Maven, Gradle and test-scope negatives."
    allowDelete: false

  - id: CHESS-RAG-LOCALIZED-CLI
    base: "77ee7272e6ae5b488b7d85e8bf10d0d56b3b4db6"
    from: atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java
    test: ro.atf.chess.RagCliEncodingTest#redirectedStdoutPreservesUnicodeAndCitationHashesUnderLegacyCodepages
    contract: "Preserve the UTF-8 process contract and assert edition prose while keeping the pair command and argument order."
    allowDelete: false

  - id: CHESS-RAG-LOCALIZED-ROUTES
    base: "77ee7272e6ae5b488b7d85e8bf10d0d56b3b4db6"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java
    test: ro.atf.chess.ReleaseGovernanceTest#ragRetrievesOnlyAffectedGuidanceAndVerifiesTheAnchor
    contract: "Match localized instructions and diagnostics while preserving owner anchors, checks, flags and workflow order."
    allowDelete: false

  - id: CHESS-RAG-LOCALIZED-SIGNING
    base: "77ee7272e6ae5b488b7d85e8bf10d0d56b3b4db6"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#ragCoversTheModuleIdentityAndDeliveryScripts
    contract: "Keep the signing-continuity hint in the language of the edition without changing the signing commands or ownership."
    allowDelete: false

  - id: CHESS-RAG-SHARED-CATALOG-PAIR
    base: "137b9ecda6c3f8511923d39f83115bd6fff522e9"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    test: ro.atf.chess.DocumentationPairGovernanceTest#pairedGateRejectsInventoryStructureLinksAndEvidenceDrift
    contract: "Only the edition text can vary. Reject an owner or command change made in one shared RAG catalog."
    allowDelete: false

  - id: CHESS-RAG-SHARED-CATALOG-ROUTING
    base: "137b9ecda6c3f8511923d39f83115bd6fff522e9"
    from: atf-tests/src/test/java/ro/atf/chess/RagLocaleGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/RagLocaleGovernanceTest.java
    test: ro.atf.chess.RagLocaleGovernanceTest#localizedGuidanceSourceRequiresBothEditionsWithoutAMarkdownDiff
    contract: "Preserve paired verification for the retriever and cover both the new shared catalog and the localized text."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-01
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-02
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#currentDocumentationResolvesEveryLocalTargetAndHeading
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-03
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/HardAndroidApiTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HardAndroidApiTest.java
    test: ro.atf.chess.HardAndroidApiTest#theScannerRejectsModernFactoriesAndSequencedCallsButIgnoresExamples
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-04
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    test: ro.atf.chess.MainMenuLayoutTest#offersChaptersAndLocalPlayInBothLanguages
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-05
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/MatchToolbarResourcesTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchToolbarResourcesTest.java
    test: ro.atf.chess.MatchToolbarResourcesTest#sharesOneRowAndLetsLocalizedAutomationWrapInsideTheRemainingWidth
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-06
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    test: ro.atf.chess.PlatformLibraryProvenanceTest#publishedPairsKeepTheProducerBytes
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-07
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleChromePresentationComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleChromePresentationComponentTest.java
    test: ro.atf.chess.PuzzleChromePresentationComponentTest#keepsTheBulbQuietAndItsTouchTargetAccessibleOnBothAdapters
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-08
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeResourcesTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeResourcesTest.java
    test: ro.atf.chess.PuzzleChromeResourcesTest#exposesStableLocalizedPuzzleOptionsAndNavigation
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-09
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java
    test: ro.atf.chess.PuzzleExplainLayoutTest#keepsTheFullWidthReplayBodyBetweenTheHeaderAndTheFixedControls
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-10
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#outputAndClasspathChecksFailBeforeCredentialsAreUsed
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-11
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    test: ro.atf.chess.ReleaseVersionIdentityTest#candidateMetadataAgreesAcrossTheReactorAndAndroid
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-12
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/SourceBoundaryGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SourceBoundaryGovernanceTest.java
    test: ro.atf.chess.SourceBoundaryGovernanceTest#forbiddenImportsFailInNegativeFixturesAndDomainImportsRemainAllowed
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-13
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/StockfishOpponentModeComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/StockfishOpponentModeComponentTest.java
    test: ro.atf.chess.StockfishOpponentModeComponentTest#AndroidAndWebExposeThePlayableModeAndRouteItToStockfish
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-14
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#rejectsProseTablesAndCodeAtTheirActualSourceLine
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-15
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownVisualContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.governance.documentation.MarkdownDiagramGovernanceTest#typeCheckingPreservesTheExistingEdgeAndLegendRequirements
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-16
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-17
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: release-tools/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-18
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: release-tools/scripts/ReleaseWorkspace.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#outputAndClasspathChecksFailBeforeCredentialsAreUsed
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-01
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-02
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
    test: ro.atf.chess.DocumentationGovernanceTest#currentDocumentationResolvesEveryLocalTargetAndHeading
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-03
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/HardAndroidApiTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/HardAndroidApiTest.java
    test: ro.atf.chess.HardAndroidApiTest#theScannerRejectsModernFactoriesAndSequencedCallsButIgnoresExamples
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-04
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MainMenuLayoutTest.java
    test: ro.atf.chess.MainMenuLayoutTest#offersChaptersAndLocalPlayInBothLanguages
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-05
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/MatchToolbarResourcesTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchToolbarResourcesTest.java
    test: ro.atf.chess.MatchToolbarResourcesTest#sharesOneRowAndLetsLocalizedAutomationWrapInsideTheRemainingWidth
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-06
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java
    test: ro.atf.chess.PlatformLibraryProvenanceTest#publishedPairsKeepTheProducerBytes
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-07
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleChromePresentationComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleChromePresentationComponentTest.java
    test: ro.atf.chess.PuzzleChromePresentationComponentTest#keepsTheBulbQuietAndItsTouchTargetAccessibleOnBothAdapters
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-08
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeResourcesTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleChromeResourcesTest.java
    test: ro.atf.chess.PuzzleChromeResourcesTest#exposesStableLocalizedPuzzleOptionsAndNavigation
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-09
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java
    test: ro.atf.chess.PuzzleExplainLayoutTest#keepsTheFullWidthReplayBodyBetweenTheHeaderAndTheFixedControls
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-10
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#outputAndClasspathChecksFailBeforeCredentialsAreUsed
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-11
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseVersionIdentityTest.java
    test: ro.atf.chess.ReleaseVersionIdentityTest#candidateMetadataAgreesAcrossTheReactorAndAndroid
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-12
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/SourceBoundaryGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/SourceBoundaryGovernanceTest.java
    test: ro.atf.chess.SourceBoundaryGovernanceTest#forbiddenImportsFailInNegativeFixturesAndDomainImportsRemainAllowed
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-13
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/StockfishOpponentModeComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/StockfishOpponentModeComponentTest.java
    test: ro.atf.chess.StockfishOpponentModeComponentTest#AndroidAndWebExposeThePlayableModeAndRouteItToStockfish
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-14
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#rejectsProseTablesAndCodeAtTheirActualSourceLine
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-15
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownVisualContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.governance.documentation.MarkdownDiagramGovernanceTest#typeCheckingPreservesTheExistingEdgeAndLegendRequirements
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-16
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-17
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: release-tools/pom.xml
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#reactorConsumesOneIndependentReleaseArtifact
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-18
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: release-tools/scripts/ReleaseWorkspace.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.ReleaseModuleLayoutTest#outputAndClasspathChecksFailBeforeCredentialsAreUsed
    contract: "Retain every original test identity, negative assertion and Chess policy while executing the reusable source, Markdown, Maven and XML mechanisms through the qualified shared binary; preserve auditable Extent evidence."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-EN-19
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    test: ro.atf.chess.DocumentationPairGovernanceTest#pairedGateRejectsInventoryStructureLinksAndEvidenceDrift
    contract: "Retain every original bilingual rejection oracle. Preserve physical inline-link and reference-definition order while adapting common Markdown facts; reject reordered destinations and accept the ordered repair."
    allowDelete: false

  - id: CHESS-SHARED-GOVERNANCE-RO-19
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java
    test: ro.atf.chess.DocumentationPairGovernanceTest#pairedGateRejectsInventoryStructureLinksAndEvidenceDrift
    contract: "Retain every original bilingual rejection oracle. Preserve physical inline-link and reference-definition order while adapting common Markdown facts; reject reordered destinations and accept the ordered repair."
    allowDelete: false

  - id: CHESS-SHARED-LEGEND-EN-01
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#acceptsBothLanguagesAndWrappedResponsibilityBullets
    contract: "Keep both localized bullet continuations, physical structural diagnostics and the rejection after a blank line. Verify the original inline View code span and following reference."
    allowDelete: false

  - id: CHESS-SHARED-LEGEND-RO-01
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#acceptsBothLanguagesAndWrappedResponsibilityBullets
    contract: "Keep both localized bullet continuations, physical structural diagnostics and the rejection after a blank line. Verify the original inline View code span and following reference."
    allowDelete: false

  - id: CHESS-SHARED-COVERAGE-XML-EN-01
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/MatchStoreCoverageGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchStoreCoverageGovernanceTest.java
    test: ro.atf.chess.MatchStoreCoverageGovernanceTest#checkedInProfileKeepsThePersistenceMeasureOptInAndOwned
    contract: "The J0 secure XML reader rejects document types. All original XPath assertions for the MatchStore coverage profile, selector, class population and numeric thresholds remain intact."
    allowDelete: false

  - id: CHESS-SHARED-COVERAGE-XML-RO-01
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/MatchStoreCoverageGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/MatchStoreCoverageGovernanceTest.java
    test: ro.atf.chess.MatchStoreCoverageGovernanceTest#checkedInProfileKeepsThePersistenceMeasureOptInAndOwned
    contract: "The J0 secure XML reader rejects document types. All original XPath assertions for the MatchStore coverage profile, selector, class population and numeric thresholds remain intact."
    allowDelete: false

  - id: CHESS-SHARED-GUIDE-LINES-EN-01
    base: "bb4a4b0bbf601b55798c613d4f370c2b2c59f394"
    from: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    test: ro.atf.chess.GameFlowDocumentationGovernanceTest#theGuideNamesFourIndependentAuditedComparisons
    contract: "Keep the four original audited comparisons, accept the same evidence records with LF or CRLF and reject a blank line inside a record."
    allowDelete: false

  - id: CHESS-SHARED-GUIDE-LINES-RO-01
    base: "8c2a7ea7cd26eb37c7989ec4387ed46b1d52200a"
    from: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    test: ro.atf.chess.GameFlowDocumentationGovernanceTest#theGuideNamesFourIndependentAuditedComparisons
    contract: "Keep the four original audited comparisons, accept the same evidence records with LF or CRLF and reject a blank line inside a record."
    allowDelete: false

  - id: CHESS-DOCUMENTATION-OWNERS-INVENTORY
    base: b5e1b9174a7f9cd9ec984874d6fc52c299cf5786
    from: atf-tests/src/test/java/ro/atf/chess/ModuleReadmeGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ModuleReadmeGovernanceTest.java
    test: ro.atf.chess.ModuleReadmeGovernanceTest#discoversAddedNestedModulesAndIgnoresBuildOutput
    contract: Verifică descoperirea modulelor Maven și Gradle imbricate prin inventarul comun folosit și de matricea selectorilor.
    allowDelete: false

  - id: CHESS-BOLD-LEGEND-GRAMMAR
    base: "64887826e8619ad1964368a1c86e0c3f0b66bc15"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContract.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#rejectsExpandedMisidentifiedAndUnterminatedSummaries
    contract: "Reject bare, misidentified, or unterminated titles while preserving the previous legend checks."
    allowDelete: false

  - id: CHESS-BOLD-LEGEND-FIXTURES
    base: "64887826e8619ad1964368a1c86e0c3f0b66bc15"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java
    test: ro.atf.chess.governance.documentation.DiagramLegendContractTest#acceptsBothLanguagesAndWrappedResponsibilityBullets
    contract: "Accept the canonical bold title in both editions and preserve the explained ownership bullets."
    allowDelete: false
```

</details>

<!-- test-change-register:end -->

## Schema YAML

| Câmp | Rol |
|---|---|
| `id`, `base` | ID stabil și unic pentru control și SHA-ul complet al bazei Git revizuite. |
| `from`, `replacement` | Căi exacte de la rădăcina proiectului. Înlocuitorul indică fișierul care deține metoda de probă. |
| `test`, `contract` | Selectorul JUnit exact `clasă#metodă` și comportamentul protejat. Metoda trebuie să apară o singură dată în suita de componente sau de guvernanță și să folosească auditul Extent. |
| `allowDelete` | Permisiune explicită de ștergere. Ștergerea cere `true` și un fișier înlocuitor distinct. |
| `nativePath`, `nativeProbe` | Sursa Android păstrată și eticheta stabilă a aserțiunii. Declarați ambele câmpuri pentru migrarea din Android în JVM. Metoda înlocuitoare aparține suitei de componente. |

La mutarea din Android în JVM, comparați aserțiunile vechi cu cele noi. Păstrați proba Android pentru comportamentul care cere un dispozitiv sau un emulator, inclusiv gesturi, randare, date Android și restart de proces.

`CHESS-NATIVE-HARD-ALEKHINE-ORACLE` leagă schimbarea sursei de o probă de componentă pentru poziția exactă și cele două adâncimi Stockfish. Ghidul de diagnostic consemnează rezultatul măsurat. [Diagnosticul Native Hard](../testing/native-diagnostics.md#diagnosticul-căutării-în-alehină)

## Formatul comun

J1 păstrează baza revizuită, căile exacte, motivul și comanda probei. Whist urmărește diff-ul revizuit prin proba originală până la calificarea release-ului. Chess aplică același traseu cu schema YAML locală și runnerul JUnit. [Controalele J1](https://github.com/crististefanita/atf_j1/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) · [Traseul probei în Whist](https://github.com/crististefanita/whist/blob/main/docs/governance/ATF_TestChangesBaseline.md#test-change-proof-flow)
