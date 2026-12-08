# APK Game Review parity and recovery

Android and Web derive grades, accuracy, player comparison, graph points and replay branches from the shared `GameReview` model. Stockfish Lite supplies exact free/played observations at a common completed depth. Native opponent difficulty and its Elo policy remain independent; no Native fallback fills incomplete external analysis.

## Incremental work

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Resume an exact Stockfish review
    accDescr: The collector resumes at the first missing pair, commits each complete pair and builds the archive from restored observations.
    Save["Game"] -->|resume| Pair{"Missing?"}
    Pair -->|commit| Journal["Pair"]
    Journal -->|next ply| Pair
    Pair -->|done| Archive["Archive"]
```

<details>
<summary><strong>Legend — evidence before progress and grades</strong></summary>

- Identity includes the game, exact history and installed engine provenance.
- Only complete common-depth pairs cross the persistence boundary.
- A failed write stops the path before progress or completion.
- Aggregation uses restored observations; it does not initiate another search.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [StockfishReviewJournal.java](../../../chess-core/src/main/java/ro/atf/chess/StockfishReviewJournal.java)
- [StockfishReviewPersistenceComponentTest.java](../../../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java)

</details>

`StockfishReviewJournal` preserves CP/mate, WDL, complete legal PVs and actual reported work. Its checksum detects corruption; engine build/source/options and exact initial position/history determine reuse. Branching retains only the common prefix. Rejected data is recollected, not classified. A failed transaction stops progress and completion. Stable IDs reject obsolete workers; an older collector cannot overwrite a longer compatible prefix. Native work and completed archives have separate namespaces/codecs.

The Android background collector, live-match review and completed-game review use the same durable preparation path. A restored complete journal still verifies the installed engine identity but issues no UCI searches. A completed archive opens directly. Study-board reviews remain on demand and do not acquire a game ID.

## Display contract

- Use the shared Back/title header and a square board.
- Keep previous, bulb, next and key-moment navigation stable. The compact explanation icon retains its accessibility label and slot; contextual actions stay at the end.
- Preserve cursor, branch and grade/score semantics. Navigation must not move the board.
- Keep 48 dp action targets, center the rail and wrap into another row in very narrow windows. Font enlargement changes measured captions, not icon target size.
- The report pane scrolls independently so its graph, comparison table and full history remain reachable. This is distinct from allowing the board or controls to scroll out of the review workspace.

## Focused checks

- **Persistence.** `StockfishReviewPersistenceComponentTest` checks interrupted work, missing suffix, final aggregation, branch, provider and corruption rejection, write failure, stale workers and the common horizon.
- **Layout and navigation.** `ReviewControlsLayoutTest` and the Game Review session, timeline and graph tests cover window size, enlarged text, touch targets, cursor and model parity.
- **Provider and receipts.** `AndroidStockfishCoachingTest` checks external-engine routing. `AndroidReviewParityEvidenceTest` rejects missing or failing native evidence. `GameReviewGovernanceTest` checks the policy and production boundaries.
- **Installed persistence probe.** `BoardSanity` collects `stockfish-review-collect` and `stockfish-review-resume`. Keep the durable prefix, real process restart, missing-only searches, archive round trip and original rendered frame.

The `stockfish-review-*` phases use a fresh run ID and an isolated preference file in the `.sanity` app. Reserve the shared emulator, run collection, force-stop that app and run resume with the same ID. Preserve the original JSON, instrumentation logs, APK identity and screenshot. Restore font and settings and release the lease in `finally`. Keep this persistence probe separate from the signed qualification below.

`AndroidReviewParityPublication` imports those original inputs into ATF Extent. It rejects missing/failed native assertions, substituted files, a reused process, changed history and review scores without their original UCI lines. The report embeds the native assertions, manifest, full receipts/UCI and screenshot; the original files remain external for replay and integrity checks.

## Android Game Review qualification

For development, build the `sanity` variant and run `scripts/run-android-sanity.ps1 -GameReviewOnly`. On a reserved clean device, qualify the signed package with `-Distribution -GameReviewOnly -SourceCommit <sha> -QualificationRunId <id>`. If the diff also affects base flows, use `-IncludeGameReview` and take the review receipt from `game-review/`.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Three phases of Android Game Review
    accDescr: The runner resets its test fixture after the base review, then force-stops the Why phase and restores it in a different process.
    Base["Review · 23"] -->|reset| Why["Why? · 5"]
    Why -->|stop app| Restore["Restore · 2"]
```

<details>
<summary><strong>Legend — what survives the process restart</strong></summary>

- `game-review` checks the review workspace, controls and archive round trip.
- `game-review-why` checks both scores and depth when needed, restores the history viewport on Back, exercises both replay branches and saves the open played line.
- `game-review-why-restore` reopens that line in a new PID. Confirming creates a separate continuation and preserves the archive.

</details>

<details>
<summary><strong>References — runner, instrumentation and release gate</strong></summary>

- [Sanity launcher](../../../scripts/run-android-sanity.ps1)
- [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java)
- [NativeQualification](../../../release-tools/src/main/java/ro/atf/chess/release/NativeQualification.java)

</details>

Publish `android-game-review.html` from `game-review.txt` with `-Dtest=AndroidSanityPublication#publishGameReviewSanity` and `-Dchess.android.receipt=$receipt`. Keep all three raw receipts, execution metadata and captures together. The publisher checks their run ID, the PID change between Why and restore, APK and device identity, and capture fingerprints.

Use the same candidate and run identity in the [promotion request](ui-promotion.md#receipt-contract). The [0.18.3 reports](../../../release/0.18.3/reports/README.md) record all 30 assertions on API 28. Find newer published evidence in the [edition catalog](../../../release/README.md#published-release).

## Historical sanity observation

The 2026-11-29 study is retained under `C:\work\sah\.studii\2026-11-29-apk-review-parity`. Its API 28 sanity run passed 23 original assertions with font 1.3. It stopped after two committed comparisons, resumed in a new process at ply 2, searched only plies 3–4, and assembled the complete review without extra searches. Previous/next navigation retained the board rectangle. The captured APK source is `ae8e9c9cb0dd6ba21f487374130ad06a69c3d1fb`.

This is focused sanity evidence. It does not qualify a new signed delivery, both languages in every rotation, physical TalkBack, or exact coaching on every previously incomplete context. Those remain separately selected acceptance in [feedback](../../feedback/stockfish-web.md). Current release links continue to identify their published artifact.

## Signed delivery 0.18.1

Edition [0.18.1](https://github.com/crististefanita/chess/blob/fb51ed59206b7219dcd33cdb15c99f1014380ac8/release/0.18.1/reports/README.md) carries this repair in the signed distribution APK, producer `7c71dc5e13eed97193732806634c0b4adb42686e`. The new API 28 probe checks 23 assertions on the distribution package: two comparisons are committed before force-stop, a new process resumes the prefix and searches only the missing suffix, and final aggregation starts no searches. Navigation and the actual frame remain bound to original UCI journals. The earlier isolated probe retains its original source and scope.

Application source and instrumentation revision are declared separately. Oracle corrections reconcile the published batch with its exact UCI journal, including cache reuse; the newest journal is not necessarily the displayed observation. Compact acceptance covers Stockfish hints in RO/EN and restart. YAML renderer compatibility is an explicit fixture, distinct from the user's Stockfish entry. The full rotation and speech matrix remains in feedback.
