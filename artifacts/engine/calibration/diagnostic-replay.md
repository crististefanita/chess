# Diagnostic replay of games and mate puzzles

## Scope

The 2026-12-10 sample uses new observations produced at `b4cc178897972606b5538f9cef5689dbac769dcf`. It retains the original plans, 14 game ledgers and PGNs, and 23 observations from 16 puzzle attempts. The original historical results remain separate in the [evidence index](README.md).

- **Games.** Native profiles use the first two opening starts in the frozen plan with both colors. Stockfish Lite uses the first start with both colors. The selection follows the plan order.
- **Puzzles.** Each profile attempted the first and last catalog entries in the mate-in-one and mate-in-two chapters. The fixtures retain the original rows and the exact positions behind each result.
- **Identity.** The plans carry the producer, run and anchor identities. The fixture ZIP has SHA-256 `7d938338a2416c4e17261f62cdeefc54653cc1ec623ec5a3a735eadce0fc41dd`.

## Observations

| Profile | Wins / draws / losses / unfinished | First move | Full route |
|---|---:|---:|---:|
| Basic | 0 / 0 / 4 / 0 | 3 / 4 | 3 / 4 |
| Advanced | 1 / 0 / 3 / 0 | 4 / 4 | 4 / 4 |
| Hard | 2 / 0 / 1 / 1 | 4 / 4 | 4 / 4 |
| Stockfish Lite | 2 / 0 / 0 / 0 | 4 / 4 | 4 / 4 |

The unfinished Hard game remains outside the resolved-game score. Basic's observed results are saturated. With one opening family, Lite has insufficient data for a family interval. The test verifies this refusal. The Native estimates are diagnostic for two families and their configured anchor.

## Replay

[Original observations](../../../atf-tests/src/test/resources/calibration/diagnostic-replay.zip) · [ATF component test](../../../atf-tests/src/test/java/ro/atf/chess/calibration/CalibrationSampleTest.java)

Run from a working checkout. Write Extent to a fresh external path.

```powershell
mvn -B -ntp -pl atf-tests -am '-Dtest=CalibrationSampleTest' `
  '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.extent=$report" test
```

The same component runs in CI. Full four-profile, separate-anchor and Lite league collections have their own replay suites.

## Original reports

[Extent, UCI and engine probes](diagnostic-verification.zip) · SHA-256 `333b405a9fe7cb44c92821060d47a6ffce855a6d74c6a73049c7227d43fc182b`

| Check | Result |
|---|---|
| Diagnostic ATF replay | Two tests passed, with an Extent report |
| Stockfish desktop through UCI | Hint and Game Review probe passed |
| Lite WASM engine | The position after 1.e4 and the mating position passed |
| Web bundle | Build passed. The extended integration probe reached its VM time limit during collection. |

These reports belong to the short sample and its stated probes. Full collections are produced separately.
