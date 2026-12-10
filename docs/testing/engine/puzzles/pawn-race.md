# Validarea unei curse de pioni

[Curriculum tactic](../../../board/quest-curation.md) · [Diagnosticul independent](../search/hard-continuation-copies.md#regresie-reală-și-referință-curriculară-nepotrivită)

## Comportament corectat

```mermaid
flowchart LR
    A["Lecție originală"] -->|extinde| B
    B["Extensie revizuită"] -->|auditează| C
    C["Replay H17/H19"] -->|confirmă| D
    D["Rezultat final Syzygy"] -->|protejează| E["Teste de migrare"]
```

<details>
<summary><strong>Legendă — Dovezile lecției</strong></summary>

- Prefixul original, ID-ul și cheia rămân legate de lecție.
- Stockfish evaluează pas cu pas continuarea publicată.
- Rezultatul Syzygy exact acoperă poziția finală cu șase piese.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [Training060PayoffTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java)
- [Training060TablebaseTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060TablebaseTest.java)

</details>

training-060 păstrează ID-ul, FEN-ul, cheia Kxf2, poziția în dificultate și recompensele salvate. Vechiul final de trei semimutări Kxg2 pierde conform comparațiilor H17/H19 păstrate. Corecția folosește soluția Lichess originală de șapte semimutări, Kxf2 b5 e4 b6 e3 b7 e2, apoi o extensie Chess Lab de douăzeci de semimutări verificată separat; extensia nu este atribuită Lichess.

Ambele tabere promovează. Promovarea albului inversează temporar materialul; cea neagră restaurează doar un pion. Lecția continuă în finalul de dame până la ...Kg3 și **+200 cp material real**, păstrat după orice replică albă legală imediată, cu jocul încă activ. Obiectivul general material închis rămâne.

Linia are 27 semimutări/14 decizii ale rezolvitorului. Intermediarele corecte programează apărarea legală și mențin Next blocat. Promovarea etapei cinci nu acordă rezolvare prematură. Explicația finală reia promovările și materialul real, fără a prezenta dama temporară drept câștig dovedit.

## Sursa și profesorul

[Răspunsul Lichess 0470w](https://lichess.org/api/puzzle/0470w), PGN-ul complet și istoricul UCI independent sunt fixate în resurse. Cele 71 semimutări sursă ajung la FEN-ul neschimbat, cu ceasuri; cele șapte mutări originale sunt prefix exact.

Extensia a fost descoperită cu Stockfish 19 fără limitare. După înghețare, o repetare independentă a auditat **toate 27 mutări la H17/H19**, cu replici libere la același orizont: **54 comparații** păstrează WDL-ul profesorului și **58 faze brute** acoperă rădăcini libere și forțate separat. Toate orizonturile au terminat. Alegerile negre păstrează victoria estimată; apărările albe păstrează rezultatul liber. Sunt estimări la orizont complet, nu tablebase sau Elo Native.

hard-lessons/training-060-payoff-proof.json păstrează planul, motorul, istoricele/ceasurile, rolurile, scor/WDL/PV, UCI brut, hashuri și încheierea. Pinul verifică semantica JSON pentru portabilitate LF/CRLF; faptele alterate sunt respinse. Hashurile originale ale octeților rămân legate de fazele externe. Martorul vechiului final pierzător rămâne imuabil.

## Confirmarea exactă a poziției finale

Syzygy confirmă rezultatul poziției finale cu șase piese pentru toate apărările legale. DTZ măsoară distanța până la resetarea contorului.

<details>
<summary><strong>Poziția finală exactă și continuarea verificată</strong></summary>

Reluarea independentă ajunge la FEN cu șase piese 8/8/8/K3p3/4q2p/6k1/3Q4/8 w - - 4 50. [API Lichess Syzygy](https://tablebase.lichess.ovh/standard?fen=8%2F8%2F8%2FK3p3%2F4q2p%2F6k1%2F3Q4%2F8%20w%20-%20-%204%2050) răspunde **loss pentru alb**, dtz=-8, precise_dtz=-8, dtm=-58. Toate cele 25 mutări albe duc la win pentru negru. Prima apărare optimă DTZ este Qc3+. Ceasul de patru semimutări permite evenimentul de resetare; nu este blessed loss.

[Contractul API](https://github.com/lichess-org/lila-tablebase#http-api) separă DTZ de distanța la mat. Linia DTZ se reia independent în 22 semimutări legale până la mat negru; resetarea este la opt, ceas maxim unsprezece. Nu pretinde mat forțat în 22 contra apărării optime pentru distanța la mat.

hard-lessons/training-060-final-syzygy.json fixează semantic răspunsul și contextul. [Training060TablebaseTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060TablebaseTest.java) adaugă două componente pentru FEN/ceasuri, inventarul legal, categorie/DTZ, LF/CRLF și negative cu FEN/categorie/distanță schimbate. Confirmă doar poziția finală cu șase piese; cursa anterioară păstrează domeniul H17/H19. Nu implică tablebase inițial sau Elo.

</details>

## Contracte de componente și upgrade

[Training060PayoffTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java) verifică:

- ID/FEN/cheie/ordine stabile și prefixul autentic înaintea extensiei etichetate.
- Indiciu legal în fiecare etapă, restart cu apărare în așteptare și următoarea tablă exactă.
- Ambele promovări, fără rezolvare prematură, material final +200 și toate apărările imediate.
- Respingerea vechiului Kxg2, rulărilor/pozițiilor/ceasurilor/mutărilor substituite, orizonturilor lipsă și WDL inventat; LF/CRLF echivalent rămâne portabil.
- ID-urile rezolvate, recompensa exact o dată, prefixul inițial nerezolvat și revenirea sigură din vechiul final salvat.

Catalogul material complet verifică toate liniile cu pragul +200 existent și dovezile independente ale cheii la orizont scurt. Nu schimbă căutarea adversarului, furnizorul analizei, obiectivul global, punctajul sau numărul problemelor.

Rădăcină `SAH_STUDY_ROOT`, colecție .studii/cache-reuse/. curriculum-evidence/ păstrează descoperirea/profesorul înghețat; curriculum-build/ păstrează buildurile JVM, reproducerea roșie și Extent corectat. APK, browser și Android sunt în afara acestei curări.
