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
- [TestChangePolicyTest.java](../../atf-tests/src/test/java/ro/atf/chess/release/changes/TestChangePolicyTest.java)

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
<summary><strong>CHESS-MAIN-RO-WEB-BUILD-PACKAGING</strong></summary>

```yaml
testChanges:
  - id: CHESS-MAIN-RO-WEB-BUILD-PACKAGING
    base: "738536abbd7ddc8daafa717e0c0043e12a57d7c3"
    from: atf-tests/src/test/java/ro/atf/chess/release/qualification/PromotionPackagingEvidenceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/release/qualification/PromotionPackagingEvidenceTest.java
    test: ro.atf.chess.release.qualification.PromotionPackagingEvidenceTest#routesPackagingAndAutomationToTheirEvidenceOwners
    contract: "Route the relocated Web build and historical diff to the UI promotion evidence owner without changing JVM automation."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-MAIN-RO-WEB-BUILD-STACK</strong></summary>

```yaml
testChanges:
  - id: CHESS-MAIN-RO-WEB-BUILD-STACK
    base: "738536abbd7ddc8daafa717e0c0043e12a57d7c3"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/ReadmeStackGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/ReadmeStackGovernanceTest.java
    test: ro.atf.chess.governance.documentation.ReadmeStackGovernanceTest#rootStackAndOwnerMapAgreeWithTheActualBuildDeclarations
    contract: "Keep the README technology declarations linked to the Web build entrypoint in web/tools and preserve its Java target."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-ARTIFACT-CATALOG-WORKSPACE-RO</strong></summary>

```yaml
testChanges:
  - id: CHESS-ARTIFACT-CATALOG-WORKSPACE-RO
    base: "a225debd83f07e98de5c2a686a9204f357438206"
    from: release-tools/scripts/ReleaseWorkspace.ps1
    replacement: atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseModuleLayoutTest.java
    test: ro.atf.chess.release.policy.ReleaseModuleLayoutTest#javaAndPowerShellLocateTheSameRelocatedCheckout
    contract: "Keep release qualification and original evidence verifiable after moving the catalog beneath artifacts."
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
