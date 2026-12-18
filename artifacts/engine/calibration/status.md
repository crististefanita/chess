# Starea dovezilor pentru puzzle-uri și Elo

## Pe scurt

| Întrebare | Stare | Dovadă |
|---|---|---|
| Câte exerciții rezolvă Hard nativ în Antrenament? | 114 din 114 | [Catalogul parcurs complet](training-060-continuation.md) · [Calibrarea anterioară și Elo pe perechi](hard-training-conversion.md) |
| Câte exerciții rezolvă candidatul Hard nativ în Tactică și Intermezzo? | 100 din 100 la Tactică și 24 din 24 la Intermezzo | [Rejucarea celor trei capitole și Elo pe perechi](hard-material-chapters.md) |
| Poate Hard câștiga partida după captura damei în `tactic-097`? | Mat contra Stockfish Lite la 250.000 și 500.000 de noduri per replică | [Rejucarea conversiei native](hard-material-chapters.md#conversia-nativă-după-captura-damei) |
| Poate Hard forța fiecare mat publicat împotriva oricărei replici legale? | Verificat cu Hard nativ | [Apărările în puzzle-uri de mat](#apărările-în-puzzle-uri-de-mat) |
| Cât parcurge fiecare profil din soluțiile publicate? | Cataloage complete, măsurate și rejucate | [Colecția celor patru profiluri](#colecția-celor-patru-profiluri) · [Rularea Hard nativ](#rularea-hard-nativ) |
| Ce Elo relativ susține liga păstrată? | Două estimări finite și două scoruri la limită | [Colecția celor patru profiluri](#colecția-celor-patru-profiluri) |
| Ce măsurători avem pentru ancoră? | Loturile Basic/Lite și Advanced/Hard au pilot și final documentate separat. | [Basic și Lite](#pilotul-ancorei-și-lotul-final-lite) · [Advanced și Hard](advanced-hard-anchor.md) |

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

## Pilotul ancorei și lotul final Lite

| Colecție | Rezultat consemnat | Dovadă |
|---|---|---|
| Pilotul ancorei pentru patru profiluri | Toate cele 16 partide planificate au fost rejucate. Pilotul a ales 256 de noduri pentru Basic și 250.000 pentru Lite. | [Arhiva pilotului](anchor-pilot-replay.zip) |
| Lotul final al ancorei pentru Basic și Lite | Au fost rejucate 76 de partide cu setările din pilot. | [Lotul final al ancorei](anchor-final.md) |
| Lotul final Stockfish Lite | Au fost rejucate 40 de partide finale și 12 partide din pilot și proba de rezervă. | [Arhiva lotului final Lite](lite-final-replay.zip) |

Pe 2026-12-10, partida întreruptă din pilotul ancorei a continuat de la semimutarea 77 și s-a încheiat prin remiză prin repetare la semimutarea 133. În jurnalul inițial, după `isready` lipsește răspunsul `readyok`. În lotul final Lite, motorul a confirmat că era pregătit și a ajuns la 110.471 de noduri înainte să expire așteptarea pentru `bestmove`. Ambele poziții au produs mutări legale la reluarea din istoricul salvat. Colectarea offline a așteptat până la 120 de secunde pentru confirmarea de pregătire și până la 900 pentru căutarea mutării, cu aceleași bugete de noduri.

Arhiva pilotului păstrează ambele culori, prefixul exact al partidei reluate, timeout-ul original și selecția recalculată. La fiecare setare aleasă, trei din patru partide s-au încheiat, cu un scor de 50% în partidele încheiate. Lotul final separat folosește selecția sigilată și își păstrează estimarea în propriul dosar.

**SHA-256 al arhivei pilotului** `608e31a4da6a268ccd745cdb35944a5d8c259dad4eaef5dd85199682c65c9871`

Lotul final Lite separat s-a încheiat pe 2026-12-11. Cele 20 de perechi cu culori inversate au dat 7 victorii, 11 remize, 6 înfrângeri și 16 partide care au atins limita de 240 de semimutări. Planul folosește un Stockfish desktop cu UCI_Elo nominal 3190 și 4.000.000 de noduri cerute, iar Lite are 200.000. Cele 24 de partide cu rezultat pe tablă dau un Elo relativ de **3204**, cu un interval descriptiv de 95% de **3027–3411**, pe 3 grupuri de deschidere.

Arhiva conține cele 16 rezultate finale inițiale, cele 24 de rezultate rămase, pilotul și proba de rezervă, precum și jurnalul timeout-ului Lite. Cele patru partide începute fără rezultat au continuat din istoricul salvat sau din deschiderea planificată, dacă registrul era gol. După repornirile VM-ului, partidele au continuat de la ultima mutare salvată. Am verificat octeții inițiali și rezultatele înainte de rejucarea finală. Politica include cele 46 de încercări anterioare declarate. Registrele lor brute nu au fost disponibile pentru rejucare.

**SHA-256 al arhivei finale Lite** `45ef5e0a5c5d753fe3cfb1f499009ab082ae310ffbe6fb7892ed9c2fe6173954`

Arhivele pilotului și lotului Lite păstrează codul și rezultatele verificării în `receipts/`.

## Rejucarea colecției

Dezarhivează colecția într-un director temporar. Folosește rădăcina lui pentru `chess.fourProfiles` în [suita de calibrare](../../../docs/testing/engine/calibration/four-profile-calibration.md#reluare-și-dovezi). Rejucarea verifică istoricul legal, mutările înregistrate, estimările și verdictele la puzzle-uri. [Ghidul de verificare a problemelor](../../../docs/testing/engine/puzzles/verification.md) acoperă progresul, recompensele și rejucarea în aplicație.
