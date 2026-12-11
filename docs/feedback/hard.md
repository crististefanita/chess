# Hard · priorități deschise

Selectorul live este `LEGACY`. Citiți [contractul runtime-ului și al candidaților](../board/hard-candidates.md), apoi [pașii ordonați](../testing/engine/search/hard-progress.md) și [protocolul A/B](../testing/hard-ab-elo.md). Creșterea demonstrată a forței de joc are prioritate față de șlefuirea scorului unui puzzle deja inspectat.


## Responsabilii dovezilor

- [Martorii partidelor](../../atf-tests/src/test/resources/native-hard-live-petroff.yaml) conțin prefixele legale, apărările decisive și fazele oracolului la rece. [Procedura de diagnostic](../testing/native-diagnostics.md) descrie cum se observă următoarea decizie.
- [Istoricul calibrării](../../artifacts/engine/calibration/README.md) păstrează măsurătorile anterioare și domeniul lor. Alegeți lucrul curent pe baza pozițiilor reverificate și a componentei responsabile.
- [Auditul pierderilor din partide](../../artifacts/engine/calibration/hard-game-losses.md) leagă primele pierderi confirmate de istoricul legal, căutările Stockfish pornite la rece și proba cu buget fix.

## Priorități curente

| Prioritate | Pas deschis | Criteriu de închidere |
|---|---|---|
| P1 | HARD-03 · izolează regresia de la rădăcină la H5 | Lotul nou respinge garda: o familie pierde 260,5–478‰ la H17/H19, în ambele culori și la ambele bugete. Ordinea replicii liniștite cu dama și a capturii de cal coincide cu Stockfish în toate cele opt comparații decisive. Urmărește cele două rădăcini publicate până la promovarea pionului liber la același orizont și păstrează cei 14 martori de turn. Califică orice corecție pe familii noi înainte de Elo. [Dovezi executabile](../../atf-tests/src/test/resources/native-hard-h5-replies.yaml) |
| P1 | HARD-04 · admiterea completă la învățare | [Completarea îndrumării](stockfish-web.md) încă nu are observații/analize exacte pentru fiecare partidă declarată. Cereți observații efective înainte de fiecare mutare pe ambele culori și analiză finală completă. Observațiile eșuate sau reconstruite retrospectiv rămân explicite; PGN-urile de rating nu devin automat date de învățare. |
| P2 | HARD-06 · calificarea reutilizării căutării | Calificați [candidatul cu cache](../testing/engine/search/hard-cache-reuse.md) pe cazuri pereche înghețate recent. Păstrați istoricul, limitele tipizate și contabilizarea nodurilor. Redeschideți o ratare istorică după o reproducere nouă. |
| P2 | HARD-07 · lecții transferabile | Extrageți condiții YAML generale, apărarea bună, un contraexemplu apropiat și familiile excluse din primele pierderi WDL confirmate. Măsurați separat prima alegere, linia întreagă și conversia. Un dicționar FEN–răspuns nu este progres de joc. |

## Responsabilități și limite

- [Metoda celor patru profiluri](../testing/engine/calibration/four-profile-calibration.md), [reperul Native comun](../testing/engine/calibration/current-profile-calibration.md) și [recalibrarea ancorei](../testing/engine/calibration/four-profile-calibration.md#recalibrarea-separată-a-ancorei) explică limitele fiecărei comparații. Citiți fiecare rezultat împreună cu setările lui.
- Stockfish Lite deține indiciile, bara de evaluare și analizele; modul său jucabil este un motor extern. [Prioritățile furnizorului](stockfish-web.md) nu înlocuiesc căutarea Native Hard și nu demonstrează Elo Native.
- Probele A3, aspiration și forcing respinse rămân în [rezultatele variantelor](../testing/engine/search/hard-current-variants.md) și [studiul frontierei](../testing/engine/search/native-forcing-frontier.md). Redeschideți un martor protejat numai pentru o regresie nou reprodusă.
- [Compatibilitatea recepțiilor arhivate](../testing/engine/hard-audit.md#metadate-opționale-ale-deciziei-și-recepții-vechi) și [Cursa pionilor](../testing/engine/puzzles/pawn-race.md) sunt proprietari tehnici, nu ToDo-uri active. Curriculumul schimbat nu este câștig de motor.
- Păstrați observația activă lângă fixture-ul portabil și testul responsabil. [Ciclul documentației](../testing/documentation-lifecycle.md) guvernează fișierele temporare și referințele istorice.
