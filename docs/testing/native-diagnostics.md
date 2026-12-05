# Referințe de diagnostic Native

## Domeniu

Tabelul curent urmărește mutările jucate de Native Hard. Prioritățile și criteriile de promovare sunt în [feedback-ul Hard](../feedback/hard.md) și în [protocolul de măsurare](hard-ab-elo.md).

## Martori din partide noi

Native Hard a jucat două partide noi din Petroff, cu culorile inversate, pe sursa `dd43a4595b8bba767a6139d9d4500d0acba60fb5`. A câștigat cu albul în 113 semimutări și a pierdut cu negrul în 199. Adversarul Stockfish 19 a folosit `UCI_Elo=1500` și 6.000 de noduri pentru a obține poziții de diagnostic.

Probele Stockfish 19 pornesc la rece și refac istoricul complet la H17 și H19. Tabelul arată pierderea scorului așteptat WDL la mie, din perspectiva jucătorului Native. Ambele orizonturi folosesc un fir, 32 MiB hash și forță completă.

| Culoare Native și semimutare | Jucată | Alegere liberă | Pierdere WDL H17 / H19 |
|---|---|---|---:|
| Alb 12 | `Nd2` | `Nc3` | 189,5 / 290 |
| Alb 26 | `Ne4` | `f3` | 861,5 / 870 |
| Negru 7 | `…d5` | `…Nxe4` | 403 / 440,5 |

După `14.Ne4 Re8`, turnul leagă calul de rege. Componenta verifică faptul că `Nc5` este ilegală pe tabla cu legătură și devine legală după ce regele pleacă de pe coloana e și negrul joacă `…Nd7`. Ambele căutări libere preferă `f3`, urmată de dezvoltare sau de asigurarea regelui înaintea mutării calului.

Native H5 a înregistrat `…d5` ca replică principală și a evaluat `Ne4` la +220 cp. Urmăriți vizitarea și ordonarea replicii `…Re8` la același buget în [prioritatea curentă](../feedback/hard.md#priorități-curente).

[Fixture-ul portabil](../../atf-tests/src/test/resources/native-hard-live-petroff.yaml) cuprinde ambele istorice și fazele originale la rece. Rulați [`NativeHardLiveGameTest`](../../atf-tests/src/test/java/ro/atf/chess/NativeHardLiveGameTest.java) pentru rejucare, legătură și contraexemplu, plus respingerea istoricului străin. Folosiți protocolul partidelor pereche pentru măsurarea forței de joc.

## Registrul diagnostic Native păstrat

Reluarea din 4 decembrie 2026 folosește selectorul live `LEGACY` și reface istoricul complet anterior fiecărei mutări. Coloana de lucru arată adâncimea atinsă și nodurile suplimentare. Pierderea se măsoară față de jocul liber Stockfish la H17/H19, pe recepțiile compatibile păstrate în repo.

<!-- native-hard-positions -->
| Poziție | Jucată atunci | Hard acum | Adâncime / noduri supl. | Oracol liber H17/H19 | Pierdere WDL H17/H19 (‰) | Verdict |
|---|---|---|---:|---|---:|---|
| `alekhine-hard-black` | `c5f2` | `c5e7` | 5 / 200000 | `e8g8` | 0,0 / 0,0 | Sub 150‰ la ambele adâncimi |
| `english-11` | `d8f6` | `d8f6` | 5 / 200000 | `b8c6` | 350,5 / 394,0 | Pierdere mare reprodusă |
| `french-20` | `f1b5` | `e5c4` | 6 / 175874 | `e5c4` | 0,0 / 0,0 | Sub 150‰ la ambele adâncimi |
| `kings-gambit-hard-black` | `f8b4` | `f8b4` | 5 / 100000 | `f8g7` | 300,0 / 329,0 | Pierdere mare reprodusă |
| `kings-indian-bd7` | `c8d7` | `c8d7` | 5 / 200000 | `e7e6` | 231,0 / 242,0 | Pierdere mare reprodusă |
| `nimzo-rubinstein-hard-white` | `d1b3` | `d1b3` | 5 / 168460 | `c3a4` | 250,5 / 244,5 | Pierdere mare reprodusă |
| `petroff-hard-white` | `h2h3` | `h2h3` | 5 / 100000 | `b1d2` | 206,0 / 236,5 | Pierdere mare reprodusă |
| `queens-gambit-21` | `d8a5` | `d8a5` | 5 / 100000 | `a6a5` | 225,5 / 219,5 | Pierdere mare reprodusă |
| `scandinavian-12` | `g2g4` | `c3e4` | 4 / 200000 | `f1c4` | 25,5 / 110,5 | Sub 150‰ la ambele adâncimi |
| `slav-hard-black` | `e4c3` | `e4c3` | 5 / 200000 | `a6b4` | 284,5 / 230,5 | Pierdere mare reprodusă |
<!-- /native-hard-positions -->

Pierderea este mare când ambele adâncimi ating pragul de 150‰. O mutare neevaluată cere probe proprii cu căutare liberă și impusă. Aceste măsurători provin din poziții reluate. Forța de joc se măsoară după [protocolul partidelor pereche](hard-ab-elo.md#partide-pereche-și-elo).

Fixture-urile păstrează istoricul, mutarea originală și fazele oracolului cu cache rece. [Pierderi din ligă](../../atf-tests/src/test/resources/hard-defeat-witnesses.yaml) · [Pierderi de studiu](../../atf-tests/src/test/resources/hard-learning-witnesses.yaml) · [Continuări și martor](../../atf-tests/src/test/resources/hard-continuation-witnesses.yaml) · [Indiana Regelui](../../atf-tests/src/test/resources/kings-indian-first-loss.yaml) · [Reluare și controale](../../atf-tests/src/test/java/ro/atf/chess/NativeHardDiagnosticTest.java)

Selectați explicit `NativeHardDiagnosticTest` cu `-Dtest=NativeHardDiagnosticTest` în reactorul Maven pentru un Extent nou. Cele două verificări rapide leagă registrul de cazurile portabile și resping calificarea unei mutări fără scor.

## Diagnosticul căutării în Alehină

În `alekhine-hard-black`, Stockfish 19 preferă `11…O-O` la H17 și H19. În reperul inițial, Native Hard se oprea la H5 după `…Qxf2+`, cu un scor de +304 cp, înainte de recaptura legală `Kxf2`. Căutarea vizitează din nou ambele mutări la H6. Iterația epuizează plafonul de 200.000 de noduri suplimentare, așa că alegerea vine din H5. Poziția și recepțiile originale ale oracolului sunt în martorul de ligă de mai sus.

Verificarea de frontieră aplicată la sacrificiile de piesă pe pion cu șah verifică ieșirile legale când regele poate captura dama. Fiecare replică este taxată din bugetul curent. Hard alege `…Be7` la H5. Stockfish confirmă 0‰ pierdere față de `…O-O` la H17 și H19. [Recepțiile Stockfish](../../atf-tests/src/test/resources/native-hard-alekhine-oracle.yaml)

Cele opt poziții noi păstrează mutarea Hard, inclusiv sacrificiul corect din Traxler. Proba mai largă a agravat Slava cu 484‰ la H17 și 471‰ la H19 și a fost respinsă.
