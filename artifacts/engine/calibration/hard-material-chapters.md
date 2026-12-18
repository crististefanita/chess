# Hard în Tactică, Intermezzo și Antrenament

## Pe scurt

Hard nativ a parcurs toate cele trei capitole contra apărărilor din catalog. Reperul este `origin/main` la `376541a274dc8a6eac417f609727b548e36f3813`.

| Capitol | Reper | Candidat anterior | Candidat curent |
| --- | ---: | ---: | ---: |
| Tactică | 89/100 | 100/100 | 100/100 |
| Intermezzo | 23/24 | 24/24 | 24/24 |
| Antrenament | 114/114 | 114/114 | 114/114 |

Candidatul curent a păstrat toate cele 238 de trasee din rejucarea precedentă, inclusiv intrarea turnului din `tactic-097`. Patru îmbunătățiri anterioare din Tactică au creditat mutarea jucată după ce dovada a confirmat câștigul garantat de referință contra oricărei apărări legale.

| Exercițiu de Tactică | Mutare jucată | Apărări legale verificate |
| --- | --- | ---: |
| `tactic-049` | `c5c4` | 5 |
| `tactic-059` | `c6c8` | 34 |
| `tactic-065` | `d6c5` | 43 |
| `tactic-088` | `b7a6` | 41 |

Stockfish 19 Lite WASM a calibrat aceste patru poziții cu patru milioane de noduri per căutare. Dovada include căutările libere și cele cu prima mutare fixată, pragul de material și recuperarea arătată în reluare.

## Intrarea turnului sprijinit de damă

În `tactic-097`, Hard verifică intrarea turnului și captura de pion cu șah la aceeași adâncime. Un șah cu o singură replică legală poate prelungi oricare dintre linii în bugetul inițial de noduri. Hard joacă `…Rc2 Kf2 …Rxe2` și încheie exercițiul din catalog. Alegerea s-a confirmat în trei poziții separate, inclusiv cu culorile inversate.

Stockfish Lite a evaluat `…Rc2` la +643 de centipioni și `…Qxd4+` la +3 în căutări separate de câte patru milioane de noduri. Pentru reperul de conversie, Lite a jucat ambele culori la 250.000 de noduri per mutare după `…Rc2`. Negrul a dat mat după încă 40 de semimutări. Dovada include partida completă și deciziile native pe linia din catalog.

## Conversia nativă după captura damei

Din poziția de după `…Txe2`, Hard a ales singur fiecare mutare împotriva Stockfish 19 Lite WASM. Prima conversie validată a schimbat rezultatul la 250.000 de noduri din remiză prin repetare în mat. O rejucare separată la 500.000 de noduri a scos la iveală o repetare mai târzie.

| Noduri Lite per replică | Înainte de verificarea atacului asupra pionului | Candidat curent |
| ---: | --- | --- |
| 250.000 | Mat în 80 de semimutări | Mat în 80 de semimutări |
| 500.000 | Remiză prin repetare după 27 de semimutări | Mat în 58 de semimutări |

| Hard a jucat | Rol |
| --- | --- |
| `…Dc4` | Ține sub control pionul advers înainte ca acesta să devină pion liber. Mutarea de damă și avansarea pionului propriu au avut scor egal. |
| `…Tf7` | Folosește sprijinul regelui pentru a contesta linia a șaptea înainte ca turnurile albe să se dubleze. |
| `…a1=D` și `…Dxa1` | Dama sprijină promovarea și poate captura în siguranță ultimul turn advers. |
| `…Df4` | În rejucarea la 500.000 de noduri, atacă pionul liber de pe coloana g înainte ca turnurile albe să înceapă șahurile repetitive. Dama capturează apoi pionul pe g6. |

Testele de componentă reiau ambele apărări până la mat. Poziții separate confirmă atacul asupra pionului liber când un pion se află pe a6 și cu culorile inversate. Dovada păstrează cele două victorii, rezultatele de referință și comparațiile Stockfish Lite.

## Conversia avantajului

În `tactic-051`, Hard începe cu `Rxh4`. Când un șah de damă ar repeta poziția, Hard verifică `Rxe4`, mutarea care deviază pionul și permite `Qxe5`. Traseul salvat asigură câștigul cerut cu cel mult o mutare de recuperare după orice replică. Dovada păstrează rejucarea contra Stockfish Lite la 250.000 de noduri per replică și cele două poziții separate pentru verificarea transferului.

## Calibrarea anterioară

| Schimbare verificată | Dovadă |
| --- | --- |
| Un șah de damă poate ataca simultan o piesă ușoară. | `tactic-076` și poziția separată cu pionul pe h6. |
| Dama poate apăra un turn care atacă dama adversă. | `tactic-046` și poziția separată cu pionul pe a3. |
| Un final diferit poate obține același câștig de material contra oricărei replici legale. | `tactic-011`, `tactic-084`, `tactic-087` și `intermezzo-007`. |

Verificările Stockfish Lite anterioare au folosit două milioane de noduri per căutare. Au trecut toate cele 78 de teste selectate de componentă și guvernanță. Conversia și partidele pe perechi au fost rejucate cu verificarea independentă a mutărilor legale. [Componenta Hard nativ](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) · [Componenta de câștig material](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestForcedPayoffTest.java)

## Elo pe perechi

Candidatul a obținut **0 Elo** față de `origin/main` pe lotul fix de zece deschideri. Toate cele 20 de partide s-au încheiat și au fost rejucate legal. Candidatul a avut nouă victorii, două remize și nouă înfrângeri. Fiecare pereche cu culorile inversate a adus un punct din două partide. Estimarea descrie lotul măsurat.

[Rezultatele cataloagelor, calibrarea Stockfish Lite și perechile rejucabile](hard-material-chapters.json)
