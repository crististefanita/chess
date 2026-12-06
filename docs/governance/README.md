# Guvernanța documentației

## Pe scurt

Acest ghid deține regulile de redactare, navigare și revizie. [Indexul documentației](../README.md) indică domeniul; [contractul ciclului documentației](../testing/documentation-lifecycle.md) guvernează feedbackul, dovezile originale și autoritatea consultativă RAG.

## Reguli de întreținere

- **README principal:** scop, linkurile APK și browser în Jocul, orientare **Pe scurt**,
  stivă tehnologică și hartă owner/build colapsate, notele ediției separat și rute
  către testare, release și feedback. Legați tehnologiile de declarațiile POM,
  Gradle sau compilator reale; separați zonele de surse de modulele reactorului
  și dependențele runtime de uneltele de verificare.
- **README de modul.** Fiecare modul declarat în Maven sau Gradle și fiecare zonă de surse întreținută are un `README.md` local. Descrie responsabilitățile, punctele de intrare și verificările care probează comportamentul. Leagă direct ghidul din harta de proprietari.
- **Ghidul zonei:** responsabilitate, intrări, rezultat și limite. Puneți
  comanda lângă prerechizite și indicați dovada care confirmă rezultatul.
- **Strategia de testare:** păstrați alegerea nivelului, limitele de acceptare și legăturile în [strategie](../testing/README.md). Comenzile și dovezile stau în ghidul responsabil. La mutarea unei proceduri citate, păstrați ancora secțiunii ca rută către noul ghid.
- **Format:** un titlu, Markdown semantic și blocuri cu limbaj declarat.
  Folosiți tabele pentru comparații și pași ordonați pentru proceduri.
  Folosiți `flowchart LR`, `sequenceDiagram`, `stateDiagram-v2` sau `classDiagram`, cu conținut executabil după tip. Etichetați relațiile de flux prin verbe scurte.
- **Grupuri de documente.** Fiecare grup din `docs/` are `README.md` și cel mult opt intrări imediate: indexul, ghidurile Markdown și subgrupurile care conțin documentație. Grupați după responsabilitate și actualizați linkurile la mutare. Buildurile și dosarele edițiilor stau în afara acestui arbore.
- **Proză vizibilă.** În strategie, în ghidul de guvernanță și în ghidul despre [calitatea AI](../board/ai-quality.md) folosiți cel mult trei propoziții într-un paragraf vizibil. După cel mult două paragrafe consecutive cu minimum două propoziții, folosiți o listă, un tabel sau o diagramă. Păstrați explicațiile secundare și exemplele lungi într-un bloc pliabil închis.
- **Identitate.** Folosiți `chess` pentru rutele actuale ale depozitului și checkout-ului, iar Chess Lab pentru aplicație. Păstrați identificatorii opaci de semnare/protocol și recepțiile istorice imuabile. Fixați dovada istorică la commitul care o conține; tagul buildului poate preceda raportul ulterior.
- **Limbă:** revizuiți proza și etichetele vizibile din ambele ramuri conform
  [contractului documentației bilingve](../release/README.md#documentație-bilingvă).
- **Linkuri:** căi relative și ancore existente; verificați destinația după
  mutarea documentului. În exemple, folosiți parametri pentru căi locale.
- **Feedback:** observație, prioritate, responsabilitate, probă și criteriu de
  închidere. Promovați regula confirmată în ghidul ei și eliminați punctul închis.
- **Dovezi.** Construiți și măsurați într-un director extern deținut sub `C:\work\sah`; TMP în comenzile vechi înseamnă staging temporar, nu directorul Windows obligatoriu. Dovezile promovate rămân în dosarul ediției identificate.
- **Legende și referințe.** Explică responsabilii, relațiile și limitele dovezilor prin puncte scurte. Pune legenda, legăturile către surse și comenzile în zone pliabile separate.
- Păstrează vizibilă comanda scurtă de care cititorul are nevoie. Pliază blocurile lungi sub un titlu precis și lasă prerechizitele și dovezile așteptate lângă comandă.
- Folosește un flux orizontal pentru responsabilități sau dovezi. Păstrează diagramele de stare ori secvență pentru tranziții și ordinea mesajelor.

Testele automate de mai jos acoperă o parte din contract. Revizuiește afirmațiile din diagrame, referințele și randarea în ambele ediții.

- **Etichetele schemelor de flux.** Folosește cel mult 18 caractere pe nod în README-ul proiectului și 24 în celelalte ghiduri. Folosește 2–16 caractere pentru relații. Pune etichetele explicite ale dreptunghiurilor sau romburilor între ghilimele, pe o singură linie.
- **Referințe la sursă.** Pune o secțiune **Referințe** separată și colapsată imediat după fiecare legendă. Leagă fișiere existente în checkout, precum codul, testele, declarațiile de build sau ghidurile responsabile.

## Verificarea documentației

Rulați din copia TMP, cu JDK 21. Dacă folosiți `-o`, depozitul Maven ales
trebuie să conțină deja dependențele și pluginurile.

<details>
<summary><strong>Rulează suita de guvernanță</strong></summary>

```powershell
mvn -pl atf-tests -am test '-Dtest=ChessGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' '-Dchess.extent=target/doc-governance.html'
```

</details>

`ChessGovernanceSuite` include `SourceBoundaryGovernanceTest` pentru limitele
importurilor de producție, plus `DocumentationGovernanceTest`,
`DocumentationPairGovernanceTest`, `MarkdownDiagramGovernanceTest`,
`SuiteGovernanceTest`, `ExtentGovernanceTest` și guvernanța release-ului.
Împreună verifică rutele README, navigarea locală, structura bilingvă,
Markdown-ul, auditarea rapoartelor și regulile de publicare.

| Întrebare | Verificare executabilă | Revizuire |
|---|---|---|
| Se parcurge ușor pagina? | [Regula de proză] și [testele diagramelor] | Citiți la lățime normală și îngustă. Fiecare diagramă răspunde unei întrebări. |
| Se citesc bine coloanele? | Regula comună verifică secvențele vizibile din tabelele selectate. | Folosiți anteturi și etichete scurte. Puneți selectorii lungi lângă comenzi și verificați tabelul într-o fereastră îngustă și una lată. |
| E verificarea la nivelul potrivit? | [Testele fluxurilor de joc] | Alegeți cele mai mici date de test și precizați observația care cere Android sau Web. |
| Se poate audita rezultatul? | Teste de linkuri, indexuri și paritate EN/RO | Folosiți raportul original al rulării și păstrați strategia generică. |

[Regula de proză]: ../../atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
[testele diagramelor]: ../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
[Testele fluxurilor de joc]: ../../atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java

La revizie, comparați afirmațiile cu sursele și declarațiile de build.
Verificați proprietarul informației, fidelitatea exemplelor, randarea și
rezultatul comenzilor. [Calificare](../release/README.md#calificare-și-publicare)

<details>
<summary><strong>Ce demonstrează verificările documentației</strong></summary>

- `ProjectDocumentationIdentityTest` respinge vechile denumiri din textul, rutele și ancorele ghidurilor curente și rezolvă local dovezile Chess fixate în obiectele Git indicate. Păstrați tagurile/commiturile citate; un arbore exportat singur nu demonstrează proveniența istorică.
- `AiDocumentationBudgetTest` compară introducerea indiciului și tabelul bugetului ordinar cu limitele YAML pentru căutarea ordinară și rezerva de dovadă.
- [ModuleReadmeGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/ModuleReadmeGovernanceTest.java) derivă reactorul Maven și căile declarate literal în Gradle, apoi include zonele menținute Android, Chess Core și Web. Verifică numele exact, introducerea de modul și linkurile locale.
- [ReadmeStackGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/ReadmeStackGovernanceTest.java) compară hărțile colapsate cu țintele Java/Android, modulele reactorului, scope-urile de test și sursele automatizării; cazurile negative resping declarații învechite și responsabilități de modul inventate.
- Identificatorii opaci de semnare/protocol și recepțiile imuabile ale edițiilor își păstrează numele originale.
- Sensul prozei, fidelitatea traducerii și linkurile externe străine cer în continuare revizuire; aceste verificări nu le certifică.

</details>

[Ciclul documentației](../testing/documentation-lifecycle.md) guvernează curățarea feedbackului, căile istorice și autoritatea distinctă a sursei, testelor, RAG și dovezilor de execuție.

[DiagramLegendContractTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java) păstrează legendele localizate cu bullets, liniile diagnosticului, delimitatoarele corecte și inspecția fără modificări. Negativele acoperă legende goale, deschise, imbricate și neînchise, proză, tabele și cod. `DocumentationGovernanceTest` aplică același contract ghidurilor redactate; nu inspectează recepțiile istorice imuabile ale edițiilor.

[Controlul organizării](../../atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java) verifică toate grupurile de ghiduri din `docs/`. Proba negativă respinge a noua intrare și un subgrup fără index.

- [Matricea executabilă](../../atf-tests/test-matrix.md) leagă modulele de executori. TestMatrixGovernanceTest verifică proprietarul, nivelul, selectorul și linkul direct. Descoperă testele explicite fără să deschidă Android sau browserul.

[Registrul local al schimbărilor de teste](ATF_Test_Changes_Baseline.md).

## Documentație autonomă a proiectului

Documentați comportamentul Chess, comenzile, selectorii și traseele probelor în ghidurile Chess. În spațiul ATF, folosiți ATF J0 ca referință externă pentru contractele, coordonatele și proveniența bibliotecilor comune. Citați documentația tehnică a sursei care deține o dependență sau o specificație.

Suita de guvernanță verifică referințele Markdown active către alte depozite de proiect ale aceluiași owner. [Testul de autonomie a documentației](../../atf-tests/src/test/java/ro/atf/chess/DocumentationAutonomyTest.java)
