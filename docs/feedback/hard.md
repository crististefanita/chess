# Hard · priorități deschise

Selectorul live este `LEGACY`. Citiți [contractul runtime-ului și al candidaților](../board/hard-candidates.md), apoi [pașii ordonați](../testing/hard-progress.md) și [protocolul A/B](../testing/hard-ab-elo.md). Creșterea demonstrată a forței de joc are prioritate față de șlefuirea scorului unui puzzle deja inspectat.


## Responsabilii dovezilor

- [Martorii din partide noi](../testing/native-diagnostics.md#martori-din-partide-noi) dețin perechea Petroff și cele trei confirmări la rece.
- [Istoricul calibrării](../testing/engine/calibration/four-profile-calibration.md) păstrează măsurătorile anterioare și domeniul lor. Alegeți lucrul curent pe baza pozițiilor reverificate și a componentei responsabile.

## Priorități curente

| Prioritate | Pas deschis | Criteriu de închidere |
|---|---|---|
| P1 | HARD-03 · coloana e deschisă, alb la semimutarea 26 | Comparați `Ne4` cu `f3` la bugetul live de 100.000 de noduri suplimentare din poziție. Localizați dacă Native H5 vede `…Re8` și evaluează greșit linia sau se oprește înaintea replicii. [Componenta și oracolul nou](../testing/native-diagnostics.md#martori-din-partide-noi) fixează legătura, contraexemplul cu regele mutat și măsurătorile Stockfish de 861,5‰ și 870‰. Cereți transfer pe poziții independente cu coloane deschise înainte de promovare. |
| P1 | HARD-03 · confirmarea transferului în partide | După regresia comună și transfer independent, executați [protocolul partidelor pereche](../testing/hard-ab-elo.md#partide-pereche-și-elo). Raportați Delta Elo candidat–live, interval de 95% pe perechi, V/R/Î/neterminate, sensibilitate la neterminate și p95. Comparați aceeași ancoră Stockfish identificată înaintea schimbării reperului absolut. Lipsa unui duel calificat încheiat înseamnă NOT_MEASURED. |
| P1 | HARD-04 · admiterea completă la învățare | [Completarea îndrumării](stockfish-web.md) încă nu are observații/analize exacte pentru fiecare partidă declarată. Cereți observații efective înainte de fiecare mutare pe ambele culori și analiză finală completă. Observațiile eșuate sau reconstruite retrospectiv rămân explicite; PGN-urile de rating nu devin automat date de învățare. |
| P2 | HARD-06 · calificarea reutilizării căutării | Calificați [candidatul cu cache](../testing/engine/search/hard-cache-reuse.md) pe cazuri pereche înghețate recent. Păstrați istoricul, limitele tipizate și contabilizarea nodurilor. Redeschideți o ratare istorică după o reproducere nouă. |
| P2 | HARD-07 · lecții transferabile | Extrageți condiții YAML generale, apărarea bună, un contraexemplu apropiat și familiile excluse din primele pierderi WDL confirmate. Măsurați separat prima alegere, linia întreagă și conversia. Un dicționar FEN–răspuns nu este progres de joc. |

## Responsabilități și limite

- [Măsurarea curentă](../testing/engine/calibration/four-profile-calibration.md), [reperul Native mai mare](../testing/engine/calibration/current-profile-calibration.md) și [recalibrarea separată a ancorei](../testing/engine/calibration/four-profile-calibration.md#recalibrarea-separată-a-ancorei) dețin numerele și limitele lor. Nu agregați loturi cu setări diferite și nu copiați ratingul unui candidat în selectorul live.
- Stockfish Lite deține indiciile, bara de evaluare și analizele; modul său jucabil este un motor extern. [Prioritățile furnizorului](stockfish-web.md) nu înlocuiesc căutarea Native Hard și nu demonstrează Elo Native.
- Probele A3, aspiration și forcing respinse rămân în [rezultatele variantelor](../testing/engine/search/hard-current-variants.md) și [studiul frontierei](../testing/engine/search/native-forcing-frontier.md). Redeschideți un martor protejat numai pentru o regresie nou reprodusă.
- [Compatibilitatea recepțiilor arhivate](../testing/engine/hard-audit.md#metadate-opționale-ale-deciziei-și-recepții-vechi) și [curarea training-060](../testing/engine/puzzles/training-060-curation.md) sunt proprietari tehnici, nu ToDo-uri active. Curriculumul schimbat nu este câștig de motor.
- Păstrați observația activă lângă fixture-ul portabil și testul responsabil. [Ciclul documentației](../testing/documentation-lifecycle.md) guvernează fișierele temporare și referințele istorice.
