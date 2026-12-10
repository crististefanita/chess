# Native Hard: îmbunătățire controlată și Elo

## Scop și responsabilități

Măsoară adversarul Java într-o comparație înghețată. Stockfish Lite furnizează analiza calculată pe Web și Android. Un proces Stockfish desktop, fixat separat, poate arbitra o mutare jucată sau servi drept ancoră Elo. Fiecare observație își păstrează furnizorul și scopul. [Contractul analizei](../feedback/stockfish-web.md) · [Prioritățile curente](../feedback/hard.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Admiterea comparațiilor Hard
    accDescr: Dovezile de componentă stabilesc dacă un candidat legal merge la transfer sau rămâne diagnostic.
    A["Reper înghețat"] -->|califică| B["Brațe comparabile"]
    B -->|verifică| C["Teste de componentă"]
    C -->|trece| D["Transfer independent"]
    D -->|confirmă| E["Comparație pereche"]
    C -->|FAIL tactic| F["Doar diagnostic"]
```

<details>
<summary><strong>Legendă — Admiterea comparațiilor Hard</strong></summary>

- Brațele păstrează aceleași ipoteze despre sursă, istoric și contabilizare. Identifică singura schimbare verificată.
- Componentele protejează legalitatea, limitele și recepțiile. Verifică familii independente și conversia înaintea duelului de promovare.
- Un candidat legal cu eșec tactic poate intra într-un duel marcat separat ca diagnostic.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [HardMoveAudit](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/evidence/HardMoveAudit.java)
- [NativeMinimaxWindowTest](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java)
- [HardQuestTransferBenchmarkTest](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardQuestTransferBenchmarkTest.java)

</details>

## Înghețarea reperului real

Citește selectorul public din `hard-runtime.yaml`. Valoarea curentă este `LEGACY`. Identifică explicit adaptoarele experimentale și politicile lor. O schimbare de repertoriu cere un reper nou. [Configurația motorului](../../chess-core/src/main/resources/hard-runtime.yaml)

| Îngheață înainte de prima rulare | Înregistrează |
|---|---|
| Sursă și build | Commit, diff local, amprentele sursei și claselor, versiunea Java și adaptorul efectiv |
| Politică de joc | Amprentele YAML și ale repertoriului, capacitatea cache-ului, plafonul de noduri și contabilizarea |
| Comparație | Starturi, familii, ambele culori, limite și regula de oprire |

| Braț | Schimbare | Dovadă |
|---|---|---|
| Reper | Adversarul public înghețat | Mutare, adâncime și cost reproductibile |
| A · viteză | O schimbare de implementare exactă | Mutări legale ordonate, perft și paritate în căutare. Compară alocările, CPU și timpul real în cel puțin patru JVM-uri seriale încălzite, cu ordine alternată. |
| B · forță | Un mecanism de căutare sau evaluare | Limite legale, contraexemple, transfer independent și conversie, apoi duel pereche direct |
| Studiu de buget | Configurație fixă, adaptivă sau la timp egal | Păstrează regimurile separat. Fixează activarea adaptivă înainte de holdout și taxează verificarea, liniile forțate și reluările. |

Testează o combinație ca braț propriu după experimentele individuale. `LEGACY_EXTRA` exclude căutarea comună inițială H3. Declară costul total când l-ai măsurat. Raportează p95 pe stări comparabile și, la buget adaptiv, pe deciziile care au folosit efectiv extensia. [Definiția bugetului](../board/ai-quality.md#buget-adaptiv-în-prim-plan)

## Componente înaintea campaniilor mari

| Întrebare | Verificare focalizată |
|---|---|
| S-a schimbat semantica de căutare? | Compară scorurile exacte și limitele EXACT/LOWER/UPPER cu minimax exhaustiv. Acoperă întreruperea și cache-ul rece, încălzit și dezactivat. |
| Frontiera este legală? | Acoperă șah, legări, atacuri descoperite, en passant, rocadă, remiză, distanța la mat și promovare. Verifică apărările legale la șah sau confirmă matul. Linia forțată întreruptă nu furnizează un scor exact. |
| Se poate refolosi lucrul? | Leagă culoarea, istoricul, drepturile, contoarele, politica și adâncimea rămasă. Validează limita în fereastra curentă. |
| Celelalte niveluri se comportă identic? | Compară mutarea, adâncimea încheiată și nodurile pentru Basic și Advanced. Declară diferențele când unul dintre niveluri intră în scop. |

O refactorizare exactă își dovedește viteza prin măsurători repetabile și paritate. Un experiment separat, la timp egal, măsoară eventualul câștig de forță din timpul economisit.

## Dovezi din probleme și partide

Îngheață familiile de studiu, validare și evaluare finală înainte de arbitraj și reglaj. Ține partida sursă, transpozițiile și inversările de culori în aceeași partiție. Mută o ratare consultată la regresie.

Pentru probleme, raportează separat prima mutare, linia completă, apărările alternative și conversia. Păstrează starea regulilor în verificările Syzygy. O lecție YAML reutilizabilă cuprinde o condiție generală, apărarea optimă, un contraexemplu și dovada pe familii excluse.

<details>
<summary><strong>Dovezi păstrate pentru un studiu de joc și analiză</strong></summary>

| Înregistrare | Legată de același istoric legal înaintea mutării |
|---|---|
| Mutare Native | Rulare, partidă și semimutare, FEN inițial și prefix complet, actor, selector, adâncime încheiată, lucru taxat și decizie |
| Analiză | Observația Lite înaintea mutării și UCI brut, identitatea furnizorului, buildului și rețelei, opțiuni, adâncime atinsă, noduri, scor, WDL și PV legală |
| Arbitraj independent | Căutare liberă și forțată pe mutarea jucată la același orizont încheiat. Păstrează centipionii sau scorul de mat când WDL saturează. |
| Încheiere | Mutarea executată și analiza finală când studiul cere analiza completă. Înregistrează explicit observațiile lipsă. |

Apelează `analyzeBot` o dată pentru decizia Native observată și păstrează raportul original. La rândul Native, mutarea executată coincide cu alegerea auditată. La rândul celuilalt actor, analiza Native este o observație de control. O căutare ulterioară este o dovadă separată.

</details>

Folosește scorul așteptat `E = W + D/2`, în miimi, pentru același arbitru și aceeași culoare la mutare. Pierderea este `max(0, E(liber) − E(jucat))`. Păstrează ambele valori WDL și când căutarea liberă și cea forțată aleg aceeași mutare. Înregistrează separat adâncimea încheiată, adâncimea selectivă și lungimea PV. [Definițiile UCI Stockfish](https://official-stockfish.github.io/docs/stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html)

Grupează primele pierderi verificate după mecanism, frecvență și pierderea WDL cumulată. După trei variante nereușite ale aceluiași mecanism, reia cauza și dovezile înainte de alt reglaj.

## Corectitudine, diagnostic și promovare distincte

| Verdict | Dovadă |
|---|---|
| Blocat | Mutare ilegală, regulă încălcată, limită coruptă sau recepție invalidă |
| Doar diagnostic | Candidat legal cu eșec tactic. Păstrează eșecul lângă orice rezultat din partide. |
| Admis la comparația de promovare | Controalele critice și etapele acceptate sunt păstrate, iar transferul independent și conversia au trecut |
| Promovare, respingere sau rezultat neconcludent | Judecă duelul direct după criteriile înghețate și raportează costul. |

O calibrare nouă descrie adversarul configurat față de ancoră. Progresul candidatului cere un duel direct cu reperul său înghețat.

## Partide pereche și Elo

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Rating pereche din perspectiva candidatului
    accDescr: Fiecare start se joacă în ambele culori. Estimarea pe partide încheiate și sensibilitatea la neterminate se calculează separat.
    A["Start înghețat"] -->|joacă| B["Pereche cu inversare"]
    B -->|estimează| C["ΔElo pe încheiate"]
    B -->|delimitează| D["Limite cu neterminate"]
    C -->|raportează| E["Rezultat raportat"]
    D -->|raportează| E
```

<details>
<summary><strong>Legendă — Rating pereche din perspectiva candidatului</strong></summary>

- Ține împreună ambele culori. Grupează starturile înrudite după familiile declarate pentru sensibilitatea pe familii.
- Estimarea pe încheiate folosește partidele cu rezultat. Anvelopa tratează neterminatele la extremele toate înfrângeri și toate victorii.
- Raportează bilanțul, intervalele și efectul plafonului lângă estimare. Păstrează limitele infinite.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [PairedElo](../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/PairedElo.java)
- [PairedEloResolvedTest](../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/PairedEloResolvedTest.java)
- [NativeHardPairedExchangeTest](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardPairedExchangeTest.java)

</details>

Joacă ambele culori din același start. Comparația inițială completă candidat–reper se planifică pentru 100 de perechi noi și poate fi precedată de un pilot mai mic, stabilit dinainte. Fixează efectul util și regula de oprire înaintea evaluării. Dimensionează confirmarea independentă în funcție de incertitudinea din pilot. [Metodele statistice Fishtest](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html)

| Măsurare | Ce compară |
|---|---|
| Duel direct candidat–reper | Două variante Native cu sursa fixată și o politică de resurse declarată |
| Ligă internă între profiluri | Basic, Advanced și Hard în lotul configurat de `AiLeagueBenchmarkTest` |
| Calibrare externă | Fiecare revizie măsurată contra aceleiași configurații Stockfish fixate. Declară executabilul, rețeaua, opțiunile, lucrul solicitat și observat și hardware-ul. |

### Elo pentru partide încheiate și plafonate

| Măsură | Populație | Calcul |
|---|---|---|
| Punct pe încheiate | Partidele cu rezultat conform regulilor | `p = (W + D/2)/(W + D + L)` |
| Sensibilitate la neterminate | Toate partidele din lotul înghețat | `p_low = (W + D/2)/N` și `p_high = (W + D/2 + U)/N`, unde `N = W + D + L + U` |
| Interval de 95% pe încheiate | Starturi pereche | Reeșantionează perechi întregi și recalculează raportul pentru partidele încheiate. Omite eșantioanele bootstrap cu zero partide încheiate. |
| Incertitudine extinsă | Starturi pereche sau familii declarate | Recalculează ambele extreme pentru fiecare eșantion. Cuantilele inferioară de 2,5% și superioară de 97,5% formează anvelopa. |

Transformă orice scor `p` prin `400 log10(p/(1-p))`. Scorurile 0 și 1 dau limite infinite. `PairedElo.estimateResolved` cere cel puțin două starturi care au fiecare cel puțin o partidă încheiată. Un eșantion insuficient este `NOT_MEASURED` în raportul pereche al candidatului.

Raportează victorii, remize, înfrângeri și neterminate (W/D/L/U), ΔElo pe partidele încheiate cu intervalul său de 95% și sensibilitatea la neterminate. Dacă păstrezi punctul central al limitelor cu neterminate, etichetează-l ca descriptiv. Separă bugetul fix, cel adaptiv și timpul egal. Punctele relative la ancoră țin de configurația fixată. [Modelul Stockfish pentru meciuri pereche](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html#engine-match-modeling)

## Rezultat auditabil și decizie

Publică în Extent rândurile originale așteptat, observat și verdict. Leagă dovada de sursă, rulare și istoric. Păstrează indexul studiului, PGN-urile complete și jurnalul rejucabil sub `SAH_STUDY_ROOT`, împreună cu înregistrările brute de arbitraj și analiză necesare reproducerii. [Verificarea recepțiilor de ligă](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/league/HardLeagueAuditTest.java)

Consemnează reperul și candidatul, schimbarea, verdictele de regresie și transfer, conversia, bilanțul W/D/L/U, ΔElo cu incertitudine sau `NOT_MEASURED`, lucrul taxat și p95. Scrie decizia și criteriul care a determinat-o. Calificarea APK aparține procesului de release.
