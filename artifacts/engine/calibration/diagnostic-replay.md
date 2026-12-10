# Rejucarea diagnostică a partidelor și puzzle-urilor de mat

## Domeniu

Lotul din 2026-12-10 folosește observații noi produse la revizia `b4cc178897972606b5538f9cef5689dbac769dcf`. Păstrează planurile originale, registrele și PGN-urile a 14 partide și 23 de observații din 16 încercări de puzzle. Rezultatele istorice rămân separat în [indexul de dovezi](README.md).

- **Partide.** Profilurile Native folosesc primele două poziții de start din plan, cu ambele culori. Stockfish Lite joacă ambele culori din prima poziție. Selecția urmează ordinea din plan.
- **Puzzle-uri.** Fiecare profil a încercat primul și ultimul exercițiu din capitolele de mat într-o mutare și în două mutări. Păstrăm înregistrările originale și poziția exactă a fiecărui rezultat.
- **Identitate.** Planurile păstrează producătorul, rularea și ancora. Arhiva de test are SHA-256 `7d938338a2416c4e17261f62cdeefc54653cc1ec623ec5a3a735eadce0fc41dd`.

## Observații

| Profil | Victorii / remize / înfrângeri / neterminate | Prima mutare | Traseu complet |
|---|---:|---:|---:|
| Basic | 0 / 0 / 4 / 0 | 3 / 4 | 3 / 4 |
| Advanced | 1 / 0 / 3 / 0 | 4 / 4 | 4 / 4 |
| Hard | 2 / 0 / 1 / 1 | 4 / 4 | 4 / 4 |
| Stockfish Lite | 2 / 0 / 0 / 0 | 4 / 4 | 4 / 4 |

Partida Hard neterminată rămâne în afara scorului pentru partidele încheiate. La Basic, toate rezultatele de aici sunt înfrângeri. Cu o singură familie de deschideri, Lite are date insuficiente pentru un interval pe familii. Testul verifică acest refuz. Estimările Native rămân diagnostice pentru două familii și ancora lor.

## Rejucare

[Observațiile originale](../../../atf-tests/src/test/resources/calibration/diagnostic-replay.zip) · [Testul de componentă ATF](../../../atf-tests/src/test/java/ro/atf/chess/calibration/CalibrationSampleTest.java)

Rulați dintr-un checkout de lucru. Scrieți Extent într-o locație externă nouă.

```powershell
mvn -B -ntp -pl atf-tests -am '-Dtest=CalibrationSampleTest' `
  '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.extent=$report" test
```

Aceeași componentă rulează în CI. Colecțiile complete pentru cele patru profiluri, ancora separată și liga Lite au suite proprii de rejucare.

## Rapoarte originale

[Extent, UCI și probele motorului](diagnostic-verification.zip) · SHA-256 `333b405a9fe7cb44c92821060d47a6ffce855a6d74c6a73049c7227d43fc182b`

| Verificare | Rezultat |
|---|---|
| Rejucarea ATF a lotului diagnostic | Două teste trecute, cu raport Extent |
| Stockfish desktop prin UCI | Proba de indiciu și Game Review a trecut |
| Motorul Lite WASM | Probele din poziția după 1.e4 și cea de mat au trecut |
| Pachetul Web | Buildul a trecut. Integrarea extinsă a atins limita de timp pe VM în timpul colectării. |

Aceste rapoarte aparțin lotului scurt și probelor indicate. Colecțiile complete se produc separat.
