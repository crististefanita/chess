# Guvernanța documentației

## Pe scurt

Folosește acest ghid pentru a încadra, redacta și revizui documentația Chess. Ghidul ciclului documentației deține regulile pentru feedback, dovezi istorice și RAG consultativ. [Indexul documentației](../README.md) · [Ciclul documentației](../testing/documentation-lifecycle.md)

## Reguli de întreținere

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Locul unei schimbări de documentație
    accDescr: Schimbarea este documentată de responsabilul ei. Ambele ediții trimit către ghidul respectiv.
    Change["Schimbare în sursă"] -->|actualizează| Owner["Ghidul responsabil"]
    Index["Indexul zonei"] -->|trimite la| Owner
    Owner -->|are edițiile| Pair["EN și RO"]
```

<details>
<summary><strong>Legendă — locul schimbării</strong></summary>

- Ghidul responsabil descrie rolul, intrările, rezultatul și limitele.
- Indexul oferă o rută directă. Păstrează ancora existentă ca rută când muți o procedură deja citată.
- Textul vizibil și etichetele urmează contractul bilingv.

</details>

<details>
<summary><strong>Referințe — rute și ediții</strong></summary>

- [DocumentationRoutingTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationRoutingTest.java)
- [Documentație bilingvă](../release/README.md#documentație-bilingvă)

</details>

- **README principal.** Păstrează scopul, linkurile APK și browser sub `Jocul`, orientarea `Pe scurt`, stiva tehnologică și harta responsabilităților pliate, notele ediției și rutele către testare, release și feedback. Leagă tehnologiile de declarațiile reale. Diferențiază rularea de verificare și modulele reactorului de zonele de surse.
- **README de modul.** Fiecare modul Maven sau Gradle și fiecare zonă de surse întreținută are un `README.md` local cu numele exact. Descrie responsabilitatea, punctul de intrare și verificările de comportament. Leagă ghidul direct din harta responsabilităților.
- **Testare și feedback.** Păstrează alegerea nivelului și limitele de acceptare în strategie. Lasă comenzile, prerechizitele și dovezile așteptate în ghidul responsabil. Notează pentru fiecare constatare deschisă prioritatea, responsabilul, dovada și criteriul de închidere, apoi mută regula confirmată în ghid și elimină punctul închis. [Strategia de testare](../testing/README.md)
- **Grupuri și linkuri.** Fiecare grup din `docs/` are un index și cel mult opt intrări directe de navigare. Numără fișierele Markdown, inclusiv indexul, și subgrupurile care conțin ghiduri. Folosește căi relative, verifică ancorele după mutări și folosește parametri pentru căile locale.
- **Identitate și dovezi.** Folosește `chess` pentru rutele curente și Chess Lab pentru aplicație. Păstrează identificatorii de semnare și protocol, precum și recepțiile originale. Rulează buildurile și măsurătorile într-un director de studiu dedicat și păstrează dovezile promovate cu ediția lor. Fixează linkul istoric la commitul care conține dovada.

**Format ușor de parcurs**

- Folosește un titlu, Markdown semantic și blocuri cu limbaj declarat. Folosește pași ordonați pentru proceduri și tabele compacte pentru comparații. În tabelele selectate, regula comună măsoară secvențele vizibile de text neîntrerupt. Verifică lățimea coloanelor în pagina randată.
- Limitează paragrafele vizibile din strategie, guvernanță și calitatea AI la trei propoziții. După cel mult două paragrafe consecutive cu mai multe propoziții, folosește o listă, un tabel sau o schemă. Pliază explicațiile secundare și comenzile lungi.
- Alege `flowchart LR` pentru flux, `sequenceDiagram` pentru ordinea mesajelor, `stateDiagram-v2` pentru tranziții și `classDiagram` pentru tipuri. Include conținut executabil. Etichetele ocupă o singură linie, cu maximum 18 caractere pe nod în README-ul principal și 24 în rest. Pune etichetele explicite ale nodurilor între ghilimele și folosește 2–16 caractere pentru relații.
- După fiecare diagramă, pune o legendă închisă cu puncte scurte, urmată de o secțiune **Referințe** separată și închisă. Leagă surse din proiect. [Calitatea AI](../board/ai-quality.md) · [Contractul vizual](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/diagram/MarkdownVisualContract.java)

## Verificarea documentației

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Dovezi și revizie pentru o schimbare de ghid
    accDescr: Verificarea produce un raport Extent. Revizia umană verifică sensul și randarea înainte de pregătirea perechii bilingve.
    Change["Diff revizuit"] -->|selectează| Check["Teste punctuale"]
    Check -->|înregistrează| Data["Extent"]
    Change -->|cere| Review["Revizie umană"]
    Data -->|susține| Pair["Perechea EN/RO"]
    Review -->|verifică| Pair
```

<details>
<summary><strong>Legendă — probe automate și revizie</strong></summary>

- Testele verifică regulile observabile, inclusiv formatul, linkurile, diagramele, responsabilitățile și selectorii documentați.
- La revizie, compară afirmațiile cu sursele și declarațiile de build. Verifică sensul, traducerea, linkurile externe, randarea și rezultatele comenzilor.
- Extent consemnează verificarea. Perechea EN/RO comisă validează edițiile. Dovezile istorice își păstrează identitatea originală.

</details>

<details>
<summary><strong>Referințe — verificări și calificare</strong></summary>

- [ChessGovernanceSuite](../../atf-tests/src/test/java/ro/atf/chess/suites/ChessGovernanceSuite.java)
- [DocumentationGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java)
- [Calificare](../release/README.md#calificare-și-publicare)

</details>

| Zonă verificată | Sursă executabilă |
|---|---|
| Proză, linkuri, grupuri | [DocumentationGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) |
| Diagramă și legendă | [DiagramLegendContractTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/diagram/DiagramLegendContractTest.java) · [Suita punctuală](../../atf-tests/src/test/java/ro/atf/chess/suites/ChessDiagramGovernanceSuite.java) |
| Tabele selectate | [HardDocumentationTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardDocumentationTest.java) |
| README și build | [ModuleReadmeGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/ModuleReadmeGovernanceTest.java) · [ReadmeStackGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/ReadmeStackGovernanceTest.java) |
| Fluxuri de joc | [GameFlowDocumentationGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/GameFlowDocumentationGovernanceTest.java) · [Matricea executabilă](../../atf-tests/test-matrix.md) |

Folosește JDK 21 din rădăcina checkout-ului și setează `$workRoot` la un director extern existent. Suita diagramelor acoperă verificările punctuale. Pentru toate componentele de guvernanță, folosește `ChessGovernanceSuite`.

Cu `-o`, folosește un cache care conține deja artefactele și pluginurile necesare.

<details>
<summary><strong>Rulează guvernanța diagramelor cu Extent</strong></summary>

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl atf-tests -am test '-Dtest=ChessDiagramGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.extent=$workRoot/diagram-governance.html"
```

</details>

- Folosește [ProjectDocumentationIdentityTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/navigation/ProjectDocumentationIdentityTest.java) pentru rutele actuale și destinațiile Git istorice, iar [AiDocumentationBudgetTest](../../atf-tests/src/test/java/ro/atf/chess/governance/source/AiDocumentationBudgetTest.java) pentru limitele documentate și valorile YAML.
- Revizuiește [perechea EN/RO comisă](../release/README.md#documentație-bilingvă) înainte de publicare. Înregistrează modificările testelor protejate în [registrul local](ATF_Test_Changes_Baseline.md).

## Documentație autonomă a proiectului

Păstrează comportamentul Chess, comenzile, selectorii și rutele probelor în Chess. Folosește ATF J0 pentru contractele și proveniența bibliotecilor comune, iar pentru dependențe sau specificații citează sursa care le deține. [DocumentationAutonomyTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationAutonomyTest.java)

### Practici ATF și verificări Chess

- J0 deține regulile comune de documentare și alegere a nivelului de testare, descrise în `README_Atf_DocumentationBestPractices.md` și `ATF_TestingStrategy.md`. J1 exemplifică adoptarea lor într-un proiect consumator.
- Chess verifică local perechea JAR/POM selectată, apelurile către mecanismele comune și aserțiunile proprii. Compară fiecare afirmație de produs cu sursa și cu proba de pe nivelul care observă comportamentul. [Governance Kit](../../lib/README.Governance.md) · [Strategia Chess](../testing/README.md)
