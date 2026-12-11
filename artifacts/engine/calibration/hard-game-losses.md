# Auditul pierderilor Hard din partide

## Domeniu

Din [liga Hard păstrată](hard-replay.zip), verificăm toate cele cinci înfrângeri și partidele lor pereche cu culorile inversate. Triem 522 de decizii Hard la adâncimea 11. Pentru primul caz confirmat din fiecare partidă, comparăm căutarea liberă cu cea forțată pe mutarea jucată, pe același istoric și cu Stockfish pornit la rece la adâncimile 17 și 19. Confirmarea cere o pierdere de cel puțin 150‰ din scorul așteptat la ambele verificări. Primul caz confirmat depinde de triere.

## Ce arată partidele

| Partidă | Mutare jucată | Referința Stockfish | Pierdere la H17 / H19 |
|---|---|---|---:|
| Alekhine, Hard cu Albul | `c1e3` | `f2f3` | 1.000 / 1.000‰ |
| Petroff, Hard cu Albul | `e4e5` | `b1c3` | 658 / 655‰ |
| Pirc austriacă, Hard cu Negrul | `c8d7` | `c6b4` | 324,5 / 287‰ |

Toate cele zece partide au dat câte un caz confirmat, inclusiv trei victorii și două partide neterminate din lotul de comparație. Deciziile Hard consemnate s-au oprit la adâncimea cinci. Mutarea preferată la H19 lipsește din nouă clasamente Native returnate. În Pirc, trei mutări au avut scorul 104 și zero vizite anterioare. Departajarea după activitate a ales `c8d7`, cu 12 puncte de activitate față de 0 pentru `c6b4`. Pentru celelalte cazuri, urmărim generarea, limitele și replicile legale ca să vedem cum a fost evaluată alternativa.

## Experiment pe bugetul de căutare

Am ridicat bugetul de bază de la 100.000 la 200.000 de noduri suplimentare, cu plafonul de 200.000. Din zece poziții reproduse, proba a schimbat 0 mutări. La un prag de 50‰ în aceeași direcție la ambele adâncimi, a dat 0 îmbunătățiri și 0 regresii. Totalul de noduri suplimentare a trecut de la 1.526.975 la 1.893.161 (24,0%). Proba măsoară decizii din poziții.

Prioritatea este să urmărim mutarea jucată și alternativa la același orizont, pe istoricul original. Petroff și Alekhine dau cazuri cu replici forțante. Pirc oferă un caz de egalitate între mutări. Păstrăm martorii de turn și verificăm transferul pe familii rezervate înaintea unui meci pereche direct. [Procedura de diagnostic nativ](../../../docs/testing/native-diagnostics.md) · [Căutarea Stockfish 19](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp) · [Modelul Fishtest](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html#engine-match-modeling)

## Rejucare

[Arhiva auditului](hard-loss-study.zip) păstrează trierea, schimburile UCI originale de la H17/H19, observațiile ambelor bugete și sursele verificării. Amprenta SHA-256 leagă auditul de liga Hard originală. Extrage cele două arhive într-un director temporar. Compilează fișierele Java din `receipts/` cu dependențele testelor Chess Lab. Rulează `ro.atf.chess.calibration.HardLossStudy replay <directorul-ligii-Hard> <directorul-analysis>` și `ro.atf.chess.calibration.HardBudgetProbe replay <directorul-analysis>`. `ro.atf.chess.calibration.PircTieTrace <directorul-ligii-Hard> <directorul-analysis>` verifică departajarea arhivată. Trierea H11 ghidează selecția. Verificarea H17/H19 se reface din schimburile UCI originale. [Opțiunile UCI Stockfish](https://official-stockfish.github.io/docs/stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html)

**SHA-256 al arhivei** `b87169f8f56be2c3eace9966bed7e210b07e7ab7072bde305fbbdcabc555d3eb`
