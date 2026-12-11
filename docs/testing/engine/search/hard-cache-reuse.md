# Reutilizarea căutării Native în aceeași decizie

[Lecții Stockfish](hard-stockfish-lessons.md) · [Priorități deschise](../../../feedback/hard.md) · [Protocol de măsurare](../../hard-ab-elo.md)

## Domeniu și contractul cache-ului

```mermaid
flowchart LR
    accTitle: Reutilizarea cache-ului pe decizie
    accDescr: O intrare leagă cheia și adâncimea de un scor exact sau de o limită. Fiecare recitire consumă lucru.
    A["O decizie Hard"] -->|fixează| B
    B["Cheie și adâncime"] -->|stochează| C
    C["Valoare sau limită"] -->|reutilizează| D["Reutilizare taxată"]
```

<details>
<summary><strong>Legendă — Reutilizarea în cadrul deciziei</strong></summary>

- Contextul include istoricul, adâncimea rămasă și semantica frontierei.
- Folosește valoarea exactă sau limita suficientă pentru fereastra cerută.
- Fiecare recitire vizitată se taxează.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [HintFrontierTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java)
- [NativeMinimaxWindowTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java)

</details>

Un candidat poate partaja un cache limitat între căutarea obișnuită Hard și verificările ei din aceeași decizie. Compară reutilizarea activată și dezactivată cu același cod compilat și aceeași politică de căutare.

| Contract | Dovadă păstrată |
|---|---|
| Durată | O singură decizie Hard |
| Responsabil | Rădăcină, istoric, contorul fără progres, repetiții și contextul deschiderii |
| Cheie | Poziție, drepturi și en passant, adâncime, distanță la mat, obiectiv, extensii și frontieră |
| Intrare | `EXACT`, `LOWER` sau `UPPER` |
| Consum | Orice hit vizitat intră în plafonul moștenit |

- **Comparație.** Păstrează bugetul, evaluarea și repertoriul. Basic și Advanced rămân independente de tabel.
- **Fereastră.** Reutilizează o limită doar când răspunde ferestrei cerute. PV-ul afișat are nevoie de dovada lui.
- **Căutare întreruptă.** Copiii terminați pot rămâne utilizabili. Admite doar cadre complete. Reutilizarea între poziții sau partide ar cere normalizarea separată a istoricului și a distanței la mat.

Referințele sunt [contractul de transpoziție](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/tt.h) și [căutarea Stockfish 19](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp). Ideile motivează experimentul; constantele și valorile altui orizont nu devin răspunsuri certificate Chess Lab.

## Calificare

Compară reutilizarea activată și dezactivată cu aceeași politică a motorului. Păstrează vizibile ordinea mutărilor legale, mutarea aleasă, adâncimea completă, linia principală și lucrul taxat. Include căutări la cald, la rece și întrerupte, plus o verificare independentă pe arbori mici.

Folosește o singură capacitate pentru căutare și demonstrarea rezultatului. O verificare separată trebuie să țină cont de intrările deja ocupate. Basic și Advanced rămân martori când schimbarea privește Hard. [Contractul motorului și al candidaților](../../../board/hard-candidates.md)

Pentru un câștig de viteză, repetă măsurarea timpului CPU și a timpului scurs, în rulări noi, pe poziții dense și rare. Dacă se schimbă deciziile, aplică protocolul de transfer independent și partide pe perechi. [Pașii de îmbunătățire](hard-progress.md)
