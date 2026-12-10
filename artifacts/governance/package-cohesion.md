# Package cohesion evidence

## Scope

The first J0 inventory identified four over-budget packages. The first reorganization resolved Android and release tooling. This change resolves the remaining core and JVM test packages and runs the same J0 rule without migration exceptions.

## Results

| Source set | Original maximum | First reorganization | Strict candidate |
|---|---:|---:|---:|
| `atf-tests/src/test/java` | 359 | 339 | 8 |
| `chess-core/src/main/java` | 100 | 77 | 8 |
| `android/app/src/main/java` | 32 | 8 | 8 |
| `release-tools/src/main/java` | 21 | 7 | 7 |

## Replay

Run `PackageCohesionGovernanceTest` through Maven with a fresh external Extent path. The fixtures cover the ninth file, a declaration in the wrong directory and independent budgets for production and test sources.

[Package cohesion](../../docs/code-quality.md#package-cohesion)
