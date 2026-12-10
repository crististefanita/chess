# Web games and navigation

## Overview

Follow the Web flow from the home menu to an AI or local game, its controls, checkpoint and reopen behavior. [Web verification index](README.md) · [Game behavior](../docs/board/README.md#game-against-the-computer)

## Main menu and pieces

- **Play in browser** opens the Chess Lab menu in APK order even when games are saved. **Saved games** appears for active matches. Explicit `#ai`, `#openings` and `#review` URLs open the requested screen. [Importing and reopening a review](game-review.md#game-review)
- **Name** and **Settings** end the menu. `PlayerProfile` validates the name. English is the default and a blank name displays **You** or **Tu**. Profile and language are separate from the match checkpoint, which survives editing and reopening.
- `ChessPieceArtwork` supplies the shared outlines from the worker in the APK's 48 × 48 space. `ChessWebShellTest` checks order, EN/RO text against Android, storage, history, URLs and SVG reuse. MCP sanity checks all six piece types before the first move. [Feature matrix](parity.md#contracts-and-checks) · [Test strategy](../docs/testing/README.md#game-and-history)

## AI match

**New game vs computer** offers White, Black or Random and Native Basic, Advanced, Hard or **Stockfish Lite**. Random color resolves once. The saved checkpoint uses version 7 when it needs to preserve the Lite choice. Older checkpoints reopen with Native.

`MatchOpponentName` picks a name from the shared roster distinct from other active AI opponents and independent of level. The checkpoint retains that name in lists, across reload and on continuation. Older games keep their established level-based names.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: From a saved AI turn to a committed reply
    accDescr: The page schedules one calculation for the current snapshot, applies only the expected revision and publishes the reply after saving.
    participant Page as Match page
    participant Calc as Reply worker
    participant Game as Java match worker
    participant Slot as Local ledger
    Note over Page,Slot: The last played move is already saved
    Page->>Page: Schedule one reply after 650 ms
    Page->>Calc: Compute from the waiting checkpoint
    alt Turn cancelled or snapshot changed
        Note over Page,Calc: Abort obsolete work and leave the current board intact
    else Snapshot still current
        Calc-->>Page: Return the candidate move
        Page->>Game: Apply with the expected revision
        alt Move applied
            Game-->>Page: Return the updated checkpoint
            Page->>Slot: Commit the new ledger
            alt Ledger write succeeds
                Slot-->>Page: Confirm before adopting the reply
            else Write fails or another tab changed the ledger
                Note over Page,Slot: Keep the durable state and report the failure or conflict
            end
        else Revision or move rejected
            Page->>Slot: Restore the last durable state
        end
    end
```

<details>
<summary><strong>Legend — scheduling, cancellation and commit</strong></summary>

- The timer deduplicates by match snapshot. Only the current AI turn with automation enabled can schedule work. History, a blocked screen and another tab's changed data prevent scheduling.
- Clearing **Let AI play its moves** cancels a pending timer or running worker. Re-enabling it on the current AI turn schedules one reply. The match worker checks the revision and legality again before applying a move.
- Reloads restore the durable checkpoint. If it is the AI's turn, one fresh reply can be scheduled. After a saved reply, the human is next unless the game ended. A computation or commit failure on the current turn exposes retry.

</details>

<details>
<summary><strong>References — timer, worker and verification</strong></summary>

- [Web controller](src/main/web/game-review.mjs) · [Reply timer](src/main/web/match-bot-timer.mjs) · [Web worker](src/main/web/engine-worker.mjs)
- [Opponent policy](stockfish.md#opponent-turn) · [Orientation verification](../docs/testing/README.md#board-orientation-in-a-game)

</details>

- **Captures.** `MatchCaptures` follows the selected ply and orientation, groups pieces and shows the material lead as **+N**. Its icon uses the shared silhouette, APK fill and outline at 82% of caption size. The board keeps detailed pieces.
- **Seats.** The profile name and opponent with **AI + level** sit beside captures on compact screens and above them on wide screens. Rows stay mounted even when empty, aligned to the board when the rail is visible. Long names remain complete in the accessible label and title.
- **Orientation.** **Flip board** shows the same position from the opposite side, including in history. An active slot retains that orientation on reopening.

Browser probes use the compiled `$site`, the `$edge` executable and a fresh `$evidence` directory outside the site for each run. For public probes with a dedicated flag, append the README URL as the last Node argument. [Test strategy](../docs/testing/README.md)

The driver verifies served files under `/chess/` and reloads on the Native Hard turn. TeaVM and JVM calculate the reply from the same saved checkpoint, including the opponent name and opening choice. After changing name and language, the match checkpoint is identical. Extent embeds captures. For the public destination, use `-Dchess.web.bot.public=true`. [Android check](../docs/testing/README.md#game-and-history)

<details>
<summary><strong>Reload probe and Extent</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ai $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebBotPublication' "-Dchess.web.bundle=$site" "-Dchess.web.bot.receipt=$receipt"
```

</details>

## AI reply control

The checkbox is inactive in history. At the current position, clearing it lets the player move both colors. Match type, automation and manual AI-side intervention are separate fields. A legal move played for the AI makes the match ineligible for Elo. Toggling and resuming preserve that marker and the match identity. Older libraries retain their saved classification. [Shared JVM and TeaVM checks](../docs/testing/README.md#controlling-ai-replies)

## Analysis in an AI match

Analysis starts unchecked and persists in the slot. The bar follows board orientation, White's score appears above history and the bulb sits by the arrows.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Keep match analysis bound to the displayed position
    accDescr: Reuse the current session on a flip. Start a new worker for a different match, checkpoint or ply and admit only the correlated result.
    View["Displayed match"] -->|analysis off| Stop["Close analysis"]
    View -->|same position| Keep["Keep session"]
    View -->|new position| Start["Replace worker"]
    Start -->|open request| Reply{"Response current?"}
    Reply -->|obsolete| Drop["Ignore reply"]
    Reply -->|matches| Show["Score and hint"]
    Reply -->|invalid| Unavailable["Analysis unavailable"]
```

<details>
<summary><strong>Legend — session identity, cancellation and replay</strong></summary>

- **Keep or replace.** A session belongs to the match ID, analysis checkpoint and displayed ply. Flipping the same position updates presentation and keeps the session. A new source or disabling analysis terminates the old worker. Reload creates a new page session and an empty in-memory broker cache.
- **Accept the current reply.** Ignore replies from a replaced worker or a different pending request. A wrong revision or ply on the pending request marks analysis unavailable. The [Stockfish broker](stockfish.md#request-and-validation) can reuse an exact engine result even when a new UI session opens.
- **Replay.** The bulb clears selection and shows a recommendation. At the current position, tapping its legal destination can play it when no piece is selected. The replay preserves the source board size, fixed header and navigation, and a separate explanation scroll area. Closing returns to the history position. Reopening the slot returns to the latest move with the hint hidden.

</details>

<details>
<summary><strong>References — session, worker and verification</strong></summary>

- [Inline session controller](src/main/web/match-inline-analysis.mjs) · [Engine worker](src/main/web/engine-worker.mjs) · [Session tests](tests/navigation/home-menu.test.mjs)
- [Component and UI checks](../docs/testing/README.md#analysis-in-the-ai-game)

</details>

**📊 Game review** appears with the result at the final position. The menu also offers review during play when analysis is enabled and there are moves. [Per-move calculation and reopening](game-review.md#resuming-an-archived-match-review)

## AI match options

- The menu uses the APK's `MatchControls`. It opens beside the trigger, can open upward and scrolls internally. Escape or outside dismissal closes it and restores focus according to the command. History keeps navigation actions.
- An accepted draw or confirmed resignation saves the same ID in the archive. A rejected draw leaves the current position.
- **Analysis board** uses `AnalysisEntry` at the displayed ply and retains orientation. You can play both sides and inspect opening theory. **Back** restores selection and focus. The contextual visit has its own bookmark, and reloading the URL opens standalone study. [Shared JVM and Web cases](../docs/testing/README.md#analysis-board-from-a-game)

## Saved and finished matches

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Save the move and restore the checkpoint
    accDescr: The local ledger holds separate active and finished entries. On reopen, the worker restores the position from the checkpoint.
    Store["Ledger"] -->|active| Active["Saved games"]
    Store -->|finished| Archive["Results"]
    Active -->|loads| Restore["Checkpoint"]
    Archive -->|opens| History["History"]
```

<details>
<summary><strong>Legend — ledger and reopen</strong></summary>

- The browser writes one versioned local record. On first run it migrates local and AI games from the older format together.
- Both lists use `MatchStore` with up to ten entries each, newest first. A row shows the date, plies, profile and, for AI, the named opponent and level. The result uses the player's perspective.
- Reopening an active slot restores legal moves, side to move, orientation and saved options from its checkpoint. Switching match or history position invalidates commands from the previous revision.

</details>

<details>
<summary><strong>References — storage and presentation</strong></summary>

- [Shared storage](../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java) · [APK–Web matrix](parity.md#contracts-and-checks)
- [Component and publication checks](../docs/testing/README.md#saved-games-archive-and-continuation)

</details>

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Continue play from a selected ply
    accDescr: Confirmation keeps the move prefix and writes the current slot or a separate slot when the source is archived.
    Ply["Ply"] -->|confirm| Route["Source"]
    Route -->|active| Same["Same slot"]
    Route -->|archived| New["New slot"]
```

<details>
<summary><strong>Legend — game continuation</strong></summary>

- **Continue from here** keeps the prefix through the selected position. An active game rewrites its slot. From the archive board, continuation needs a free or reusable slot and preserves the source. When all slots are active, the board stays at the selected position.
- An AI match can continue with automatic or manual replies. Continuation from an archive copies the displayed orientation to the new slot and preserves the archive's saved orientation.

</details>

<details>
<summary><strong>References — recovery and continuation</strong></summary>

- [Slot projection](../atf-tests/src/test/java/ro/atf/chess/match/presentation/MatchListsProjectionTest.java) · [Continuing from a saved review](game-review.md#continuing-from-game-review)

</details>

`ChessWebLedgerPublication` publishes the receipt for both lists. For the public destination, use `-Dchess.web.ledger.public=true`.

<details>
<summary><strong>Local ledger probe</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ledger $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebLedgerPublication' "-Dchess.web.bundle=$site" "-Dchess.web.ledger.receipt=$receipt"
```

</details>

`ChessWebMatchListPresentationTest` covers AI levels in EN and RO. `ChessWebMatchListPlaywrightE2e` migrates one local and one AI game, checks both lists, finishes the local game and checks its archive, reload and Analysis board geometry. Extent includes images, clicks, assertions, the commit, Chromium version and bundle fingerprint. Use the full `$sourceCommit` and a fresh `$extent` path.

<details>
<summary><strong>Playwright list probe</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebMatchListPlaywrightE2e' "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$edge" "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.web.playwright.extent=$extent"
```

</details>

## Local match and fresh analysis

**Local game** accepts moves from both sides and offers a promotion choice. The worker checks each move and the page saves the checkpoint before displaying it. Reload restores history and the turn from that checkpoint.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Run fresh analysis for the confirmed local match
    accDescr: An independent worker analyzes the confirmed checkpoint and reports progress per ply. Cancel stops the worker. A result is accepted only for the current match and checkpoint.
    Match["Confirmed checkpoint"] -->|analyze game| Job["Analysis worker"]
    Job -->|each ply| Progress["Progress"]
    Job -->|completed| Current{"Same checkpoint?"}
    Job -->|cancel| Stop["Terminate worker"]
    Stop -->|resume play| Match
    Current -->|yes| Report["Positional report"]
    Current -->|stale| Drop["Discard result"]
```

<details>
<summary><strong>Legend — match, worker and result</strong></summary>

- **Analyze game** sends the confirmed checkpoint to a separate Stockfish Lite worker. Progress counts analyzed plies in that checkpoint.
- **Cancel analysis** terminates the worker and leaves the saved match ready to play. The page accepts messages only from the current job. On completion it checks the current match and route, then confirms that the returned checkpoint matches the request.
- The local report is positional, without an Elo estimate. The browser probe cancels a first calculation, reloads at ply three, computes an unfinished report, then plays `d8h4` and requests a fresh report for the checkmate.

</details>

<details>
<summary><strong>References — analysis lifecycle and browser test</strong></summary>

- [Game controller and worker lifecycle](src/main/web/game-review.mjs) · [Active-match browser test](tests/publication/browser-game-review.mjs)
- [Feature matrix](parity.md#contracts-and-checks) · [Analysis policy](../docs/board/game-review.md#evaluating-a-ply)

</details>

The `--active` probe checks resume, fresh review and captures bound to the build. Extent also compares each analyzed ply with a fresh Stockfish reference. [Exact comparison](verification.md#stockfish-review-comparison-in-extent). [Shared and native checks](../docs/testing/README.md#resuming-game-review-on-android-and-the-web)

<details>
<summary><strong>Active match analysis probe</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --active $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebGamePublication' "-Dchess.web.bundle=$site" "-Dchess.web.game.receipt=$receipt"
```

</details>
