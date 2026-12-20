# Release and RAG

## Overview

Use this guide to decide what to check, when the edition can ship and where to find the proof. [Published editions](../../artifacts/releases/README.md) · [Test execution](../testing/execution/README.md#overview) · [Review with LangGraph](#langgraph-pilot)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Choose the release route
    accDescr: A reviewed change may call for a bilingual document check, a signed APK qualification or verification of the static site.
    Diff["Reviewed change"] -->|reviews| Docs["EN/RO docs"]
    Diff -->|qualifies| Apk["Signed APK"]
    Diff -->|checks| Site["Static site"]
```

<details>
<summary><strong>Legend — review routes</strong></summary>

- Document changes use the EN/RO pair gate.
- APK promotion follows the qualification runbook. ReleaseGate selects extra UI scopes from the reviewed diff.
- Pages publishes the qualified static commit and tree digest.

</details>

<details>
<summary><strong>References — promotion authority</strong></summary>

- [ReleaseGate.java](../../release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java)
- [PromotionQualification.java](../../release-tools/src/main/java/ro/atf/chess/release/qualification/PromotionQualification.java)

</details>

## Checks selected from the reviewed diff

Use the exact ancestor and candidate for review, test-change control and promotion. Evaluate both paths of a rename.

| Change | First check | Owner |
|---|---|---|
| Documentation | EN/RO document pair | [Bilingual documentation](#bilingual-documentation) |
| Protected test | `TestChangeReview` on the exact base and path | [Test-change register](../governance/ATF_Test_Changes_Baseline.md#recorded-controls) |
| Game, engine or corpus | Smallest check that observes the changed contract | [Test matrix](../../atf-tests/test-matrix.md) · [AI evidence](../board/ai-quality.md#checks-for-every-change) |
| Android, Web or shared UI | Compact scopes selected by `ReleaseGate` | [UI scope policy](../testing/android/ui-promotion.md#scope-policy) |
| Distribution APK | Preflight, components and signed Game Review | [Promotion request](../testing/android/ui-promotion.md#receipt-contract) |

Enable external AI probes for the affected contract and record their inputs. For APK promotion, the release baseline applies on every diff. The affected UI owners determine the extra compact probes. [JVM suite commands](../testing/README.md#jvm-suites) · [Extent proof](../testing/README.md#extent-reporting)

## Qualification and Publication

Start from the published version on `origin/main`. Prepare the candidate in a clean external checkout and use a separate work directory, such as a subdirectory of `$env:TEMP`. Use the synchronization checkout for the final delivery step.

The [APK proof workflow](../../.github/workflows/chess-apk-proof.yml) runs the JVM suite and the APK-bound RAG review for the selected producer. Supply the same qualification ID used by the signed Android probes.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From reviewed source to verified download
    accDescr: Preflight fixes the source, qualification checks the signed APK, publication verifies the download, and the final check verifies the synchronized copy.
    Source["Reviewed source"] -->|pins| Preflight["Preflight"]
    Preflight -->|prepares| Proof["Signed APK proof"]
    Proof -->|qualifies| Download["Verified download"]
    Download -->|then syncs| Local["Local copy"]
```

<details>
<summary><strong>Legend — release evidence</strong></summary>

- **Preflight** records the source, its review base and the governance results.
- **Qualification** binds component checks, Android Game Review and any additional UI probes to the signed APK.
- **Delivery** verifies the public download and then the copy in the synchronization checkout.

</details>

<details>
<summary><strong>References — qualification and evidence</strong></summary>

- [Promotion commands](../testing/android/ui-promotion.md#commands)
- [Published catalog](../../artifacts/releases/README.md)

</details>

<details>
<summary><strong>Publication checklist</strong></summary>

1. Pin the full reviewed ancestor and candidate. [Select the checks](#checks-selected-from-the-reviewed-diff)
2. Choose a `0.x` version. Increment patch for a fix or minor for a new feature or contract change. Align `versionName`, `versionCode`, Maven and the APK name. [Release catalog](../../artifacts/releases/README.md)
3. Update the notes and the affected EN/RO guides. Move confirmed feedback into its owning guide. [Bilingual documentation](#bilingual-documentation) · [Web publication](../../web/parity.md#publishing-the-link)
4. Commit the reviewed candidate in the external worktree. Run `DocumentationGovernanceTest`, `ReleaseGovernanceTest` and `ExtentGovernanceTest` through `ChessGovernanceSuite`. Run `TestChangeReview` on the same candidate and ancestor and keep the original preflight receipts. [Preflight commands](#signing-identity-and-clean-installation)
5. Load the protected signing identity and build the distribution APK and Android tests with Gradle. Verify the signing certificate, version and installation mode. [Signing and clean installation](#signing-identity-and-clean-installation)
6. Run `ChessComponentSuite`, signed Game Review and the selected compact scopes. Bind the original receipts, Extent and captures to one APK, commit and qualification run. [Qualification](../testing/android/ui-promotion.md#commands) · [Replay checks](../testing/android/android-replay.md#compact-release-probe)
7. After qualification, publish the candidate tag and its GitHub asset. Read the published release by tag and asset ID, then set the canonical route in both READMEs and promote the catalog. [Publication and retention](#bilingual-documentation)
8. Download from the English README on GitHub and run `ReleaseGate publication`. Retain the public and authenticated receipts, publish the reports commit and repeat the download from the final README and verify the full APK.
9. Sync the published edition to the `artifacts/published/` directory in the synchronization checkout and retain `ReleaseGate local-delivery` output for that path. [Local published release](#local-published-release)

- The catalog uses `currentVersion` for the published edition and keeps the current and previous comparison editions in `versions`. Stage the candidate separately.
- Keep the tag on the qualified producer commit and check the release metadata’s `targetCommit`. Resolve the canonical asset route after the draft is published. The upload response can carry an interim route.
- The publication gate checks the channel, actual HTTP status, complete bytes, SHA-256 and ZIP CRC. Keep report and receipt paths inside the edition and preserve generated Extent bytes in Git.
- Send the release notes as UTF-8. Read back the body by tag, verify the evidence link and apply retention after complete download verification.

</details>

## Report layout

The catalog links each edition's `reports/README.md`. Keep one direct link per evidence file. Keep paths referenced by qualification and delivery stable. Group auxiliary evidence under `android/`, `web/`, `governance/` or `publication/`.

1. Compare evidence bytes before and after reorganizing the index. Keep the original Extent, receipt archives and source commits.
2. Run the offline dossier check on both branches. It verifies index coverage, duplicate links and HTML, ZIP fingerprints and CRCs. It reconciles each JVM case with the original Surefire XML and replays all three Android Game Review phases, including restart, against the qualified run and the published assertion total. [Executable checks](../../atf-tests/src/test/java/ro/atf/chess/release/qualification/ReleaseDossierTest.java)
3. Check committed EN/RO parity. Use `local-delivery` with the exact archived APK for delivery replay. The dossier check reads the two qualified editions in the catalog and needs only the Git checkout and the release-tools classpath.

<details>
<summary><strong>Verify the committed release dossier</strong></summary>

```powershell
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate report-dossier artifacts/releases
```

</details>

RAG selects `ReleaseDossierTest` for changes under a versioned `reports/`. The report audit remains independent of APK promotion.

For native replay, obtain the exact APK, unpack the original component and native archives, and pass their suite and Game Review directories with the original Extent files. Find the version and producer commit in the edition's qualification receipt. [Release catalog](../../artifacts/releases/README.md)

<details>
<summary><strong>Verify the original component and native evidence</strong></summary>

```powershell
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate verify-evidence $version $producer $apk $componentXml $componentExtent $gameReviewReceipts $gameReviewExtent
```

</details>

`VERIFIED_EVIDENCE_ONLY` means the original observations were reconciled offline.

## Release module

[Release tools](../../release-tools/README.md) owns the Java gates, delivery scripts and protected signing record. Build its JAR before running the CLI. `atf-tests` uses that JAR through Maven.

## Local published release

Pin the published Git commit and the qualified APK producer separately. The [synchronizer](../../release-tools/scripts/sync-published-release.ps1) reads the catalog and original reports from the published tree. It checks qualification, the tag, the README route and both download receipts before replacing the local projection.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Deliver the published edition to the local checkout
    accDescr: The released source and verified APK form the local copy of the release. Verify that same destination and retain its receipt.
    Source["Published Git"] -->|syncs| Target["Local checkout"]
    Target -->|verifies| Receipt["Receipt"]
```

<details>
<summary><strong>Legend — delivery evidence</strong></summary>

- The source includes the published README, both download receipts and the APK tied to the qualified producer.
- Run synchronization and verification against the same absolute destination. Record that destination next to the green receipt.

</details>

<details>
<summary><strong>References — delivery executors</strong></summary>

- [Synchronizer](../../release-tools/scripts/sync-published-release.ps1) · [Local delivery gate](../../release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java)

</details>

- Deliver the published edition to `artifacts/published/` in the synchronization checkout after the publication checks. Keep staging files and the `ReleaseGate local-delivery` receipt in an external work directory.
- Stage outside both checkouts. Preserve the previous projection for recovery and record the absolute destination and the gate output with the RAG evidence.
- The local `PUBLISHED_RELEASE_CHECKOUT` index contains the current edition, exact APK, Extent, receipts and edition README. The tracked catalog owns the previous comparison edition.
- Run `ReleaseGate local-delivery` to check every delivered file. `local-sync.yaml` binds the publication commit, qualified producer and inventory. Keep the local APK and receipt outside Git. Repeating an identical delivery returns `UNCHANGED`.

<details>
<summary><strong>Sync the published release to the local checkout</strong></summary>

Set `$workCheckout` to the absolute path of the clean working checkout, `$publicationRef` to the published edition ref and `$syncCheckout` to the absolute path of the final delivery checkout. Set `$verifiedApk` and `$releaseClasspath` to the verified APK and the built release runtime.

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

Use an existing external work directory and the release runtime on the pinned Governance Kit and Core. `PublishedReleaseArchiveTest` checks offline admission for stale README links, retagging, truncation, changed Extent, missing receipts and unsafe destinations.

## Bilingual Documentation

**Chess documentation editions** verifies the published EN/RO pair after a push and on demand. Its artifact records the two reviewed commits and the gate verdict. [Actions workflow](../../.github/workflows/chess-documentation-editions.yml)

Review the English and Romanian editions together. Translate authored headings, summaries, links and diagram legends. Preserve identifiers, commands, SAN, quotations and the original bytes of generated reports and raw receipts.

- In the root README, use **Game** and **Published Release** in English and **Jocul** and **Ediția publicată** in Romanian. Put the APK and browser links in that order under the play heading. Place the GitHub notes below the architecture.
- Base each edition on its published revision. Review both editions with `DocumentationGovernanceTest` and verify the two committed SHAs. Use the same release metadata and delivery routes in both languages.
- Review translated meaning, interface labels and diagram legends. Publish the verified pair atomically. When the edition changes, verify the complete APK from the English release link and confirm that the Romanian edition uses the same route.

Use a [private Maven repository](../../release-tools/README.md#build-and-commands) for each candidate worktree. Both can read the same warm cache.

<details>
<summary><strong>Verify the committed EN/RO pair</strong></summary>

```powershell
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate documentation-pair . $enCommit $roCommit
if ($LASTEXITCODE) { exit $LASTEXITCODE }
```

</details>

The pair gate compares tracked Markdown, heading order, links, exact release evidence and shared Git objects. Its declared edition-specific files carry the localized governance and RAG behavior. [Pair contract](../../release-tools/src/main/java/ro/atf/chess/release/documentation/DocumentationPair.java) · [Testing strategy](../testing/README.md#choosing-the-test-level)

## Strict Exception for Installing the Exact APK

Use this exception when publication has explicit approval, the signer changed, and the only available emulator holds data that must be preserved.

<details>
<summary><strong>Required evidence and signing steps</strong></summary>

- Publish with `PUBLISHED_WITH_INSTALL_EXCEPTION` and `CLEAN_INSTALL_REQUIRED`. Record the reason, the distribution APK commit and hash, the supplementary APK hash and its assertion count.
- Keep `publication-exception.json`, the build and signing receipts, supplementary sanity and Extent with its verified hash, both download receipts and GitHub release metadata.
- Report the supplementary result on its own APK. The strict `qualification.json` belongs to an exact distribution installation.
- Apply the regular test, signature, asset integrity and full-download requirements. Replace the exception with strict evidence when a clean emulator becomes available. [Qualification and publication](#qualification-and-publication)

</details>

## Signing Identity and Clean Installation

- Read the current certificate from the [release catalog](../../artifacts/releases/README.md). Strict releases identify it in the qualification receipt. Exception releases identify it in the build receipt.
- `Initialize-J7Signing.ps1` checks the complete signing record in `infrastructure/signing` under `-DataRoot`, outside the source and TMP. The project record in [`.atf-signing`](../../release-tools/.atf-signing/README.md) loads automatically when present. Its PKCS12 password is DPAPI-protected for the original Windows account. Recover the identity separately on a different account.
- Load `J7_SIGNING_STORE` and `J7_SIGNING_PASSWORD` by dot-sourcing the signing script in the build session. An authorized replacement uses `-StartNewIdentity`, with `-ProjectIdentity` for the project record. Initialization uses the catalog for current certificate evidence; the continuity script can use an explicit baseline.
- `signing-continuity` requires the same certificate in `UPGRADE`. A changed certificate needs `CLEAN_INSTALL`. Android does not migrate local saves across different signers. Signed distribution sanity checks the installed APK bytes and requires a device without the game package. [Certificate controls](../../atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseGovernanceTest.java)

Use the externally staged candidate, its own Maven repository and fresh report paths. Verify Android API compatibility with `-Pj7Distribution :app:assembleRelease :app:lintRelease`. Keep the lint result with the signed APK build receipt. Run `:app:assembleReleaseAndroidTest` when preparing the separate device checks.

<details>
<summary><strong>Capture the preflight identity</strong></summary>

Place the JVM scratch directory beside the external Extent report. Delivery probes must distinguish an existing directory from a forbidden Windows Temp location.

```powershell
$probeTemp = Join-Path (Split-Path -Parent $governanceExtent) 'jvm-probes'
New-Item -ItemType Directory -Force -Path $probeTemp | Out-Null
$forkTemp = '-DargLine=-Djava.io.tmpdir="{0}"' -f $probeTemp
$preflightCommit = git rev-parse HEAD
$preflightRun = [guid]::NewGuid().ToString('N')
$identity = @("-Dchess.preflight.commit=$preflightCommit", "-Dchess.preflight.runId=$preflightRun")
mvn @mavenRepo test $forkTemp "-Dtest=ChessGovernanceSuite" "-Dchess.extent=$governanceExtent" @identity
mvn @mavenRepo test $forkTemp "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent" @identity
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate preflight atf-tests/target/surefire-reports . $reviewBase $preflightRun
```

</details>

Preflight checks the exact candidate and reviewed ancestor. Three original suite receipts and the Git review receipt carry one preflight ID and unique, passing test cases. The qualification run has its own ID.

<details>
<summary><strong>Collect the release receipts</strong></summary>

```powershell
$runId = [guid]::NewGuid().ToString('N')
$commit = git rev-parse HEAD
$site = ./web/tools/Build-ChessWeb.ps1 -WorkRoot (Join-Path $workRoot "chess-web-qualification-$runId")
mvn @mavenRepo -pl atf-tests -am test "-Dtest=ChessComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" `
  "-Dchess.study.bundle=$site" "-Dchess.web.bundle=$site" "-Dchess.stockfish.bundle=$site" `
  "-Dchess.stockfish.executable=$hostStockfish" "-Dchess.stockfish.receipts=$hostReceipts" `
  "-Dchess.extent=$componentExtent" "-Dchess.qualification.commit=$commit" "-Dchess.qualification.runId=$runId"
  # Move the suite's Surefire receipts to $componentReceipts before Android publication.
  # Run signed sanity with -SourceCommit $commit -QualificationRunId $runId.
```

</details>

Build the Web bundle from the same commit and supply it through both `chess.study.bundle` and `chess.web.bundle`. Archive the component Surefire directory before the Android publisher writes additional XML. The Stockfish Web probe uses the same bundle. Set $hostStockfish to the Stockfish 19 executable and $hostReceipts to the external directory for UCI receipts. [Web build](../../web/README.md#build-and-verification)

Prepare one schema-1 promotion request and reuse it for qualification and publication. Use the exact APK, original receipts, Extent and affected captures. [Receipt contract](../testing/android/ui-promotion.md#receipt-contract) · [Android selectors and receipts](../testing/android/ui-promotion.md#android-selectors-and-receipts) · [Edition evidence](../../artifacts/releases/README.md#published-release)

For private access, read the English README with an authenticated account, match the tagged asset’s `browser_download_url` and verify the complete download through the API. Use Git Credential Manager and a fresh external output directory. Review historical releases with the verifier from their qualified producer commit. [GitHub assets API](https://docs.github.com/en/rest/releases/assets#get-a-release-asset)

<details>
<summary><strong>Verify the authenticated download</strong></summary>

Set `$version` and `$candidateCommit` to the candidate version and commit. Supply the qualified APK as `$qualifiedApk`, the schema 1 promotion YAML as `$promotionRequest` and a new external output directory as `$downloadEvidence`.

```powershell
./release-tools/scripts/verify-authenticated-download.ps1 -Repository crististefanita/chess `
  -Version $version -CandidateCommit $candidateCommit -QualifiedApk $qualifiedApk `
  -PromotionRequest $promotionRequest `
  -OutputDirectory $downloadEvidence
```

</details>

## Advisory Context

`ReleaseRag` gives each affected path a `COVERED` or `NEEDS_REVIEW` result. A citation carries its source path, anchor, line, check and LF-normalized UTF-8 SHA-256. The qualification citation also prints the numbered runbook. Historical citations retain their published fingerprints.

Use a build receipt and the schema-2 plan to bind the ordered JVM checks to the committed diff. Record `SEPARATE_CHECK` evidence with its own owner and resolve `NEEDS_REVIEW` paths. `--index` and `--evidence` reconcile the original Surefire results. [Plan and receipt commands](../../release-tools/README.md#advisory-evidence)

- **Web.** Keep the runtime identity with the viewport, locale, observed labels and assertions.
- **APK.** Store the downloaded hash, signer, source commit and resource inspection together. Keep the visual or installation check pending until it runs on those exact bytes.
- **Elo.** Retain the source-bound cohort, anchor settings, unfinished games and confidence interval. A new performance claim requires a new qualified measurement or a verified replay of the exact source. [Calibration](../testing/engine/calibration/current-profile-calibration.md)

Supply the exact checkout root as `source-root`. The CLI rejects subdirectories and writes output and errors in UTF-8. Keep that encoding when saving the advisory output and retain the original native files. [Process contract](../../release-tools/README.md#build-and-commands)

<details>
<summary><strong>Retrieve the guides affected by the diff</strong></summary>

```powershell
$paths = @(git -C $checkout diff --name-only --no-renames $reviewBase $candidateCommit)
. "$scratch/release-tools/scripts/ReleaseWorkspace.ps1"
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Join-Path $scratch release-tools)
java -cp $releaseClasspath ro.atf.chess.release.rag.ReleaseRag $scratch @paths
```

</details>

### RAG in Actions

Pull requests and pushes to either edition run an advisory review of the Git diff. Open **Chess RAG review** to see verified JVM evidence, unmapped paths and checks that need separate evidence. [Workflow and artifacts](../../release-tools/README.md#rag-in-actions)

### LangGraph pilot

LangGraph compares the planned JVM checks with the original test result files. It writes a progress file, called a checkpoint, so the review can continue when more results arrive. Keep that file in an external work directory. [Inputs and commands](../../release-tools/README.md#langgraph-pilot)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From planned checks to a LangGraph verdict
    accDescr: Java supplies the plan and findings. An existing checkpoint is checked on resume. The pilot compares the order, reviews the result files and records the outcome.
    Plan["Plan and results"] -->|supplies| Resume["Verify identity"]
    Prior["Earlier checkpoint"] -->|on resume| Resume
    Resume -->|continues| Order["Compare order"]
    Order -->|then checks| Receipts["Check result files"]
    Receipts -->|records| Result["Save checkpoint"]
```

<details>
<summary><strong>Legend — how to read the review</strong></summary>

- **Starting or resuming.** Resume requires the same source, run and plan. A previously recorded result becomes invalid if its original file is missing or changed.
- **Reading the verdict.** `PENDING` means a planned file is still missing. `RECEIPTS_MATCHED` means the planned JVM result files were verified. The command guide explains the remaining outcomes and exit codes.
- **Publication.** ReleaseGate decides qualification and publication. Android and Web checks supply their own evidence.

</details>

<details>
<summary><strong>References — review and checkpoint</strong></summary>

- [RagEvidenceReview.java](../../release-tools/src/main/java/ro/atf/chess/release/rag/RagEvidenceReview.java)
- [pilot.mjs](../../release-tools/langgraph/pilot.mjs)

</details>


## Separate application and instrumentation revisions

Record the APK producer and the instrumentation commit separately. For an oracle-only correction, compare Git objects for the main code, resources, Core and Gradle configuration before applying newly signed instrumentation to the qualified APK. Keep the instrumentation SHA, test APK hash, focused checks and proof of application identity. Archive the original receipts under the APK producer. Qualify changes to the application against its new source.

## Validate the Web request before push

GitHub Actions reads the two-line [publication request](../../web/publication.request) on `main`. Run the production parser before committing. `WebPublicationRequestTest` covers the actual request and rejects extra rows with LF and CRLF. [Pages workflow](../../.github/workflows/chess-pages.yml)

<details>
<summary><strong>Check the Web publication request</strong></summary>

```powershell
node web/scripts/validate-publication-request.mjs web/publication.request
```

</details>

Publish the qualified static commit and tree digest. If Pages cannot find the upload metadata, wait for the attempt to finish and start a fresh dispatch with those same inputs. Verify the served entry page and runtime assets against the qualified Git blobs. Keep the failed run during the investigation. APK evidence has its own publication gate. [Web publication](../../web/parity.md#publishing-the-link)

- Keep the current release tag and the qualified Web commits reachable in the publication histories. Historical receipts keep their original full source SHA.
- For explicitly requested Actions cleanup after a successful deployment, stage the run inventory and useful logs in a temporary directory outside the checkout. Retain the latest successful completed run, active runs and the active deployment. Archive useful evidence and replace retired-run links in active guides with pinned qualified source links. [Workflow-run deletion](https://docs.github.com/en/rest/actions/workflow-runs#delete-a-workflow-run)
