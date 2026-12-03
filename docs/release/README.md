# Release and RAG

## Overview

This guide ties the commit, signed APK, Android probe, and verified download together.
The [release catalog](../../release/README.md) identifies the available version and its evidence.

Qualification and publication enforce compact UI evidence from the reviewed Git diff. Pass the schema-1 promotion request with the clean producer checkout, distinct ancestor and identified preflight receipts. RAG stays advisory; a diff without UI owners needs no supplemental UI probes. [Required scopes, raw receipts and CLI commands](../testing/ui-promotion.md)


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Source["Pinned source"] -->|builds| APK["Identified APK"]
    Source -->|selects checks| Tests["Required probes"]
    Tests -->|records| Evidence["Receipts and Extent"]
    APK -->|binds identity| Gate["ReleaseGate"]
    Evidence -->|reconciles| Gate
    Gate -->|admits publication| Publish["Release and<br/>download"]
```

<details>
<summary>Legend — candidate identity, qualification and publication</summary>

- The gate reconciles the candidate and required evidence; a successful build or existing report alone does not qualify a release.
- RAG selects affected checks and documentation, while the immutable EN/RO pair gate checks the reviewed editions.
- The procedure below owns signing, installation exceptions, access verification and the exact publication sequence.

</details>

## Qualification and Publication

Check the available version in the README from `origin/main`. If the local branch contains parallel work, start the candidate from `origin/main` in TMP and transfer only the files reviewed for the release.

1. Investigate the changes from the latest tag and run `ReleaseRag` with the modified paths. Open the cited documents and record the risks, affected suites, and acceptance criteria.
2. Select the version from the 0.x series. A fix increments the patch, and a new feature or contract change increments the minor version. Align `versionName`, `versionCode`, the Maven version, and the APK name. In `release/index.json`, `currentVersion` is the current release, and `versions` contains the current release followed by one previous release for comparison. The candidate remains separate until publication. [Release catalog](../../release/README.md)
3. Update the notes and affected guides on both branches. Move confirmed rules from feedback into the owning guide. In `main` use **Game** and **Published Release**. In `main_RO` use **Jocul** and **Ediția publicată**. Place the APK and browser links under the play heading in that order. Place the GitHub notes below the architecture. [Bilingual documentation](#bilingual-documentation) · [Web publication](../../web/parity.md#publishing-the-link)
4. Create the candidate commit in a clean Git worktree in TMP. Declare the SHA of the review baseline, a distinct ancestor of the candidate. Run DocumentationGovernanceTest, ReleaseGovernanceTest, ExtentGovernanceTest, TestChangeReview, and ReleaseGate preflight before signing. Keep the reports and Git review receipt. Enable the AI probes when the diff affects the engine or corpus. [JVM suites](../testing/README.md#jvm-suites) · [Test changes](../testing/README.md#test-changes-against-a-git-baseline)
5. Load the identity by dot-sourcing `release-tools/scripts/Initialize-J7Signing.ps1`; an existing encrypted project record is detected automatically. For a new key after a published release, use `-StartNewIdentity` explicitly. The script rejects implicit rotation and protects the key with ACL and DPAPI. Build the APK and Android tests with Gradle, then verify the signature, `versionCode`, and compatibility through `release-tools/scripts/verify-signing-continuity.ps1`. Run the flow that covers the change on the emulator and keep the installed APK hash and Extent report. If the signing identity changed and the emulator still has the old release, preserve the installation containing valuable data. A sanity APK with a different `applicationId` supplies supplementary evidence and cannot qualify the distribution binary.
6. Run `ChessComponentSuite` and Game Review sanity under the same qualification ID. Pass the APK, commit, raw receipt directories, and Extent reports through `ReleaseGate qualification`. Check the expandable comparisons and captures for their steps in Extent. For a change to Opening theory or **Why?**, add the compact probe at a 1.3× font scale in RO and EN for the same APK and commit. [Shared replay](../testing/README.md#shared-replay-on-a-compact-screen) [Extent audit criteria](../testing/README.md#extent-reporting)
7. After signing and qualification, push the candidate tag without rewriting history and publish the GitHub asset. Keep `currentVersion`, the comparison list, and the main README on the latest verified release until the new asset exists. Then promote the catalog and README on both branches. GitHub retains only the current release and its version tag after complete download verification. The catalog's preceding comparison is offline historical evidence, not a second active GitHub release. Before retiring temporary Web refs, retain the qualified static commit in both primary histories. Preserve the active Pages deployment; remove only completed obsolete deployments after verifying the served bytes. Record retired identities under the external study directory.
8. Read the README from `main` on GitHub and download the APK from the displayed URL. Use `ReleaseGate publication` to verify the tag, channel, HTTP status, byte count, SHA-256, and CRC. Save the evidence, push the reports commit, and repeat the download from the final version of the README.
9. Synchronize the current published edition into the developer checkout and pass `ReleaseGate local-delivery` before reporting completion. [Local published release](#local-published-release)

- Keep the public and authenticated download receipts separately. The GitHub metadata must identify the qualified producer under `targetCommit`; the public receipt records the actual HTTP status, complete bytes, digest and CRC from the canonical README asset route. A successful authenticated download alone does not complete publication governance.

- After publishing a draft, read the release again by tag and identify the asset by ID. GitHub may return an interim route with the “untagged” segment in the upload response. Use only the canonical route from the published release metadata in the README and verify the complete download.

- Send the notes from the UTF-8 file. For REST, send the UTF-8 bytes of the JSON and reread the published release body by tag. Compare the text with the source and check that the evidence link opens the release folder.

- Keep generated Extent HTML byte for byte, including in the Git index, so that the qualification hashes remain valid. Apply the formatting check to manually edited files.

- In the checkout, current-release governance recalculates HTML fingerprints for strict qualification and checks Android receipts against the source, APK, and total assertion count. Report and receipt paths must stay within the release folder.

## Release module

The [release-tools module](../../release-tools/README.md) owns the Java gates, delivery adapters and protected signing record. Build its JAR before invoking CLI commands; `atf-tests` consumes that artifact through Maven. ATF integration tests remain in their audited suites. The game build and qualified APK identity remain unchanged.

## Local published release

Publication also delivers the current edition to the developer checkout's `release/` directory. A successful remote download alone does not complete this local handoff. The working source may contain parallel experiments and must remain untouched.

- Pin the publication commit from the live branch, separately from the APK's qualified producer. Read the catalog and original report bytes from that immutable Git tree.
- Keep **only the current edition** in this local projection, including the complete signed APK, Extent, receipts and edition README. The tracked publication catalog can retain its previous comparison edition; this local projection has its own `PUBLISHED_RELEASE_CHECKOUT` index.
- Run [the synchronizer](../../release-tools/scripts/sync-published-release.ps1) from the verified publication worktree. It checks qualification, tag identity, README route, both download receipts, APK size, digest and ZIP CRC before replacing anything.
- Stage outside both checkouts under `C:\work\sah`. Preserve a prior local directory there for recovery, check for concurrent changes, then replace only the destination `release/`. Repeating an identical sync returns `UNCHANGED`.
- Finish with `ReleaseGate local-delivery`. Missing, changed or extra files fail the gate. `local-sync.yaml` identifies the publication commit, qualified producer and exact inventory; it does not qualify experimental working source. The generated APK and this local receipt stay outside Git.

```powershell
git fetch origin
$publication = git rev-parse origin/main_RO
$destination = Join-Path $developmentCheckout 'release'
$work = 'C:\work\sah\.studii\release-sync'
./release-tools/scripts/sync-published-release.ps1 -PublicationCommit $publication -Destination $destination `
  -WorkRoot $work -Apk $verifiedApk -Classpath $releaseClasspath
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate local-delivery . $publication $destination $verifiedApk
```

The workspace must already exist. The classpath resolver reads the selected Governance Kit and Core pins and includes the runtime libraries copied by Maven. `PublishedReleaseArchiveTest` runs offline, with auditable negative cases for a stale README, retagged producer, truncated APK, changed Extent, missing download evidence and unsafe destinations. This adopts Whist's verified local-delivery boundary without coupling the two games' release schemas or qualifying the source checkout by association.

## Bilingual Documentation

Use `main` for English and `main_RO` for Romanian. Prepare both updates in
detached worktrees in TMP. The default branch owns publication, and version
metadata, the APK link and evidence identify the same release in both branches.

Write all authored Markdown prose in English on `main` and Romanian on
`main_RO`, including headings, summaries, tables, link labels, diagram labels
and legends. Preserve the same meaning, facts, procedure and coverage in both
versions. Code identifiers, commands, SAN and quoted interface labels retain
their required spelling. Generated HTML, JSON and raw execution receipts keep
their original bytes and observed interface language; translate the README
that explains the evidence, rather than rewriting a qualified artifact.

1. Start from the live `origin/main` and `origin/main_RO`. Make the Romanian
   wording precise and translate the same change into English. Keep document
   paths, section hierarchy, command meaning, values and evidence aligned.
2. Review the wording and actual UI labels in both languages. Use standard SAN
   in English chess examples. Record any localization that intentionally differs
   in display while keeping the same move or behavior.
3. Run `DocumentationGovernanceTest` in each candidate worktree and the pair
   gate against the two committed candidate SHAs. Check J0's rules for
   orientation, concise visible prose, diagram labels and adjacent legends.
4. Push both tested commits together with an ordinary atomic fast-forward.
   When the edition changes, verify the complete APK from the English README
   on `main` and confirm the Romanian route points at the same release.

Allocate one [private Maven repository](../../release-tools/README.md#build-and-commands) per candidate worktree before running sequential commands. Each checkout can read the same warm cache without reinstalling its ATF files into another JVM’s repository.

```powershell
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate documentation-pair . $enCommit $roCommit
git push --atomic origin "${enCommit}:refs/heads/main" "${roCommit}:refs/heads/main_RO"
```

The pair gate verifies the tracked Markdown inventory, ordered structure,
corresponding links and heading destinations, and byte-identical published
evidence. It also compares every shared non-Markdown file by Git object and
mode; only the six explicit language-specific governance and RAG files differ.
Missing or changed shared source fails the gate. [Pair contract](../../release-tools/src/main/java/ro/atf/chess/release/DocumentationPair.java)

Review every prose block and visible diagram label for its language
and translated meaning; a passing structural gate alone does not establish
language completeness or translation fidelity. [Testing strategy](../testing/README.md#choosing-the-test-level)

GitHub Actions deploys the qualified Web asset from an immutable Git commit
when the two-line [publication request](../../web/publication.request) changes on
`main`. The [Pages workflow](../../.github/workflows/chess-pages.yml) validates
the request and the static tree digest; manual dispatch remains available.
If Pages cannot find freshly uploaded artifact metadata, start a fresh manual
dispatch with the same site commit and tree digest. Do not rerun failed jobs
within the same workflow run: a second upload can create two `github-pages`
artifacts and make deployment ambiguous. Confirm the served index and runtime
assets against the qualified Git blobs.
Permanent branches are limited to `main` and `main_RO`. Keep only the current
release tag. Qualified Web commits remain reachable through both primary
histories, without extra deployment tags. Keep the active Pages deployment and
leave pending/in-progress deployments untouched during cleanup. Historical
comparison receipts keep their original bytes and full source SHA; use that SHA
instead of a retired tag. [Web publication](../../web/parity.md#publishing-the-link)

After successful Web publication, explicitly requested Actions cleanup may retain only the latest successful completed run. Save the retired-run inventory and any needed diagnostic logs under `C:\work\sah` before deletion. Leave active executions and the current Pages deployment untouched; APK and Extent evidence keep their own retention. In active guides, replace retired-run links with pinned qualified source links; original release receipts retain their bytes. [Workflow-run deletion](https://docs.github.com/en/rest/actions/workflow-runs#delete-a-workflow-run)

## Strict Exception for Installing the Exact APK

- `ReleaseGate qualification` compares Surefire cases with Extent assertion tables and the three Android receipts, metadata and PNGs.
- Qualification requires one run ID, the exact source and distribution APK hash. Missing results, another run or another APK stop the gate.

The exception requires explicit publication authorization, a confirmed signing change, and old emulator data to preserve.

<details>
<summary>Required evidence and signing steps</summary>

If the signature changed, the only available emulator has the old installation and data that must be kept, and the user explicitly requested publication through the README, the release can only be published with status `PUBLISHED_WITH_INSTALL_EXCEPTION`. The release folder must contain `publication-exception.json`, a verifiable build receipt, the supplementary sanity report and receipt, signing transition, Extent with a verified hash, public and authenticated download receipts, and GitHub release metadata. The exception applies only to the exact installation. Its reason, distribution APK commit and hash, different sanity APK hash, supplementary assertion count, and `CLEAN_INSTALL_REQUIRED` are validated separately. The release omits `qualification.json` and makes no claim that the exact APK was installed. The tests, signature, asset integrity, and full-download requirements still apply. Once a clean emulator is available, run strict qualification and replace the exception with complete evidence.

Dot-source the script in the build session to load `J7_SIGNING_STORE` and `J7_SIGNING_PASSWORD`. DPAPI decrypts the password locally, and the password stays hidden. For an upgrade, the certificate must match exactly. A different signature explicitly requires `CLEAN_INSTALL` mode. Android cannot update the installed version, and old app data does not migrate. Gradle builds the signed pair with `-Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest`. The runner with `-Distribution -SourceCommit <sha>` requires an emulator without the game package and compares the installed bytes with the qualified APK before instrumentation.

</details>

## Signing Identity and Clean Installation

- Identify the current release certificate in the [catalog](../../release/README.md).
  Strict qualification keeps it in the qualification receipt, and a release
  published with an exception keeps it in the build receipt. If the current
  key is missing, recover it or explicitly choose a clean installation with a
  new identity. Android cannot migrate local saves across different signatures.

- `Initialize-J7Signing.ps1` rejects partial records and stores the key,
  certificate, and DPAPI-protected password in `infrastructure/signing` under
  `-DataRoot`, outside the source and TMP. For deliberate rotation, use
  `-StartNewIdentity`. The `signing-continuity` gate rejects a mismatch in
  `UPGRADE` mode. Only `CLEAN_INSTALL` records it as an incompatibility.
  [Negative tests](../../atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java)
  verify the gate.

  Chess also keeps the explicitly requested encrypted project record in
  [`.atf-signing`](../../release-tools/.atf-signing/README.md). An existing directory is loaded
  automatically; `-ProjectIdentity -StartNewIdentity` provisions a missing one
  only after explicit approval of the signing transition. Paths in its manifest
  are relative. The PKCS12 password stays DPAPI-protected for the original
  Windows account; logs and plaintext passwords are excluded from Git.
  A different Windows account requires separate recovery, not silent rotation.
  Both records retain the certificate comparison and `CLEAN_INSTALL` requirement.

- `ReleaseGovernanceTest#committedProjectCertificateMatchesPublishedIdentityAndRejectsTampering` checks the public certificate in `.atf-signing` against its manifest and the current published signer during preflight. It rejects changed certificate bytes or a stale manifest. The encrypted key and DPAPI credential remain in the protected project record; the build still verifies the actual APK signature separately.

- Without an explicit baseline, `verify-signing-continuity.ps1` looks for
  certificate evidence in the current release folder. When recovering a missing
  key, initialization also reads the catalog and stops rotation if current-release
  evidence is missing.

In the TMP copy, before signing:

Run the tests from the candidate Git copy. Choose fresh TMP paths for the
governance and review reports. Preflight checks the baseline and current
commit against the TestChangeReview receipt and requires passing documentation,
release, and Extent controls.


```powershell
$preflightCommit = git rev-parse HEAD
$preflightRun = [guid]::NewGuid().ToString('N')
$identity = @("-Dchess.preflight.commit=$preflightCommit", "-Dchess.preflight.runId=$preflightRun")
mvn @mavenRepo test "-Dtest=ChessGovernanceSuite" "-Dchess.extent=$governanceExtent" @identity
mvn @mavenRepo test "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent" @identity
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate preflight atf-tests/target/surefire-reports . $reviewBase $preflightRun
```

Preflight requires the expected source commit and a declared execution ID in all three governance receipts and the Git review receipt. XML headers do not establish execution: nonempty, unique testcases must match the suite and count, with no failure/error/skipped descendants. Missing, duplicate or foreign identity fails admission. The CLI requires the run ID; old header-only inputs are not new-run evidence. Historical archive readers remain unchanged. The preflight source is the tested Git candidate, not an APK producer from another explicitly identified stage.

- Run the suites from the same TMP checkout and choose fresh report paths.
- Save the fresh component Surefire directory before the Android publisher writes other XML files there.
- Build the Web bundle from the candidate commit in TMP and pass it through both `chess.study.bundle` and `chess.web.bundle`. If either is absent, worker or list probes are skipped and strict qualification rejects the suite. [Web build](../../web/README.md#build-and-verification)

```powershell
$runId = [guid]::NewGuid().ToString('N')
$commit = git rev-parse HEAD
$site = ./web/Build-ChessWeb.ps1 -WorkRoot (Join-Path $env:TEMP "chess-web-qualification-$runId")
mvn @mavenRepo -pl atf-tests -am test "-Dtest=ChessComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" `
  "-Dchess.study.bundle=$site" "-Dchess.web.bundle=$site" `
  "-Dchess.extent=$componentExtent" "-Dchess.qualification.commit=$commit" "-Dchess.qualification.runId=$runId"
  # Move the suite's Surefire receipts to $componentReceipts before Android publication.
  # Run signed sanity with -SourceCommit $commit -QualificationRunId $runId.
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate qualification `
  $version $commit $apk $promotionRequest
```

Build `$promotionRequest` from the [UI promotion contract](../testing/ui-promotion.md). It identifies the receipts, Extent files and subjects for this qualification.

`$nativeRun` is the directory containing `game-review.txt`, `execution.json`,
and the `why` and `why-restore` subdirectories. Archive the HTML files and
receipt fingerprints in the release directory. Keep raw XML and the captures
already embedded in reports in TMP.

<details>
<summary>Puzzle board and danger marker</summary>

For changes to the board or danger marker in Puzzles, run
`-Distribution -PuzzleDangerOnly -SourceCommit <sha>` on the signed APK.
For layout changes, also run `-Distribution -PuzzleMateReplayOnly -SourceCommit <sha>`
on 720 × 1280 at 320 dpi and native 1080 × 1920, both at a 1.3× font scale.
Publish Extent from both receipts and compare the commit and APK hash.
[Puzzle probes](../testing/README.md#puzzle-progress)

</details>

<details>
<summary>Puzzle header, scoring and controls</summary>

For changes to the Puzzles header, scoring, or shared controls, run
`-Distribution -PuzzleUxOnly -SourceCommit <sha>` with `-PuzzleLanguage ro` on
the compact profile and `-PuzzleLanguage en` on the physical profile, both at a
1.3× font scale. Publish `puzzle-ux.txt` with
`AndroidSanityPublication#publishPuzzleUxSanity` and keep the result and the
fingerprints for all six captures on each profile.
[Six-chapter contract](../testing/README.md#puzzle-progress)

</details>

<details>
<summary>Openings</summary>

For changes to Openings, add `-IncludeOpenings` to signed sanity. The runner executes the probe on the same APK after checking game resumption. Publish Extent from the `openings/openings.txt` receipt and use the same commit and APK hash to qualify both reports. [Openings probe](../testing/README.md#openings)

</details>

<details>
<summary>Compact AI game geometry</summary>

For geometry changes in the AI game, run `-Distribution -AnalysisOnly -CompactMatchAnalysisOnly -SourceCommit <sha>` on the same signed APK. Publish Extent from `analysis-compact-prepare-ro/analysis-compact-prepare-ro.txt`. Verify a common ID for preparation and resumption in RO and EN, and keep the report, aggregate receipt, and six capture fingerprints under `additionalAndroidChecks.analysis-compact` in the qualification. [Geometry and the compact probe](../testing/README.md#game-and-history)

</details>

<details>
<summary>Game Review</summary>

For a change limited to Game Review, use `-Distribution -GameReviewOnly -SourceCommit <sha> -QualificationRunId <id>`. Publish Extent from `game-review.txt`. If the diff also affects the base flows, run them with `-IncludeGameReview`. The review receipt is then in the `game-review` subdirectory. [Resumption and review probe](../testing/README.md#game-and-history)

</details>

<details>
<summary>Analysis board and Elo references</summary>

For changes to the Analysis board, use `-ManualAnalysisOnly` during development and `-IncludeManualAnalysis` for signed sanity. Publish Extent from `manual-analysis/manual-analysis.txt` and verify APK identity through `manual-analysis/execution.json`. For changes to the Elo references, keep the three report and TSV replay pairs and verify the calculation with `GameReviewGovernanceTest`. [Analysis board](../testing/README.md#analysis-board) · [Anchor protocol](../board/ai-quality.md#external-anchor-results)

</details>

<details>
<summary>Shared hints</summary>

For shared hints, run `-Distribution -AnalysisOnly -IncludeManualAnalysis -SourceCommit <sha>`. Publish both Extent reports while the raw directories retain the structure produced by the runner. The three phases share one ID, and the publishers compare the source, APK, and instrumentation fingerprints. Keep these reports as evidence for the affected flows alongside Game Review qualification. [Game and history](../testing/README.md#game-and-history)

</details>

<details>
<summary>Archived hint evidence</summary>

The hint archive contains the two HTML files and `hint-analysis-execution.json`.
In `qualification.json`, record the final receipt SHA-256 under
`hintAnalysisExecutionSha256`. Governance rereads the three phases, compares the
run and APK identity with the Extent tables, and recalculates fingerprints for
the HTML and embedded PNG files. Releases 0.13.5 and 0.13.6 use the existing
receipt. Releases without this flow retain their format.

</details>

<details>
<summary>Saved and finished game menus</summary>

For changes to game lists, run the signed probe for both menus. The runner keeps the same installation and resets test data between phases. Qualify both Extent reports separately against the common APK identity. Persistence checks run in `MatchStoreTest`.

</details>

```powershell
./scripts/run-android-sanity.ps1 -Adb <adb> -Serial <serial> -LeaseFile <lease-file> `
  -Distribution -MatchMenusOnly -SourceCommit <sha>
```

If the release also changes the board or hints, run the analysis flow with `-AnalysisOnly -IncludeManualAnalysis -IncludeMatchSlots -IncludeMatchArchive`.

- `ReleaseGate` exposes Java qualification and publication checks. For a private release, read the README on `main` with an authenticated account, reconcile the link with the tagged asset's `browser_download_url`, and download through the authenticated API. Record the route, status, commit, hash, and CRC result in the release directory. The README link remains the browser route for signed-in users. [GitHub release assets API](https://docs.github.com/en/rest/releases/assets#get-a-release-asset)

- To audit a historical publication, use the verifier from the release's qualified commit and the README identified in the publication receipt. New releases use the current **Game** section format.

- After publication, run verification with the existing GitHub authentication in Git Credential Manager. The output directory is fresh and stays in TMP.

```powershell
./release-tools/scripts/verify-authenticated-download.ps1 -Repository crististefanita/chess `
  -Version <version> -CandidateCommit <sha> -QualifiedApk <qualified-apk> `
  -PromotionRequest <schema-1-promotion-yaml> `
  -OutputDirectory <new-external-study-directory>
```

## Advisory Context

The `ReleaseRag` CLI emits UTF-8 on both output streams, including failing-command diagnostics. Decode saved output as UTF-8; PowerShell 7.4+ native redirection preserves these bytes. Earlier shell pipelines require an explicit UTF-8 reader. CLI encoding does not rewrite historical evidence or qualify a candidate. [Process contract](../../release-tools/README.md#build-and-commands)

For new citations, RAG calculates SHA-256 over UTF-8 text after converting CRLF
line endings to LF. The anchor and fingerprint come from the same document read.
Historical citations retain the fingerprints published with their releases.

After compilation, call `ReleaseRag` from the TMP copy with the source root and affected paths:

```powershell
$paths = @(git -C $checkout diff --name-only $previousSource $candidateCommit)
. "$scratch/release-tools/scripts/ReleaseWorkspace.ps1"
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Join-Path $scratch release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseRag $scratch @paths
```

- Pass the paths from the Git checkout to the command in TMP. RAG reports each as `COVERED` or `NEEDS_REVIEW`, including mixed lists.
- Each citation identifies its document, anchor, line, hash and check. **Qualification and Publication** citations also print the steps in order.
- Keep the output in the release directory. Run qualification and publication checks separately.

## Separate application and instrumentation revisions

Freeze the APK producer and identify the instrumentation revision separately. An oracle-only correction may use newly signed instrumentation on the unchanged qualified APK after comparing Git objects for main code, resources, Core and Gradle configuration. Retain the instrumentation SHA, test APK hash, focused checks and application identity proof. Receipts identify the APK source; never rewrite original results or present a `.sanity` probe as distribution installation. Application changes require qualification of the new source.

## Validate the Web request before push

Run the production parser against the actual two-line publication request before committing. An extra blank row is rejected; keep that failure visible and correct the request rather than weakening its parser. `WebPublicationRequestTest` executes the same Node parser on the current file and negative LF/CRLF fixtures.

`node web/scripts/validate-publication-request.mjs web/publication.request`

A provider deployment failure does not invalidate the separately verified APK. Keep the qualified static commit and manifest unchanged, retain the failed run during diagnosis, and use a fresh workflow from the current main identity after the earlier attempt finishes. Verify served bytes before closing Web publication; a recovered run alone does not identify the original cause.
