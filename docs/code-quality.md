# Contractul de calitate a codului

Folosiți ghidul împreună cu [atlasul arhitecturii](architecture.md) pentru a
stabili ownerul unei schimbări, apoi alegeți dovezile din [strategia de testare](testing/README.md).
Ghidul descrie limitele și regulile verificabile ale proiectului Chess.

## Proprietatea și direcția dependențelor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Android["Adaptor Android"] -->|folosește reguli| Core["chess-core"]
    Web["Adaptor Web"] -->|folosește reguli| Core
    Tests["Componente JVM"] -->|verifică reguli| Core
    Tests -->|verifică dovezi| Governance["Guvernanță release"]
```

<details>
<summary><strong>Legendă — proprietarii runtime-ului și limita verificării</strong></summary>

- `chess-core` deține regulile de șah, starea partidei, proiecțiile comune și
  politicile pure folosite de ambii clienți.
- Android deține view-urile Android, preferințele, ciclul de viață și adaptoarele
  de accesibilitate. Web deține prezentarea browserului, stocarea și mesajele
  workerului.
- `release-tools` deține dovezile release-ului și rutele consultative. Nu face
  parte din comportamentul jocului.
- `atf-tests` deține verificările de componentă și guvernanță. ATF Reporting și
  Test Kit rămân dependențe cu scope de test.
- Săgețile arată direcția dependențelor, nu afirmă că adaptoarele partajează
  codul de randare.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [SourceBoundaryGovernanceTest.java](../atf-tests/src/test/java/ro/atf/chess/governance/source/SourceBoundaryGovernanceTest.java)
- [architecture.md](architecture.md)

</details>

Atlasul arhitecturii rămâne ownerul inventarului complet de module și al
topologiei build-ului. Acest ghid deține doar regulile de revizie de mai jos.

## Revizia schimbării

- Păstrați deciziile de domeniu în `chess-core`; păstrați efectele sistemului de
  operare, browserului, stocării, randării și ciclului de viață în adaptoarele
  platformei.
- Partajați o regulă prin core numai când Android și Web pot folosi același
  comportament fără să importe API-urile vreunei platforme.
- Atribuiți fiecărei tranziții de stare un singur owner. Adaptoarele traduc
  intrarea și prezintă rezultatul; nu reimplementează tacit regulile jocului sau
  politica de persistență.
- Preferați starea tipizată și rezultate explicite la boundary-uri. Un fallback
  nu trebuie să transforme dovezile lipsă, expirate sau incomplete într-un
  rezultat reușit.
- Extrageți o abstracție când elimină o politică duplicată sau izolează o limită
  reală. Nu împărțiți clase și nu adăugați module doar pentru a respecta un prag
  de dimensiune.
- Adăugați cel mai mic test de componentă care observă contractul schimbat.
  Păstrați sanity-ul nativ sau de browser doar pentru comportamentul platformei
  pe care o componentă nu îl poate observa. [Alegerea nivelului de testare](testing/README.md#alegerea-nivelului)

## Guvernanță executabilă

| Contract | Guard | Ce nu demonstrează |
|---|---|---|
| Importurile surselor de producție respectă limitele platformelor | `SourceBoundaryGovernanceTest` | Reflecție, bytecode generat și comportament runtime |
| Fiecare pachet Java respectă limita de opt fișiere | `PackageCohesionGovernanceTest` | Comportamentul jocului |
| Parserele comune rămân la producător, iar fațadele execută apelurile declarate | `SharedGovernanceAdoptionTest` | Corectitudinea fiecărei decizii de politică specifice proiectului |
| Arhitectura din README corespunde declarațiilor Maven și Gradle | `DocumentationGovernanceTest` | Dacă proza explică fiecare clasă |
| Linkurile, ancorele, Markdown-ul și diagramele rămân navigabile | `DocumentationGovernanceTest`, `MarkdownDiagramGovernanceTest`, `DiagramLegendContractTest` | Sensul traducerii sau pixelii randării Android/Web |
| Fiecare test JVM aparține unei singure suite primare și are audit Extent | `SuiteGovernanceTest`, `ExtentGovernanceTest` | Randarea nativă sau în browser |
| Documentele în engleză și română păstrează inventarul și structura pereche | `DocumentationPairGovernanceTest` | Echivalența semantică a prozei și exemplelor reformulate |
| [Ciclul feedbackului activ](testing/documentation-lifecycle.md) | `FeedbackLifecycleTest` | Reparația efectivă sau calificarea forței de joc |
| [Planificarea Hard și RAG localizat](testing/documentation-lifecycle.md) | `HardRagGovernanceTest`, `RagLocaleGovernanceTest` | Teste executate, traducere semantică sau Elo măsurat |

Rulați suita de guvernanță a proiectului dintr-o copie curată în TMP:

<details>
<summary><strong>Rulează guvernanța surselor și arhitecturii</strong></summary>

```powershell
mvn -pl atf-tests -am test '-Dtest=ChessGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' '-Dchess.extent=target/engineering-governance.html'
```

</details>

Verificarea importurilor analizează fișierele din toate directoarele de producție obligatorii într-o singură invocare a compilatorului. Comentariile și exemplele între ghilimele nu introduc dependențe. Compilatorul recunoaște tokenurile Java scrise cu secvențe Unicode. Controlul eșuează dacă un director obligatoriu lipsește sau este gol. Numai validatorul independent de release poate folosi pachetele bibliotecii de guvernanță. Modulele jocului rămân independente.

`DocumentationGovernanceTest` folosește biblioteca pentru a analiza Markdown, legăturile și declarațiile Maven. Verificările resurselor XML și cititoarele dovezilor de release folosesc același parser securizat. Proiectul Chess decide profilul de compilare, politica API Android, regulile diagramelor localizate și asocierea dintre sursă și dovezile rulării. [Mecanisme comune și limite](../lib/README.Governance.md)

### Coeziunea pachetelor

Grupați fișierele Java în jurul unei singure responsabilități. În fiecare modul
și set de surse, Chess permite maximum opt fișiere pe pachet și verifică dacă
declarația fiecărui fișier corespunde directorului.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Verificarea coeziunii pachetelor
    accDescr: Inventarul surselor Java trece prin regula J0 și produce un raport pe pachete.
    Sources["Surse Java"] -->|intră în| Rule["Regula J0 pentru pachete"]
    Rule -->|produce| Report["Raport pe pachete"]
```

<details>
<summary><strong>Legendă — coeziunea pachetelor</strong></summary>

- Sursele de producție și cele de test au limite independente.
- Raportul numește pachetul și fișierele sale. Alegeți granița fiecărei separări după responsabilitatea codului.
- Orice pachet peste limită face verificarea să eșueze. Raportul numește pachetele și fișierele lor.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [PackageCohesionGovernanceTest.java](../atf-tests/src/test/java/ro/atf/chess/governance/structure/PackageCohesionGovernanceTest.java)
- [Dovezi de măsurare](../artifacts/governance/package-cohesion.md)

</details>

`ChessGovernanceSuite` aplică regula J0 în mod strict la fiecare rulare.

| Responsabilitate | Pachete Java comune | Verificare JVM |
|---|---|---|
| Mutări legale și starea partidei | `position`, `match` | Componente de poziție și partidă |
| Analiză și forță de joc | `engine.*`, `analysis` | Componente de motor și calibrare |
| Partide și rapoarte salvate | `match.storage`, `review.*` | Restaurare, arhivă și rejucare |
| Puzzle-uri și studiul deschiderilor | `puzzle.*`, `opening.*` | Contracte de catalog, rejucare și progres |

## Responsabilitatea feedback-ului

Înregistrați o lacună de calitate confirmată și nerezolvată în [registrul de feedback](feedback/README.md), cu owner, dovezi și criteriu de închidere. După ce
o regulă stabilă este acoperită de acest ghid și guard-ul său, eliminați punctul
închis din feedback în loc să păstrați o a doua copie normativă. Păstrați lucrul
despre forța jocului și calitatea căutării în documentele owner ale AI-ului; acest
ghid nu schimbă algoritmii sau pragurile respective.
