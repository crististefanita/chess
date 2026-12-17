# Hard evită fortăreața din colț

## Pe scurt

În acest final din Antrenament 081, negrul trebuie să păstreze pionul de margine și să împiedice schimbul care îi oferă albului remiza. Hard verifică mutarea liniștită de nebun care pregătește captura pe b3.

```mermaid
flowchart LR
    accTitle: Nebunul împiedică fortăreața din colț
    accDescr: Mutarea regelui permite schimbul care duce la remiză. Mutarea nebunului acoperă schimbul și păstrează avantajul.
    King["Regele merge la e3"] -->|permite| Exchange["Albul poate remiza cu b3"]
    Bishop["Nebunul merge la d5"] -->|pregătește| Capture["Nebunul poate captura pe b3"]
```

<details>
<summary><strong>Legendă — cele două planuri</strong></summary>

- **Mutarea regelui.** În baza de finaluri cu șapte piese, b3 este singura apărare care remizează după Re3.
- **Mutarea nebunului.** Nd5 este singura mutare câștigătoare din poziția de plecare. După b3, pionul de pe coloana a apără captura nebunului.

</details>

| Verificare | Rezultat |
| --- | --- |
| Rejucare proaspătă contra Stockfish Lite | Hard alege Nd5 și câștigă finalul în 37 de semimutări. Motorul anterior a ales Re3 și a câștigat în 145 de semimutări. Lite caută 250.000 de noduri pe mutare în ambele partide. |
| Transfer | Hard găsește aceeași apărare la oglindirea coloanelor, la inversarea culorilor și la ambele transformări împreună. |
| Buget de căutare | Motorul compară la aceeași adâncime fiecare mutare de rege aflată la egalitate și contabilizează căutarea în limita existentă a lui Hard. |
| Catalogul de Antrenament | Ambele versiuni rezolvă 76 din cele 114 trasee și aleg aceleași mutări în catalog. |
| Elo pe perechi | Candidatul obține 7 victorii, 4 remize și 7 înfrângeri față de `origin/main`. Ambele partide din perechea rămasă au atins limita de semimutări. Estimarea pentru cele nouă perechi încheiate este de 0 Elo. |

[Rejucare și verificarea pozițiilor](hard-bishop-fortress.json) · [Test de componentă](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardBishopCornerDefenceTest.java)
