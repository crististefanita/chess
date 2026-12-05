# Hard · priorități deschise

Selectorul live este `LEGACY`. Citiți [contractul runtime-ului și al candidaților](../board/hard-candidates.md), apoi [pașii ordonați](../testing/hard-progress.md) și [protocolul A/B](../testing/hard-ab-elo.md). Creșterea demonstrată a forței de joc are prioritate față de șlefuirea scorului unui puzzle deja inspectat.


## Responsabilii dovezilor

- [Martorii partidelor](../../atf-tests/src/test/resources/native-hard-live-petroff.yaml) conțin prefixele legale, apărările decisive și fazele oracolului la rece. [Procedura de diagnostic](../testing/native-diagnostics.md) descrie cum se observă următoarea decizie.
- [Istoricul calibrării](../testing/engine/calibration/four-profile-calibration.md) păstrează măsurătorile anterioare și domeniul lor. Alegeți lucrul curent pe baza pozițiilor reverificate și a componentei responsabile.

## Priorități curente

| Prioritate | Pas deschis | Criteriu de închidere |
|---|---|---|
| P1 | HARD-03 · verifică schimbarea la următorul orizont | Pe 16 partide independente, în ambele culori, garda a selectat recapturi în 30/32 starturi la fiecare buget. Alegerile publicate coincid cu reperul, iar ΔElo rămâne nemăsurat. Într-o familie, adaptiv H5 pierde 480,5–492‰ față de fix H4 la H17/H19, în ambele revizii. Urmărește de ce replica liniștită legală este evaluată sub captura jucată la H5, apoi compară aceleași frunze pe familii noi. Păstrează cei 14 martori de turn și paritatea Advanced. [Dovezi de componentă](../../atf-tests/src/test/resources/native-hard-recapture-transfer.yaml) |
| P1 | HARD-04 · admiterea completă la învățare | [Completarea îndrumării](stockfish-web.md) încă nu are observații/analize exacte pentru fiecare partidă declarată. Cereți observații efective înainte de fiecare mutare pe ambele culori și analiză finală completă. Observațiile eșuate sau reconstruite retrospectiv rămân explicite; PGN-urile de rating nu devin automat date de învățare. |
| P2 | HARD-06 · calificarea reutilizării căutării | Calificați [candidatul cu cache](../testing/engine/search/hard-cache-reuse.md) pe cazuri pereche înghețate recent. Păstrați istoricul, limitele tipizate și contabilizarea nodurilor. Redeschideți o ratare istorică după o reproducere nouă. |
| P2 | HARD-07 · lecții transferabile | Extrageți condiții YAML generale, apărarea bună, un contraexemplu apropiat și familiile excluse din primele pierderi WDL confirmate. Măsurați separat prima alegere, linia întreagă și conversia. Un dicționar FEN–răspuns nu este progres de joc. |

## Responsabilități și limite

- [Măsurarea curentă](../testing/engine/calibration/four-profile-calibration.md), [reperul Native mai mare](../testing/engine/calibration/current-profile-calibration.md) și [recalibrarea separată a ancorei](../testing/engine/calibration/four-profile-calibration.md#recalibrarea-separată-a-ancorei) dețin numerele și limitele lor. Nu agregați loturi cu setări diferite și nu copiați ratingul unui candidat în selectorul live.
- Stockfish Lite deține indiciile, bara de evaluare și analizele; modul său jucabil este un motor extern. [Prioritățile furnizorului](stockfish-web.md) nu înlocuiesc căutarea Native Hard și nu demonstrează Elo Native.
- Probele A3, aspiration și forcing respinse rămân în [rezultatele variantelor](../testing/engine/search/hard-current-variants.md) și [studiul frontierei](../testing/engine/search/native-forcing-frontier.md). Redeschideți un martor protejat numai pentru o regresie nou reprodusă.
- [Compatibilitatea recepțiilor arhivate](../testing/engine/hard-audit.md#metadate-opționale-ale-deciziei-și-recepții-vechi) și [curarea training-060](../testing/engine/puzzles/training-060-curation.md) sunt proprietari tehnici, nu ToDo-uri active. Curriculumul schimbat nu este câștig de motor.
- Păstrați observația activă lângă fixture-ul portabil și testul responsabil. [Ciclul documentației](../testing/documentation-lifecycle.md) guvernează fișierele temporare și referințele istorice.
