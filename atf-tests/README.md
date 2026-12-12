# Verificarea Chess

## Pe scurt

Acest consumator Maven compilează nucleul comun și rulează componente JVM, guvernanță și benchmarkuri selectate explicit. ATF Reporting, Test Kit și Governance Kit sunt biblioteci de test. [Strategie](../docs/testing/README.md) · [Arhitectură](../docs/architecture.md)

Mecanismele comune pentru surse, Markdown, Maven și XML sunt executate de Governance Kit; Chess păstrează politicile țintite pentru module, diagrame și recepții. `SharedGovernanceAdoptionTest` respinge apelurile delegate lipsă și namespace-urile care imită biblioteca. Validatorul independent de release consumă și el binarul comun în afara acestui scope de test. [Harta responsabilităților](../lib/README.Governance.md)

- [Matricea executabilă](test-matrix.md) indică selectorii, condițiile de rulare și limitele dovezii pentru fiecare proprietar.

## API-ul public de audit

- [`audit.Checks`](src/test/java/ro/atf/chess/audit/Checks.java) înregistrează comparații, respingeri așteptate și verdicte observate originale. Aserțiunile aruncă în continuare la eșec; snapshoturile sunt imuabile, iar dovezile integrale păstrează limita existentă.
- [`audit.ExtentAudit`](src/test/java/ro/atf/chess/audit/ExtentAudit.java) deține injectarea parametrului, fazele reale de pregătire/corp/curățare, diagnosticul și sesiunea comună. O observație sau o aserțiune numai la curățare nu califică un corp gol.
- [NodeComponentRun](src/test/java/ro/atf/chess/audit/node/NodeComponentRun.java) gestionează procesele pentru Pages, Deschideri, aspectul analizei Web, bara de evaluare și transportul Stockfish. Folosește același termen pentru pornire și execuție, confirmă curățarea în termen și păstrează în Extent un extras TAP la eșec. [Testele runnerului](src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java) verifică executabilul, argumentele și identitatea rulării.
- [NodeTapReceipt](src/test/java/ro/atf/chess/audit/node/NodeTapReceipt.java) admite aserțiunile originale după ce planul TAP final confirmă toate cazurile declarate. Un verdict repetat, abandonul sau fluxul incomplet invalidează recepția. [Testele importatorului](src/test/java/ro/atf/chess/audit/node/NodeTapReceiptTest.java) verifică aceste cazuri fără să pornească Node.
- Pachetele noi importă aceste tipuri publice. Nu importă ajutoare din pachetul rădăcină sau tipuri de joc pentru a publica aserțiuni. Este un API local de suport pentru teste, nu o dependență a aplicației sau o bibliotecă distribuită nouă.
- Vechile `Checks` și `ExtentAudit` din rădăcină sunt adaptoare compatibile. Nu adaugă implementări ale comparațiilor, fazelor sau publicării; extensia furnizează doar tipul și instanța parametrului vechi. Eliminați-le după migrarea ultimului consumator.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Legacy["Teste rădăcină"] -->|folosesc| Adapter["Adaptoare"]
    Adapter -->|deleagă| Audit["API de audit"]
    Docs["Teste diagrame"] -->|folosesc| Audit
    Audit -->|publică| Report["Raportare"]
```

<details>
<summary><strong>Legendă — responsabilii testelor și limita raportării</strong></summary>

- Ambele populații folosesc aceeași implementare a auditului și un singur responsabil al sesiunii pentru fiecare rădăcină JUnit. Consumatorii existenți din rădăcină păstrează selecțiile și tipurile parametrilor; clasele mutate au o migrare explicită de pachet.
- Pachetul diagramelor deține politica Markdown și a legendelor, nu regulile jocului. Inspectorul vizual public este folosit și de verificarea amplă a documentației.
- Extent păstrează valorile, verdictele și fazele reale. Un fixture JVM nu dovedește randarea nativă sau în browser.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Checks.java](src/test/java/ro/atf/chess/audit/Checks.java)
- [ExtentAudit.java](src/test/java/ro/atf/chess/audit/ExtentAudit.java)
- [MarkdownVisualContract.java](src/test/java/ro/atf/chess/governance/documentation/diagram/MarkdownVisualContract.java)

</details>

## Suita de guvernanță focalizată

`ChessDiagramGovernanceSuite` selectează cele două clase pentru diagrame și cele douăsprezece metode originale din `ro.atf.chess.governance.documentation`. Este un subset focalizat; `ChessGovernanceSuite` rămâne proprietarul primar unic, iar `ChessJvmSuite` le descoperă prin acesta.

Cazurile focalizate acoperă limitele etichetelor, legendele colapsate și referințele către surse existente. Verificarea documentației aplică aceleași controale ghidurilor întreținute.

Din checkout-ul izolat, cu JDK 21, depozit Maven pregătit și un director extern de lucru:

<details>
<summary><strong>Rulează suita diagramelor</strong></summary>

```powershell
mvn -pl atf-tests -am test '-Dtest=ChessDiagramGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/diagram-governance.html"
```

</details>

Folosiți o cale de raport nouă. Rularea subsetului și a suitei primare înseamnă două execuții cu teste suprapuse, nu acoperire suplimentară. Benchmarkurile și publicatorii nativi/browser păstrează porțile separate ale intrărilor.

## Acoperirea persistenței

**Chess persistence coverage** rulează profilul când se schimbă persistența, testele selectate sau intrările profilului. Arhiva Actions păstrează rezultatele originale, contoarele JaCoCo pe metode și amprenta clasei. [Workflow Actions](../.github/workflows/chess-persistence-coverage.yml)

Rulați dintr-un snapshot extern al sursei, cu JDK 21 și un `$workRoot` extern deja creat. Alegeți o cale Extent nouă pentru fiecare execuție.

<details>
<summary><strong>Măsoară și verifică MatchStore</strong></summary>

<!-- chess-pair: example -->
```powershell
$flags = @(& ./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot)
mvn @flags -pl atf-tests -am -Pcoverage-audit "-Dchess.extent=$workRoot/match-store.html" clean verify
```

</details>

- Selecția implicită include `MatchStoreTest`, `MatchLedgerReviewTest`, `MatchStoreRecoveryTest` și `StockfishReviewPersistenceComponentTest`. Selecția rulează și metoda de reanaliză explicită din `ExternalEngineAnalysisTest`, precum și componentele pentru jurnal `ReviewJournalComponentTest` și `ReviewIncrementalPersistenceComponentTest`. Profilul folosește un singur proces Surefire și păstrează opțiunile JVM ale apelantului. `verify` aplică pragul măsurat de 167 de ramuri și 168 de linii executate în `MatchStore`.
- Pentru a măsura un lot de comparație mai mic, setați `-Dchess.coverage.tests=<selector>` și rulați `clean test org.jacoco:jacoco-maven-plugin:0.8.13:report@match-store-coverage-report`. Pentru poarta de acoperire folosiți `clean verify` cu selecția implicită.
- Păstrați XML-ul Surefire, Extent, timpul, fișierul `atf-tests/target/coverage/jacoco.exec`, rapoartele HTML/XML/CSV din `coverage/report` și SHA-256 pentru `target/classes/ro/atf/chess/match/storage/MatchStore.class`. Măsurarea implicită acoperă clasa `MatchStore` propriu-zisă.
- Cereți fișierul de execuție, clasa corespunzătoare, inventarul testelor selectate și verificarea JaCoCo reușită în jurnalul buildului. O verificare omisă înseamnă o rulare incompletă. Comparați octeți identici în probele de paritate. Când se schimbă persistența, raportați diferențele pe metode împreună cu identitățile clasei vechi și noi.
- Componentele de recuperare acoperă scrierile refuzate, reîncercarea după redeschidere, câmpurile de arhivă corupte și reluarea unei partide cu ordine ilizibilă. Contorul de ramuri exclude tratarea excepțiilor. [Componente de recuperare](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java) · [Contoare JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/counters.html) · [Verificarea Maven](https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html)
- Cazurile de recuperare redeschid snapshoturi portabile cu index lipsă, de tip greșit, trunchiat sau cu duplicate. Proba cu scriere refuzată umple arhiva, verifică snapshotul intact și reîncearcă folosind același ID, cu limita obișnuită și analizele păstrate. [Componente de recuperare](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- Proba de recuperare a poziției de revizuire verifică dacă un cursor în afara partidei și o scriere refuzată păstrează analiza și varianta jucată la redeschidere. Apoi verifică restaurarea poziției nou selectate după o reîncercare reușită. [Componente de recuperare](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- Dacă selectarea unei partide salvate eșuează, ținta anterioară de reluare se păstrează la redeschidere. O reîncercare reușită trece la partida aleasă într-o singură tranzacție. [Selectarea partidei](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- Recuperarea Stockfish citește jurnalul complet din arhivă când slotul păstrează ID-ul, dar pierde checkpointul, și după reutilizarea slotului. Fără un ID salvat, operația este anulată înainte de căutare sau scriere. Schimbarea alegerii de deschidere anulează operațiile vechi chiar dacă mutările coincid, iar partida redeschisă își colectează propriile evaluări. Scrierile cu un jurnal mai scurt sau invalid păstrează jurnalul acceptat. [Jurnalul Stockfish](src/test/java/ro/atf/chess/review/persistence/StockfishReviewPersistenceComponentTest.java)
- Componentele de arhivă verifică separat raportul și poziția salvată. Un raport lipsă, corupt sau de la alt checkpoint este ignorat, iar partida arhivată rămâne disponibilă. Salvarea raportului cere checkpointul exact al partidei încheiate. Un refuz păstrează datele intacte, iar reîncercarea înlocuiește doar raportul. [Teste de recuperare din arhivă](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- După schimbarea checkpointului din arhivă, un marcaj legat de checkpointul anterior este refuzat. Registrul portabil cere amprenta checkpointului la salvarea raportului și a poziției. După o scriere refuzată, redeschiderea restaurează raportul și poziția deja salvate. [Legarea marcajului de arhivă](src/test/java/ro/atf/chess/match/storage/MatchStoreTest.java) · [Registrul portabil](src/test/java/ro/atf/chess/match/storage/MatchLedgerReviewTest.java)
- Migrarea înregistrează verificarea fără import pentru partide active sau rapoarte legate de alt checkpoint. Reanaliza externă explicită cere dovezi externe valide pentru partida arhivată. Salvarea înlocuiește raportul și șterge vechiul marcaj într-o singură tranzacție. O validare sau o scriere refuzată păstrează raportul și marcajul anterior. [Migrarea rapoartelor vechi](src/test/java/ro/atf/chess/match/storage/MatchLedgerReviewTest.java) · [Înlocuirea analizei externe](src/test/java/ro/atf/chess/engine/stockfish/ExternalEngineAnalysisTest.java)
- Căutarea în arhivă refuză ID-urile lipsă și necunoscute. Cheia checkpointului poate exista și pentru o intrare care nu se poate redeschide. Lista recuperată păstrează partidele încheiate și lizibile și lasă datele intrărilor corupte în stocare. [Teste de recuperare din arhivă](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- Testele de componentă pentru ordinea arhivei verifică indexurile lipsă, cu tip greșit sau contradictorii, precum și cheile străine și ID-urile invalide. Ele verifică ordinea refăcută la redeschidere și salvarea ei împreună cu următorul rezultat. [Recuperarea listei](../docs/board/README.md#recuperarea-listei-de-partide-încheiate) · [Componenta de recuperare](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)

### Acoperirea marcajului Game Review

Măsurați o singură clasă la fiecare rulare, într-un `$workRoot` extern nou. Începeți cu codificarea marcajului și testele de sesiune și persistență.

<details>
<summary><strong>Măsoară poziția de revizuire salvată</strong></summary>

<!-- chess-pair: example -->
```powershell
$flags = @(& ./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot)
$subject = 'GameReviewBookmark'
$evidence = Join-Path $workRoot $subject
$tests = 'GameReviewSessionTest,MatchStoreTest,MatchLedgerReviewTest,MatchStoreRecoveryTest'
mvn @flags -pl atf-tests -am -Pcoverage-audit `
    "-Dchess.coverage.subject=$subject" "-Dchess.coverage.tests=$tests" `
    "-Dchess.coverage.data=$evidence.exec" "-Dchess.coverage.report=$evidence-report" `
    "-Dchess.extent=$evidence.html" clean test `
    org.jacoco:jacoco-maven-plugin:0.8.13:report@match-store-coverage-report
```

</details>

Pentru redeschidere, repetați comanda o dată pentru `GameReviewSession` și o dată pentru `GameReviewTimeline`, cu `$tests = 'GameReviewSessionTest,GameReviewTimelineTest'`. Citiți contoarele constructorului sesiunii și ale metodei `restore` împreună cu aserțiunile pentru tabla finală și mutarea salvată din istoric. [Teste de sesiune](src/test/java/ro/atf/chess/review/GameReviewSessionTest.java)

Verificați că fiecare raport conține exact clasa selectată. Păstrați SHA-256 al clasei, selecția exactă, XML-ul Surefire și fișierele originale JaCoCo. Comanda `verify` pentru MatchStore aplică pragul de persistență.

## Verificări de conservare

- [Dovezile fluxului partidei](../docs/board/README.md#dovezi-pentru-fluxul-partidei) indică patru metode JVM existente și comparațiile lor exacte în Extent. Selectați direct metoda afectată. `GameFlowDocumentationGovernanceTest` verifică legătura dintre ghid și corpul testului. Ghidul acceptă terminatori de linie LF și CRLF. O linie goală separă înregistrările de dovezi.
- [Dovezile fluxului problemelor](../docs/board/README.md#dovezi-pentru-fluxul-problemelor) indică verificările JVM mici pentru reluare, nivelurile indiciului și deblocarea următoarei probleme. `GameFlowDocumentationGovernanceTest` verifică etichetele exacte în metodele indicate.
- [Dovezile fluxului deschiderilor](../docs/board/openings.md#dovezi-pentru-fluxul-deschiderilor) leagă lecția, marcajele indiciului și rejucarea de trei metode JVM mici și de comparațiile exacte din Extent.

- `AuditApiComponentTest` consumă API-ul din alt pachet și verifică eșecurile înregistrate, snapshoturile imuabile, limitele dovezilor, fazele reale și respingerea PASS fals.
- `ExtentGovernanceTest` păstrează consumatorul vechi și negativele recepțiilor. Rularea consumatorilor vechi și noi în aceeași colecție verifică și sesiunea comună.
- `SuiteGovernanceTest` verifică identitatea suitei primare, separarea benchmarkurilor și subsetul focalizat. `AuditBoundaryGovernanceTest` analizează dependențele Java, respinge sursa invalidă și exercită admiterea dovezii de înlocuire prin extensia publică. Governance Kit furnizează analiza sintactică și verificarea publicațiilor. Chess deține inventarul și verdictul. [Contractul bibliotecii](../lib/README.Governance.md)
- Dovezile extragerii compară inventarul și rândurile originale expected/actual/verdict înainte și după mutare. Păstrați metodele și etichetele, normalizați numai schimbările declarate de pachet/parametru și respingeți orice metodă pierdută nejustificat.

- [`NodeComponentRunTest`](src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java) verifică ordinea scripturilor, calea bundle-ului opțional, identitatea rulării și curățarea în termen. La migrarea Stockfish, comparați aserțiunile TAP și verdictele Extent cu bundle valid, bundle invalid și selectorul opțional dezactivat. Comparați contoarele JaCoCo pe metodă folosind octeții clasei corespunzători fiecărei rulări. [Componente Stockfish](src/test/java/ro/atf/chess/web/stockfish/ChessWebStockfishTransportTest.java) · [Protocolul de acoperire](../docs/testing/README.md#suite-jvm)
- [`MatchEvaluationTest`](src/test/java/ro/atf/chess/analysis/MatchEvaluationTest.java) verifică direct evaluarea finală în JVM. Respinge partidele active și verifică poziția neutră pentru fiecare tip de remiză. În studiile A/B/C, comparați contoarele JaCoCo pe metodă folosind octeți identici pentru `MatchEvaluation.class` și consemnați separat respingerea JVM. Paritatea adaptoarelor Java și proba de afișare Node păstrează selectorii originali. [Protocolul de acoperire](../docs/testing/README.md#suite-jvm)

[Politica documentației](../docs/governance/README.md) · [Lucrul rămas](../docs/feedback/README.md)
