# Instrumentele de release Chess

## Pe scurt

Modulul JVM autonom construiește `chess-release-tools`. Folosește RAG pentru selecția verificărilor, LangGraph pentru reluarea revizuirii consultative și `ReleaseGate` pentru calificarea sau livrarea ediției. [Procesul de release](../docs/release/README.md)

## Mecanisme comune și runtime autonom

- Governance Kit și ATF Core, în versiunile fixate, citesc Markdown și XML securizat. Chess gestionează identitatea ediției, reconcilierea Extent, verificarea bilingvă și admiterea. [Harta responsabilităților](../lib/README.Governance.md)
- Maven așază bibliotecile necesare rulării în `target/lib`. Manifestul JAR și `Get-ChessReleaseClasspath` folosesc această structură. Adaptorul verifică dependențele față de `lib/library-provenance.json` înainte de lansare. Reconstruiește modulul dacă lipsește un fișier sau dacă este modificat ori învechit.
- `atf-tests` consumă JAR-ul compilat prin Maven și publică Extent din suitele proprii. Android și Web rulează separat. `ReleaseModuleLayoutTest` acoperă relocarea, dependențele alterate și preflight-ul XML. [Testul de componentă](../atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseModuleLayoutTest.java)

## Recipisa rulării preflight

**Cum ajung XML-urile originale la poarta de promovare?**

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Captura și admiterea rulării preflight
    accDescr: Invocarea candidatului scrie patru rapoarte. Recipisa le fixează identitatea și amprentele pentru admitere.
    Run["Invocare Maven"] -->|scrie XML| Record["record-preflight"]
    Record -->|fixează probe| Receipt["preflight-receipt.txt"]
    Receipt -->|leagă XML| Gate{"preflight"}
```

<details>
<summary><strong>Legendă — captură și admitere</strong></summary>

- **Invocare.** Documentația, release-ul, Extent și `TestChangeReview` au același commit, selector și ID preflight. Revizuirea declară și baza Git. [Comenzile](../docs/release/README.md#calificare-și-publicare)
- **Captură.** `record-preflight` verifică verdictul și identitatea din XML, apoi scrie cele patru amprente SHA-256 în recipisă.
- **Admitere.** `preflight` verifică amprentele și cazurile din aceiași octeți. Refuză un XML trecut din altă invocare a aceluiași candidat.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Implementare](src/main/java/ro/atf/chess/release/PreflightReceipt.java) · [TestChangePolicyTest#releasePreflightRequiresACleanCandidateAndTheMatchingReviewReceipt](../atf-tests/src/test/java/ro/atf/chess/release/changes/TestChangePolicyTest.java)

</details>

## Responsabilități

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Instrumentele de release și rezultatele lor
    accDescr: RAG produce un plan consultativ. ReleaseGate verifică dovezile promovării. Scripturile execută pașii autorizați.
    RAG["ReleaseRag"] -->|selectează| Plan["Plan consultativ"]
    Proof["Cerere de promovare"] -->|trimite| Gate["ReleaseGate"]
    Gate -->|validează| Delivery["Ediție sau copie locală"]
```

<details>
<summary><strong>Legendă — autoritatea de publicare</strong></summary>

- Planul selectează verificările JVM și indică dovezile pe care le gestionează celelalte verificări.
- Calificarea și publicarea cer solicitarea de promovare în schema 1. Poarta deduce domeniile UI compacte din diff-ul revizuit.
- Scripturile PowerShell gestionează semnarea, descărcarea autentificată și sincronizarea locală.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ReleaseRag.java](src/main/java/ro/atf/chess/release/rag/ReleaseRag.java) · [ReleaseGate.java](src/main/java/ro/atf/chess/release/ReleaseGate.java) · [Admiterea UI](../docs/testing/android/ui-promotion.md)

</details>

## Build și comenzi

Construiește din rădăcina unui worktree extern. Setează `$workRoot` la un director extern existent și folosește un depozit Maven inscriptibil per checkout. Maven 3.9+ poate citi un cache deja populat. Folosește `-o` doar cu acel cache sau omite `-CacheRepository` când nu ai cache. Bootstrapul instalează binarele și POM-urile fixate din `lib/`. [Teste pentru argumentele Maven](scripts/tests/MavenRepositoryArguments.Tests.ps1)

<details>
<summary><strong>Construiește și verifică utilitarul autonom</strong></summary>

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl release-tools -am package
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$version = ([xml](Get-Content -Raw pom.xml)).project.version
$releaseJar = "release-tools/target/chess-release-tools-$version.jar"
java -jar $releaseJar links README.md
if ($LASTEXITCODE) { exit $LASTEXITCODE }
java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag . release-tools/pom.xml
```

</details>

`ReleaseRag` scrie stdout și stderr în UTF-8. La eroare întoarce un cod nenul și diagnosticul original. Contractul ieșirii se aplică după ce Windows transmite argumentele către Java. `RagCliEncodingTest` verifică octeții redirecționați cu PowerShell 7.4+ și include diagnosticul în Extent. Setează `chess.pwsh` când este necesar. [RagCliEncodingTest](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagCliEncodingTest.java)

- **Citări Java.** Rulează `ReleaseRag` cu JDK 21 pentru probele numite. Citarea și guvernanța Markdown verifică declarația prin același control. Un refuz indică rândul cu legătura. [Matricea forcing](../docs/board/ai-quality.md#regula-forcing-comună-pentru-hint-și-game-review)
- **Rută comună.** Un diff care include motorul și testul istoric verifică declarația o dată și emite o singură citare a matricei.

## Identitate și migrare

Identitatea protejată se află în modul. Inițializatorul respinge atât înregistrările incomplete, cât și identitatea veche rămasă în rădăcină. Recuperează cheia existentă dacă lipsește. Rapoartele de semnare și certificatele generate folosesc un `-WorkRoot` extern. Pentru descărcarea autentificată, folosește un director extern nou. [Identitatea de semnare](.atf-signing/README.md) · [Ediții publicate](../artifacts/releases/README.md)

## Planificarea Hard și feedback

Rutele Hard citează prioritatea activă și protocolul Elo pereche înaintea ghidului general al tablei. O cale fără rută primește `NEEDS_REVIEW`. Dacă o rută cunoscută pierde ghidul sau titlul, verificarea eșuează. `HardRagGovernanceTest` și `FeedbackLifecycleTest` verifică regulile. [Feedback Hard](../docs/feedback/hard.md) · [Protocolul de comparație Hard](../docs/testing/hard-ab-elo.md) · [Ciclul documentației](../docs/testing/documentation-lifecycle.md)

## RAG în Actions

**Chess RAG review** rulează pentru pull requesturile și actualizările celor două ediții. Din **Run workflow** poți indica SHA-ul complet al unui commit strămoș pentru a lărgi comparația. Rezumatul arată rezultatul pentru revizia exactă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la diferențele Git la dovada reviziei RAG
    accDescr: Actions alege verificările din diferențele Git și rulează clasele JVM selectate. LangGraph verifică dovezile originale și arată ce rămâne de revizuit.
    Diff["Diferențe Git"] -->|plan| Tests["Verificări JVM"]
    Tests -->|XML Surefire| Graph["LangGraph"]
    Graph -->|păstrează| Evidence["Dovezi de revizie"]
```

<details>
<summary><strong>Legendă — cum citești rezultatul din Actions</strong></summary>

- **Plan.** Pentru un pull request, comparația folosește revizia de integrare și baza lui. Pentru un push, folosește revizia anterioară. O rulare manuală fără bază folosește primul părinte.
- **Dovezi.** LangGraph pornește înaintea testelor și reia revizia folosind planul exact și XML-urile originale Surefire. Arhiva include citările, planul, logurile și ambele checkpointuri.
- **Rezultat.** `RECEIPTS_MATCHED` confirmă toate clasele JVM selectate. `NO_JVM_CHECKS` arată că diferențele Git nu au selectat clase JVM. `NEEDS_REVIEW` păstrează la vedere căile fără ghid asociat. Jobul eșuează la un test picat sau la o dovadă planificată lipsă ori invalidă.
- **Pilot de reutilizare.** La pornirea cu `shared_governance`, același raport nativ de documentație intră în revizia RAG și în verificarea de guvernanță. Suita suplimentară rulează restul inventarului. Când planul selectează `DocumentationGovernanceTest`, o a doua citire verifică raportul original după commit, selectorul complet, identitatea rulării și amprenta fișierului. Rezultatul este în `governance-reuse.yaml`. Suita de guvernanță își verifică în continuare selecția proprie.
- **Ediție.** Revizia de cod afișează probele de platformă și celelalte verificări cu execuție separată. Ediția urmează în continuare procedura de calificare.

</details>

<details>
<summary><strong>Referințe — workflow și verificator</strong></summary>

- [Workflow Actions](../.github/workflows/chess-rag.yml) · [Scriptul de execuție](scripts/Invoke-ChessRagCi.ps1) · [Verificatorul planului](src/main/java/ro/atf/chess/release/rag/RagCiReview.java)
- [Calificarea ediției](../docs/release/README.md#calificare-și-publicare)

</details>

## Dovezi consultative

Folosește recepția de build existentă, SHA-ul complet al stării de bază revizuite în `$base` și checkout-ul curat al candidatului în `$checkout`. Rulează exemplul din rădăcina acelui checkout, cu un `$workRoot` extern nou și un director extern `$receipts` gol.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Planul JVM și dovezile lui
    accDescr: Diff-ul revizuit și recepția de build identifică planul ordonat. Selectorul exact produce XML-urile Surefire care sunt indexate și reverificate.
    Source["Diff și build"] -->|plan| Plan["Plan JVM ordonat"]
    Plan -->|execută testele| XML["XML Surefire original"]
    XML -->|index| Index["Amprentele XML"]
    Index -->|evidence| Facts["Dovezi JVM verificate"]
```

<details>
<summary><strong>Legendă — plan și recepții</strong></summary>

- `--plan` identifică în Git clasele de test în ordinea catalogului. Același candidat, același reper și același ID de rulare produc aceiași octeți în planul schema 2.
- `JVM_SELECTOR` enumeră clasele JVM directe. `SEPARATE_CHECK` indică suitele, benchmarkurile sau comenzile cu dovezi separate. `NEEDS_REVIEW` indică fișierele fără rută. Pentru un diff fără clase JVM directe rămân indicațiile pe căi, iar planul nu se generează.
- `--index` cere toate XML-urile planificate și le respinge pe cele în plus. `--evidence` reverifică octeții originali folosind indexul. Pentru schema 2, ambele refac selectorii ordonați din Git.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [RagEvidenceReview.java](src/main/java/ro/atf/chess/release/rag/RagEvidenceReview.java) · [RagPlanPreparationTest](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagPlanPreparationTest.java)

</details>

<details>
<summary><strong>Generează planul și reconciliază rezultatele native</strong></summary>

<!-- chess-pair: example -->
```powershell
$run = [guid]::NewGuid().ToString('N')
$plan = Join-Path $workRoot 'rag-plan.yaml'
$receiptIndex = Join-Path $receipts 'rag-index.yaml'
$guidance = java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag --plan $checkout $buildReceipt $base $run $plan
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$guidance
$selectorLine = $guidance | Where-Object { $_.StartsWith('JVM_SELECTOR | ') } | Select-Object -First 1
if ($null -eq $selectorLine) { throw 'Missing JVM_SELECTOR' }
$selector = $selectorLine.Substring('JVM_SELECTOR | '.Length)
if ([string]::IsNullOrWhiteSpace($selector)) { throw 'Empty JVM_SELECTOR' }
$planSha = (Get-FileHash -LiteralPath $plan -Algorithm SHA256).Hash.ToLowerInvariant()
$commit = (git -C $checkout rev-parse HEAD).Trim()
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$probeTemp = Join-Path $workRoot 'jvm-probes'
New-Item -ItemType Directory -Force -Path $probeTemp | Out-Null
$forkTemp = '-DargLine=-Djava.io.tmpdir="{0}"' -f $probeTemp
$proofArgs = @(
    $forkTemp,
    "-Dtest=$selector", '-Dsurefire.failIfNoSpecifiedTests=false',
    "-Dchess.preflight.commit=$commit", "-Dchess.preflight.runId=$run",
    "-Dchess.rag.planSha256=$planSha", "-Dchess.extent=$workRoot/rag-components.html"
)
mvn @mavenRepo -pl atf-tests -am test @proofArgs
if ($LASTEXITCODE) { exit $LASTEXITCODE }
foreach ($suite in $selector.Split(',')) {
    $xml = Join-Path $checkout "atf-tests/target/surefire-reports/TEST-$suite.xml"
    Copy-Item -LiteralPath $xml -Destination $receipts -ErrorAction Stop
}
java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag --index $checkout $buildReceipt $plan $receiptIndex
if ($LASTEXITCODE) { exit $LASTEXITCODE }
java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag --evidence $checkout $buildReceipt $plan $receiptIndex
```

</details>

<!-- chess-pair: translated -->
`RECEIPT_MATCHED` consemnează dovezile JVM verificate. `OTHER_GUIDANCE | NOT_OBSERVED` păstrează deschise celelalte recomandări. Alege o cale nouă pentru fiecare ieșire. Păstrează împreună planul, indexul și XML-urile originale. Comanda pe căi și revizuirea manuală în schema 1 rămân disponibile. ReleaseGate decide admiterea APK-ului și a dovezilor de platformă.

Exemplele marcate se compară după normalizarea terminatorilor de linie. Pentru proza marcată se verifică absența textului copiat. La revizia EN/RO, verifică și sensul. [PairedMarkdownContentTest](../atf-tests/src/test/java/ro/atf/chess/release/documentation/PairedMarkdownContentTest.java)

## Pilotul LangGraph

Pilotul opțional citește rezultatul Java din `--pilot`, parcurge cele trei noduri ale grafului și scrie un checkpoint consultativ extern.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Revizuirea și reluarea LangGraph
    accDescr: Graful verifică identitatea reluării, compară selectorii în ordine și reconciliază recepțiile observate.
    Resume["Identitate"] -->|fixează| Order["Ordinea testelor"]
    Order -->|verifică| Receipts["Surefire XML"]
```

<details>
<summary><strong>Legendă — reluare și recepții</strong></summary>

- `verifyResume` verifică sursa, baza de revizuire, ID-ul rulării și amprentele recepției de build și ale planului exact.
- `compareSelection` compară cele două liste ordonate. `reconcileReceipts` consemnează `MISSING`, `OBSERVED`, `REVALIDATED` sau `INVALID`.
- La reluare poți completa recepțiile lipsă. Un XML deja înregistrat devine invalid dacă se schimbă sau dispare. Pentru înlocuire, pornește cu un plan și o rulare noi.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [pilot.mjs](langgraph/pilot.mjs) · [RagEvidenceReview.java](src/main/java/ro/atf/chess/release/rag/RagEvidenceReview.java)

</details>

Folosește Node și JDK 21. Copiază [directorul pilotului](langgraph/) în afara checkout-ului, instalează dependențele fixate cu `npm ci --ignore-scripts` și setează `$pilot` la copia `pilot.mjs`. Folosește aceeași recepție de build și același plan schema 2 pentru ambele comenzi, cu un fișier nou pentru fiecare checkpoint.

<details>
<summary><strong>Pornește și reia checkpointul consultativ</strong></summary>

<!-- chess-pair: example -->
```powershell
$initial = Join-Path $workRoot 'pilot-start.json'
$resumed = Join-Path $workRoot 'pilot-resume.json'
node $pilot start $releaseJar $checkout $buildReceipt $base $run $plan $receipts $initial
if ($LASTEXITCODE) { exit $LASTEXITCODE }
node $pilot resume $releaseJar $checkout $buildReceipt $base $run $plan $receipts $resumed $initial
```

</details>

| Condiție | Rezultat | Cod |
|---|---|---|
| Selecția diferă | `DIFFERENT` | 2 |
| XML neașteptat sau invalid | `RECEIPTS_INVALID` | 2 |
| Cale de revizuit | `NEEDS_REVIEW` | 2 |
| Lipsește un XML planificat | `PENDING` | 0 |
| XML-urile planificate sunt verificate | `RECEIPTS_MATCHED` | 0 |

Tabelul arată ordinea deciziilor. Un apel invalid sau o reluare respinsă are codul 1. Citește starea checkpointului chiar și la codul 0. Fiecare checkpoint este `ADVISORY_ONLY`.

Rulează auditul opțional cu directorul extern al pilotului în `chess.langgraph.dir`. Auditul compară fișierele pregătite pentru rulare cu cele ale candidatului și importă aserțiunile Node originale într-un raport Extent nou. Proprietatea activează auditul. [RagLangGraphPilotAudit.java](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagLangGraphPilotAudit.java)

<details>
<summary><strong>Rulează auditul opțional LangGraph</strong></summary>

<!-- chess-pair: example -->
```powershell
$pilotDir = Split-Path -Parent $pilot
mvn @mavenRepo -pl atf-tests -am test '-Dtest=RagLangGraphPilotAudit' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.langgraph.dir=$pilotDir" "-Dchess.extent=$workRoot/langgraph-audit.html"
```

</details>

Pentru testele Node directe, setează `CHESS_ASSERTIONS_MODULE` la [adaptorul de aserțiuni al proiectului](../web/tests/support/atf-node.mjs). Auditul JVM completează această cale.
