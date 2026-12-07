# Chess testing guide

Choose the observation level in the [testing strategy](../docs/testing/ATF_TestingStrategy.md). Use this guide to select a runner and find its evidence.

## Test matrix

| Area | Start with | Evidence |
| --- | --- | --- |
| Chess rules, puzzles, openings and review | Run JVM components through `ChessComponentSuite`. Use the [executable test matrix](test-matrix.md) for a single method. | Surefire results and Extent for the component suite. |
| Browser controller and packaged worker | Start with the Node.js navigation selections. Use `ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` when the packaged worker changes. [Web tests](../web/README.md) | Node diagnostics or the parity check from the packaged worker. |
| Android adapter and native interaction | Start with `AndroidStockfishCoachingTest` for the adapter. Use [Android sanity](../docs/testing/android/sanity.md) for installed-app behavior. | Gradle test result or original native receipt and capture. |
| Browser Stockfish, rendering and reload | Use the Playwright selection against a served bundle. [Stockfish Web verification](../web/stockfish.md#verification) | Browser observation and its own Extent report. |
| Documentation, policies and evidence intake | Run `ChessGovernanceSuite`. Use [change review](../docs/testing/ATF_TestingStrategy.md#test-changes-against-a-git-baseline) for a specific Git baseline. | Extent verdicts with the evaluated comparisons and negative cases. |

## Run the offline suite

Use a fresh external copy with JDK 21, Maven and Node.js. Set the private Maven repository arguments and a fresh path for each report. [Build setup](../release-tools/README.md#build-and-commands)

~~~powershell
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
~~~

Read the actual versus expected values in Extent alongside the native result. Platform runners and benchmark probes require their documented inputs. [Testing index](../docs/testing/README.md) · [Published evidence](../release/README.md)
