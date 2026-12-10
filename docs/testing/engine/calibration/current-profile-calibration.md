# Profilurile Native: reperul comun

[Calibrarea motorului](README.md) · [Dovezile reperului Native](../../../../artifacts/engine/calibration/README.md)

## Pe scurt

Basic, Advanced și Hard joacă ambele culori din aceleași poziții inițiale, împotriva unui singur adversar de referință configurat. Păstrarea acestor condiții face mai ușoară comparația între cele trei profiluri Native.

```mermaid
flowchart LR
    accTitle: Cum comparăm profilurile Native
    accDescr: Pozițiile comune produc perechi cu culori inversate împotriva aceleiași ancore. Un eșantion separat păstrează indiciile și analiza finală.
    A["Deschideri comune"] -->|inversează| B["Partide Native"]
    B -->|rezumă| C["Rating relativ"]
    B -->|alege dinainte| D["Lot cu indicii"]
```

<details>
<summary><strong>Legendă — Reperul comun și lotul cu indicii</strong></summary>

- Motorul desktop joacă rolul adversarului. Stockfish Lite oferă indicii și analiza finală pentru un lot ales înainte de joc.
- Partidele încheiate determină estimarea centrală. Partidele neterminate rămân vizibile în analiza de sensibilitate.
- Rejucarea catalogului arată unde a ratat profilul o mutare. O schimbare a catalogului poate modifica totalul independent de felul în care joacă profilul.

</details>

<details>
<summary><strong>Referințe — Rating și rejucare</strong></summary>

- [Calculul ratingului](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/AiProfileRating.java)
- [Cititorul de dovezi](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/observations/AiProfileEvidence.java)

</details>

## Când folosim fiecare rezultat

| Întrebare | Dovada potrivită |
|---|---|
| Cum au jucat cele trei profiluri împotriva ancorei? | Reperul Native pentru sursa măsurată, cu incertitudinea lui |
| Crește forța după o schimbare de cod? | O [comparație pereche a candidatului](../../hard-ab-elo.md) pe poziții rezervate |
| E pregătită o partidă pentru studiu? | Observațiile originale, indiciile și analiza completă conform [contractului de admitere](../puzzles/learning-archive.md) |

## Reproducerea reperului

1. Fixăm sursa, politicile, binarele și deschiderile înainte de joc. Alegem dinainte partidele care vor primi indicii.
2. Păstrăm deciziile originale, schimburile UCI și fișierele PGN. O continuare tehnică pornește din prefixul exact și consemnează separat noua sesiune de motor.
3. Rejucăm mutările legale și rezultatele finale, apoi recalculăm verdictele puzzle-urilor și intervalul pe familii. Culorile lipsă, duplicatele sau înregistrările străine sunt eșecuri de audit, iar o partidă neterminată nu intră în scorul partidelor încheiate.

[Verificările de rating](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/AiProfileRatingTest.java) · [Cititorul de dovezi](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/observations/AiProfileEvidence.java) · [Metoda celor patru profiluri](four-profile-calibration.md)
