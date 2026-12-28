# Publicare și RAG

## Pe scurt

Aici alegi ce verifici, când poți publica ediția și unde găsești dovezile. [Ediții publicate](../../artifacts/releases/README.md) · [Execuția testelor](../testing/execution/README.md#pe-scurt) · [Revizia cu LangGraph](#pilotul-langgraph)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alege traseul de publicare
    accDescr: O schimbare revizuită poate cere verificarea documentelor EN/RO, calificarea APK-ului semnat sau verificarea site-ului static.
    Diff["Schimbare revizuită"] -->|verifică| Docs["Documente EN/RO"]
    Diff -->|califică| Apk["APK semnat"]
    Diff -->|verifică| Site["Site static"]
```

<details>
<summary><strong>Legendă — trasee de verificare</strong></summary>

- Schimbările de documentație folosesc poarta perechii EN/RO.
- Promovarea APK-ului urmează procedura de calificare. ReleaseGate selectează domeniile UI suplimentare din diff-ul revizuit.
- Pages publică site-ul aferent commitului calificat și amprentei arborelui static.

</details>

<details>
<summary><strong>Referințe — autoritatea de promovare</strong></summary>

- [ReleaseGate.java](../../release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java)
- [PromotionQualification.java](../../release-tools/src/main/java/ro/atf/chess/release/qualification/PromotionQualification.java)

</details>

## Verificări selectate din diff-ul revizuit

Folosiți strămoșul revizuit și candidatul exact pentru analiză, controlul schimbării testelor și promovare. Evaluați ambele căi ale unei redenumiri.

| Schimbare | Prima verificare | Ghid |
|---|---|---|
| Documentație | Perechea de documente EN/RO | [Documentație bilingvă](#documentație-bilingvă) |
| Test protejat | `TestChangeReview` pe baza și calea exacte | [Registrul schimbărilor](../governance/ATF_Test_Changes_Baseline.md#controale-înregistrate) |
| Joc, motor sau corpus | Cea mai mică probă care observă contractul schimbat | [Matricea testelor](../../atf-tests/test-matrix.md) · [Dovezi AI](../board/ai-quality.md#control-la-fiecare-schimbare) |
| UI Android, Web sau comun | Domeniile compacte selectate de `ReleaseGate` | [Politica domeniilor UI](../testing/android/ui-promotion.md#politica-domeniilor) |
| APK distribuibil | Preflight, componente și Analiza partidei pe APK semnat | [Cererea de promovare](../testing/android/ui-promotion.md#contractul-recepțiilor) |

Activați probele AI externe pentru contractul afectat și consemnați intrările. Baza de release se aplică la fiecare promovare a APK-ului. Domeniile UI afectate determină probele compacte suplimentare. [Comenzile suitelor JVM](../testing/README.md#suite-jvm) · [Dovezile Extent](../testing/README.md#raportare-extent)

## Calificare și publicare

Pornește de la versiunea publicată în `origin/main`. Pregătește candidatul într-un checkout extern curat și folosește un director separat pentru lucru, de exemplu un subdirector din `$env:TEMP`. Folosește checkout-ul de sincronizare pentru livrarea finală.

[Fluxul de dovezi APK](../../.github/workflows/chess-apk-proof.yml) rulează suita JVM și revizia RAG legată de APK pentru commitul producător. Folosește același ID de calificare ca în probele Android pe APK-ul semnat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la sursa revizuită la descărcarea verificată
    accDescr: Preflight fixează sursa, calificarea verifică APK-ul semnat, publicarea verifică descărcarea, iar ultimul pas verifică exemplarul sincronizat.
    Source["Sursă revizuită"] -->|fixează| Preflight["Preflight"]
    Preflight -->|pregătește| Proof["Dovada APK-ului semnat"]
    Proof -->|califică| Download["Descărcare verificată"]
    Download -->|sincronizează| Local["Copie locală"]
```

<details>
<summary><strong>Legendă — dovezile ediției</strong></summary>

- **Preflight** consemnează sursa, baza revizuită și rezultatele guvernanței.
- **Calificarea** leagă testele de componentă, analiza partidei pe Android și probele UI suplimentare de APK-ul semnat.
- **Livrarea** verifică descărcarea publică și apoi copia din checkout-ul de sincronizare.

</details>

<details>
<summary><strong>Referințe — calificare și dovezi</strong></summary>

- [Comenzile de promovare](../testing/android/ui-promotion.md#comenzi)
- **Refuzul dovezii native din altă rulare a aceluiași APK și commit.** [ReleaseGovernanceTest#qualificationRejectsNativeEvidenceFromAnotherRunOfTheSameBuild](../../atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseGovernanceTest.java#L203)
- [Catalogul edițiilor](../../artifacts/releases/README.md)

</details>

<details>
<summary><strong>Lista de verificare pentru publicare</strong></summary>

1. Fixați SHA-ul complet al strămoșului revizuit și al candidatului. [Alegeți verificările](#verificări-selectate-din-diff-ul-revizuit)
2. Alegeți o versiune `0.x`. Creșteți patch-ul pentru o corecție sau minorul pentru o funcție nouă ori un contract schimbat. Aliniați `versionName`, `versionCode`, versiunea Maven și numele APK-ului. [Catalogul edițiilor](../../artifacts/releases/README.md)
3. Actualizați notele și ghidurile afectate în EN și RO. Mutați feedbackul confirmat în ghidul responsabil. [Documentație bilingvă](#documentație-bilingvă) · [Publicarea Web](../../web/parity.md#publicarea-linkului)
4. Comiteți candidatul revizuit în worktree-ul extern. Rulați `DocumentationGovernanceTest`, `ReleaseGovernanceTest` și `ExtentGovernanceTest` prin `ChessGovernanceSuite`. Rulați `TestChangeReview` pentru același candidat și strămoș și păstrați recepțiile preflight originale. [Comenzile preflight](#identitatea-de-semnare-și-instalare-curată)
5. Încărcați identitatea protejată și construiți APK-ul distribuibil și testele Android prin Gradle. Verificați certificatul, versiunea și modul de instalare. [Semnare și instalare curată](#identitatea-de-semnare-și-instalare-curată)
6. Rulați `ChessComponentSuite`, Analiza partidei pe APK semnat și domeniile compacte selectate. Legați recepțiile originale, Extent și capturile de un singur APK, commit și ID de calificare. [Calificare](../testing/android/ui-promotion.md#comenzi) · [Probe de reluare](../testing/android/android-replay.md#proba-compactă-de-release)
7. După calificare, publicați tagul candidatului și asset-ul GitHub. Recitiți ediția publicată după tag și ID-ul asset-ului, apoi treceți ruta canonică în ambele README-uri și promovați catalogul. [Publicare și retenție](#documentație-bilingvă)
8. Descărcați APK-ul din README-ul EN de pe GitHub și rulați `ReleaseGate publication`. Păstrați recepțiile publice și autentificate, publicați commitul cu rapoarte și repetați descărcarea completă din README-ul final.
9. Sincronizați ediția publicată în directorul `artifacts/published/` al checkout-ului de sincronizare și păstrați ieșirea `ReleaseGate local-delivery` pentru acea cale. [Ediția publicată în checkout-ul local](#ediția-publicată-în-checkout-ul-local)

- Catalogul folosește `currentVersion` pentru ediția publicată și păstrează în `versions` ediția curentă și pe cea anterioară pentru comparație. Pregătiți candidatul separat.
- Fixați tagul pe sursa calificată și verificați `targetCommit` în metadatele ediției. Luați ruta canonică după publicarea draftului. Răspunsul la upload poate conține o rută provizorie.
- Poarta de publicare verifică canalul, statusul HTTP observat, octeții compleți, SHA-256 și CRC-ul ZIP. Păstrați căile rapoartelor și recepțiilor în dosarul ediției și octeții Extent generați identic în Git.
- Trimiteți notele în UTF-8. Recitiți corpul publicat după tag, verificați linkul către dovezi și aplicați retenția după verificarea descărcării complete.

</details>

## Organizarea rapoartelor

Catalogul trimite la `reports/README.md` al fiecărei ediții. Păstrează câte un link direct pentru fiecare dovadă și menține căile folosite de calificare și livrare. Grupează dovezile auxiliare în `android/`, `web/`, `governance/` sau `publication/`.

1. Compară octeții dovezilor înainte și după reorganizarea indexului. Păstrează rapoartele Extent, arhivele și commiturile sursă originale.
2. Rulează verificarea offline a dosarului pe ambele ramuri. Verifică acoperirea indexului, linkurile și fișierele HTML duplicate, amprentele arhivelor și CRC-urile. Reconciliază fiecare caz JVM cu XML-ul Surefire original și reia toate cele trei faze Android Game Review, inclusiv restartul, în raport cu rularea calificată și totalul publicat de aserțiuni. [Verificări executabile](../../atf-tests/src/test/java/ro/atf/chess/release/qualification/ReleaseDossierTest.java)
3. Verifică paritatea commiturilor EN/RO. Pentru reluarea livrării folosește `local-delivery` cu APK-ul arhivat exact. Verificarea dosarului citește cele două ediții calificate din catalog și folosește checkout-ul Git și classpath-ul release-tools.

<details>
<summary><strong>Verifică dosarul de release din Git</strong></summary>

```powershell
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate report-dossier artifacts/releases
```

</details>

RAG selectează `ReleaseDossierTest` pentru schimbări în `reports/` al unei ediții. Auditul dosarului este independent de promovarea APK-ului.

Pentru reluarea dovezilor native, obține APK-ul exact, extrage arhivele originale de componente și Android și indică directoarele suitei și analizei partidei, alături de rapoartele Extent originale. Citește versiunea și commitul producător din recepția de calificare a ediției. [Catalogul edițiilor](../../artifacts/releases/README.md)

<details>
<summary><strong>Verifică dovezile originale de componentă și native</strong></summary>

```powershell
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate verify-evidence $version $producer $apk $componentXml $componentExtent $gameReviewReceipts $gameReviewExtent
```

</details>

`VERIFIED_EVIDENCE_ONLY` confirmă reconcilierea offline a observațiilor originale.

## Modulul de release

[Modulul release-tools](../../release-tools/README.md) deține porțile Java, scripturile de livrare și identitatea de semnare protejată. Construiți JAR-ul înaintea comenzilor CLI. `atf-tests` îl consumă prin Maven.

## Ediția publicată în checkout-ul local

Fixați separat commitul publicat și producătorul calificat al APK-ului. [Sincronizatorul](../../release-tools/scripts/sync-published-release.ps1) citește catalogul și rapoartele originale din arborele publicat. Verifică calificarea, tagul, ruta README și ambele recepții de descărcare înainte de înlocuire.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Livrarea ediției publicate în checkout-ul local
    accDescr: Sursa publicată și APK-ul verificat formează copia locală a ediției. Poarta verifică aceeași destinație și păstrează recepția.
    Source["Git publicat"] -->|copiază| Target["Checkout local"]
    Target -->|verifică| Receipt["Recepție"]
```

<details>
<summary><strong>Legendă — dovada livrării</strong></summary>

- Sursa include README-ul publicat, ambele recepții de descărcare și APK-ul legat de producătorul calificat.
- Folosiți aceeași destinație absolută la sincronizare și verificare. Înregistrați calea lângă recepția reușită.

</details>

<details>
<summary><strong>Referințe — executorii livrării</strong></summary>

- [Sincronizator](../../release-tools/scripts/sync-published-release.ps1) · [Poarta livrării locale](../../release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java)

</details>

- Livrați ediția publicată în `artifacts/published/` din checkout-ul de sincronizare după verificările de publicare. Păstrați fișierele de pregătire și recepția `ReleaseGate local-delivery` într-un director extern de lucru.
- Pregătiți copia în afara ambelor checkout-uri. Păstrați proiecția anterioară pentru recuperare și înregistrați destinația absolută și verdictul porții în dovezile RAG.
- Indexul local `PUBLISHED_RELEASE_CHECKOUT` conține ediția curentă, APK-ul exact, Extent, recepțiile și README-ul ediției. Ediția anterioară pentru comparație aparține catalogului urmărit în Git.
- Rulați `ReleaseGate local-delivery` pe directorul livrat pentru a verifica întregul inventar. `local-sync.yaml` leagă commitul publicat, producătorul calificat și inventarul. Păstrați APK-ul local și recepția în afara Git. O livrare identică repetată întoarce `UNCHANGED`.

<details>
<summary><strong>Sincronizează ediția publicată în checkout-ul local</strong></summary>

Setați `$workCheckout` la calea absolută a checkout-ului curat de lucru, `$publicationRef` la referința ediției publicate și `$syncCheckout` la calea absolută a checkout-ului de livrare finală. Setați `$verifiedApk` și `$releaseClasspath` la APK-ul verificat și la mediul de rulare construit.

```powershell
$releaseRemote = 'https://github.com/crististefanita/chess.git'
git -C $workCheckout fetch --tags $releaseRemote $publicationRef
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$publication = git -C $workCheckout rev-parse --verify FETCH_HEAD
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$destination = Join-Path $syncCheckout 'artifacts/published'
$work = Join-Path ([IO.Path]::GetTempPath()) ('chess-release-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $work | Out-Null
& (Join-Path $workCheckout 'release-tools/scripts/sync-published-release.ps1') -PublicationCommit $publication -Destination $destination `
  -WorkRoot $work -Apk $verifiedApk -Classpath $releaseClasspath
$receipt = Join-Path $work 'verify.log'
"Destination=$destination" | Set-Content -LiteralPath $receipt
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate local-delivery $workCheckout $publication $destination $verifiedApk |
  Tee-Object -FilePath $receipt -Append
if ($LASTEXITCODE) { exit $LASTEXITCODE }
```

</details>

Folosiți un director extern existent și mediul de rulare al porților cu versiunile fixate pentru Governance Kit și Core. `PublishedReleaseArchiveTest` verifică offline admiterea pentru linkuri README expirate, tag mutat, APK trunchiat, Extent modificat, recepții lipsă și destinații nesigure.

## Documentație bilingvă

**Chess documentation editions** verifică perechea publicată EN/RO după push și la cerere. Arhiva Actions consemnează cele două commituri verificate și verdictul porții. [Workflow Actions](../../.github/workflows/chess-documentation-editions.yml)

Revizuiți împreună edițiile în engleză și română. Traduceți titlurile, rezumatele, linkurile și legendele diagramelor. Păstrați exact identificatorii, comenzile, SAN, formulările citate și octeții originali ai rapoartelor și recepțiilor.

- În README-ul principal folosiți **Game** și **Published Release** în EN, respectiv **Jocul** și **Ediția publicată** în RO. Puneți întâi APK-ul și apoi linkul de joc în browser în secțiunea de joc. Puneți notele GitHub sub arhitectură.
- Porniți fiecare ediție de la revizia publicată. Verificați edițiile cu `DocumentationGovernanceTest` și rulați poarta pe cele două SHA-uri comise. Folosiți aceleași metadate de ediție și rute de livrare în ambele limbi.
- Revizuiți sensul traducerii, etichetele de interfață și legendele. Publicați atomic perechea verificată. Când se schimbă ediția, verificați APK-ul complet prin linkul ediției în engleză și confirmați aceeași rută în ediția în română.

Folosiți câte un [depozit Maven privat](../../release-tools/README.md#build-și-comenzi) pe worktree candidat. Ambele pot citi același cache populat.

<details>
<summary><strong>Verifică perechea EN/RO comisă</strong></summary>

```powershell
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate documentation-pair . $enCommit $roCommit
if ($LASTEXITCODE) { exit $LASTEXITCODE }
```

</details>

Poarta de paritate compară documentele urmărite în Git, ordinea titlurilor, linkurile, dovezile exacte ale ediției și obiectele Git comune. Fișierele declarate separat pe ediție conțin elementele localizate de guvernanță și RAG. [Contractul perechii](../../release-tools/src/main/java/ro/atf/chess/release/documentation/DocumentationPair.java) · [Strategia de testare](../testing/README.md#alegerea-nivelului)

## Excepție strictă pentru instalarea APK-ului exact

Aplicați excepția când publicarea are aprobare explicită, semnatarul s-a schimbat și singurul emulator disponibil conține date care trebuie păstrate.

<details>
<summary><strong>Dovezi obligatorii și pași de semnare</strong></summary>

- Publicați cu `PUBLISHED_WITH_INSTALL_EXCEPTION` și `CLEAN_INSTALL_REQUIRED`. Înregistrați motivul, commitul și hash-ul APK-ului de distribuție, hash-ul APK-ului probei suplimentare și numărul ei de aserțiuni.
- Păstrați `publication-exception.json`, recepțiile de build și semnare, proba suplimentară și Extent cu hash verificat, ambele recepții de descărcare și metadatele GitHub.
- Raportați rezultatul suplimentar pentru propriul APK. `qualification.json` din traseul strict corespunde instalării APK-ului de distribuție exact.
- Aplicați cerințele obișnuite de testare, semnare, integritate a asset-ului și descărcare completă. Înlocuiți excepția cu dovezile stricte când este disponibil un emulator curat. [Calificare și publicare](#calificare-și-publicare)

</details>

## Identitatea de semnare și instalare curată

- Citiți certificatul curent din [catalogul edițiilor](../../artifacts/releases/README.md). Edițiile stricte îl identifică în recepția de calificare. Edițiile cu excepție îl identifică în recepția de build.
- `Initialize-J7Signing.ps1` verifică înregistrarea completă de semnare din `infrastructure/signing` sub `-DataRoot`, în afara surselor și a TMP. Înregistrarea [`.atf-signing`](../../release-tools/.atf-signing/README.md) din proiect se încarcă automat dacă există. Parola PKCS12 este protejată cu DPAPI pentru contul Windows original. Recuperați identitatea separat pe alt cont.
- Încărcați `J7_SIGNING_STORE` și `J7_SIGNING_PASSWORD` prin dot-sourcing în sesiunea de build. O înlocuire autorizată folosește `-StartNewIdentity`, cu `-ProjectIdentity` pentru înregistrarea proiectului. Inițializarea citește certificatul curent din catalog. Scriptul de continuitate acceptă și o bază explicită.
- `signing-continuity` cere același certificat în modul `UPGRADE`. Un certificat schimbat cere `CLEAN_INSTALL`. Android nu migrează salvările între semnatari diferiți. Proba semnată compară octeții APK-ului instalat și cere un emulator fără jocul instalat. [Controale ale certificatului](../../atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseGovernanceTest.java)

Folosiți candidatul extern, propriul depozit Maven și căi noi pentru rapoarte. Verificați compatibilitatea API Android cu `-Pj7Distribution :app:assembleRelease :app:lintRelease`. Păstrați rezultatul lint alături de recepția APK-ului semnat. Rulați `:app:assembleReleaseAndroidTest` când pregătiți verificările separate pe dispozitiv.

<details>
<summary><strong>Capturează identitatea pentru preflight</strong></summary>

Creați folderul temporar JVM lângă raportul Extent extern. Probele de livrare trebuie să distingă un director existent de unul interzis în Windows Temp.

```powershell
$probeTemp = Join-Path (Split-Path -Parent $governanceExtent) 'jvm-probes'
New-Item -ItemType Directory -Force -Path $probeTemp | Out-Null
$forkTemp = '-DargLine=-Djava.io.tmpdir="{0}"' -f $probeTemp
$preflightCommit = git rev-parse HEAD
$preflightRun = [guid]::NewGuid().ToString('N')
$preflightSelector = 'DocumentationGovernanceTest,ReleaseGovernanceTest,ExtentGovernanceTest,TestChangeReview'
$preflightReports = 'atf-tests/target/surefire-reports'
$identity = @("-Dchess.preflight.commit=$preflightCommit", "-Dchess.preflight.runId=$preflightRun")
mvn @mavenRepo -pl atf-tests -am test $forkTemp '-Dsurefire.failIfNoSpecifiedTests=false' `
  "-Dtest=$preflightSelector" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$governanceExtent" @identity
if ($LASTEXITCODE) { throw 'Guvernanța preflight a eșuat' }
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate record-preflight $preflightReports . $reviewBase $preflightRun
if ($LASTEXITCODE) { throw 'Recipisa preflight nu a fost capturată' }
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate preflight $preflightReports . $reviewBase $preflightRun
if ($LASTEXITCODE) { throw 'Preflight a refuzat dovezile' }
```

</details>

- **Preflight.** Cele patru XML-uri vin din aceeași invocare pentru candidatul curat. Revizuirea identifică strămoșul. Păstrați XML-urile cu [recipisa preflight](../../release-tools/README.md#recipisa-rulării-preflight).
- **Calificare.** Folosește propriul ID și citește dosarul preflight original.

<details>
<summary><strong>Colectează recepțiile ediției</strong></summary>

```powershell
$runId = [guid]::NewGuid().ToString('N')
$commit = git rev-parse HEAD
$site = ./web/tools/Build-ChessWeb.ps1 -WorkRoot (Join-Path $workRoot "chess-web-qualification-$runId")
mvn @mavenRepo -pl atf-tests -am test "-Dtest=ChessComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" `
  "-Dchess.study.bundle=$site" "-Dchess.web.bundle=$site" "-Dchess.stockfish.bundle=$site" `
  "-Dchess.stockfish.executable=$hostStockfish" "-Dchess.stockfish.receipts=$hostReceipts" `
  "-Dchess.extent=$componentExtent" "-Dchess.qualification.commit=$commit" "-Dchess.qualification.runId=$runId"
  # Mutați recepțiile Surefire ale suitei în $componentReceipts înainte de publicarea Android.
  # Rulați sanity-ul semnat cu -SourceCommit $commit -QualificationRunId $runId.
```

</details>

Construiți pachetul Web din același commit și furnizați-l prin `chess.study.bundle` și `chess.web.bundle`. Arhivați directorul Surefire al componentelor înainte de XML-urile publicate ulterior din Android. Proba Web Stockfish folosește același pachet. Alegeți executabilul Stockfish 19 în $hostStockfish și directorul extern al recepțiilor UCI în $hostReceipts. [Build Web](../../web/README.md#build-și-verificare)

Pregătiți o cerere de promovare cu schema 1 și folosiți-o la calificare și la publicare. Furnizați APK-ul exact, recepțiile originale, Extent și capturile afectate. [Contractul recepțiilor](../testing/android/ui-promotion.md#contractul-recepțiilor) · [Selectori și recepții Android](../testing/android/ui-promotion.md#selectori-și-recepții-android) · [Dovezile ediției](../../artifacts/releases/README.md#ediția-publicată)

Pentru acces privat, citiți README-ul EN cu un cont autentificat, comparați `browser_download_url` al asset-ului de pe tag și verificați descărcarea completă prin API. Folosiți Git Credential Manager și un director extern nou. Verificați edițiile istorice cu instrumentul din commitul producătorului calificat. [API-ul GitHub pentru asset-uri](https://docs.github.com/en/rest/releases/assets#get-a-release-asset)

<details>
<summary><strong>Verifică descărcarea autentificată</strong></summary>

Setați `$version` și `$candidateCommit` la versiunea și commitul candidatului. Indicați APK-ul calificat prin `$qualifiedApk`, cererea de promovare YAML schema 1 prin `$promotionRequest` și un director extern de ieșire nou prin `$downloadEvidence`.

```powershell
./release-tools/scripts/verify-authenticated-download.ps1 -Repository crististefanita/chess `
  -Version $version -CandidateCommit $candidateCommit -QualifiedApk $qualifiedApk `
  -PromotionRequest $promotionRequest `
  -OutputDirectory $downloadEvidence
```

</details>

## Context consultativ

`ReleaseRag` marchează fiecare cale afectată `COVERED` sau `NEEDS_REVIEW`. O citare include calea, ancora, linia, verificarea și SHA-256 pentru textul UTF-8 cu separatori LF. Citarea secțiunii de calificare afișează și pașii numerotați. Citările istorice păstrează amprentele publicate.

Folosiți recepția de build și planul schema 2 pentru a lega verificările JVM ordonate de diff-ul comis. Consemnați dovezile `SEPARATE_CHECK` la responsabilul lor și rezolvați căile `NEEDS_REVIEW`. `--index` și `--evidence` reconciliază rezultatele Surefire originale. [Comenzile planului și recepțiilor](../../release-tools/README.md#dovezi-consultative)

- **Web.** Păstrați identitatea pachetului cu dimensiunea ferestrei, limba, etichetele observate și aserțiunile.
- **APK.** Păstrați împreună hash-ul descărcării, semnatarul, commitul sursă și inspecția resurselor. Verificarea vizuală sau instalarea rămân în așteptare până la execuția pe aceiași octeți.
- **Elo.** Păstrați cohorta legată de sursă, configurația ancorei, partidele neterminate și intervalul de încredere. O afirmație nouă despre forța de joc cere o măsurare calificată sau rejucarea verificată a sursei exacte. [Calibrare](../testing/engine/calibration/current-profile-calibration.md)

Indicați rădăcina exactă a checkout-ului analizat ca `source-root`. CLI-ul refuză subdirectoarele și emite ieșirea și erorile în UTF-8. Păstrați codificarea când salvați ieșirea consultativă și arhivați fișierele native originale. [Contractul de proces](../../release-tools/README.md#build-și-comenzi)

<details>
<summary><strong>Găsește ghidurile afectate de diff</strong></summary>

```powershell
$paths = @(git -C $checkout diff --name-only --no-renames $reviewBase $candidateCommit)
. "$scratch/release-tools/scripts/ReleaseWorkspace.ps1"
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Join-Path $scratch release-tools)
java -cp $releaseClasspath ro.atf.chess.release.rag.ReleaseRag $scratch @paths
```

</details>

### RAG în Actions

Pull requesturile și actualizările celor două ediții pornesc o revizie consultativă a diferențelor Git. Deschide **Chess RAG review** pentru dovezile JVM verificate, căile fără ghid asociat și verificările care cer dovezi separate. [Workflow și dovezi](../../release-tools/README.md#rag-în-actions)

### Pilotul LangGraph

LangGraph compară verificările JVM planificate cu fișierele originale de rezultate. Scrie un fișier de progres, numit checkpoint, pentru a putea relua revizia când apar alte rezultate. Păstrează fișierul într-un director extern. [Intrările și comenzile pilotului](../../release-tools/README.md#pilotul-langgraph)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la plan la verdictul LangGraph
    accDescr: Java furnizează planul și constatările. Reluarea verifică checkpoint-ul anterior. Pilotul compară ordinea, verifică fișierele de rezultate și salvează verdictul.
    Plan["Plan și rezultate"] -->|furnizează| Resume["Verifică identitatea"]
    Prior["Checkpoint anterior"] -->|la reluare| Resume
    Resume -->|continuă| Order["Compară ordinea"]
    Order -->|apoi verifică| Receipts["Verifică rezultatele"]
    Receipts -->|consemnează| Result["Salvează checkpointul"]
```

<details>
<summary><strong>Legendă — cum citești revizia</strong></summary>

- **Pornire sau reluare.** Reluarea cere aceeași sursă, aceeași rulare și același plan. Un rezultat consemnat anterior devine invalid dacă fișierul original lipsește ori s-a schimbat.
- **Citirea verdictului.** `PENDING` arată că lipsește un fișier planificat. `RECEIPTS_MATCHED` confirmă verificarea fișierelor de rezultate JVM planificate. Ghidul comenzilor explică celelalte rezultate și coduri de ieșire.
- **Publicare.** ReleaseGate decide calificarea și publicarea. Probele Android și Web furnizează dovezi proprii.

</details>

<details>
<summary><strong>Referințe — revizuire și checkpoint</strong></summary>

- [RagEvidenceReview.java](../../release-tools/src/main/java/ro/atf/chess/release/rag/RagEvidenceReview.java)
- [pilot.mjs](../../release-tools/langgraph/pilot.mjs)

</details>


## Revizii distincte pentru aplicație și instrumentare

Înregistrați separat producătorul APK-ului și commitul instrumentării. Pentru o corecție exclusivă a oracolului, comparați obiectele Git pentru codul principal, resurse, Core și configurația Gradle înainte de a aplica instrumentarea semnată nou pe APK-ul calificat. Păstrați SHA-ul instrumentării, hash-ul APK-ului de test, probele focalizate și dovada identității aplicației. Arhivați recepțiile originale sub commitul producătorului APK. Calificați schimbările de aplicație pe noua sursă.

## Verificarea cererii Web înainte de push

GitHub Actions citește [cererea de publicare](../../web/publication.request) cu două rânduri din `main`. Rulați parserul de producție înainte de commit. `WebPublicationRequestTest` acoperă cererea reală și respinge rândurile suplimentare atât cu LF, cât și cu CRLF. [Workflow-ul Pages](../../.github/workflows/chess-pages.yml)

<details>
<summary><strong>Verifică cererea de publicare Web</strong></summary>

```powershell
node web/scripts/validate-publication-request.mjs web/publication.request
```

</details>

Publicați commitul static calificat și amprenta arborelui. Dacă Pages nu găsește metadatele uploadului, așteptați încheierea încercării și porniți o rulare nouă cu aceleași intrări. Comparați pagina de intrare și resursele servite cu obiectele Git calificate. Păstrați rularea eșuată pe durata investigației. Dovada APK are propria poartă de publicare. [Publicarea Web](../../web/parity.md#publicarea-linkului)

- Păstrați tagul ediției curente și accesul la commiturile Web calificate în istoricul de publicare. Recepțiile istorice păstrează SHA-ul complet al sursei.
- Pentru curățarea Actions cerută explicit după un deployment reușit, pregătiți inventarul rulărilor și logurile utile într-un director temporar extern. Păstrați ultima rulare reușită și încheiată, rulările active și deployment-ul activ. Arhivați dovezile utile și înlocuiți linkurile active către rulări retrase cu linkuri către sursa calificată fixată. [Ștergerea unei rulări workflow](https://docs.github.com/en/rest/actions/workflow-runs#delete-a-workflow-run)
