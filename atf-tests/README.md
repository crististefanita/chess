# Verificarea Chess

## Pe scurt

Acest consumator Maven compilează nucleul comun și rulează componente JVM, guvernanță și benchmarkuri selectate explicit. ATF Reporting, Test Kit și Governance Kit sunt biblioteci de test. [Strategie](../docs/testing/README.md) · [Arhitectură](../docs/architecture.md)

Mecanismele comune pentru surse, Markdown, Maven și XML sunt executate de Governance Kit; Chess păstrează politicile țintite pentru module, diagrame și recepții. `SharedGovernanceAdoptionTest` respinge apelurile delegate lipsă și namespace-urile care imită biblioteca. Validatorul independent de release consumă și el binarul comun în afara acestui scope de test. [Harta responsabilităților](../lib/README.Governance.md)

## API-ul public de audit

- [`audit.Checks`](src/test/java/ro/atf/chess/audit/Checks.java) înregistrează comparații, respingeri așteptate și verdicte observate originale. Aserțiunile aruncă în continuare la eșec; snapshoturile sunt imuabile, iar dovezile integrale păstrează limita existentă.
- [`audit.ExtentAudit`](src/test/java/ro/atf/chess/audit/ExtentAudit.java) deține injectarea parametrului, fazele reale de pregătire/corp/curățare, diagnosticul și sesiunea comună. O observație sau o aserțiune numai la curățare nu califică un corp gol.
- [`audit.node.NodeTapReceipt`](src/test/java/ro/atf/chess/audit/node/NodeTapReceipt.java) validează aserțiunile Node brute pentru Stockfish, Pages, layoutul analizei și bara de evaluare. [Testele unitare](src/test/java/ro/atf/chess/audit/node/NodeTapReceiptTest.java) verifică verdictele originale și recepțiile nevalide fără a porni Node. Rulările verifică în continuare codul de ieșire, cazurile planificate și dovezile reale de randare sau workflow.
- [`audit.node.NodeComponentRun`](src/test/java/ro/atf/chess/audit/node/NodeComponentRun.java) gestionează procesele pentru Pages, aspectul analizei Web, bara de evaluare și transportul Stockfish. Pornirea și execuția folosesc același termen configurat. Pentru confirmarea terminării procesului și a descendenților observați se alocă cel mult 10 secunde. Un proces lansat târziu este curățat când pornirea revine. La eșec, Extent păstrează verdictul și un extras TAP limitat. [Selectori și intrări Stockfish](../web/stockfish.md)
- Pachetele noi importă aceste tipuri publice. Nu importă ajutoare din pachetul rădăcină sau tipuri de joc pentru a publica aserțiuni. Este un API local de suport pentru teste, nu o dependență a aplicației sau o bibliotecă distribuită nouă.
- Vechile `Checks` și `ExtentAudit` din rădăcină sunt adaptoare compatibile. Nu adaugă implementări ale comparațiilor, fazelor sau publicării; extensia furnizează doar tipul și instanța parametrului vechi. Eliminați-le după migrarea ultimului consumator.

```mermaid
flowchart LR
    Old["Teste existente din rădăcină"] -->|folosesc nume compatibile| Adapter["Adaptoare subțiri"]
    Adapter -->|deleagă auditul| Audit["API public de audit"]
    Docs["Guvernanța diagramelor"] -->|importă| Audit
    Audit -->|publică comparațiile originale| Extent["ATF Reporting"]
```

<details>
<summary>Legendă — responsabilii testelor și limita raportării</summary>

- Ambele populații folosesc aceeași implementare a auditului și un singur responsabil al sesiunii pentru fiecare rădăcină JUnit. Consumatorii existenți din rădăcină păstrează selecțiile și tipurile parametrilor; clasele mutate au o migrare explicită de pachet.
- Pachetul diagramelor deține politica Markdown și a legendelor, nu regulile jocului. Inspectorul vizual public este folosit și de verificarea amplă a documentației.
- Extent păstrează valorile, verdictele și fazele reale. Un fixture JVM nu dovedește randarea nativă sau în browser.

</details>

## Suita de guvernanță focalizată

`ChessDiagramGovernanceSuite` selectează cele două clase pentru diagrame și cele douăsprezece metode originale din `ro.atf.chess.governance.documentation`. Este un subset focalizat; `ChessGovernanceSuite` rămâne proprietarul primar unic, iar `ChessJvmSuite` le descoperă prin acesta.

Din checkout-ul izolat, cu JDK 21, depozit Maven pregătit și un director extern de lucru:

```powershell
mvn -pl atf-tests -am test '-Dtest=ChessDiagramGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/diagram-governance.html"
```

Folosiți o cale de raport nouă. Rularea subsetului și a suitei primare înseamnă două execuții cu teste suprapuse, nu acoperire suplimentară. Benchmarkurile și publicatorii nativi/browser păstrează porțile separate ale intrărilor.

## Verificări de conservare

- `AuditApiComponentTest` consumă API-ul din alt pachet și verifică eșecurile înregistrate, snapshoturile imuabile, limitele dovezilor, fazele reale și respingerea PASS fals.
- `ExtentGovernanceTest` păstrează consumatorul vechi și negativele recepțiilor. Rularea consumatorilor vechi și noi în aceeași colecție verifică și sesiunea comună.
- `SuiteGovernanceTest` verifică identitatea suitei primare, separarea benchmarkurilor și subsetul focalizat. `AuditBoundaryGovernanceTest` analizează dependențele Java, respinge sursa invalidă și exercită admiterea dovezii de înlocuire prin extensia publică. Governance Kit furnizează analiza sintactică și verificarea publicațiilor. Chess deține inventarul și verdictul. [Contractul bibliotecii](../lib/README.Governance.md)
- Dovezile extragerii compară inventarul și rândurile originale expected/actual/verdict înainte și după mutare. Păstrați metodele și etichetele, normalizați numai schimbările declarate de pachet/parametru și respingeți orice metodă pierdută nejustificat.

- [`NodeComponentRunTest`](src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java) verifică ordinea scripturilor, calea bundle-ului opțional, identitatea rulării și curățarea în termen. La migrarea Stockfish, comparați aserțiunile TAP și verdictele Extent cu bundle valid, bundle invalid și selectorul opțional dezactivat. Comparați contoarele JaCoCo pe metodă folosind octeții clasei corespunzători fiecărei rulări. [Componente Stockfish](src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java) · [Protocolul de acoperire](../docs/testing/README.md#suite-jvm)
- [`MatchEvaluationTest`](src/test/java/ro/atf/chess/MatchEvaluationTest.java) verifică direct evaluarea finală în JVM. Respinge partidele active și verifică poziția neutră pentru fiecare tip de remiză. În studiile A/B/C, comparați contoarele JaCoCo pe metodă folosind octeți identici pentru `MatchEvaluation.class` și consemnați separat respingerea JVM. Paritatea adaptoarelor Java și proba de afișare Node păstrează selectorii originali. [Protocolul de acoperire](../docs/testing/README.md#suite-jvm)

[Politica documentației](../docs/governance/README.md) · [Lucrul rămas](../docs/feedback/README.md)
