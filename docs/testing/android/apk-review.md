# APK Game Review parity and recovery

Android and Web derive grades, accuracy, player comparison, graph points and replay branches from the shared `GameReview` model. Stockfish Lite supplies exact free/played observations at a common completed depth. Native opponent difficulty and its Elo policy remain independent; no Native fallback fills incomplete external analysis.

## Incremental work

The Android background collector and the live and completed match flows share the durable preparation path. A completed archive opens directly. Study-board reviews use on-demand analysis without a durable game ID.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Restore and commit the exact Stockfish review
    accDescr: Restore the compatible prefix, prepare each missing pair at a common depth, and publish progress only after its write.
    Input["Match + provider"] -->|restore| Prefix["Verified prefix"]
    Prefix -->|from first gap| Missing{"Missing ply?"}
    Missing -->|yes| Search["Free + played"]
    Search -->|common depth| Commit["Write pair"]
    Commit -->|durable| Progress["Publish progress"]
    Progress -->|next ply| Missing
    Missing -->|no| Report["Build review"]
    Search -->|no common depth| Stop["Stop preparation"]
    Commit -->|write refused| Stop
```

<details>
<summary><strong>Legend — recovery, durability and completion</strong></summary>

- The work slot binds the stable game ID and expected checkpoint. The journal separately verifies its checksum, initial position, recorded moves and engine provenance. Missing work starts at zero. Corrupt or foreign work is rejected. A valid branch keeps its exact common prefix.
- Each pair keeps CP or mate, WDL, full legal PVs and observed work at the highest common completed depth. After opening the installed engine, a complete journal goes straight to aggregation without a UCI search.
- The collector reports the restored count first. The store must accept each pair before progress advances. It keeps a longer compatible prefix and rejects a replaced game or a snapshot outside its current history. The work journal and the final archive have separate storage.

</details>

<details>
<summary><strong>References — journal, store and observed behavior</strong></summary>

- [StockfishReviewJournal.java](../../../chess-core/src/main/java/ro/atf/chess/StockfishReviewJournal.java) · [StockfishCoaching.java](../../../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java)
- [MatchStore.java](../../../chess-core/src/main/java/ro/atf/chess/MatchStore.java) · [StockfishReviewPersistenceComponentTest.java](../../../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java)

</details>

## Display contract

- Use the shared Back/title header and a square board.
- Keep previous, bulb, next and key-moment navigation stable. The compact explanation icon retains its accessibility label and slot; contextual actions stay at the end.
- Preserve cursor, branch and grade/score semantics. Navigation must not move the board.
- Keep 48 dp action targets, center the rail and wrap into another row in very narrow windows. Font enlargement changes measured captions, not icon target size.
- The report pane scrolls independently so its graph, comparison table and full history remain reachable. This is distinct from allowing the board or controls to scroll out of the review workspace.

## Focused checks

| Layer | What it verifies |
|---|---|
| JVM persistence | The [persistence regression](../../../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java) checks interruptions, missing suffix, aggregation, branching, provider or corruption rejection, write failure, stale workers and the common horizon. |
| Layout and navigation | The [review controls](../../../atf-tests/src/test/java/ro/atf/chess/ReviewControlsLayoutTest.java), session, timeline and graph tests cover window size, enlarged text, touch targets, cursor and model parity. |
| Provider and receipts | The [Stockfish adapter](../../../atf-tests/src/test/java/ro/atf/chess/AndroidStockfishCoachingTest.java) checks routing. The [receipt check](../../../atf-tests/src/test/java/ro/atf/chess/AndroidReviewParityEvidenceTest.java) rejects missing or failing evidence. [Game Review governance](../../../atf-tests/src/test/java/ro/atf/chess/GameReviewGovernanceTest.java) verifies policy and source boundaries. |
| Persistence on the APK | [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java) runs `stockfish-review-collect` and `stockfish-review-resume`. Retain the durable prefix, real restart, missing-only searches, archive round trip and original frame. |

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

Use the same candidate and run identity in the [promotion request](ui-promotion.md#receipt-contract). For the signed 0.18.4 APK, the three Game Review phases passed 30 assertions on API 28, split 23, 5 and 2. The last phase verified the restored review in a new app process. [Original 0.18.4 evidence](../../../release/0.18.4/reports/README.md) · [Published editions](../../../release/README.md#published-release)

## Historical sanity observation

The 2026-11-29 study is retained under `C:\work\sah\.studii\2026-11-29-apk-review-parity`. Its API 28 sanity run passed 23 original assertions with font 1.3. It stopped after two committed comparisons, resumed in a new process at ply 2, searched only plies 3–4, and assembled the complete review without extra searches. Previous/next navigation retained the board rectangle. The captured APK source is `ae8e9c9cb0dd6ba21f487374130ad06a69c3d1fb`.

This is focused sanity evidence. It does not qualify a new signed delivery, both languages in every rotation, physical TalkBack, or exact coaching on every previously incomplete context. Those remain separately selected acceptance in [feedback](../../feedback/stockfish-web.md). Current release links continue to identify their published artifact.

## Signed delivery 0.18.1

Edition [0.18.1](https://github.com/crististefanita/chess/blob/fb51ed59206b7219dcd33cdb15c99f1014380ac8/release/0.18.1/reports/README.md) carries this repair in the signed distribution APK, producer `7c71dc5e13eed97193732806634c0b4adb42686e`. The new API 28 probe checks 23 assertions on the distribution package: two comparisons are committed before force-stop, a new process resumes the prefix and searches only the missing suffix, and final aggregation starts no searches. Navigation and the actual frame remain bound to original UCI journals. The earlier isolated probe retains its original source and scope.

Application source and instrumentation revision are declared separately. Oracle corrections reconcile the published batch with its exact UCI journal, including cache reuse; the newest journal is not necessarily the displayed observation. Compact acceptance covers Stockfish hints in RO/EN and restart. YAML renderer compatibility is an explicit fixture, distinct from the user's Stockfish entry. The full rotation and speech matrix remains in feedback.
