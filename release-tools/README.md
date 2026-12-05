# Instrumentele de release Chess

## Pe scurt

Modul JVM independent pentru planificarea, calificarea și livrarea edițiilor Chess. Produce `chess-release-tools`; Android și jocul Web nu consumă acest JAR. [Procesul de release](../docs/release/README.md)

Promovarea impune domeniile UI compacte obligatorii din diff-ul Git revizuit, independent de RAG consultativ. Calificarea și publicarea cer solicitarea cu schema 1; verificarea doar a recepțiilor brute nu poate promova. [Contractul și comenzile de admitere UI](../docs/testing/android/ui-promotion.md)

## Mecanisme comune și runtime autonom

Validatorul folosește binarele calificate Governance Kit și nucleul neutru Core pentru XML securizat, fapte despre rapoartele native și parsare Markdown. Chess păstrează identitatea recepțiilor, reconcilierea Extent, contractele bilingve cu ordinale/exemple și autoritatea promovării. [Harta responsabilităților](../lib/README.Governance.md)

Maven copiază dependențele runtime în `target/lib`; manifestul JAR și adaptorul PowerShell folosesc acel classpath independent. `Get-ChessReleaseClasspath` rezolvă rolurile ATF selectate din `lib/library-provenance.json` și verifică octeții înainte să pornească Java. Binarele lipsă, modificate sau învechite cer reconstruire. Nu este permisă folosirea alternativă a claselor testelor consumatorului. Artifactele jocului Android și Web nu primesc aceste dependențe.

`ReleaseModuleLayoutTest` verifică tooling-ul relocat, respingerea binarelor lipsă/modificate, reparația și preflight-ul XML autonom original. Folosește intrări controlate fără credențiale, semnare, upload sau E2E de produs.

## Responsabilități

| Zonă | Deține |
|---|---|
| `src/main/java` | RAG consultativ, revizuire Git imuabilă, porți de dovezi și sincronizarea release-ului local. |
| `scripts` | Adaptoare pentru semnare, continuitatea certificatului, download autentificat și livrare locală. |
| [`.atf-signing`](.atf-signing/README.md) | Identitatea protejată existentă, certificatul public și manifestul relativ. |
| [Componentele ATF](../atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java) | Granițele modulului, căile mutate, cazurile negative de recuperare și execuția prin dependența compilată. |

Modulul folosește versiunile fixate pentru Governance Kit și SnakeYAML. Kitul furnizează mecanismele comune pentru Markdown și XML și încarcă biblioteca neutră ATF Core. `atf-tests` consumă artefactul prin Maven; vechea includere directă a surselor este eliminată. Testele de integrare rămân în suitele ATF existente, cu un singur publicator Extent auditabil per execuție. Fișierele de semnare și scripturile de livrare sunt în afara resurselor JAR-ului.

Cititoarele pipe-urilor Git și scriitorul intrării folosesc fire daemon independente. Componentele verifică intrare mare și loturi binare repetate cu un singur fir purtător pentru fire virtuale; termenul existent de 20 de secunde pentru proces rămâne neschimbat. Astfel citirea blocată nu poate împiedica pornirea scriitorului pe un JVM mic.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    RAG["RAG consultativ"] -->|scrie| Plan["Plan JVM"]
    Scripts["Scripturi de livrare"] -->|apelează| Gate
    Scripts -->|încarcă cheia| Signing["Identitate protejată"]
    Tests["Suite ATF de componente"] -->|testează JAR| Gate
    Gate -->|validează| Release["Ediție și copie"]
```

<details>
<summary><strong>Legendă — autoritate și responsabilități</strong></summary>

- RAG citează ghiduri și scrie planul JVM consultativ. Poarta evaluează separat dovezile ediției.
- Porțile admit dovezi verificate; scripturile execută pașii expliciți de livrare.
- Identitatea de semnare este încărcată neschimbată.
- Integrarea testelor oferă aserțiuni Extent originale fără ca JAR-ul de producție să depindă de joc sau de raportarea ATF.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ReleaseRag.java](src/main/java/ro/atf/chess/release/ReleaseRag.java)
- [ReleaseGate.java](src/main/java/ro/atf/chess/release/ReleaseGate.java)

</details>

## Build și comenzi

`ReleaseRag` scrie stdout și stderr ca octeți UTF-8, independent de paginile de cod ale ieșirii JVM. Erorile întorc un cod de ieșire diferit de zero și diagnosticul original UTF-8. Contractul CLI nu înlocuiește fluxurile globale și nu schimbă recuperarea programatică, amprentele citărilor sau recepțiile istorice. Consumatorii trebuie să decodeze UTF-8; redirecționarea nativă este verificată cu PowerShell 7.4 sau mai nou.

[RagCliEncodingTest](../atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java) pornește JVM-uri reale cu stdout/stderr implicit Windows-1252 și intrare UTF-8. Verifică titluri și căi Unicode, octeții redirecționați exacți, amprentele citărilor, proiecte/ancore lipsă și documente UTF-8 invalide. Octeții originali ai ieșirii/erorilor și codurile proceselor sunt incluse în Extent. Setează `chess.pwsh` la executabilul PowerShell când nu este în PATH.

Datele de test păstrează argumentele comenzii reprezentabile în pagina de cod nativă Windows și pun textul românesc și Unicode extins în documente UTF-8. Astfel, validarea ieșirii este separată de conversia anterioară a argumentelor în lansator; argumentele arbitrare din afara paginii de cod native nu intră în acest contract al ieșirii.

Construiește într-un worktree extern sub `C:\work\sah`, cu propriul repository Maven. `package` produce JAR-ul și bibliotecile necesare la rulare în `target/lib`. Manifestul indică `ReleaseGate` și căile relative ale bibliotecilor.

Folosește câte un depozit Maven nou și inscriptibil pentru fiecare checkout paralel. Maven 3.9+ poate citi un cache existent ca rezervă și scrie în depozitul privat. Folosește `-o` doar cu un cache deja populat. Omite `-CacheRepository` dacă pornești fără cache local. Bootstrapul din rădăcină instalează în continuare JAR-urile și POM-urile urmărite din `lib/` în depozitul privat. Un artefact urmărit lipsă blochează buildul chiar dacă depozitul de rezervă are o copie mai veche. Refolosește aceleași argumente pentru comenzile secvențiale din același checkout. [Teste de argumente](scripts/tests/MavenRepositoryArguments.Tests.ps1)

<details>
<summary><strong>Construiește și verifică utilitarul autonom</strong></summary>

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl release-tools -am package
$version = ([xml](Get-Content -Raw pom.xml)).project.version
$releaseJar = "release-tools/target/chess-release-tools-$version.jar"
java -jar $releaseJar links README.md
java -cp $releaseJar ro.atf.chess.release.ReleaseRag release-tools pom.xml
```

</details>

Adaptoarele PowerShell rezolvă checkout-ul după markerii structurii, independent de directorul curent sau un număr fix de părinți. Pot folosi automat modulul compilat și `target/lib`; classpath-ul explicit rămâne acceptat. Rulează componentele ATF din rădăcină cu `-pl atf-tests -am`. [Selectarea suitei](../docs/testing/README.md#suite-jvm)

## Identitate și migrare

Identitatea s-a mutat din rădăcina repository-ului în acest modul fără schimbarea cheii criptate, a anvelopei DPAPI, a certificatului sau a manifestului relativ. Nu crea altă identitate pentru a repara o cale. Inițializatorul respinge înregistrările parțiale și un director vechi rămas în rădăcină înaintea încărcării credențialelor; cheia publicată lipsă cere în continuare recuperare explicită.

Logurile semnării și certificatele generate folosesc un `-WorkRoot` extern; downloadul cere un director extern nou. APK-urile publicate și dovezile originale rămân în [zona de release](../release/README.md). Această refactorizare a structurii surselor nu reconstruiește și nu recalifică APK-ul jocului neschimbat.

## Planificarea Hard și feedback

Fișierele Hard cunoscute citează [prioritatea activă](../docs/feedback/hard.md) și [protocolul componentelor, transferului și Elo pereche](../docs/testing/hard-ab-elo.md) înaintea gărzilor generice ale tablei. Intrările distincte afectate folosesc o singură citare pentru fiecare contract; proprietarii sau titlurile absente produc eroare în locul împrumutării altui paragraf.

RAG este consultativ. Acoperirea înseamnă navigare, nu calificare încheiată sau Elo măsurat. [Ciclul documentației](../docs/testing/documentation-lifecycle.md) ține recepțiile încheiate în afara feedbackului activ; fișierele necunoscute necesită încă revizie. HardRagGovernanceTest și FeedbackLifecycleTest verifică aceste granițe offline.

## Dovezi consultative

`ReleaseRag --plan` generează planul JVM în schema 2 din diferența Git comisă între strămoșul revizuit și checkout-ul curat identificat prin recepția de build existentă. Rezolvă clasele directe din catalog către sursele lor univoce din Git, în ordinea catalogului. Același candidat, același reper și același ID de rulare produc aceiași octeți ai planului. [Teste pentru plan și index](../atf-tests/src/test/java/ro/atf/chess/release/RagPlanPreparationTest.java)

Rulează dintr-un checkout extern nou al candidatului, cu recepția de build disponibilă și commitul complet al strămoșului revizuit în `$base`. Pregătește directorul extern `$workRoot` și un director extern gol `$receipts`. Execută selectorul exact `JVM_SELECTOR` cu commitul, ID-ul și hash-ul planului. `SEPARATE_CHECK` indică suitele, benchmarkurile și comenzile care au propriile dovezi. `NEEDS_REVIEW` indică fișierele fără rută.

<details>
<summary><strong>Generează planul și reconciliază rezultatele native</strong></summary>

<!-- chess-pair: example -->
```powershell
$run = [guid]::NewGuid().ToString('N')
$plan = Join-Path $workRoot 'rag-plan.yaml'
$receiptIndex = Join-Path $receipts 'rag-index.yaml'
$guidance = java -cp $releaseJar ro.atf.chess.release.ReleaseRag --plan $checkout $buildReceipt $base $run $plan
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$guidance
$selector = ($guidance | Where-Object { $_.StartsWith('JVM_SELECTOR | ') }).Substring('JVM_SELECTOR | '.Length)
$planSha = (Get-FileHash -LiteralPath $plan -Algorithm SHA256).Hash.ToLowerInvariant()
$commit = (git -C $checkout rev-parse HEAD).Trim()
$proofArgs = @(
    "-Dtest=$selector", '-Dsurefire.failIfNoSpecifiedTests=false',
    "-Dchess.preflight.commit=$commit", "-Dchess.preflight.runId=$run",
    "-Dchess.rag.planSha256=$planSha", "-Dchess.extent=$workRoot/rag-components.html"
)
mvn @mavenRepo -pl atf-tests -am test @proofArgs
if ($LASTEXITCODE) { exit $LASTEXITCODE }
Copy-Item -Path 'atf-tests/target/surefire-reports/TEST-*.xml' -Destination $receipts
java -cp $releaseJar ro.atf.chess.release.ReleaseRag --index $checkout $buildReceipt $plan $receiptIndex
if ($LASTEXITCODE) { exit $LASTEXITCODE }
java -cp $releaseJar ro.atf.chess.release.ReleaseRag --evidence $checkout $buildReceipt $plan $receiptIndex
```

</details>

<!-- chess-pair: translated -->
`--index` citește un plan în schema 2 și verifică XML-urile Surefire originale din directorul indexului. Cere inventarul complet și verifică pentru fiecare XML sursa, ID-ul rulării, hash-ul planului, selectorul integral și cazurile trecute înainte de a înregistra hash-ul fișierului brut. Folosește o cale nouă pentru fiecare ieșire. Păstrează planul original pentru reverificare cu `--evidence`.

- `RECEIPT_MATCHED` consemnează dovezile JVM care corespund planului. Planurile manuale în schema 1 și comanda bazată pe căi rămân disponibile. Pentru schema 2, `--index` și `--evidence` refac din Git lista completă și ordonată.
- `ADVISORY_ONLY` se aplică întregului rezultat. `OTHER_GUIDANCE | NOT_OBSERVED` acoperă recomandările rămase. `ReleaseGate` deține calificarea și publicarea, inclusiv verificarea APK-ului și a dovezilor de platformă.

Verificarea perechii protejează exemplul marcat octet cu octet după normalizarea terminatorilor de linie și respinge proza copiată din paragraful marcat, chiar dacă se schimbă codul inline sau împărțirea pe rânduri. Pune `<!-- chess-pair: example -->` imediat înainte de un bloc tipizat al cărui conținut trebuie să coincidă sau `<!-- chess-pair: translated -->` imediat înainte de paragraful de localizat. Verifică separat sensul traducerii. [Componentă dedicată](../atf-tests/src/test/java/ro/atf/chess/release/PairedMarkdownContentTest.java)

## Pilotul LangGraph

Pilotul opțional reia revizuirea unei ediții folosind diff-ul comis, planul JVM schema 2 și XML-urile Surefire originale. Scrie un checkpoint extern. Calificarea și publicarea păstrează autoritatea existentă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Revizuire consultativă LangGraph
    accDescr: Java reconstruiește planul și verifică recepțiile. LangGraph le compară și scrie un checkpoint consultativ.
    Inputs["Diff și plan"] -->|revizuiește| Java["ReleaseRag"]
    XML["XML Surefire"] -->|furnizează| Java
    Java -->|trimite date| Graph["LangGraph"]
    Previous["Checkpoint anterior"] -->|fixează reluarea| Graph
    Graph -->|scrie| Result["Verdict consultativ"]
```

<details>
<summary><strong>Legendă — plan, reluare și autoritate</strong></summary>

- Java reface selecția JVM ordonată din Git și verifică XML-urile brute față de rularea și planul exacte.
- LangGraph verifică identitatea anterioară, compară selecțiile și reconciliază recepțiile observate.
- La reluare pot apărea XML-uri planificate care lipseau. XML-urile fixate, modificate sau dispărute, sunt invalide.
- Rezultatul listează verificările separate și căile neacoperite. Probele native și admiterea ediției rămân la responsabilii lor.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [pilot.mjs](langgraph/pilot.mjs)
- [RagEvidenceReview.java](src/main/java/ro/atf/chess/release/RagEvidenceReview.java)
- [RagLangGraphPilotAudit.java](../atf-tests/src/test/java/ro/atf/chess/RagLangGraphPilotAudit.java)

</details>

Rulați pilotul opțional cu Node și JDK 21. Copiați [directorul pilotului](langgraph/) într-un director extern și instalați dependențele fixate cu `npm ci --ignore-scripts`. Folosiți recepția de build originală și planul schema 2 pregătit mai sus. Setați `$pilot` la calea externă către `pilot.mjs`.

<details>
<summary><strong>Pornește și reia checkpointul consultativ</strong></summary>

<!-- chess-pair: example -->
```powershell
$initial = Join-Path $workRoot 'pilot-start.json'
$resumed = Join-Path $workRoot 'pilot-resume.json'
node $pilot start $releaseJar $checkout $buildReceipt $base $run $plan $receipts $initial
node $pilot resume $releaseJar $checkout $buildReceipt $base $run $plan $receipts $resumed $initial
```

</details>

| Observație | Rezultat | Cod de ieșire |
|---|---|---|
| Diff-ul și planul ordonat selectează clase diferite. | `DIFFERENT` | 2 |
| O recepție este străină, eșuată, neașteptată ori diferă de amprenta admisă. | `RECEIPTS_INVALID` | 2 |
| O cale cere revizuire, iar validarea recepțiilor nu a găsit rezultate invalide. | `NEEDS_REVIEW` | 2 |
| Lipsește o recepție JVM planificată. | `PENDING` | 0 |
| Toate recepțiile JVM planificate au trecut și corespund. | `RECEIPTS_MATCHED` | 0 |

O intrare sau o reluare invalidă are codul 1. Folosește o cale nouă pentru fiecare checkpoint. Acesta fixează commitul, baza de revizuire, ID-ul rulării și amprentele pentru recepția de build, plan și XML-urile observate. Înlocuirea unui XML admis cere un plan și o rulare noi.

Intrarea `RagLangGraphPilotAudit` aparține dovezilor consultative și rulează separat de suita JVM implicită. Selectează clasa direct și indică directorul extern al pilotului, cu dependențele fixate, prin `chess.langgraph.dir`. JUnit omite auditul când proprietatea lipsește sau este goală.

Folosește un raport Extent nou pentru a păstra aserțiunile Node originale și identitatea rulării. [Sursa auditului](../atf-tests/src/test/java/ro/atf/chess/RagLangGraphPilotAudit.java)

<details>
<summary><strong>Rulează auditul opțional LangGraph</strong></summary>

<!-- chess-pair: example -->
```powershell
$pilotDir = Split-Path -Parent $pilot
mvn @mavenRepo -pl atf-tests -am test '-Dtest=RagLangGraphPilotAudit' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.langgraph.dir=$pilotDir" "-Dchess.extent=$workRoot/langgraph-audit.html"
```

</details>

Pentru rularea directă cu Node din directorul extern, setează `CHESS_ASSERTIONS_MODULE` la [adaptorul de aserțiuni al proiectului](../web/tests/support/atf-node.mjs). `RagLangGraphPilotAudit` furnizează această cale când importă aserțiunile originale în Extent.
