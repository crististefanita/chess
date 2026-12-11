# Calibrarea pe perechi pentru Advanced și Hard

## Pe scurt

Pilotul a testat ancore Stockfish 19 la 1.320, 1.500 și 1.700 Elo nominal. Fiecare profil a jucat ambele culori din trei deschideri pentru fiecare setare, în total 36 de partide de pilot. Executabilul fixat a folosit un fir, 16 MiB hash și 6.000 de noduri cerute pe mutare. Pilotul a ales ancora comună de 1.500 pentru ambele profiluri.

## Rezultatele finale

Lotul final s-a încheiat pe 2026-12-11. Fiecare profil a jucat 16 perechi cu culori inversate, din aceleași poziții de start stabilite înainte de pilot. Pozițiile finale formează cinci grupuri după primele două semimutări, toate separate de pilot. Limita a fost de 400 de semimutări, iar estimarea a reeșantionat deschiderile înrudite împreună.

| Profil | Victorii / Remize / Înfrângeri / Neterminate | Elo relativ | Interval 95% | Verdictul protocolului |
|---|---:|---:|---|---|
| Advanced | 7 / 2 / 23 / 0 | 1.309 | 1.253–1.396 | Eligibil |
| Hard | 19 / 2 / 11 / 0 | 1.589 | 1.475–1.666 | Eligibil |

Estimarea finală folosește partidele cu rezultat pe tablă. Intervalul include efectul partidelor neterminate. Arhiva păstrează valorile exacte și ambele limite pentru jocurile neterminate. Măsurarea compară profilurile publicate, cu aceleași setări ale ancorei.

## Dovezi și rejucare

[Arhiva de rejucare](advanced-hard-replay.zip) păstrează toate cele 100 de fișiere PGN, loturile separate, selecția din pilot, registrele de mutări, jurnalele colectării și estimările Elo. Clasele de joc provin din `2611da062f2d121eaed833e13a2ef243c9727f2d`. Colectarea a fost pregătită din `cf4daa4d5ce8c312d4d215fe767fe769692f51cd`.

**SHA-256 al arhivei** `7266e32316b46476d9c852998451d7981b954e6ae4fafc0213f80e647442ec20`

Extrage arhiva într-un director temporar. Compilează `receipts/NativeAnchorStudy.java` cu dependențele testelor Chess Lab și rulează `ro.atf.chess.calibration.anchor.NativeAnchorStudy replay <directorul-measurement>`. Rejucarea reconstruiește loturile și selecția ancorei, verifică ambele culori și istoricul legal, confruntă PGN-ul cu partida finală și recalculează estimările.

Folosește [diagnosticul Native](../../../docs/testing/native-diagnostics.md) pentru pierderi individuale și [protocolul de forță](../../../docs/testing/hard-ab-elo.md) pentru comparația dintre candidați pe perechi.
