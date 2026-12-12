# Pawn race evidence

## Overview

The retained inputs identify the authored payoff of `training-060`. Source replay, Stockfish comparison and tablebase confirmation each cover a defined part of the lesson. [Lesson and verification guide](../../docs/testing/engine/puzzles/pawn-race.md)

## Source and search

| Record | Retained observation |
| --- | --- |
| Source replay | All 71 source plies reach the catalog FEN with its clocks. The seven Lichess plies are the exact prefix. Chess Lab authors the following twenty plies. |
| Completed Stockfish comparison | The frozen line contains 27 plies and 14 solver choices. It has 54 comparisons at H17 and H19 and 58 raw phases. Every requested horizon completed and each authored root retained the free search's WDL. |
| Material payoff | `…Kg3` ends the authored line with a 200-centipawn gain that survives each immediate legal White reply. The earlier promotion alone gives only a temporary result. |

[Original Lichess puzzle](https://lichess.org/api/puzzle/0470w) · [Pinned Stockfish phases and plan](../../atf-tests/src/test/resources/hard-lessons/training-060-payoff-proof.json) · [Payoff verification](../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java)

## Final position

The retained Syzygy response covers `8/8/8/K3p3/4q2p/6k1/3Q4/8 w - - 4 50`. White is losing and all 25 legal White replies preserve a Black win. The response gives `dtz=-8`, `precise_dtz=-8` and `dtm=-58`. The first defense in the DTZ order is `Qc3+`.

The original guide also records a DTZ-selected demonstration of 22 plies, with the first counter reset at ply eight and a maximum quiet clock of eleven. The retained response here binds the endpoint and its legal replies. [Original record](https://github.com/crististefanita/chess/blob/bf9eb9067d2aeb36640845c4e59920d4057df634/docs/testing/engine/puzzles/pawn-race.md#exact-final-position-confirmation)

[Original tablebase response and request](../../atf-tests/src/test/resources/hard-lessons/training-060-final-syzygy.json) · [Tablebase verification](../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060TablebaseTest.java)

## Receipt integrity

The offline tests bind the parsed JSON facts, so LF and CRLF carry the same evidence. The receipts keep their raw engine phases, engine identity, scores and digests. The tablebase check admits the exact final position and legal reply inventory. [Verification scope](../../docs/testing/engine/puzzles/pawn-race.md#component-and-upgrade-contracts)
