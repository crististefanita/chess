# Contractul de calitate a codului

## Pe scurt

Folosește ghidul ca să alegi unde faci o schimbare și prin ce probă o verifici. Găsește modulul responsabil în [atlasul arhitecturii](architecture.md), apoi alege cea mai mică probă relevantă din [strategia de testare](testing/README.md#alegerea-nivelului).

## Proprietatea și direcția dependențelor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Android și Web folosesc aceleași reguli de șah
    accDescr: Adaptoarele Android și Web depind de chess-core pentru regulile comune și starea partidei.
    Android["Android"] -->|folosește reguli| Core["chess-core"]
    Web["Web"] -->|folosește reguli| Core
```

<details>
<summary><strong>Legendă — cine răspunde de fiecare parte</strong></summary>

- `chess-core` păstrează regulile, starea partidei și deciziile comune celor doi clienți.
- Android gestionează interfața nativă, preferințele, ciclul de viață și accesibilitatea. Web gestionează interfața, stocarea și mesajele workerului din browser.
- `release-tools` verifică dovezile de livrare și indică probele relevante. `atf-tests` deține verificările de componentă și guvernanță.

</details>

<details>
<summary><strong>Referințe — arhitectură și verificarea surselor</strong></summary>

- [Atlasul arhitecturii](architecture.md)
- [SourceBoundaryGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/source/SourceBoundaryGovernanceTest.java)

</details>

## Revizia schimbării

1. **Așază regula.** Păstrează deciziile de șah comune în nucleu. Lasă randarea, stocarea specifică și ciclul de viață în adaptoare.
2. **Dă tranziției un singur responsabil.** Folosește rezultate explicite la granița dintre module. Dovezile lipsă, expirate sau incomplete trebuie să se distingă de un rezultat reușit.
3. **Grupează după responsabilitate.** Extrage o regulă comună când clienții o pot folosi fără API-uri de platformă. Desparte un pachet prea mare după o responsabilitate pe care codul o are deja.
4. **Alege proba cea mai apropiată.** Începe cu o verificare de componentă. Adaugă o probă Android sau Web când comportamentul depinde de aplicația instalată sau de site-ul servit. [Alegerea nivelului de testare](testing/README.md#alegerea-nivelului)

## Guvernanță executabilă

| Ce verificăm | Verificare executabilă |
|---|---|
| Importurile în sursele Java de producție | [SourceBoundaryGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/source/SourceBoundaryGovernanceTest.java) |
| Dimensiunea pachetului Java și directorul | [Coeziunea pachetelor](#coeziunea-pachetelor) |
| Apelurile delegate către J0 | [SharedGovernanceAdoptionTest](../atf-tests/src/test/java/ro/atf/chess/governance/source/SharedGovernanceAdoptionTest.java) |
| Declarațiile de build, Markdown, diagramele și edițiile | [DocumentationGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) · [Verificarea documentației](governance/README.md#verificarea-documentației) |
| Încadrarea în suite JVM și dovezile Extent | [SuiteGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/suites/SuiteGovernanceTest.java) · [ExtentGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/audit/ExtentGovernanceTest.java) |
| Feedbackul activ și rutele RAG | [Ciclul documentației](testing/documentation-lifecycle.md) |

Folosește `ChessGovernanceSuite` pentru verificarea completă. [Comenzile suitelor JVM](../atf-tests/test-matrix.md#suite-jvm) arată cum rulezi suita și păstrezi raportul într-un director de lucru dedicat.

<details>
<summary><strong>Ce observă verificările surselor</strong></summary>

- Verificarea importurilor analizează declarațiile Java din directoarele de producție obligatorii. Respinge directoarele lipsă sau goale și recunoaște importurile scrise cu secvențe Unicode. Uneltele de livrare pot folosi pachetele bibliotecii comune de guvernanță.
- [Governance Kit din J0](../lib/README.Governance.md) oferă verificări reutilizabile pentru Java, Markdown și XML. Chess alege intrările și decide ce dovezi sunt admise.
- Poarta bilingvă compară structura și legăturile. Revizia umană verifică sensul și randarea fiecărei ediții, iar probele de platformă verifică aplicația instalată sau site-ul servit.

</details>

### Coeziunea pachetelor

Chess permite până la opt fișiere Java pe pachet și set de surse în directoarele verificate. Directorul trebuie să corespundă declarației pachetului.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Verificarea dimensiunii și directorului pachetului
    accDescr: Testul compară declarațiile Java cu directoarele și aplică limita comună de opt fișiere.
    Sources["Java"] -->|intră în| Rule["Regula J0"]
    Rule -->|produce| Report["Raport"]
```

<details>
<summary><strong>Legendă — cum citești raportul pe pachete</strong></summary>

- Un pachet se numără separat în fiecare set de surse verificat.
- Inventarul arată numărul de fișiere pe pachet. O depășire indică fișierele afectate.
- O declarație în directorul greșit eșuează separat. Corectează împreună responsabilitatea și directorul ei.

</details>

<details>
<summary><strong>Referințe — directoare verificate și dovezi</strong></summary>

- [PackageCohesionGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/structure/PackageCohesionGovernanceTest.java)
- [Dovezi privind coeziunea pachetelor](../artifacts/governance/package-cohesion.md)

</details>

## Responsabilitatea feedback-ului

Înregistrează o problemă reproductibilă cu responsabil, dovadă și criteriu de închidere. Mută regula confirmată în ghidul care o deține și închide punctul de feedback după verificare. [Registrul de feedback](feedback/README.md) · [Ciclul documentației](testing/documentation-lifecycle.md)
