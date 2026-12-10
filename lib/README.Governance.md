# Governance Kit

## Domeniu

Chess folosește publicația J0 calificată `atf.api:atf-governance-kit:1.0.0-g19`.
Biblioteca deține mecanismele reutilizabile. Chess deține intrările admise, politica modulelor și deciziile asupra dovezilor.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Sources["Surse admise"] -->|furnizează| Kit["Mecanisme comune"]
    Kit -->|returnează fapte| Policy["Politica Chess"]
    Policy -->|consemnează| Evidence["JUnit și Extent"]
```

<details>
<summary><strong>Legendă — responsabilitatea implementării și politicii</strong></summary>

- Inventarul admite intrări locale exacte; rădăcinile obligatorii lipsă sunt refuzate.
- Biblioteca parsează intrarea și returnează fapte tipate sau diagnostice.
- Chess selectează profilul și păstrează aserțiunile negative originale.
- JUnit și Extent consemnează verificările executate; adoptarea bibliotecii nu califică jocul sau release-ul.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [library-provenance.json](library-provenance.json)
- [SharedGovernanceAdoptionTest.java](../atf-tests/src/test/java/ro/atf/chess/governance/source/SharedGovernanceAdoptionTest.java)
- [PackageCohesionGovernanceTest.java](../atf-tests/src/test/java/ro/atf/chess/governance/structure/PackageCohesionGovernanceTest.java)

</details>

| Mecanism | API comun | Responsabilitate locală |
|---|---|---|
| Inventar și sintaxă Java | `SourceInventory`, `JavaSourceContext`, `JavaSourceFacts` | Module obligatorii, importuri interzise și politica Android API 26. |
| Coeziunea pachetelor | `PackageCohesionRules` | Opt fișiere Java pe pachet și set de surse, cu declarații și directoare conforme. |
| Markdown și diagrame | `MarkdownSource`, `MermaidGraph`, `MarkdownChecks`, `LegendBodyRules` | Tipuri acceptate, relații LR, rezumate localizate și legende stricte cu marcatori și limite opționale de lizibilitate pentru tabele. |
| Linkuri și fapte Maven | `MarkdownLinkSyntax`, `MarkdownAnchorIndex`, `MavenProject` | Rute obligatorii, graful modulelor și interogări restrânse ale declarațiilor de surse. |
| Documente și rapoarte XML | `XmlDocuments`, `NativeXmlReports` | Schema recepțiilor Chess, identitatea sursei/rulării și reconcilierea Extent. |
| Admiterea binarelor | `PublishedLibrary`, `LibraryIdentity` | Coordonate exacte, sigiliul surselor și amprentele arhivelor fizice/încărcate. |
| Responsabilitatea implementării | `LegacyImplementationRules` | Căi explicite ale fațadelor și ținte delegate efectiv; fără motor comun copiat. |

[Politica surselor](../docs/code-quality.md) · [Responsabilitățile testelor](../atf-tests/README.md)

## Build și dovezi

[POM-ul rădăcină](../pom.xml) centralizează versiunea selectată și instalează JAR-ul/POM-ul autonom livrat. [Manifestul](library-provenance.json) păstrează sigiliul surselor și 198 de teste executate de producător. Acest rezultat nu înlocuiește acceptanța consumatorului Chess.

[POM-ul testelor](../atf-tests/pom.xml) selectează Governance Kit și nucleul neutru Core c6 cu scope test. [Validatorul independent de release](../release-tools/pom.xml) le folosește ca dependențe de tooling la execuție. Nu intră în codul jocului Android sau Web. Core c4 și generațiile existente Console, Mock, Reporting și Test Kit își păstrează descriptorii și identitatea originală a octeților.

[Adaptorul PowerShell](../release-tools/scripts/ReleaseWorkspace.ps1) validează binarele auxiliare selectate față de manifest înainte să lanseze Java. Binarele ATF lipsă, modificate sau învechite sunt refuzate cu indicația de reconstruire. Nu folosește clasele testelor consumatorului ca alternativă.

<details>
<summary><strong>Rularea controalelor focalizate ale bibliotecii comune</strong></summary>

Folosiți un JDK 21 complet, Maven și un director temporar extern deținut. Rezolvați normal dependențele înainte de a selecta modul offline.

```powershell
$workRoot = Join-Path (Split-Path (Get-Location).Path -Parent) ('chess-verification-' + (Get-Date -Format yyyyMMdd-HHmmss))
New-Item -ItemType Directory -Path $workRoot | Out-Null
mvn -B -ntp -pl atf-tests -am test '-Dtest=SharedGovernanceAdoptionTest,PackageCohesionGovernanceTest,PlatformLibraryProvenanceTest,SourceBoundaryGovernanceTest,ReleaseModuleLayoutTest,MarkdownDiagramGovernanceTest,DiagramLegendContractTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/governance-report.html"
```

</details>

`SharedGovernanceAdoptionTest` respinge un namespace care imită biblioteca și o fațadă fără apelul comun obligatoriu, apoi verifică reparațiile. `PlatformLibraryProvenanceTest` leagă toate cele șapte perechi și arhivele Governance Kit/Core încărcate. `ReleaseModuleLayoutTest` verifică binare lipsă sau modificate și preflight-ul autonom real, fără semnare ori publicare.

## Granițe locale deliberate

<details>
<summary><strong>Java specific edițiilor existent</strong></summary>

Adoptarea păstrează patru diferențe Java localizate preexistente; adaptoarele comune noi sunt identice în ambele ediții.

- [Roluri și fixture-uri de documentație localizate](../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java).
- [Fixture-uri pentru documentația release-ului](../atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseGovernanceTest.java).
- [Fixture-uri ale aprobărilor localizate](../atf-tests/src/test/java/ro/atf/chess/release/changes/TestChangePolicyTest.java).
- [Ghidaj RAG tradus](../release-tools/src/main/java/ro/atf/chess/release/rag/RagEditionText.java).

</details>

Chess păstrează decodorul schema-1 al aserțiunilor Node: ID-urile de rulare, indicii rândurilor și escaparea aparțin protocolului său. Promovarea release-ului, identitatea APK, contractele bilingve cu ordinale/exemple și reconcilierea Extent sunt autoritate locală. Consumatorii lor folosesc parsarea comună; deciziile de politică nu sunt delegate.

Proba Android API păstrează visitorul AST deoarece setul API acceptat este specific Chess. Compilatorul și capturile surselor sunt comune. Compilatorul replay Web creează un artifact real; nu dublează motorul de analiză a surselor.

Adoptarea nu introduce E2E noi, generare Atlas, emulator sau algoritmi de produs. [Strategia de acceptanță](../docs/testing/README.md)

