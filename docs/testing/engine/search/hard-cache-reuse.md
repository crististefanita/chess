# Reutilizarea căutării Native în aceeași decizie

[Lecții Stockfish](hard-stockfish-lessons.md) · [Priorități deschise](../../../feedback/hard.md) · [Protocol de măsurare](../../hard-ab-elo.md)

## Domeniu și contractul cache-ului

```mermaid
flowchart LR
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

Prototipul folosește un singur LRU comun de **22.000 de intrări** pentru căutarea obișnuită Hard și confirmările selectate din aceeași decizie. Compară același cod compilat cu `hard-search-reuse.yaml` activat și dezactivat, la aceeași politică.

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

## Primul prototip măsurat

Catalogul înghețat de **1.238 trasee**, anterior corecției training-060, păstrează **1.222 chei / 1.193 trasee**, fără pierderi anterior acceptate, inclusiv 056/091/096 și cele opt recuperări. Pe **2.219 contexte**, lucrul suplimentar scade 150.499.363 → 136.987.390 (**8,98%**). Lotul consumat de 53 de contexte economisește 13,89%, dar este alt eșantion. Dezactivarea reproduce integral cele 53 de observații. Basic/Advanced sunt identice pe 26 contexte/52 apeluri.

Cele 24 de partide sursă Lichess noi exclud lotul precedent și pozițiile catalogului. Toate rădăcinile sunt identice, cu 4.362.349 → 3.397.024 noduri (**22,13%**). Cele **100 faze exacte H17/H19** includ rădăcini libere, jucate și de autor. Pierderea WDL H19 este 62,69‰ pentru ambele brațe. Este dovadă de primă alegere pe surse excluse, nu conversie sau Elo.

Patru JVM-uri seriale ABBA, câte trei încălziri nemăsurate și două repetări per braț: CPU al firului −18,44%, CPU al procesului −11,91%. Sunt observații pe o singură VM; nu califică viteza generală sau Android. Nodurile, CPU și forța de joc sunt rezultate distincte.

Trei contexte anterior neacceptate schimbă rădăcina. Cele **18 faze suplimentare** păstrează victoria în tactic-059; training-081 pierde cu ambele. În training-090, WDL se înrăutățește cu **86,5/109,5‰**, ambele ratând ...Rxh3+. Nondegradarea strictă rămâne FAIL, chiar sub pragul predeclarat de 150‰; meciul diagnostic nu promovează motorul.

## Limita corectată a memoriei dovezii

Revizia a găsit o eroare: dovada promovării scădea mărimea vechiului tabel local, gol când fazele foloseau tabelul comun. Cache-ul populat putea primi încă un buget complet. Componenta reală reproduce **22.000 în loc de 21.980**; raportul original păstrează șapte succese și eșecul.

Copilul v2 scade ocuparea comună reală; dezactivarea păstrează comportamentul local. **22 de componente** trec, cu certificat real, întreruperi, ferestre exacte/limite, minimax independent și continuările protejate. Alte **53 apeluri Native** reproduc observațiile prototipului.

Delta este limitată la PawnPushProof.eligible. Niciunul dintre cele 2.219 contexte înghețate și cele 24 de rădăcini sursă nu activează ramura. Dovezile vechi sunt moștenite prin această diferență verificată, nu redenumite 1.238 rulări v2. Ramura eligibilă este executată în componentă; CPU rămâne măsurarea prototipului original.

Prima lansare pereche a fost oprită înaintea reglajului: două rezultate și patru prefixe neterminate, 213 cadre rejucate fără defecte, fără Elo. Rularea v2 a fost apoi oprită la **100 de jocuri auditate**: 11.139 cadre fără defecte, 94 rezultate și șase neterminate; 49 perechi complete și două starturi singulare. Nu este lotul de 100 de perechi; **ΔElo nu este măsurat**. Cinci rezultate ulterioare sunt păstrate separat și excluse. Nu există worker activ și campania nu se reia.

## Audit și decizia rămasă

Rădăcina este `SAH_STUDY_ROOT`, colecția .studii/cache-reuse/. cache-plan-v1/v2.json fixează intrările; output/catalog-grade.json, transfer-grade.json, changed-grade.json și cost-grade.json păstrează observațiile. admission-v2.json separă controalele reale de moștenire și păstrează regresia moderată. Campania abandonată, eroarea FEN și defectul inițial de memorie rămân vizibile.

Rularea este închisă la 100 de jocuri, sub cele 100 de perechi/200 planificate. Comparatorul rămâne părintele cu limite tipizate și cache dezactivat. Nu estimăm ΔElo din prefixul asimetric, nu moștenim Elo-ul altui copil și nu calificăm Android. Registrele fără indicii Lite și analiză finală sunt excluse din învățare. O cohortă nouă cere autorizare explicită.

[Cursa pionilor](../puzzles/pawn-race.md) închide separat un defect de curriculum, păstrând ID/progres și obiectivul +200. Linia mai lungă nu rescrie catalogul înghețat sau dovedește joc Native mai puternic.
