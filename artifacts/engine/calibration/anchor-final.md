# Separate anchor final

## Overview

The [sealed pilot](anchor-pilot-replay.zip) chose the anchor settings. The final roster uses a separate set of openings from the pilot and plays both colors. It counts 24 Basic games and 52 Stockfish Lite games alongside the 16 earlier pilot attempts, for 92 of the 100 allowed games.

## Results

The final cohort finished on 2026-12-11. The cap was 400 plies. Stockfish Lite used its 200,000-node playing policy.

| Profile | Desktop anchor (nominal Elo / requested nodes) | Wins / Draws / Losses / Unfinished | Relative Elo | 95% interval | Protocol verdict |
|---|---|---:|---:|---|---|
| Basic | 1,320 / 256 | 3 / 4 / 16 / 1 | 1,097 | 966–1,241 | Eligible |
| Stockfish Lite | 3,190 / 250,000 | 21 / 19 / 5 / 7 | 3,319 | 3,176–3,381 | Eligible |

The Elo point comes from games with a board result. The interval groups related opening starts and includes the sensitivity to unfinished games. The protocol requires at least 75% resolved games, a finite interval with width, and a decisive result. The archive retains the exact estimates and both unfinished-game scenarios. The interval uses seven opening groups for Basic and eight for Lite.

## Original evidence

The [final archive](anchor-final-replay.zip) contains the frozen plan, 76 PGNs, move ledgers, attempts and ratings. Its pilot admission seals the original files from the separately published pilot archive. Collection used compiled playing source `2611da062f2d121eaed833e13a2ef243c9727f2d` and was prepared from `5115ba0ccc5fa55ca6e4242834e7303f6880e618`.

The offline collector allowed 120 seconds for readiness and 900 seconds for the Lite move. Each engine used one thread and retained its original node budget.

**Final archive SHA-256** `cc0dab03a28ae90c8fca4c8809deef06898fcf16abda53a33c544c04b12c6822`

## Replay

From the repository root, restore both archives into one temporary study. The arrangement keeps the pilot observations in their original archive and makes their checksums available to the final verifier. The published archive passed all 14 cases in `AnchorCalibrationSuite` in each edition. The suite also rejects altered histories, foreign anchors and premature operational stops.

```powershell
$records = Join-Path $PWD 'artifacts/engine/calibration'
$work = Join-Path $env:TEMP ('chess-anchor-' + [guid]::NewGuid())
Expand-Archive (Join-Path $records 'anchor-final-replay.zip') $work
$pilot = Join-Path $work 'pilot-source'
Expand-Archive (Join-Path $records 'anchor-pilot-replay.zip') $pilot
Copy-Item (Join-Path $pilot 'anchor-refresh/*') (Join-Path $work 'pilot-admission') -Recurse
$anchorEvidence = Join-Path $work 'measurement'
mvn -o -B -ntp -pl atf-tests -am test '-Dtest=AnchorCalibrationSuite' `
  '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.anchorRefresh=$anchorEvidence" `
  "-Dchess.extent=$work/anchor-replay.html"
```
