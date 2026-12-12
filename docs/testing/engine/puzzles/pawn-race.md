# Validarea unei curse de pioni

## Pe scurt

În această lecție promovează ambele tabere. Joacă finalul de dame până când negrul obține un câștig material pe care albul nu îl poate recupera la mutarea următoare.

[Programa tactică](../../../board/quest-curation.md) · [Dovezile păstrate](../../../../artifacts/puzzles/pawn-race-verification.md)

## Comportament corectat

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Termină cursa de pioni după ambele promovări
    accDescr: Pornești din linia originală Lichess, joci ambele promovări și rezolvi problema când avantajul material rezistă următoarei replici legale.
    Lesson["Sursă"] -->|joacă| Queens["Promovări"]
    Queens -->|câștig stabil| Solved["Rezolvată"]
```

<details>
<summary><strong>Legendă — când se acordă rezolvarea</strong></summary>

- `training-060` păstrează poziția inițială, cheia `Kxf2`, locul în clasamentul de dificultate și recompensele salvate. Lecția începe cu linia originală Lichess. Chess Lab compune și verifică extensia.
- Prima promovare schimbă temporar materialul. Lecția trece prin ambele promovări și acordă rezolvarea la `…Kg3`, când avantajul material de doi pioni al negrului rezistă oricărei replici legale imediate a albului, iar poziția rămâne jucabilă.
- Fiecare mutare corectă înainte de final pornește apărarea și ține **Următoarea** blocată. Explicația urmărește mutările și materialul până la final.

</details>

<details>
<summary><strong>Referințe — lecție și verificări</strong></summary>

- [Training060PayoffTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java)
- [Training060TablebaseTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060TablebaseTest.java)

</details>

## Sursa și profesorul

Reia partida originală până la poziția din catalog, cu tot cu contoarele de mutări. Verifică dacă soluția sursă este prefixul exact al liniei lecției. Pentru extensie, compară fiecare mutare cu alegerea liberă a Stockfish la aceeași adâncime finalizată. Păstrează ambele căutări și scorurile originale. [Dovezile sursei și căutării](../../../../artifacts/puzzles/pawn-race-verification.md#sursă-și-căutare)

## Confirmarea exactă a poziției finale

Baza de finaluri dă rezultatul exact al poziției finale cu șase piese și al replicilor legale. Mutările anterioare se verifică prin comparația cu motorul de referință. [Dovada poziției finale](../../../../artifacts/puzzles/pawn-race-verification.md#poziția-finală)

## Contracte de componente și upgrade

| Verificare | Comportament așteptat |
| --- | --- |
| Rezolvi, întrerupi și redeschizi | Apărarea în așteptare reia exact poziția. Ambele promovări apar în explicație. Recompensa se acordă la final. |
| Restaurezi progresul | ID-ul rezolvat și recompensa originală se păstrează. O salvare din finalul vechi se redeschide dintr-o poziție compatibilă. |
| Accepți dovezile | O poziție schimbată, o adâncime lipsă sau o replică inconsistentă sunt respinse. LF și CRLF echivalente păstrează aceleași date JSON. |

[Teste de final și de persistență](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java) · [Upgrade Android semnat](../../android/progress-upgrade.md#proba-de-upgrade-semnat)
