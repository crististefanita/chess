# Cum verificăm deciziile Native Hard cu Stockfish

[Diagnostic Native](../../native-diagnostics.md) · [Protocolul Elo pe perechi](../../hard-ab-elo.md)

## Rolul fiecărui motor

| Rol | La ce răspunde | Ghid |
|---|---|---|
| Native Hard | Ce mutare joacă adversarul cu politica live? | [Motorul Hard](../../../board/hard-candidates.md) |
| Antrenorul Stockfish Lite | Ce analiză poate afișa aplicația pentru poziție? | [Integrarea Stockfish](../../../../web/stockfish.md) |
| Stockfish independent | Cum se compară două alegeri legale cu același istoric și aceleași setări de căutare? | [Verificarea independentă](../../native-diagnostics.md#oracol-independent) |
| Ancora de rating | Cum a punctat jucătorul în partide pe perechi, cu un reper fix? | [Calibrarea profilurilor](../calibration/README.md) |

## Verificarea unui singur mecanism

Reconstruiește același istoric pentru fiecare comparație, apoi verifică atât căutarea liberă, cât și mutările impuse, la aceeași adâncime completă. Păstrează versiunea motorului, opțiunile și rezultatul efectiv împreună cu linia legală. Include o poziție apropiată în care regula propusă ar trebui să aleagă altfel.

Pentru o optimizare, compară scorurile exacte și limitele în aceeași fereastră și verifică lucrul taxat. Pentru o schimbare a deciziei de joc, verifică liniile complete și transferul înaintea partidelor pe perechi. [Verificarea minimax pe arbori mici](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java) · [Cache-ul pe decizie](hard-cache-reuse.md) · [Auditul dovezii independente](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAuditTest.java)
