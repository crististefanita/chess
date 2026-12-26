# Cum se calculează analiza partidei

## Pe scurt

Analiza partidei arată ce ai jucat, ce recomandă motorul și cum s-a schimbat evaluarea. Android și Web păstrează local partida, raportul și poziția la care ai rămas în analiză.

| Vreau să… | Încep aici |
|---|---|
| Revăd o partidă încheiată | O deschid din **Partide încheiate**, apoi aleg analiza. [Redeschid raportul salvat](#salvare-și-verificare) |
| Continui calculul după închidere sau restart | Deschid analiza aceleiași partide. [Reiau calculul](#lucru-persistent-pe-fiecare-mutare) |
| Revăd un moment dintr-o partidă în curs sau din studiu | Activez **Analiză AI** într-o partidă cu mutări sau aleg **Analizează toate mutările** pe tabla de studiu. [Navighez în analiză](#navigarea-în-review-și-variantele-recomandate) |

<details>
<summary><strong>Referințe — calcul și proveniență</strong></summary>

- [Furnizorul Stockfish Lite](../../web/stockfish.md) stabilește proveniența comparațiilor, bara de evaluare și graficul mutării selectate. Rapoartele vechi păstrează sursa care le-a produs.
- [Sursele analizei](analysis-sources.md) explică referințele de deschidere și evaluarea statică a redării. [GameReview.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java) calculează categoriile, precizia și cele două linii. Partidele încheiate eligibile pot include Elo.

</details>

## De la partidă la raport

Raportul folosește comparația completă dintre mutarea recomandată și cea jucată, în fiecare poziție. Arhiva poate păstra raportul complet lângă rezultat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la partidă la raportul de analiză
    accDescr: Analiza pregătește comparațiile din mutările jucate. Comparațiile complete alcătuiesc raportul, care se poate salva lângă partida încheiată corespunzătoare.
    Move["Mutări jucate"] -->|furnizează| Work["Compară mutările"]
    Work -->|adună| Pairs["Comparații complete"]
    Pairs -->|alcătuiește| Report["Raport de analiză"]
    Report -->|atașează| Archive["Partidă încheiată"]
```

<details>
<summary><strong>Legendă — din ce se compune raportul</strong></summary>

- Poți analiza o partidă în curs sau o linie de studiu după prima mutare. În partida activă folosești **Analiză AI**.
- Fiecare comparație completă folosește același istoric, motor și adâncime pentru mutarea jucată și cea recomandată.
- Raportul calculează categoriile și precizia. O partidă încheiată eligibilă include și Elo. Raportul se salvează în arhivă doar pentru partida încheiată corespunzătoare.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [StockfishReviewJournal.java](../../chess-core/src/main/java/ro/atf/chess/review/persistence/StockfishReviewJournal.java)
- [ReviewIncrementalPersistenceComponentTest.java](../../atf-tests/src/test/java/ro/atf/chess/review/persistence/ReviewIncrementalPersistenceComponentTest.java)

</details>

- Indexul ECO identifică ultima poziție denumită, inclusiv dacă poziția a fost atinsă prin transpoziție. Separat, marchează prefixul de mutări care urmează efectiv o linie de carte. O mutare din acel prefix primește categoria **De carte** doar dacă pierde sub 100‰ față de recomandare. [Indexul ECO](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningIndex.java)

## Evaluarea unei semimutări

- **Comparații Stockfish.** Înainte de fiecare mutare păstrați FEN inițial și istoricul complet. Comparați recomandarea liberă și rădăcina jucată la cea mai mare adâncime comună încheiată, același build și politică. Doar rândurile exacte complete sunt admise; lotul incomplet, comparația lipsă sau PV ilegală blochează review-ul complet. Păstrați CP/mat, WDL, noduri, adâncime selectivă și timp. Plafonul cerut și lungimea PV nu sunt lucru efectiv sau adâncime încheiată. Android respectă același contract, fără fallback Native.

- **Domeniul Native istoric.** O semimutare aparține unei singure culori. Motorul recuperează poziția și istoricul. La rădăcină identifică remizele automate prin material, repetiție sau numărul de semimutări fără pion ori captură.
- **Plafon Native istoric.** Comparația folosește aceeași adâncime finalizată. Căutarea încearcă de la trei la șase semimutări, cu extensie tactică și 85.000 de noduri suplimentare pe poziție. La întrerupere, rămâne ultima comparație comună încheiată. [Căutarea](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java) · [Configurația](../../chess-core/src/main/resources/game-review.yaml)
- **Continuarea Native istorică.** [Matricea forcing comună](ai-quality.md#regula-forcing-comună-pentru-hint-și-game-review) descrie calificarea extensiei din acel studiu. Modul Stockfish urmează regulile de admitere din primul rând.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    History["Istoric exact"] -->|reia| Pair["Optimă și jucată"]
    Depth["Adâncime comună"] -->|califică| Pair
    Pair -->|compară| Loss["Pierdere"]
    Loss -->|clasifică| Grade["Calificativ"]
    Grade -->|filtrează| Accuracy["Precizie"]
    Pair -->|redă pentru alb| Plot["Scorul jucat"]
```

<details>
<summary><strong>Legendă — traseul scorurilor</strong></summary>

- Ambele rădăcini folosesc aceeași adâncime completă și același furnizor. Pierderea stabilește calificativul.
- Precizia exclude mutările teoretice și forțate. Graficul arată scorul jucat din perspectiva albului.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [GameReview.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java)
- [game-review.yaml](../../chess-core/src/main/resources/game-review.yaml)

</details>

- Scorul intern se raportează la culoarea care mută. Motorul evaluează pozițiile obișnuite în centipioni, iar maturile demonstrabile primesc scoruri extreme. Analiza transformă scorul pe scara 0–1.000, apoi compară cele două valori.

```text
puncte(cp) = rotunjire(1000 / (1 + exp(-cp / 220)))
pierdere = max(0, puncte(recomandare) - puncte(mutare jucată))
```

- De exemplu, dacă recomandarea are +220 cp și mutarea jucată 0 cp, valorile sunt 731‰ și 500‰. Pierderea este **231‰**. Pe grafic, 500‰ înseamnă echilibru. Pentru o mutare a negrului, valoarea desenată este `1000 − puncte(mutare jucată)`, astfel încât partea de sus favorizează mereu albul. Primul punct pornește de la evaluarea recomandării din poziția inițială. [Calcul și grafic](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java) · [Afișarea Android](../../android/app/src/main/java/ro/atf/chess/android/review/GameReviewDialog.java)

- În pozițiile exacte din repertoriul verificat, raportul recomandă replica de repertoriu și evaluează ambele variante la aceeași adâncime încheiată. O linie terminală demonstrată sau o remiză automată la rădăcină păstrează prioritatea. Dacă evaluarea locală a mutării jucate depășește scorul recomandării, pierderea rămâne zero. [Repertoriul](../../chess-core/src/main/resources/ai-repertoire.yaml)

- O frontieră nerezolvată activată poate folosi rezerva `CoachingProof`, contabilizată separat. Plafonul și statusul incomplet rămân separate de bugetul ordinar al analizei și de pornirea H3 moștenită. Păstrați recepția completă de lucru după restart. [Rezervă și contractul scorurilor exacte](ai-quality.md#frontiera-dinamică-de-coaching)

## Categorii și precizie

- Motorul verifică regulile în ordinea de mai jos. Prima regulă aplicabilă stabilește categoria. Pragurile din tabel sunt valorile implicite ale secțiunii `classification` din [game-review.yaml](../../chess-core/src/main/resources/game-review.yaml). Testele de guvernanță verifică valorile, unitățile întregi și ordinea pragurilor. Analizele deja salvate păstrează rezultatul calculat la momentul respectiv. Toate mutările intră în tabel, iar coloana jucătorului rămâne prima dintre cele numerice chiar dacă joacă cu negrul.

| Ordine | Categorie | Condiție |
|---|---|---|
| 1 | De carte | În prefixul ECO, cu pierdere sub 100‰. |
| 2 | Forțată | Există o singură mutare legală. |
| 3 | Strălucită | Scor cel puțin egal cu al recomandării, adâncime de minimum 4, scor jucat de cel puțin 550‰ și sacrificiu acceptat de minimum 200 cp în replica găsită. Mai cere un avantaj de cel puțin 100‰ față de alternativa estimată sau un singur mat demonstrat în căutare. |
| 4 | Excelentă tactic | Scor cel puțin egal cu al recomandării, adâncime de minimum 4, avantaj de cel puțin 100‰ față de alternativă și trecerea pragului evaluat de motor. Recomandarea ajunge la minimum 750‰ cu alternativa sub 700‰ sau la minimum 450‰ cu alternativa sub 400‰. |
| 5 | Cea mai bună | Scorul intern al mutării atinge cel puțin scorul recomandării. |
| 6 | Ocazie ratată | Adversarul tocmai a pierdut cel puțin 100‰, recomandarea ajunge la minimum 750‰, iar mutarea jucată la maximum 550‰. |
| 7–11 | Greșeală gravă, greșeală, imprecizie, bună, excelentă | Pragurile sunt ≥200‰, ≥100‰, ≥50‰, ≥20‰, respectiv sub 20‰. |

- Precizia se calculează separat pentru fiecare culoare, din pierderile mutărilor cu alegere. Mutările de carte și cele forțate sunt excluse.

```text
precizie = rotunjire(100 - suma pierderilor / (10 × numărul de mutări cu alegere))
```

- Cu două mutări eligibile care pierd 231‰ și 50‰, precizia este **86%** după rotunjire. Fără mutări eligibile, câmpul rămâne necompletat. [Clasificarea și agregarea](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java)

## Cum se estimează Elo

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    A["Reper AI"] -->|ancorează| E["Estimare Elo"]
    B["Rezultatul partidei"] -->|informează| E
    C["Minimum 10 decizii"] -->|permite| E
    E -->|produce| D["Valoare și interval"]
    H["Mutări pentru AI"] -->|limitează| F["Precizie și categorii"]
```

<details>
<summary><strong>Legendă — eligibilitatea estimării Elo</strong></summary>

- Reperul configurat al adversarului și rezultatul partidei dau estimarea după zece decizii cu alternative.
- Dacă jucătorul mută pentru adversar, raportul rămâne pozițional și păstrează precizia și calificativele.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [GameReviewPolicy.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReviewPolicy.java)
- [GameReviewTest.java](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewTest.java)

</details>

- Elo estimat folosește rezultatul și reperul profilului AI. Pentru jucător, `s` este 1 la victorie, 0,5 la remiză și 0 la înfrângere. Formula se aplică după minimum zece mutări cu alegere.

```text
p = (1 + s) / 3
diferență Elo = rotunjire(400 × log10(p / (1 - p)))
estimare = Elo de referință + diferență Elo
```

- Rezultatul unic actualizează o distribuție uniformă a scorului așteptat la `Beta(1 + s, 2 − s)`. Afișajul adaugă diferențele Elo din cuantilele 5% și 95% la capetele intervalului reperului AI. De exemplu, o înfrângere contra **Advanced**, cu reper 1461 și suficiente decizii, dă **≈1341 (549–1900)**. Intervalul arată cât de puțină informație oferă o singură partidă. Reperul AI provine din protocolul local de calibrare cu Stockfish. [Calibrarea externă](ai-quality.md#rezultatele-ancorei-externe) · [Configurația](../../chess-core/src/main/resources/game-review.yaml)

## Salvare și verificare

Deschide aceeași partidă din **Partide încheiate**. Un raport utilizabil revine la selecția salvată. Dacă lipsește ori e incompatibil, analiza se pregătește din mutările arhivate.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum redeschizi analiza unei partide încheiate
    accDescr: Arhiva deschide raportul compatibil sau îl pregătește din partida originală. Un marcaj valid readuce mutarea și pasul ales.
    Game["Partidă încheiată"] -->|verifică| Report{"Raport utilizabil?"}
    Report -->|da| Bookmark["Reia selecția"]
    Report -->|nu| Prepare["Pregătește raportul"]
```

<details>
<summary><strong>Legendă — raportul și marcajul</strong></summary>

- **Raportul.** Arhiva păstrează scorurile și liniile partidei salvate. Dacă raportul e deteriorat sau incompatibil, analiza se pregătește din mutările acelei partide.
- **Marcajul.** Ultima salvare reușită reține mutarea, linia, pasul și starea ferestrei **De ce?**. Un marcaj absent sau ilizibil deschide poziția finală. Dacă linia sau pasul salvat nu mai este disponibil, revii la poziția jucată.
- **Înapoi din De ce?** Închiderea explicației păstrează mutarea selectată. Pornirea unei partide noi de la o mutare din arhivă păstrează partida inițială și raportul ei.

</details>

<details>
<summary><strong>Referințe — arhivă și marcaj</strong></summary>

- [Arhiva partidelor](../../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java) · [Controlul arhivei Web](../../web/src/main/web/game-review.mjs)
- [Testele arhivei](../../atf-tests/src/test/java/ro/atf/chess/match/storage/MatchArchiveTest.java) · [Testele marcajului](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewSessionTest.java) · [Verificările pentru partidă și istoric](../testing/README.md#partidă-și-istoric)

</details>

## Navigarea în review și variantele recomandate

Alege o mutare din listă, grafic sau cu săgețile. **De ce?** arată linia jucată și cea recomandată din aceeași poziție. **Înapoi** te readuce la mutarea selectată.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Navighează la mutarea analizată și la liniile ei
    accDescr: Mutarea selectată controlează tabla și raportul. Deschiderea unei linii păstrează mutarea selectată și reține pasul de redare.
    Controls["Listă, grafic, săgeți"] -->|selectează| Cursor["Cursorul analizei"]
    Cursor -->|sincronizează| View["Tablă și raport"]
    Cursor -->|deschide| Replay["Linii comparate"]
    Replay -->|restaurează| Cursor
    Replay -->|salvează| Bookmark["Reper de reluare"]
```

<details>
<summary><strong>Legendă — cursorul și liniile de analiză</strong></summary>

- Lista, graficul și săgețile aleg același cursor. Tabla, raportul și marcajul îl urmează.
- Rejucarea păstrează mutarea sursă și pasul. Înapoi revine la mutarea selectată.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [GameReviewSession.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReviewSession.java)
- [GameReviewGraphParityTest.java](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewGraphParityTest.java)

</details>

<details>
<summary><strong>Detalii despre afișare, comenzi și explicații</strong></summary>

- Review-ul măsoară spațiul util al ferestrei după antet și zonele de sistem. În portret, tabla este cel mai mare pătrat care lasă loc barei de comenzi și începutului raportului derulabil. Într-o fereastră lată, raportul trece lateral când rămâne lizibil și tabla poate crește. Cursorul, indiciul și numele deschiderii se pot schimba fără să deplaseze tabla.

- Săgețile schimbă câte o semimutare, iar comanda **Moment-cheie următor** sare la următoarea poziție marcată. Lista și graficul permit selecția directă. Tabla, notația, categoria, scorurile și markerul graficului urmăresc același cursor. Săgețile se dezactivează la capete. Bara are ținte de 48 dp și etichete accesibile în română și engleză. În ferestre foarte înguste, bara derulează orizontal. Detaliile de scor, graficul, precizia, Elo, comparația și lista mutărilor se derulează împreună.

- Punctele desenate și atingerea folosesc aceeași proiecție orizontală, inclusiv marginile graficului. Atingerea alege semimutarea cea mai apropiată și sincronizează markerul, tabla și evidențierea mutării din listă. Poziția inițială nu are rând în listă. Atingerea în margini selectează poziția inițială sau finală. Comanda de accesibilitate pentru un rând derulează direct până la mutarea cerută, inclusiv într-o partidă lungă.

- Numele deschiderii identificate apare la intrare. Prima navigare sau activarea variantei îl retrage din raport. **Detalii despre deschidere** din meniul de acțiuni afișează la cerere numele și codul ECO.

- Becul deschide linia recomandată direct în review. La o mutare care pierde scor, **De ce?** deschide aceeași fereastră pe tot ecranul ca Teoria deschiderilor. Tabla și săgețile rămân fixe, iar explicația se derulează separat. **După mutare** și **Recomandată** pornesc din poziția anterioară mutării selectate. Prima mutare din **După mutare** este cea din partidă, iar continuarea conține replicile calculate. **Înapoi** revine la mutarea selectată, cu graficul și lista în locul în care erau. [Teoria pe tabla de analiză](openings.md#indicii-de-teorie-pe-tabla-de-analiză)

- Pentru o mutare cu pierdere de scor, explicația folosește liniile validate cu regulile și istoricul poziției. În exemplul `g4`, linia jucată arată `…Qh4#`. La mat prin promovare, explicația numește piesa ajunsă pe ultima linie. La material, compară ramurile la același număr de pași și numește captura care produce cea mai mare pierdere ce persistă până la finalul comparației. Deficitul net descrie întreaga comparație. Când ramura recomandată dovedește un câștig material ratat la același orizont, explicația numește captura și valoarea care rămâne după apărare. Când dovada tactică lipsește, explicația arată evaluarea mutării jucate, evaluarea recomandării și adâncimea comună, din perspectiva culorii care mută. O linie ilegală din cache rămâne indisponibilă. [Proba mutării](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewTimelineTest.java)

- În meniul de acțiuni, **Vezi pe tablă** închide review-ul și mută cursorul activ la semimutarea aleasă. **Reîncearcă mutarea** cere confirmarea continuării din poziția anterioară pentru mutările jucătorului sau pentru ambele culori în studiu. Anularea sau lipsa unui loc liber păstrează analiza la linia și pasul curent. Continuarea confirmată din arhivă deschide o partidă nouă din prefixul original.

- `GameReviewTimeline` validează fiecare mutare și culoare față de sursă. `GameReviewLayout` alege geometria din dimensiunile măsurate. Verificările componentelor și parcursul Android urmăresc sincronizarea, navigarea variantei și păstrarea partidei. [Sanity și Extent](../testing/README.md#partidă-și-istoric)

</details>

<a id="limitările-măsurate-ale-analizei"></a>
## Limitele analizei

Redarea legală verifică mutările din linia afișată. Categoria depinde și de scorurile și politica folosite de raport. O schimbare la indicii și o schimbare de clasificare în analiză cer verificări proprii. [Comparațiile de analiză](../testing/engine/hard-hint-study.md) · [Sursele analizei](analysis-sources.md)

## Lucru persistent pe fiecare mutare

Dacă analiza se întrerupe, redeschide-o pentru aceeași partidă. Motorul pornește de la comparațiile pe care le validează din jurnal și caută doar pentru mutările rămase.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum reiei calculul analizei după o întrerupere
    accDescr: Recuperează comparațiile compatibile din jurnal. Calculează și salvează ce lipsește. Alcătuiește raportul când toate sunt disponibile. Un jurnal complet sare etapa de căutare.
    Game["Partidă și motor"] -->|verifică| Journal["Jurnal verificat"]
    Journal -->|are goluri| Missing["Comparații lipsă"]
    Journal -->|toate gata| Report["Raport complet"]
    Missing -->|salvează tot| Report
```

<details>
<summary><strong>Legendă — ce rămâne după o întrerupere</strong></summary>

- Jurnalul păstrează în ordine comparațiile complete dintre mutarea recomandată și cea jucată. Verifică poziția inițială, istoricul, versiunea și opțiunile motorului. O ramificare păstrează partea comună a istoricului și recalculează mutările schimbate.
- Aplicația afișează progresul după salvarea reușită. O scriere refuzată lasă ultima salvare disponibilă pentru reîncercare. Un calcul pornit pentru o partidă înlocuită nu poate scrie în noua partidă.
- Când toate comparațiile sunt disponibile, raportul le folosește fără căutări noi. Marcajul din raportul arhivat stabilește de unde reiei citirea.

</details>

<details>
<summary><strong>Referințe — recuperare și rejucare</strong></summary>

- [Jurnalul Android și verificarea restartului](../testing/android/apk-review.md#lucru-incremental) · [Jurnalul Web](../../web/game-review.md#reluarea-analizei-unei-partide-arhivate)
- [Testul de persistență Stockfish](../../atf-tests/src/test/java/ro/atf/chess/review/persistence/StockfishReviewPersistenceComponentTest.java) · [Testele de progres Web](../../web/tests/review/review-progress.test.mjs)
- [Dovezile publicate pentru persistență](../../artifacts/game-review/persistence-verification.md)

</details>

<details>
<summary><strong>Stocare, identitatea motorului și programarea analizei</strong></summary>

- **Stocare.** Android scrie `stockfish-work` prin MatchStore. Web folosește un jurnal Lite separat, lângă registrul partidelor. Rămâne salvat jurnalul compatibil cel mai complet. Eliminarea din arhivă șterge partida și lucrul ei salvat. [ReviewJournal](../../chess-core/src/main/java/ro/atf/chess/review/persistence/ReviewJournal.java) · [StockfishReviewJournal](../../chess-core/src/main/java/ro/atf/chess/review/persistence/StockfishReviewJournal.java)
- **Dovezi.** Fiecare comparație păstrează liniile legale, adâncimea comună și lucrul specific sursei. Native păstrează demonstrația efectivă și politicile ei, iar Stockfish păstrează buildul, opțiunile, scorul și lucrul raportat. Reanalizarea explicită cu Stockfish înlocuiește raportul și resetează marcajul, cu același ID și istoric al partidei.
- **Programare.** Colectorul din fundal reunește actualizările rapide. Cererea de analiză finală se alătură lucrului pornit. Închiderea analizei Android oprește calculul ei. Pe tabla de studiu analiza se face la cerere. [Verificarea reutilizării](../testing/README.md#componente-pentru-reutilizarea-analizei)

</details>
