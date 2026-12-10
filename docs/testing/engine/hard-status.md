# Cum evaluăm profilul Native Hard

[Verificările motorului](README.md) · [Studiile Hard păstrate](../../../artifacts/engine/calibration/README.md)

## Pe scurt

Un puzzle poate scoate la iveală o idee ratată, o comparație cu un alt motor poate ajuta la explicarea ei, iar partidele pereche pot estima efectul asupra forței de joc. Fiecare întrebare are nevoie de dovezi proprii.

```mermaid
flowchart LR
    accTitle: Cum evaluăm îmbunătățirile profilului Hard
    accDescr: Înregistrările de puzzle și partidă dau o poziție, un motor independent ajută la explicarea deciziei, iar pozițiile noi și partidele pereche verifică schimbarea propusă.
    A["Puzzle sau partidă"] -->|alege cazul| B["Poziția originală"]
    B -->|compară| C["Analiza motorului"]
    C -->|testează| D["Poziții noi"]
    D -->|măsoară| E["Partide pereche"]
```

<details>
<summary><strong>Legendă — De la o idee ratată la o schimbare măsurată</strong></summary>

- Păstrăm poziția, regulile aplicabile și mutările care au dus la ea. Poziția și istoricul pot influența fiecare rezultatul.
- Citim analiza motorului independent ca a doua observație. Păstrăm setările și limitele împreună cu observația.
- Cerem poziții noi și replici libere înainte de a afirma că schimbarea se poate generaliza. O afirmație despre forță folosește partide pereche și incertitudinea lor.

</details>

<details>
<summary><strong>Referințe — Puzzle și dovadă</strong></summary>

- [Studiul soluțiilor Hard](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardPuzzleStudyBenchmarkTest.java)
- [Dovada împotriva apărărilor de mat](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeMateDefenseBenchmarkTest.java)

</details>

## Rezultatele problemelor

Rejucarea catalogului înregistrează prima mutare acceptată, traseul scris și etapele acceptate. Problemele de material și cele de mat se pot comporta diferit, așa că le examinăm separat. [Studiul puzzle-urilor](puzzles/hard-puzzle-study.md) explică dovada cu apărări libere și verificarea independentă.

## Instantaneul Elo relativ

Citiți fiecare estimare păstrată alături de ancora, sursa și partidele neterminate din [indexul de dovezi](../../../artifacts/engine/calibration/README.md). [Reperul Native comun](calibration/current-profile-calibration.md) explică măsurarea. [Protocolul pereche](../hard-ab-elo.md) stabilește cum evaluăm un candidat.

## Primele pierderi confirmate din liga păstrată

Pornim de la o partidă încheiată și istoricul original pentru a găsi prima decizie a cărei pierdere se confirmă independent. Păstrăm alternativele și motivele diagnosticului. Alegem ce investigăm mai departe prin [criteriile de promovare Hard](../../feedback/hard.md).

## Verificarea limitată a replicii damei

Verificarea replicii damei arată dacă o linie promițătoare rezistă la o replică liberă. [Testul de componentă](../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/HardQueenReplyTest.java) include alternative mai slabe, politici invalide și context schimbat. Indexul de dovezi păstrează verdictul studiului original.

## Dovezi și studiul următor

Păstrăm cu fiecare studiu identitatea producătorului, poziția, limitele și istoricul complet al observațiilor. O schimbare în motor are nevoie de un principiu șahist care rezistă contraexemplelor și familiilor de deschideri rezervate.

## Cursa calificată a pionului exterior

[Contractul pionului exterior](puzzles/pawn-race.md) explică rolul pionului îndepărtat și urmărește apărarea până la finalul din catalog. Dovada cu replici independente și jocul obișnuit al profilului Hard răspund unor întrebări diferite.
