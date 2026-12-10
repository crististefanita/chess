# Starea dovezilor pentru puzzle-uri și Elo

## Pe scurt

| Întrebare | Stare | Dovadă |
|---|---|---|
| Poate Hard forța fiecare mat publicat împotriva oricărei replici legale? | Verificat cu Hard nativ | [Apărările în puzzle-uri de mat](#apărările-în-puzzle-uri-de-mat) |
| Cât parcurge fiecare profil din soluțiile publicate? | Cataloage complete, măsurate și rejucate | [Colecția celor patru profiluri](#colecția-celor-patru-profiluri) · [Rularea Hard nativ](#rularea-hard-nativ) |
| Ce Elo relativ susține liga păstrată? | Două estimări finite și două scoruri la limită | [Colecția celor patru profiluri](#colecția-celor-patru-profiluri) |
| Avem o ancoră recalibrată și o estimare Lite nouă? | Colecții incomplete | [Măsurători deschise](#măsurători-deschise) |

**Prima mutare** trece de pasul inițial. **Traseul complet** urmează apărările publicate până la obiectiv. La **verificarea matului**, testul parcurge fiecare replică legală și rulează din nou Hard după fiecare dintre ele.

## Colecția celor patru profiluri

Colectată pe 2026-12-10 din sursa `b4cc178897972606b5538f9cef5689dbac769dcf`. [Arhiva portabilă](four-profile-replay.zip) conține planurile, 96 de fișiere PGN, registrele de mutări și de puzzle-uri și estimările Elo. Fiecare profil a încercat 1.238 de puzzle-uri și a jucat cu ambele culori în 12 familii de deschidere.

| Profil | Prima mutare | Traseu complet | Victorii / Remize / Înfrângeri / Neterminate | Ancoră | Elo relativ (interval 95%) |
|---|---:|---:|---:|---:|---|
| Basic | 854 | 773 | 0 / 0 / 24 / 0 | 1.500 | Limită inferioară |
| Advanced | 1.115 | 1.066 | 8 / 0 / 13 / 3 | 1.500 | 1.416 (1.220–1.620) |
| Hard | 1.214 | 1.185 | 14 / 1 / 5 / 4 | 1.500 | 1.668 (1.442–1.874) |
| Stockfish Lite (Web) | 1.237 | 1.222 | 24 / 0 / 0 / 0 | 2.600 | Limită superioară |

Planurile prevăd 6.000 de noduri pentru ancoră și 200.000 pentru Lite. Intervalul grupează partidele după familia de deschidere și ține cont de partidele care au atins limita de mutări. La saturație, estimarea rămâne fără o valoare finită la capătul respectiv. Citește fiecare estimare în raport cu ancora și setările ei. Obiectivul de parcurgere completă rămâne deschis pentru 53 de puzzle-uri cu Hard.

**SHA-256 al arhivei** `9a930dad0a47e92dc7daa79a53c0e2e92f7872e4f0985798dddb45dec8d99d91`

Pe 2026-12-10, rejucarea completă a trecut în ambele ediții. În ediția engleză au trecut și 24 de cazuri de componentă pentru progres, stocare, câștig și rejucare. Testul care cere toate traseele complete a semnalat cele 53 de cazuri rămase.

## Rularea Hard nativ

Colectată din sursa `2611da062f2d121eaed833e13a2ef243c9727f2d` pe 2026-12-10. [Arhiva Hard](hard-replay.zip) păstrează planurile, fișierele PGN originale, registrele și rezultatele calculate. Catalogul și familiile de deschidere fixe permit repetarea măsurătorii în aceleași condiții.

La 24 de puzzle-uri, prima mutare nu a fost acceptată. În total, 53 de trasee au rămas incomplete. Fișierul `puzzles/gaps.csv` din arhivă indică prima mutare respinsă pentru fiecare traseu incomplet.

| Capitol | Catalog | Prima mutare | Traseu complet |
|---|---:|---:|---:|
| Mat într-o mutare | 500 | 500 | 500 |
| Mat în două mutări | 300 | 300 | 300 |
| Mat în trei mutări | 200 | 200 | 200 |
| Tactică | 100 | 95 | 87 |
| Antrenament | 114 | 95 | 76 |
| Intermezzo | 24 | 24 | 22 |

Hard a jucat 24 de partide în 12 perechi cu culori inversate împotriva ancorei de 1.500. Cele 15 victorii, 5 înfrângeri și 4 partide neterminate dau un Elo relativ de 1.691 (interval 95% de 1.442–1.917). Măsurarea refolosește familiile de deschidere, iar intervalul este larg.

**SHA-256 al arhivei** `73e05f23178772de95b4eefef46dbcfc0c15725df399735db6b1e6fe7f4662df`

## Apărările în puzzle-uri de mat

`NativeMateDefenseBenchmarkTest` a trecut pe sursa în română `c5ffc4e9105c73183e0a8a42927d8fba1aebd766` pe 2026-12-10. A verificat toate cele 1.000 de puzzle-uri de mat, 2.236 de decizii Hard, 1.236 de ramuri de apărare și 1.500 de linii terminate. [Dosarul pentru apărări](mate-defense.md) păstrează dovada anterioară și sursa ei.

## Măsurători deschise

| Colecție | Rezultat consemnat | Ce lipsește pentru o estimare nouă |
|---|---|---|
| Recalibrarea ancorei pentru patru profiluri | Pilotul are 15 rezultate din 16 partide începute și un timeout la `readyok`. Lotul final a rămas neînceput. | Încheierea pilotului cu transport funcțional și verificarea separată a lotului final. |
| Forța Stockfish Lite | Pilotul și proba de rezervă au 12 rezultate. Lotul final are 16 rezultate din 40 de partide planificate. | Încheierea tuturor perechilor din lotul final și verificarea lor înainte de estimarea Elo. |

Dosarele pentru [ancoră](four-profile.md) și [Lite](lite-opponent.md) păstrează estimările anterioare, în condițiile fiecărui protocol.

## Rejucarea colecției

Dezarhivează colecția într-un director temporar. Folosește rădăcina lui pentru `chess.fourProfiles` în [suita de calibrare](../../../docs/testing/engine/calibration/four-profile-calibration.md#reluare-și-dovezi). Rejucarea verifică istoricul legal, mutările înregistrate, estimările și verdictele la puzzle-uri. [Ghidul de verificare a problemelor](../../../docs/testing/engine/puzzles/verification.md) acoperă progresul, recompensele și rejucarea în aplicație.
