# Dovezi pentru coeziunea pachetelor

## Domeniu

Primul inventar J0 a identificat patru pachete peste limită. Prima reorganizare a rezolvat pachetele Android și uneltele de release. Schimbarea de față rezolvă pachetele rămase din nucleu și din testele JVM și aplică aceeași regulă J0 fără derogări de migrare.

## Rezultate

| Set de surse | Maxim inițial | Prima reorganizare | Candidat strict |
|---|---:|---:|---:|
| `atf-tests/src/test/java` | 359 | 339 | 8 |
| `chess-core/src/main/java` | 100 | 77 | 8 |
| `android/app/src/main/java` | 32 | 8 | 8 |
| `release-tools/src/main/java` | 21 | 7 | 7 |

## Reexecutare

Rulați `PackageCohesionGovernanceTest` prin Maven cu o cale externă Extent nouă. Testele acoperă al nouălea fișier, declarația într-un director greșit și limitele independente pentru sursele de producție și test.

[Coeziunea pachetelor](../../docs/code-quality.md#coeziunea-pachetelor)
