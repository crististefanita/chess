# Continuarea din Antrenament 060

## Pe scurt

Hard rezolvă **114 din 114** exerciții de Antrenament contra replicilor din catalog. Celelalte 113 exerciții păstrează mutările, adâncimile și numărul de noduri din rularea precedentă.

| Verificare | Rezultat |
| --- | --- |
| Alegerile motorului nativ | Hard mută regele la f1 și urmează traseul alternativ până la captura pe h3. Traseul reproduce 23 de semimutări din rejucarea proaspătă contra Stockfish Lite. |
| Câștig de material | Captura pe h3 atinge câștigul cerut. Captura `e5e3` este singura replică imediată care îl reduce sub țintă, iar recaptura `b3e3` îl restabilește. |
| Verificare independentă | chess.js confirmă continuarea și amprenta neschimbată a catalogului. O variantă care se oprește înainte de a asigura câștigul este respinsă. |
| Progres | Poziția alternativă și replica în așteptare se păstrează la redeschidere. Linia inițială rămâne jucabilă, iar punctele se acordă o singură dată. |

Căutarea motorului este aceeași ca în măsurarea Elo pe perechi. Catalogul joacă acum continuarea verificată și acordă punctele când câștigul este demonstrat. [Calibrarea anterioară și Elo pe perechi](hard-training-conversion.md)

[Traseul nativ și rezultatul catalogului](training-060-continuation.json) · [Testul de componentă](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) · [Verificarea Web compilată](../../../web/tests/study/lessons/study-quests-worker.test.mjs)
