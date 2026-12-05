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

Deschideți mai jos intrările recente. Pentru controalele istorice, alegeți baza Git revizuită și restrângeți căutarea la calea exactă. Controlul aceleiași căi pe altă bază aparține altei revizuiri. [Sursa YAML](../testing/test-changes.yaml)

```powershell
node scripts/render-test-change-register.cjs --list-bases
node scripts/render-test-change-register.cjs --base $reviewBase
node scripts/render-test-change-register.cjs --base $reviewBase --path $changedPath
```

Căutarea returnează YAML-ul înregistrat pentru baza exactă și calea opțională. Lipsa unui control și perechile bază/cale ambigue produc eroare. `TestChangeReview` verifică eligibilitatea pe diff-ul real al candidatului. [Selecția verificărilor de release](../release/README.md#verificări-selectate-din-diff-ul-revizuit)

După editarea YAML-ului, regenerați și verificați declarațiile afișate mai jos.

```powershell
node scripts/render-test-change-register.cjs
node scripts/render-test-change-register.cjs --check
```

<!-- test-change-register:start -->

<details>
<summary><strong>CHESS-WEB-STUDY-ORIGINAL-ASSERTIONS</strong></summary>

```yaml
testChanges:
  - id: CHESS-WEB-STUDY-ORIGINAL-ASSERTIONS
    base: "478f302097391ee1cda09a2b6b9aff905542cae7"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    test: ro.atf.chess.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser
    contract: "Preserve the exact offline study inventory and import original Node comparison values from the same execution."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-ANALYSIS-FLOW-EVIDENCE</strong></summary>

```yaml
testChanges:
  - id: CHESS-ANALYSIS-FLOW-EVIDENCE
    base: "478f302097391ee1cda09a2b6b9aff905542cae7"
    from: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    test: ro.atf.chess.GameFlowDocumentationGovernanceTest#theAnalysisBoardGuideKeepsHistoryLegalitySlotsAndWebReturnAuditable
    contract: "Bind the analysis journey to exact component assertions for history, terminal legality, slot capacity and Web return."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-LANGGRAPH-PARTIAL-RECEIPTS</strong></summary>

```yaml
testChanges:
  - id: CHESS-LANGGRAPH-PARTIAL-RECEIPTS
    base: "be51d5ef98b8a2d0c884e0e514b3ceece45b9ab4"
    from: atf-tests/src/test/java/ro/atf/chess/release/RagPlanPreparationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/release/RagPlanPreparationTest.java
    test: ro.atf.chess.release.RagPlanPreparationTest#pilotReportsTheGitSelectionAndValidatesPartialOriginalReceipts
    contract: "Keep the exact Git selector and admit only original XML from the bound execution while identifying missing and unexpected reports."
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
