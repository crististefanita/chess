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
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Revizuirea unei schimbări de test protejate
    accDescr: Diff-ul Git selectează controlul local. Proba JUnit produce rapoartele Extent și recepția de revizuire a candidatului.
    Diff["Diff Git"] -->|selectează| Control["Control YAML"]
    Control -->|indică| Method["Metodă JUnit"]
    Method -->|produce| Extent["Extent"]
    Extent -->|susține| Gate["Calificare"]
```

<details>
<summary><strong>Legendă — diff, control și probă</strong></summary>

- Baza și calea exactă determină controlul eligibil.
- Metoda JUnit protejează regula și consemnează aserțiunile în Extent.
- Calificarea candidatului folosește recepția de revizuire alături de celelalte dovezi cerute pentru release.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [test-changes.yaml](../testing/test-changes.yaml)
- [TestChangePolicyTest.java](../../atf-tests/src/test/java/ro/atf/chess/TestChangePolicyTest.java)

</details>

## Controale înregistrate

Deschideți mai jos intrările recente. Pentru controalele istorice, alegeți baza Git revizuită și restrângeți căutarea la calea exactă. Controlul aceleiași căi pe altă bază aparține altei revizuiri. [Sursa YAML](../testing/test-changes.yaml)

<details>
<summary><strong>Listează bazele de revizuire disponibile</strong></summary>

```powershell
node scripts/render-test-change-register.cjs --list-bases
node scripts/render-test-change-register.cjs --base $reviewBase
node scripts/render-test-change-register.cjs --base $reviewBase --path $changedPath
```

</details>

Căutarea returnează YAML-ul înregistrat pentru baza exactă și calea opțională. Lipsa unui control și perechile bază/cale ambigue produc eroare. `TestChangeReview` verifică eligibilitatea pe diff-ul real al candidatului. [Selecția verificărilor de release](../release/README.md#verificări-selectate-din-diff-ul-revizuit)

După editarea YAML-ului, regenerați și verificați declarațiile afișate mai jos.

<details>
<summary><strong>Regenerează registrul localizat</strong></summary>

```powershell
node scripts/render-test-change-register.cjs
node scripts/render-test-change-register.cjs --check
```

</details>

<!-- test-change-register:start -->

<details>
<summary><strong>CHESS-PAGES-ARTIFACT-READINESS</strong></summary>

```yaml
testChanges:
  - id: CHESS-PAGES-ARTIFACT-READINESS
    base: "477570ae0211cf86c4d8a4b77ba3f620a38e4852"
    from: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    test: ro.atf.chess.PagesWorkflowComponentTest#actualDeploymentScriptBindsTheUploadAndFailsClosedWithoutPublishingFalseSuccess
    contract: "Keep the exact upload receipt and original failure checks. Exercise delayed visibility of the same ID, bounded retries, access denial and a foreign receipt after recovery."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-OPENING-COMPACT-CONTROLS</strong></summary>

```yaml
testChanges:
  - id: CHESS-OPENING-COMPACT-CONTROLS
    base: "f8206ea2f4186f8958c15871e73ea475dc5d0ed7"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Keep the original opening assertions and verify the shared 48 px replay controls and named comparison action across valid and invalid EN/RO branches."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-MATCH-ARCHIVE-RAG-LINT</strong></summary>

```yaml
testChanges:
  - id: CHESS-MATCH-ARCHIVE-RAG-LINT
    base: "fd415b1127de3ae9d274bda1333c3c71a771902f"
    from: atf-tests/src/test/java/ro/atf/chess/release/RagRouteCatalogTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/release/RagRouteCatalogTest.java
    test: ro.atf.chess.release.RagRouteCatalogTest#matchArchiveGuidanceIncludesRecoveryLintAndSeparateDeviceChecks
    contract: "Route archive changes to the existing recovery component, Android release lint and the separately reported device check."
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

`CHESS-NATIVE-HARD-ALEKHINE-ORACLE` leagă schimbarea sursei de o probă de componentă pentru poziția exactă și cele două adâncimi Stockfish. Ghidul de diagnostic definește măsurarea rezultatului. [Diagnosticul Native Hard](../testing/native-diagnostics.md#oracol-independent)
