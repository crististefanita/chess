# APK Game Review parity and recovery

Android and Web derive grades, accuracy, player comparison, graph points and replay branches from the shared `GameReview` model. Stockfish Lite supplies exact free/played observations at a common completed depth. Native opponent difficulty and its Elo policy remain independent; no Native fallback fills incomplete external analysis.

## Incremental work

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Save["Saved game"] -->|validates| Pair{"Missing pairs?"}
    Pair -->|yes| Search["Compare roots"]
    Search -->|commits| Journal["Exact pair"]
    Journal -->|reports| Progress["Progress"]
    Progress -->|next move| Pair
    Pair -->|no| Archive["Archive review"]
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

| Layer | Entry point | Evidence |
|---|---|---|
| Components | Review persistence | Interrupted prefix, process-independent restore, missing suffix, final aggregation, branch, provider/corruption rejection, write failure, stale worker and common horizon |
| Components | `ReviewControlsLayoutTest` and existing Game Review layout/session/timeline/graph tests | Narrow/wide windows, measured enlarged text, touch targets, cursor and model parity |
| Components | `AndroidStockfishCoachingTest` · `AndroidReviewParityEvidenceTest` | External-engine routing and rejection of missing or failing native evidence. |
| Governance | `GameReviewGovernanceTest` | Review policy and production source boundaries. |
| Native sanity | `BoardSanity`, phases `stockfish-review-collect` then `stockfish-review-resume` | Packaged Lite, durable prefix, actual process restart, only missing searches, archive round trip and original rendered frame |

The persistence checks run through `StockfishReviewPersistenceComponentTest`.

The native phases use a fresh run ID and an isolated preference file in the `.sanity` app. Reserve the shared emulator first. Run collection, force-stop that app, then run resume with the same ID. Preserve original JSON, instrumentation logs, APK identity and screenshot. Restore font/settings and release the lease in `finally`; never clear or uninstall the main application to force success.

`AndroidReviewParityPublication` imports those original inputs into ATF Extent. It rejects missing/failed native assertions, substituted files, a reused process, changed history and review scores without their original UCI lines. The report embeds the native assertions, manifest, full receipts/UCI and screenshot; the original files remain external for replay and integrity checks.

## Android Game Review qualification

1. For a development probe, build the `sanity` variant and run `scripts/run-android-sanity.ps1 -GameReviewOnly`. For the signed distribution package, use `-Distribution -GameReviewOnly -SourceCommit <sha> -QualificationRunId <id>`. If the diff also affects the base flows, use `-IncludeGameReview` and take the review receipt from the `game-review` subdirectory.
2. Use the existing archived-game fixture and sample only the required moves. Check the full-screen layout, fixed board, both evaluations and depth in **Why?**, restoration of the move and visible history on Back, cancellation, process restart, and a separate continuation with the archive intact.
3. Publish `android-game-review.html` from `game-review.txt` with `-Dtest=AndroidSanityPublication#publishGameReviewSanity` and `-Dchess.android.receipt=$receipt`. Keep the native phases and captures together. Extent checks the common run ID, distinct PIDs at restart, APK and device identity, and capture fingerprints.

Use the same candidate and run identity in the [promotion request](ui-promotion.md#receipt-contract). Find the published counts and receipt identities in the [edition catalog](../../../release/README.md#published-release).

## Historical sanity observation

The 2026-11-29 study is retained under `C:\work\sah\.studii\2026-11-29-apk-review-parity`. Its API 28 sanity run passed 23 original assertions with font 1.3. It stopped after two committed comparisons, resumed in a new process at ply 2, searched only plies 3–4, and assembled the complete review without extra searches. Previous/next navigation retained the board rectangle. The captured APK source is `ae8e9c9cb0dd6ba21f487374130ad06a69c3d1fb`.

This is focused sanity evidence. It does not qualify a new signed delivery, both languages in every rotation, physical TalkBack, or exact coaching on every previously incomplete context. Those remain separately selected acceptance in [feedback](../../feedback/stockfish-web.md). Current release links continue to identify their published artifact.

## Signed delivery 0.18.1

Edition [0.18.1](https://github.com/crististefanita/chess/blob/fb51ed59206b7219dcd33cdb15c99f1014380ac8/release/0.18.1/reports/README.md) carries this repair in the signed distribution APK, producer `7c71dc5e13eed97193732806634c0b4adb42686e`. The new API 28 probe checks 23 assertions on the distribution package: two comparisons are committed before force-stop, a new process resumes the prefix and searches only the missing suffix, and final aggregation starts no searches. Navigation and the actual frame remain bound to original UCI journals. The earlier isolated probe retains its original source and scope.

Application source and instrumentation revision are declared separately. Oracle corrections reconcile the published batch with its exact UCI journal, including cache reuse; the newest journal is not necessarily the displayed observation. Compact acceptance covers Stockfish hints in RO/EN and restart. YAML renderer compatibility is an explicit fixture, distinct from the user's Stockfish entry. The full rotation and speech matrix remains in feedback.
