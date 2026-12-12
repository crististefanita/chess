# Dovezile cursei de pioni

## Pe scurt

Intrările păstrate identifică finalul compus al problemei `training-060`. Redarea sursei, comparația cu Stockfish și confirmarea în baza de finaluri acoperă fiecare o parte definită a lecției. [Lecția și verificările ei](../../docs/testing/engine/puzzles/pawn-race.md)

## Sursă și căutare

| Probă | Observație păstrată |
| --- | --- |
| Redarea sursei | Cele 71 de semimutări ajung la poziția din catalog, cu contoarele ei. Cele șapte semimutări Lichess sunt prefixul exact. Chess Lab compune următoarele douăzeci. |
| Comparația Stockfish finalizată | Linia fixată are 27 de semimutări și 14 alegeri ale rezolvitorului. Include 54 de comparații la H17 și H19 și 58 de faze brute. Toate adâncimile cerute s-au încheiat, iar fiecare mutare aleasă păstrează rezultatul WDL al căutării libere. |
| Câștigul material | `…Kg3` termină linia lecției cu un câștig de 200 de centipioni care rezistă fiecărei replici legale imediate a albului. Prima promovare produce un rezultat temporar. |

[Problema originală Lichess](https://lichess.org/api/puzzle/0470w) · [Fazele și planul Stockfish](../../atf-tests/src/test/resources/hard-lessons/training-060-payoff-proof.json) · [Verificarea finalului lecției](../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java)

## Poziția finală

Răspunsul Syzygy păstrat acoperă poziția `8/8/8/K3p3/4q2p/6k1/3Q4/8 w - - 4 50`. Albul pierde, iar toate cele 25 de replici legale ale lui păstrează victoria negrului. Răspunsul dă `dtz=-8`, `precise_dtz=-8` și `dtm=-58`. Prima apărare din ordinea DTZ este `Qc3+`.

Ghidul inițial consemnează și o demonstrație aleasă prin DTZ de 22 de semimutări, cu prima resetare la semimutarea opt și contorul urcând cel mult la unsprezece. Răspunsul păstrat aici fixează poziția finală și replicile ei legale. [Înregistrarea inițială (EN)](https://github.com/crististefanita/chess/blob/bf9eb9067d2aeb36640845c4e59920d4057df634/docs/testing/engine/puzzles/pawn-race.md#exact-final-position-confirmation)

[Cererea și răspunsul original al bazei de finaluri](../../atf-tests/src/test/resources/hard-lessons/training-060-final-syzygy.json) · [Verificarea bazei de finaluri](../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060TablebaseTest.java)

## Integritatea dovezilor

Testele offline fixează valorile JSON, astfel că LF și CRLF transportă aceleași dovezi. Recepțiile păstrează fazele brute, identitatea motorului, scorurile și amprentele. Verificarea bazei de finaluri acceptă poziția finală exactă și inventarul replicilor legale. [Limitele verificărilor](../../docs/testing/engine/puzzles/pawn-race.md#contracte-de-componente-și-upgrade)
