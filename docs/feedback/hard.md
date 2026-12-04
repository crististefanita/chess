# Hard · priorități deschise

Selectorul live este `LEGACY`. Citiți [contractul runtime-ului și al candidaților](../board/hard-candidates.md), apoi [pașii ordonați](../testing/hard-progress.md) și [protocolul A/B](../testing/hard-ab-elo.md). Creșterea demonstrată a forței de joc are prioritate față de șlefuirea scorului unui puzzle deja inspectat.


## Responsabilii dovezilor

- [Calibrarea sursei curente](../testing/engine/calibration/four-profile-calibration.md#rularea-sursei-curente-0181) deține ratingurile, numerele primei mutări/traseului și limitele lor. Sunt observații legate de sursă, nu un motor nou calificat.
- Același ghid deține auditul celor 17 trasee cu Stockfish și contractul alternativelor materiale. Recepțiile originale rămân externe; numerele actualizate sunt încă o [poartă deschisă a catalogului](README.md#priorități-de-verificare-a-produsului).
- [Experimentul istoricului mutărilor liniștite](../testing/engine/search/hard-stockfish-lessons.md#istoricul-mutărilor-liniștite-ab--2026-12-03) restrânge următoarea probă. Comparați primele replici adverse și evaluările frunzelor după `…e6` față de `…Bd7` și `…Re8+` față de `…dxc3`, la același orizont. Verificați un contraexemplu apropiat înaintea unei noi reguli de evaluare sau de frontieră. Urmăriți aserțiunea replicii comparate din Ruy Lopez în fluxul indiciilor.

- [Reluarea Native Hard](../testing/native-diagnostics.md#diagnosticul-căutării-în-alehină) închide sacrificiul fals din Alehină. Următoarea pierdere mare din registru este Engleza, 350,5‰ la H17 și 394,0‰ la H19. Cereți diagnosticul primei replici decisive, cu Slava și Traxler drept controale.

## Priorități curente

| Prioritate | Pas deschis | Criteriu de închidere |
|---|---|---|
| P1 | HARD-03 · calificarea unei reparații generale de joc | Pregătiți [reparația selectivă măsurată](../testing/engine/search/hard-selective-repair.md) prin politici explicite de nominalizare/confirmare. Închideți întâi aserțiunile deschise din Indiana regelui, Scoțiană și Ruy Lopez. Fixați cele 24 de chei Hard ratate ca lot diagnostic; extrageți tipare cu apărări optime verificate independent și contraexemple, apoi măsurați linia completă pe familii disjuncte. Păstrați valorile implicite, comparațiile exacte/limitate/incomplete, sacrificiile corecte și continuările. Cereți activarea mecanismului, apărări libere și conversie. [Investigația încrederii rădăcinii](../testing/engine/search/hard-stockfish-lessons.md) rămâne parte din poartă. Un buget diferit este braț separat, nu câștig algoritmic la buget egal. |
| P1 | HARD-03 · confirmarea transferului în partide | După regresia comună și transfer independent, executați [protocolul partidelor pereche](../testing/hard-ab-elo.md#partide-pereche-și-elo). Raportați Delta Elo candidat–live, interval de 95% pe perechi, V/R/Î/neterminate, sensibilitate la neterminate și p95. Comparați aceeași ancoră Stockfish identificată înaintea schimbării reperului absolut. Lipsa unui duel calificat încheiat înseamnă NOT_MEASURED. |
| P1 | HARD-04 · admiterea completă la învățare | [Completarea îndrumării](stockfish-web.md) încă nu are observații/analize exacte pentru fiecare partidă declarată. Cereți observații efective înainte de fiecare mutare pe ambele culori și analiză finală completă. Observațiile eșuate sau reconstruite retrospectiv rămân explicite; PGN-urile de rating nu devin automat date de învățare. |
| P2 | HARD-06 · calificarea reutilizării căutării | [Copia cu cache](../testing/engine/search/hard-cache-reuse.md) încă nu are comparația pereche completă înghețată separat, iar pierderea cunoscută training-090 rămâne regresie. Păstrați contextul exact, limitele tipizate, istoricul și contabilizarea nodurilor. Nu reluați un lot oprit și nu moșteniți Elo-ul altei copii. |
| P2 | HARD-07 · lecții transferabile | Extrageți condiții YAML generale, apărarea bună, un contraexemplu apropiat și familiile excluse din primele pierderi WDL confirmate. Măsurați separat prima alegere, linia întreagă și conversia. Un dicționar FEN–răspuns nu este progres de joc. |

## Responsabilități și limite

- [Măsurarea curentă](../testing/engine/calibration/four-profile-calibration.md), [reperul Native mai mare](../testing/engine/calibration/current-profile-calibration.md) și [recalibrarea separată a ancorei](../testing/engine/calibration/four-profile-calibration.md#recalibrarea-separată-a-ancorei) dețin numerele și limitele lor. Nu agregați loturi cu setări diferite și nu copiați ratingul unui candidat în selectorul live.
- Stockfish Lite deține indiciile, bara de evaluare și analizele; modul său jucabil este un motor extern. [Prioritățile furnizorului](stockfish-web.md) nu înlocuiesc căutarea Native Hard și nu demonstrează Elo Native.
- Probele A3, aspiration și forcing respinse rămân în [rezultatele variantelor](../testing/engine/search/hard-current-variants.md) și [studiul frontierei](../testing/engine/search/native-forcing-frontier.md). Redeschideți un martor protejat numai pentru o regresie nou reprodusă.
- [Compatibilitatea recepțiilor arhivate](../testing/engine/hard-audit.md#metadate-opționale-ale-deciziei-și-recepții-vechi) și [curarea training-060](../testing/engine/puzzles/training-060-curation.md) sunt proprietari tehnici, nu ToDo-uri active. Curriculumul schimbat nu este câștig de motor.
- Păstrați buildurile și dovezile originale în `C:\work\sah`. [Ciclul documentației](../testing/documentation-lifecycle.md) explică recuperarea căilor istorice după curățare.
