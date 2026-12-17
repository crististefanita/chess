# Conversii Hard în Antrenament

## Pe scurt

Hard rezolvă **113 din 114** exerciții de Antrenament, față de **80 din 114** în revizia publicată anterior.

| Exercițiu | Rezultat verificat |
| --- | --- |
| Antrenament 060 | Hard mută singur regele la f1 după ce compară la șase semimutări ieșirile din șah și interpunerea damei. Câștigă continuarea contra Stockfish Lite în 55 de semimutări. La acest pas, catalogul urmează în continuare linia publicată. |
| Antrenament 081 | Promovările la nebun și la turn duc în aceeași poziție după recaptura `a1e1`. Finalul este acceptat, iar rejucarea salvată păstrează promovarea la nebun. |
| Antrenament 084 | Nebunul capturează aceeași damă pe c4 cu o mutare mai devreme și păstrează câștigul cerut după orice răspuns legal. Hard câștigă rejucarea proaspătă contra Stockfish Lite în 195 de semimutări. |

Contra `origin/main` la `3beb3a09`, Hard obține **9 victorii, 4 remize și 7 înfrângeri**. Estimarea pe perechi este de **+35 Elo**, cu interval de 95% de la **0 la +89**. Fiecare dintre cele zece poziții de deschidere se joacă cu ambele culori, iar toate cele 20 de partide se încheie în limita de 220 de semimutări.

În rejucările de conversie, Stockfish Lite caută 250.000 de noduri la fiecare replică. Catalogul urmează apărările publicate și consemnează dacă fiecare exercițiu ajunge la un final acceptat.

[Rejucări și măsurători](hard-training-conversion.json) · [Verificarea deciziilor native](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) · [Verificarea câștigului și restaurării](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestForcedPayoffTest.java)
