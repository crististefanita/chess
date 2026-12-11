# Frontiera Hard în Antrenament

## Cele 53 de ratări

Am reluat istoricul legal al celor 53 de trasee incomplete, dintre care 38 din Antrenament. La H17 și H19, Stockfish a preferat mutarea publicată cu cel puțin 50‰ în 36 din cele 38 de cazuri de Antrenament și 6 din celelalte 15. Am folosit 12 cazuri din Antrenament pentru dezvoltare și am păstrat 26 pentru transfer.

## Ce s-a schimbat

În training-032, linia Hard de la H5 se termina cu dama capturând o piesă. Singura replică legală era ca regele să ia dama. Am încercat întâi recapturile damei la frontieră, apoi doar această replică forțată. Al treilea candidat pornește recăutarea numai dacă situația apare la capătul liniei pe care motorul ar alege-o. Recăutarea are propriul cache, plătește nodurile din bugetul inițial și păstrează decizia obișnuită la întrerupere.

| Variantă | Antrenament | Catalog complet | Trasee recâștigate / pierdute |
|---|---:|---:|---:|
| Hard de referință | 76 / 114 | 1.185 / 1.238 | — |
| Recaptură extinsă | 72 / 114 | 1.180 / 1.238 | 2 / 7 |
| Singura replică a regelui | 75 / 114 | 1.184 / 1.238 | 0 / 1 |
| Recăutare pe linia aleasă | 76 / 114 | 1.185 / 1.238 | 0 / 0 |

Stockfish a confirmat 6 din 7 regresii noi ale variantei extinse și 1 din 1 pentru regula restrânsă. Recăutarea pe linia aleasă are 0 trasee recâștigate în lotul de transfer, 14 controale identice din 14 și toate cele 1.000 de puzzle-uri de mat rezolvate împotriva apărărilor legale.

În training-032, recăutarea a recuperat mutarea a doua, iar traseul s-a oprit la a treia. Pe istoricul legal, h3g4 are un scor așteptat cu 500‰ peste e4c3 la ambele adâncimi Stockfish. Arhiva păstrează ambele linii forțate.

## Forța pe perechi

| Variantă față de Hard de referință | Perechi | Victorii / Remize / Înfrângeri / La plafon | ΔElo | Interval 95% |
|---|---:|---:|---:|---|
| Recaptură extinsă | 24 | 18 / 2 / 27 / 1 | −67 | −163 … +14 |
| Recăutare pe linia aleasă | 16 | 14 / 4 / 14 / 0 | 0 | 0 … 0 |

În duelul recăutării, 16 perechi din 16 au avut același istoric în cele două partide. În acest lot simetric, estimarea și intervalul bootstrap sunt zero.

Proba cu singura replică a regelui a obținut 1.522 Elo relativ (1.432–1.620 la 95%) în 16 perechi cu Stockfish 19 la 1.500 Elo nominal și 6.000 de noduri. Cele 32 de partide au dat 15 victorii, 4 remize, 13 înfrângeri și 0 la plafon. Variantele rămân experimente. Pragurile cer un câștig în afara eșantionului de dezvoltare, protejarea catalogului și un interval Elo cu limită inferioară pozitivă. [Protocolul pe perechi](../../../docs/testing/hard-ab-elo.md)

## Dovezi și rejucare

Arhiva păstrează registrele puzzle-urilor, cele 112 PGN-uri, schimburile UCI și patch-urile. Rejucarea reconstruiește numărătorile și estimările Elo din partidele legale. Clasele de verificare sunt în folderul receipts. [Arhiva rejucabilă](hard-training-frontier-replay.zip)

**SHA-256** 749bfd5583792c7a508d12bf3fe7b1fab5b9d2ca035e69ba78d3fa0ac4ac506c
