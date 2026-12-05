# Admiterea în arhiva de învățare

## Pe scurt

Folosește arhiva pentru a reproduce o decizie jucată, a verifica un indiciu sau a alege o poziție de studiu.

| Scop | Începe aici |
|---|---|
| Înregistrarea unei partide noi | [Dovezile obligatorii](#dovezile-obligatorii) |
| Verificarea unei mutări sau linii | [Admitere și calitate](#admitere-și-calitate) |
| Reproducerea unei colecții | [Reproducere și retenție](#reproducere-și-retenție) |
| Calificarea unei schimbări de ordonare | [Studii de ordonare învățată](#studii-de-ordonare-învățată) |

## Dovezile obligatorii

```mermaid
flowchart LR
    Move["Înainte de mutare"] -->|înregistrează| Frame["Hard și indiciu"]
    Frame -->|leagă| Journal["Jurnal înlănțuit"]
    Journal -->|rejoacă| Replay["Verdict integritate"]
    Replay -->|selectează| Oracle["Stockfish H17/H19"]
    Oracle -->|evaluează| Quality["Verdicte calitate"]
    Replay -->|raportează| Report["Extent"]
    Quality -->|raportează| Report
```

<details>
<summary><strong>Legendă — de la mutare la dovadă</strong></summary>

- Albul, negrul, mutările de teorie și mutările Stockfish au fiecare o observație proprie înainte de mutare.
- Colectorul scrie intrarea în jurnal înainte să avanseze tabla. O scriere eșuată păstrează analiza în așteptare și poziția.
- Integritatea verifică sursa și istoricul legal. Stockfish evaluează separat alegerile și liniile înregistrate.

</details>

<details>
<summary><strong>Referințe — jurnal și oracol</strong></summary>

- [Contractul jurnalului](../../../../atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java)
- [Verificări de componentă](../../../../atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java)
- [Benchmarkul arhivei](../../../../atf-tests/src/test/java/ro/atf/chess/LearningArchiveBenchmarkTest.java)
- [Recepția Stockfish](../../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java)

</details>

| Dovadă | Ce leagă |
|---|---|
| Decizia Hard nativ | Sursa și politica, FEN-ul inițial, istoricul legal, culoarea, contoarele, mutarea, adâncimea, nodurile și linia. |
| Indiciul public | Cererea separată de 200.000 de noduri obișnuite, liniile oferite și rezerva de dovadă taxată separat, dacă se folosește. |
| Partida originală | Recepțiile înlănțuite ale mutărilor și adversarului, PGN-ul, planul înghețat și amprentele manifestelor. |

Înregistrează consumul efectiv. Indiciul și decizia nativă se pot încheia sub bugetele lor independente. [Politica de căutare și bugete](../../../board/ai-quality.md)

## Admitere și calitate

| Verdict | Verificare |
|---|---|
| Integritate | Rejoacă toate semimutările în ordine și verifică producătorul și amprentele de încredere. |
| Calitatea mutării native | Compară alegerea nativă înregistrată cu o căutare Stockfish liberă din aceeași poziție. |
| Calitatea indiciului și analizei | Compară fiecare mutare de start oferită, replică ipotetică și poziție finală, în ambele culori. Indiciul public și analiza finală au verdicte distincte. |
| Transfer și Elo | Folosește întâi familii neconsultate, apoi protocolul de partide pereche pentru a măsura forța. |

În aceeași poziție și la același orizont al oracolului, `E = W + D/2` este scorul așteptat în miimi (victorii plus jumătate din remize), iar `L = max(0, E_free − E_forced)` este pierderea. O pierdere mare stabilă înseamnă `L ≥ 150` la H17 și H19. Leagă ambele cereri de același istoric complet, aceeași poziție inițială, același binar și aceleași opțiuni. [Contractul oracolului](../../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java) · [Protocolul ligii](../hard-audit.md#elo-și-partidele-neterminate)

## Reproducere și retenție

1. Ia din indexul colecției externe revizia producătorului, mediul și amprentele de încredere. Deschide o colecție nouă pentru o execuție observată nouă.
2. Păstrează împreună PGN-ul, UCI-ul, jurnalul și analiza originale. Păstrează amprentele care împiedică reutilizarea acelorași poziții când retragi material istoric incomplet.
3. Pune regresiile mici, rejucabile, în fixture-urile proiectului. Ține dovezile complete în arhiva externă.

Pentru o poziție compusă, folosește contoarele FEN inițiale standard până la calificarea restaurării altor contoare. Raportează traseele oprite la un plafon de semimutări ca neterminate.

<details>
<summary><strong>Rulează benchmarkul arhivei</strong></summary>

Setează `$archive`, `$producer`, `$manifestHash` și `$oracleManifestHash` din metadatele originale ale colecției. Alege o cale nouă pentru `$extent` și rulează dintr-un checkout extern.

```powershell
mvn -pl atf-tests -am test '-Dtest=LearningArchiveBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.learning.output=$archive" "-Dchess.learning.revision=$producer" "-Dchess.learning.manifestSha256=$manifestHash" "-Dchess.learning.oracleManifestSha256=$oracleManifestHash" "-Dchess.extent=$extent"
```

</details>

**Revizuirea release-ului.** Pilotul LangGraph compară lista ordonată din planul schema 2 cu diff-ul Git revizuit și verifică XML-ul Surefire original la reluare. Arhiva răspunde de rejucarea PGN/UCI și de verdictele de calitate. [Pilotul LangGraph](../../../release/README.md#pilotul-langgraph)

## Analiza finală și capetele indiciilor

| Observație | Dovadă |
|---|---|
| Partida are un rezultat | `GameReview.analyze` și `review.json` complet, legat de checkpoint-ul final și jurnalul original. |
| Traseul s-a oprit la plafon | `analyzeLine` și statut neterminat. |
| Analiza folosește rezervă de dovadă | Păstrează consumul obișnuit și rezerva când le furnizează recepția. Politica analizei configurează 85.000 de noduri suplimentare obișnuite. |
| Indiciul ajunge la poziția finală afișată | Verifică ultima mutare, capturile legale și apărările liniștite. Un sacrificiu corect rămâne martor pentru linie. |

Păstrează ramurile jucate și recomandate, calificativele și perspectiva scorului. Estimarea locală a unei partide încheiate respectă rolurile jucătorilor. Elo-ul ligii vine din partide pereche. [Politica analizei](../../../../chess-core/src/main/resources/game-review.yaml) · [Auditul analizei](../../../../atf-tests/src/test/java/ro/atf/chess/LearningReviewAudit.java) · [Benchmarkul de după partidă](../../../../atf-tests/src/test/java/ro/atf/chess/LearningPostgameBenchmarkTest.java)

## Reconfirmarea unei capturi cu dama

Păstrează contraexemplul original. Compară indiciul corectat la același orizont complet și cu același domeniu de capturi, cu nodurile efective și fiecare ramură oferită. Adaugă un sacrificiu corect și apărări noi pentru a verifica transferul. [Martori portabili](../../../../atf-tests/src/test/resources/hard-learning-witnesses.yaml) · [Benchmark pe sursa curentă](../../../../atf-tests/src/test/java/ro/atf/chess/HardLearningWitnessBenchmarkTest.java)

## Studii de continuare până la rezultat

| Condiție | Tratare |
|---|---|
| Remiză automată | Folosește repetiția de cinci ori și regula celor 75 de mutări dacă lipsește acțiunea de revendicare. |
| Plafon de diagnostic | Păstrează istoricul, motivul opririi și analiza liniei. |
| O corecție ulterioară de oracol sau de text | Înregistreaz-o cu propria identitate de sursă și păstrează datele originale. |

Compară fiecare semimutare ipotetică și apărare liniștită. Scrie un martor mic al primei pierderi în proiect când acesta poate reproduce regula. [Protocolul indiciilor](../hard-hint-study.md) · [Ciclul documentației](../../documentation-lifecycle.md)

## Admiterea rădăcinii și a liniei complete

- Verifică prima mutare corectată cu recepții exacte, libere și impuse.
- Verifică fiecare semimutare ulterioară de la prefixul ei real și raportează pierderile stabile și verdictele divergente între adâncimi.
- Admite linia când prima mutare trece și nu rămâne nicio pierdere mare stabilă sau divergență nerezolvată între adâncimi. Leagă rezultatul nativ de inventarul complet al oracolului. [Martor negativ](../../../../atf-tests/src/test/java/ro/atf/chess/ScotchPromotionEvidenceTest.java)

## Studii de ordonare învățată

Împarte lotul înainte de antrenare după partida-sursă, transpoziții și familii echivalente la inversarea culorilor. Include alternative corecte și pierzătoare. Măsoară separat ordinea, deciziile complete, apărările și conversia la bugete egale. [Protocolul studiului](hard-puzzle-study.md) · [Priorități deschise](../../../feedback/hard-learning.md)

<details>
<summary><strong>Interpretarea martorului istoric de ordonare</strong></summary>

- Studiul liniar înghețat a modificat ordinea și a păstrat alegerile finale în lotul său de transfer tactic.
- Intervalul din partidele pereche include egalitatea. Rezultatul istoric H5/44k rămâne legat de mediul original.
- Păstrează în indexul extern identitatea studiului și martorii deja analizați. Testează familii noi pe profilul live înainte de a susține o creștere de forță.

</details>
