# Lotul final separat al ancorei

## Pe scurt

[Pilotul sigilat](anchor-pilot-replay.zip) a ales setările ancorei. Lotul final pornește din deschideri separate de pilot și joacă ambele culori. Cele 24 de partide Basic și 52 Stockfish Lite se adaugă celor 16 încercări din pilot, pentru un total de 92 din plafonul de 100.

## Rezultate

Lotul final s-a încheiat pe 2026-12-11. Limita a fost de 400 de semimutări. Stockfish Lite a jucat cu bugetul său de 200.000 de noduri.

| Profil | Ancoră desktop (Elo nominal / noduri cerute) | Victorii / Remize / Înfrângeri / Neterminate | Elo relativ | Interval 95% | Verdictul protocolului |
|---|---|---:|---:|---|---|
| Basic | 1.320 / 256 | 3 / 4 / 16 / 1 | 1.097 | 966–1.241 | Eligibil |
| Stockfish Lite | 3.190 / 250.000 | 21 / 19 / 5 / 7 | 3.319 | 3.176–3.381 | Eligibil |

Estimarea Elo folosește partidele cu rezultat pe tablă. Intervalul grupează deschiderile înrudite și include efectul partidelor neterminate. Protocolul cere cel puțin 75% rezultate pe tablă, un interval finit cu lățime nenulă și cel puțin o partidă decisivă. Arhiva păstrează estimările exacte și ambele scenarii pentru partidele neterminate. Intervalul folosește șapte grupuri de deschidere pentru Basic și opt pentru Lite.

## Dovezi originale

[Arhiva finală](anchor-final-replay.zip) conține planul fixat, 76 de fișiere PGN, registrele de mutări, încercările și estimările Elo. Datele de admitere sigilează fișierele originale din arhiva separată a pilotului. Colectarea a folosit clasele de joc compilate din `2611da062f2d121eaed833e13a2ef243c9727f2d` și a fost pregătită din `5115ba0ccc5fa55ca6e4242834e7303f6880e618`.

Colectarea offline a așteptat până la 120 de secunde pentru confirmarea de pregătire și până la 900 pentru mutarea Lite. Fiecare motor a folosit un singur fir și bugetul de noduri stabilit.

**SHA-256 al arhivei finale** `cc0dab03a28ae90c8fca4c8809deef06898fcf16abda53a33c544c04b12c6822`

## Rejucare

Din rădăcina proiectului, asamblează cele două arhive într-un director temporar de studiu. Observațiile pilotului rămân în arhiva originală, iar verificarea lotului final folosește amprentele lor. Arhiva publicată a trecut toate cele 14 cazuri din `AnchorCalibrationSuite` în fiecare ediție. Suita respinge istoricul modificat, ancorele străine și opririle premature.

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
