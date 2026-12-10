# Ce poate învăța Native Hard de la Stockfish Lite

Dosar istoric preluat din ghidul publicat. Pentru comportamentul și metoda întreținute, consultați [ghidul](../../../docs/testing/engine/search/hard-stockfish-lessons.md).

[Corecția selectivă](../../../docs/testing/engine/search/hard-selective-repair.md) · [Priorități](../../../docs/feedback/hard.md) · [Protocol A/B](../../../docs/testing/hard-ab-elo.md)

## Identificarea reperului real

```mermaid
flowchart LR
    A["Referință fixată"] -->|motivează| B
    B["O singură ipoteză"] -->|testează| C
    C["Probă cu buget egal"] -->|califică| D["Transfer independent"]
```

<details>
<summary><strong>Legendă — De la referință la probă</strong></summary>

- Înregistrează binarul Stockfish, rețeaua și setările folositoare comparației.
- Schimbă un singur mecanism și compară ferestre complete cu martori.
- Promovarea cere o familie independentă de evaluare.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [NativeMinimaxWindowTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java)
- [StockfishStudyAuditTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAuditTest.java)

</details>

Analiza Chess Lab folosește Stockfish.js 19.0.1, sursa 0d5dd7944f88c817c07a26bc4fb1905d5f9c46d6 și rețeaua NNUE Lite. Lite micșorează evaluatorul/rețeaua, fără a transforma motorul într-un simplu contor material. Compromisul este descris în [README-ul upstream fixat](https://github.com/nmrugg/stockfish.js/blob/0d5dd7944f88c817c07a26bc4fb1905d5f9c46d6/README.md). Identitatea și opțiunile Chess Lab apar în [contractul integrării](../../../web/stockfish.md).

Nu confundați analiza cu [ancora ratingului](native-baseline.md): analiza cere 200k fără limitare de forță, ancora desktop 6k cu UCI_LimitStrength=true/UCI_Elo=1500. Victoria asupra ancorei slăbite nu implică egalitate cu Lite nelimitat. [Opțiuni upstream](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html).

Stockfish combină NNUE antrenat, actualizări incrementale, alpha-beta/PVS ordonat și lucru tactic selectiv. [Documentația evaluării](https://official-stockfish.github.io/docs/stockfish-wiki/Advanced-topics.html#classical-versus-nnue-evaluation) explică milioane de poziții etichetate; [ghidul NNUE](https://official-stockfish.github.io/docs/nnue-pytorch-wiki/docs/nnue.html) descrie trăsături, acumulatori și inferență cuantizată. Bugetul singur nu înlocuiește evaluatorul. Contribuția fiecărui mecanism la diferența Chess Lab cere ablație controlată.

## Experimente ordonate

| Prioritate | Copil Native izolat | Admitere prin componente | Beneficiu măsurat |
|---|---|---|---|
| Prima | Întrebarea suficientă prin limită, în locul scorului exact inutil, fără modificarea veto-ului înghețat | Minimax mic independent, ferestre complete/nule, ordine inversată, cache rece/cald, întreruperea niciodată exactă; câștig strict la același orizont | 056/091/096, opt chei și trasee păstrate; mai puțin lucru, apoi surse excluse și jocuri pereche. |
| A doua | Reutilizare cu context și limite tipizate | EXACT/LOWER/UPPER, orizont și frontieră statică/forțată; istoric/drepturi/ceas/repetiții și contabilizare; controale activ/dezactivat/fără hash | Aceeași calitate cu mai puține noduri sau joc mai puternic la același buget; rezultate separate. |
| Ulterior | Evaluator Native mic antrenat cu profesor verificat | Deduplificare pe familie/sursă înainte de împărțire, surse de evaluare excluse, model/trăsături/ponderi/reper clasic; fără răspunsuri de catalog sau indicii live injectate în joc | WDL pe surse excluse, erori grave, conversia întregii linii și ΔElo pereche declarat separat; memorarea nu dovedește forță. |

Referințe Stockfish 19: [căutare și liniștire](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp), [transpoziții tipizate](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/tt.h), [ordonare](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/movepick.cpp). Sunt surse de studiu, nu certificare a constantelor sau eliminărilor în Chess Lab. Liniștirea interzice stand pat în șah; limita nu este scor exact. Păstrați sacrificiile corecte și evadările liniștite. Nu repetați extensia generală respinsă sub alt nume.

A doua idee are un [copil cu cache pe decizie](../../../docs/testing/engine/search/hard-cache-reuse.md): −8,98% lucru pe catalog și −22,13% pe 24 surse excluse, cu CPU serial limitat ca domeniu. Defectul real de memorie al dovezii a fost reparat în v2 separat. Meciul corectat și regresia moderată training-090 rămân distincte.

[NativeMinimaxWindowTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java) enumeră independent toate ramurile H1–H3 cu evaluatorul comun declarat. PVS/alpha-beta, ferestre nule, câștiguri stricte/egalități și cache cald trebuie să coincidă. Martorii H5 protejează cele trei continuări reale. Nu dovedește evaluator antrenat sau Elo.

## Primul prototip cu limite

Copilul extern bound întreabă [parent-1,parent], păstrând părintele exact și challengerul EXACT/UPPER/LOWER/INCOMPLETE. Doar limita superioară/scorul exact încheiat strict sub părinte poate da veto. Limita nu înlocuiește scorul/PV obișnuit. Orizonturile, nominalizarea 500k și plafonul total 3M rămân.

Focusul consumat păstrează **17 chei, 13 trasee, opt recuperări și 056/091/096**. Toate **53 rădăcini** sunt identice, cu 30.363.333 → 27.850.335 noduri (**−8,28%**). Catalogul de **1.238 trasee** păstrează **1.222/1.193**, fără pierdere față de veto; **2.219 rădăcini identice**, 154.582.272 → 150.499.363 (**−2,64%**). Economia focusului nu se substituie rezultatului general.

Trec **27/27 componente**, inclusiv limite negative, întreruperi, minimax și continuări. Basic/Advanced identice pe **26 contexte/52 apeluri**. Controalele se suprapun; nu sunt acoperire unică agregată, transfer nou, viteză serială sau Elo. Transferul cu mecanism activ și calificarea de joc sunt porți separate.

Rădăcină `SAH_STUDY_ROOT`, .studii/selective-repair/: bound-extension.json, output/bound-grade.json, bound-catalog-grade.json, bound-regression.html. Se păstrează logurile/snapshoturile originale. Trei metode reluate corectează etichete moștenite: întrebarea cu limită nu este două scoruri exacte. Campania de 100 perechi a folosit veto-ul anterior, nu acest prototip.

Un experiment ulterior poate compara modelul Native antrenat cu un evaluator NNUE mic compatibil și atribuit. Căutarea rămâne independentă de mutările profesorului live. Fixați rețeaua/trăsăturile, comparați actualizările incrementale cu reconstruirea și guvernați unitățile/perspectiva/matul. Datele de preantrenare necunoscute nu devin set independent doar prin excluderea YAML local.

## Păstrarea cauzalității și meciului încheiat

Copilul veto a măsurat **ΔElo +204,17 [95% +136,97…+260,49]** pe 100 perechi: 140 victorii/18 remize/37 înfrângeri/5 neterminate. Lucrul mediu **5,45×** dovedește o politică mai puternică și mai scumpă pe acel benchmark; nu izolează avantaj la lucru egal sau Elo absolut. [Rezultat, incertitudine și costuri](../../../docs/testing/engine/search/hard-selective-repair.md#măsurare-pereche-fixată).

Intrările compilate, sursa, contabilizarea și recepțiile candidatului rămân neschimbate. Experimentele noi au rețete/recepții distincte. Prototipul bound nu moștenește Elo. Nu combinați evaluator, ordonare și buget într-un singur rezultat. [Ghidul Fishtest](https://official-stockfish.github.io/docs/fishtest-wiki/Creating-my-first-test.html#contributor-guidelines) recomandă schimbări mici, câte o idee per test.

Catalogul complet este acum regresie consumată. Cereți cazuri noi cu activare reală, replici libere și rezultate complete. PV mai lung, binar mai mic sau noduri egale între motoare nu înseamnă forță comparată. Raportați lucrul, timpul și rezultatul separat, cu intervale și sensibilitatea neterminatelor; problema recuperată nu moștenește ancora Elo veche.

Aceasta este o direcție de cercetare cu un prototip măsurat, nu un model nou antrenat sau motor promovat. Lite deține analiza; Basic/Advanced/Hard rămân adversari Native independenți.
## Istoricul mutărilor liniștite A/B · 2026-12-03

Candidatul cu istoric pentru mutări liniștite a fost respins la verificarea tactică. Păstrează cele două cazuri prioritare ca martori.

<details>
<summary><strong>Configurația experimentului și verdictul</strong></summary>

Experimentul a penalizat alternativele liniștite deja căutate înainte ca altă mutare liniștită să provoace tăierea nodului. A adaptat [ideea de istoric din căutarea Stockfish 19](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp) la istoricul Java din fiecare decizie. Ambele variante au păstrat evaluatorul, orizontul și capacitatea cache-ului. Proba fixă a folosit 44.000 de noduri suplimentare în ambele variante. Cele trei diagnostice au rulat și cu politica adaptivă publicată, cu 100.000 de noduri suplimentare de bază și maximum 200.000.

- Pe 24 de poziții generate din 12 familii rezervate, B a schimbat o mutare. În Nimzo-Indiană, `Nf3` a îmbunătățit scorul așteptat de Stockfish cu 72,5‰ față de `dxe4` la adâncimea 16. Celelalte 23 de alegeri coincid. Toate cele 60 de observații pereche Basic/Advanced păstrează mutarea, adâncimea, nodurile suplimentare și liniile returnate.
- `…e6` în Indiana regelui și `…Re8+` în Scoțiană au rămas ratate la ambele bugete. Stockfish 19 le-a confirmat ca primă alegere liberă la adâncimile 16 și 18. În Ruy Lopez, repertoriul Native furnizează `c3`, iar eroarea replicii comparate aparține fluxului separat de indicii.
- Trasarea live a ajuns la `…e6` la H5 și i-a limitat scorul sub `…Bd7`. La 44k, `…Re8+` a intrat în H6, dar căutarea s-a oprit în ramura ei. Trasarea live a terminat acea ramură sub `…dxc3`. Probele izolate cu fereastră completă ale reperului au clasat tot mai jos rădăcina Stockfish la H6: −250 față de −238 pentru `…e6` / `…Bd7` și −335 față de −20 pentru `…Re8+` / `…dxc3`. Sunt scoruri Native la un orizont diagnostic. Ordonarea singură nu poate schimba preferința acestor comparații complete.
- **Respins la verificarea priorităților.** Câștigul dintr-o singură poziție nu a recuperat niciun caz prioritar. Delta Elo rămâne `NOT_MEASURED`. Extent original, trasările, UCI, scorurile și planul sigilat sunt în `SAH_STUDY_ROOT/studii/2026-12-03-hard-quiet-history/README.md`.

</details>

## Martorul istoric de ordonare

<details>
<summary><strong>Interpretarea martorului istoric de ordonare</strong></summary>

- Studiul liniar înghețat a modificat ordinea și a păstrat alegerile finale în lotul său de transfer tactic.
- Intervalul din partidele pereche include egalitatea. Rezultatul istoric H5/44k rămâne legat de mediul original.
- Păstrează în indexul extern identitatea studiului și martorii deja analizați. Testează familii noi pe profilul live înainte de a susține o creștere de forță.

</details>
