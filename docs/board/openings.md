# Deschideri

## Pe scurt

Deschide **Studiu → Deschideri** ca să exersezi o lecție cu explicații. Pentru o poziție proprie sau pentru a compara continuări, folosește Tabla de analiză.

[Alege o lecție](#alege-o-lecție) · [Consultă istoricul lecției](#consultă-istoricul-lecției) · [Urmărește o variantă pe tabla de analiză](README.md#urmărește-o-variantă-și-revino)

## Alege o lecție

Alege lecția și culoarea cu care vrei să joci. Culoarea aleasă stă jos, iar aplicația joacă replicile din lecție.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la catalogul deschiderilor la lecție
    accDescr: Alege o linie și joacă cu albele sau cu negrele. Joacă mutarea din lecție și urmărește replica pe tablă.
    Openings["Deschideri"] -->|alege| Lesson["Alege lecția"]
    Lesson -->|alege culoarea| Side["Albele sau negrele"]
    Side -->|începe| Play["Joacă lecția"]
```

<details>
<summary><strong>Legendă — cum joci lecția</strong></summary>

- Titlul arată deschiderea și varianta. Textul de sub tablă explică mutarea și planul pe care îl pregătește.
- Joacă pe tablă mutarea predată pentru a primi replica din catalog. O mutare legală din altă variantă păstrează pasul curent. Săgeata înainte poate juca următoarea mutare din lecție. Dacă replica e în pauză, apasă din nou săgeata sau alege **Continuă lecția**.
- **Indiciu lecție** marchează piesa. **Arată mutarea** adaugă săgeata și explică mutarea predată. Atinge destinația marcată ca să joci mutarea.

</details>

<details>
<summary><strong>Referințe — lecție și sursă</strong></summary>

- [Starea lecției](../../chess-core/src/main/java/ro/atf/chess/opening/study/OpeningLesson.java) · [Testele lecției](../../atf-tests/src/test/java/ro/atf/chess/opening/study/OpeningLessonTest.java)
- [Comenzile lecției Web](../../web/src/main/web/study-openings.mjs)

</details>

<details>
<summary><strong>Lecțiile și planurile lor</strong></summary>

| Lecție | Poziția studiată | Ideea urmărită |
|---|---|---|
| Partida italiană | Giuoco Pianissimo, C54 | Centrul susținut de c3 și d3, dezvoltarea și rocada. [Chess.com](https://www.chess.com/openings/Italian-Game) |
| Partida spaniolă | Varianta închisă cu 6.d3, C84 | Presiunea pe calul de pe c6 și consolidarea pionului e4. [Chess.com](https://www.chess.com/openings/ruy-lopez-opening) · [Linia C84 în catalogul Lichess](https://github.com/lichess-org/chess-openings/blob/master/c.tsv#L1193) |
| Apărarea Caro–Kann | Avans, varianta Short, B12 | Nebunul iese înainte de e6, apoi negrul atacă baza lanțului de pioni. [Chess.com](https://www.chess.com/openings/Caro-Kann-Defense-Advance-Variation) · [Linia Short în catalogul Lichess](https://github.com/lichess-org/chess-openings/blob/master/b.tsv#L302) |
| Gambitul damei refuzat | Apărarea ortodoxă, D63 | Negrul susține d5 și dezvoltă piesele de pe flancul regelui. [Chess.com](https://www.chess.com/openings/Queens-Gambit-Declined-Orthodox-Defense) |
| Apărarea siciliană | Najdorf, B90 | Schimbul pionului c pentru pionul d și controlul câmpului b5 cu a6. [Chess.com](https://www.chess.com/openings/Sicilian-Defense-Open-Najdorf-Variation) |
| Partida scoțiană | Atacul Blackburne, C45 | Deschiderea rapidă a centrului și presiunea asupra calului de pe d4. [Chess.com](https://www.chess.com/openings/Scotch-Game) · [Linia Blackburne în Lichess](https://github.com/lichess-org/chess-openings/blob/master/c.tsv#L753) |
| Apărarea franceză | Avans, C02 | Albului îi revine spațiul de pe e5, iar negrul atacă baza d4 cu c5. [Chess.com](https://www.chess.com/openings/French-Defense-Advance-Variation) · [Linia cu 6.a3 în Lichess](https://github.com/lichess-org/chess-openings/blob/master/c.tsv#L60) |
| Apărarea scandinavă | Varianta clasică, B01 | Dezvoltare cu tempo asupra damei și eliberarea nebunului cu Bf5. [Linia clasică în Lichess](https://github.com/lichess-org/chess-openings/blob/master/b.tsv#L95) |
| Sistemul Londonez | Împotriva fianchetto-ului, A48 | Bf4 înainte de e3 și dezvoltarea pentru rocada ambelor părți. [Chess.com](https://www.chess.com/openings/London-System) · [Linia cu Be2 în Lichess](https://github.com/lichess-org/chess-openings/blob/master/a.tsv#L642) |
| Deschiderea engleză | Patru cai și fianchetto, A29 | Controlezi d5 cu pionul c și răspunzi la ruptura centrală înainte de rocada albului. [Linia cu Nb6 în Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/a.tsv#L453) |
| Deschiderea catalană | Catalana deschisă, linia clasică, E05 | Dezvolți nebunul pe g2 și faci rocada înainte de a decide cum recuperezi pionul de pe c4. [Linia clasică în Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/e.tsv#L17) |
| Apărarea Nimzo-indiană | Clasică, apărarea Keres, E32 | Negrul leagă calul de pe c3, iar albul pregătește recaptura cu dama pentru a păstra structura de pioni. [Linia Keres în Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/e.tsv#L169) |
| Siciliana Alapin | Apărarea Barmen, linia modernă, B22 | Albul pregătește d4 prin c3, iar negrul răspunde din timp cu d5. [Linia Barmen în Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/b.tsv#L451) |
| Apărarea est-indiană | Aronin–Taimanov, E97 | Centrul larg al albului, contraatacul cu e5 și poziția închisă după d5. [Linia Aronin–Taimanov în Lichess](https://github.com/lichess-org/chess-openings/blob/master/e.tsv#L358) |

</details>

## Consultă istoricul lecției

Folosește săgețile de deasupra tablei sau atinge bara de progres pentru a reveni la o poziție jucată. **Înapoi** te readuce la pasul curent al lecției. Alege **Rejoacă de aici** ca să exersezi din nou de la poziția anterioară.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Revino la o poziție jucată și alege cum continui
    accDescr: Istoricul arată poziția anterioară și pune în pauză replica în așteptare. Înapoi revine la poziția curentă. Rejoacă de aici reia exercițiul din poziția afișată.
    Lesson["Lecție în curs"] -->|consultă| History["Poziție jucată"]
    History -->|Înapoi| Current["Pasul curent"]
    History -->|reia lecția| Restart["Rejoacă de aici"]
```

<details>
<summary><strong>Legendă — două moduri de revenire</strong></summary>

- Poziția aleasă în istoric arată mutarea și explicația ei. Cât timp consulți o poziție anterioară, replica în așteptare stă în pauză și tabla rămâne pentru consultare.
- **Înapoi** revine la pasul curent și păstrează mutările jucate. **Rejoacă de aici** păstrează mutările până la poziția afișată și te lasă să exersezi de acolo.
- La final poți parcurge linia cu săgețile sau poți exersa din nou lecția.

</details>

<details>
<summary><strong>Referințe — istoricul lecției</strong></summary>

- [Starea lecției](../../chess-core/src/main/java/ro/atf/chess/opening/study/OpeningLesson.java) · [Verificările de istoric și reluare](../../atf-tests/src/test/java/ro/atf/chess/opening/study/OpeningLessonTest.java)

</details>

<details>
<summary><strong>Comenzile lecției și analiza calculată</strong></summary>

- Pe aceeași fereastră, tabla păstrează poziția și dimensiunea când parcurgi mutările. Progresul și butoanele își rezervă înălțimea, iar **Indiciu lecție**, **Continuă lecția** și **Rejoacă de aici** folosesc același loc.

- **Analiză AI** evaluează poziția afișată, inclusiv în istoric și la finalul lecției. Scorul, bara și prima recomandare apar împreună dintr-o singură analiză încheiată. Becul monocrom folosește aceeași nuanță verde activă ca jocul AI și parcurge continuările disponibile fără o nouă căutare. Ascunderea și reafișarea AI în aceeași poziție reutilizează rezultatul; schimbarea poziției îl șterge, iar un răspuns întârziat nu poate înlocui cadrul nou. Indiciul lecției își păstrează propria mutare evidențiată. Când sugestia AI coincide cu mutarea ta din lecție, o poți juca atingând destinația. O sugestie diferită apare etichetată drept variantă AI. [Politica indiciilor AI](ai-quality.md)

</details>

## Dovezi pentru fluxul deschiderilor

Folosește aceeași lecție, culoare și poziție din istoric când compari JVM și Web. Verifică aserțiunile originale din Extent pentru comanda afectată. [Calificarea pe platforme](../testing/android/ui-promotion.md)

[Dovezile pentru deschideri și tablă de analiză](../../artifacts/study/openings-analysis-verification.md)

<details>
<summary><strong>Selectori JUnit și comparații Extent</strong></summary>

<!-- chess-pair: example -->
```text
opening-lesson
ro.atf.chess.opening.study.OpeningLessonTest#onlyTheAuthoredMoveStartsTheLessonReply(ro.atf.chess.audit.Checks)
A legal alternative cannot advance the lesson
The authored move commits the first position
The authored move makes the scripted reply available

lesson-hint
ro.atf.chess.opening.study.OpeningLessonTest#lessonHintCuesRevealThePieceThenTheAuthoredMove(ro.atf.chess.audit.Checks)
The first lesson hint reveals only e2
Show move reveals the e2 to e4 arrow

lesson-replay
ro.atf.chess.opening.study.OpeningLessonTest#reviewingPausesPendingRepliesAndReplayingStartsAtTheSelectedPosition(ro.atf.chess.audit.Checks)
A reviewed position requires explicit replay
A queued reply cannot fire while reviewing
Replaying from the middle preserves the selected two-move prefix
The learner can replay Nf3 from the restored prefix
```

</details>

## Configurarea lecțiilor

- **Ordine și identitate.** Ordinea din `openings.yaml` stabilește ordinea din meniu. Fiecare lecție are ID stabil, cod ECO, sursă HTTPS, titlu, variantă și plan în română și engleză.
- **Mutări și idei.** În `line`, fiecare pas conține mutarea UCI și ideea în ambele limbi. Pentru rocadă se declară mutarea regelui, de exemplu `e1g1`.
- **Validare.** Motorul reia toate mutările de la poziția inițială și indică lecția și pasul dacă găsește o mutare ilegală. [Catalogul YAML](../../chess-core/src/main/resources/openings.yaml)
- **Adăugarea unei linii.** Verificați codul ECO și mutările din sursă. Explicați ce schimbă mutarea pe tablă și ce plan pregătește. Păstrați ID-ul la editarea textului și adăugați o intrare distinctă pentru o variantă nouă.
- **Verificarea schimbării.** Rulați suita de componente pentru ambele culori și proba Android pentru navigare, rejucare și indicii. [Setul ECO Lichess](https://github.com/lichess-org/chess-openings) · [Strategia de testare](../testing/README.md#deschideri)

## Indicii de teorie pe tabla de analiză

Becul de pe [Tabla de analiză](README.md#tablă-de-analiză) caută continuări pentru poziția exactă, inclusiv drepturile de rocadă și en passant. Căutarea se repetă după mutări și când revii la o poziție anterioară.

| Când poziția are… | Becul oferă |
|---|---|
| Lecții aplicabile din catalog | Până la trei linii explicate, în ordinea catalogului. Liniile cu aceeași primă mutare își păstrează continuările distincte. |
| Acoperire doar în ECO | Continuări complete din ECO, fără explicațiile lecțiilor. |
| Nicio linie documentată | O variantă calculată de motor. |

Atinge eticheta de sub tablă ca să deschizi redarea. Alege o variantă și folosește săgețile ei. **Înapoi** reface poziția de studiu. [Urmărește o variantă și revino](README.md#urmărește-o-variantă-și-revino) · [Redarea în Game Review](game-review.md#navigarea-în-review-și-variantele-recomandate)

## Referințe măsurate pentru deschideri

[OpeningReference](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningReference.java) citește [opening-reference.yaml](../../chess-core/src/main/resources/opening-reference.yaml) pentru prefixul legal al lecției. Căutarea păstrează istoricul UCI complet, culoarea la mutare și drepturile speciale. Fiecare scor salvat indică producătorul și adâncimea finalizată.

<details>
<summary><strong>Setările referinței, scorurile și regenerarea</strong></summary>

Cititorul respinge producătorii invalizi, liniile ilegale sau duplicate și deltele inconsistente. Cititorul istoric poate calcula local pentru un prefix absent. Îndrumarea calculată curentă folosește Stockfish Lite pe Android și Web. [Sursele analizei](analysis-sources.md)

- **Sursă măsurată.** Stockfish 19, adâncime 16, un fir, hash de 16 MiB și MultiPV 3, cu partidă nouă și hash gol pentru fiecare prefix. YAML-ul consemnează amprenta binarului. Sunt evaluări de referință cu orizont limitat, fără pretenții de scor universal sau creștere a forței native.
- **Un singur rezultat.** Bara și cel mult trei continuări legale folosesc aceeași intrare și adâncime finalizată. Se păstrează doar mutările la cel mult 40 cp de lider. Mutarea scrisă în lecție nu devine automat cea mai bună mutare măsurată. Referința nu are recepție nativă de dovadă forțată.
- **Variația adversarului.** Partidele AI noi folosesc aceleași rădăcini Stockfish memorate pentru prefixul exact, rotite pseudoaleator cu ordinalul salvat. Suprascrierile verificate au prioritate; istoricele neacoperite păstrează teoria și căutarea. Fără proces Stockfish live pentru mutarea adversarului, iar salvările vechi păstrează alegerea deterministă. Java și YAML comune aliniază Web/APK.

- **Delta.** Scorurile sunt din perspectiva albului: cp curent minus cp al prefixului precedent; delta inițială este zero. Rotirea tablei sau alegerea negrului nu inversează convenția. Referința Web memorată afișează **Ref. Δ** și indică producătorul și adâncimea în redare. Estimarea statică nativă are o etichetă proprie și urmează culoarea la mutare în poziția sursă. Redarea calculată pe Android afișează observația Stockfish Lite.
- **Regenerare.** Exportă prefixele catalogului cu [ExportOpeningReferenceInputs](../../scripts/ExportOpeningReferenceInputs.java), apoi rulează [generate-opening-reference.cjs](../../scripts/generate-opening-reference.cjs) cu fișierul de prefixe, binarul Stockfish 19, YAML-ul rezultat și jurnalul UCI brut. Păstrează jurnalele în afara checkout-ului. [Dovezi de componentă](../testing/README.md#componente-pentru-reutilizarea-analizei)

</details>

## Dimensiunea ferestrei de redare

Redarea recomandării pornește de la dimensiunea măsurată a tablei sursă. Schimbarea variantei sau a pasului păstrează pătratul fix în limitele ferestrei. La închidere, focusul revine la recomandare.

<details>
<summary><strong>Verificarea dimensiunii și revenirea focusului</strong></summary>

În lecțiile Web cu spațiu suficient, explicația și recomandarea împart un rând. Indiciul lecției, analiza AI și becul păstrează un rând de 48 px. La 1280 × 720, compară tabla și semimutarea înainte de redare, după revenirea cu tastatura și după reload. Comenzile încap fără derularea paginii. Focusul revine la recomandare când se închide dialogul. [Geometrie Web](../../web/verification.md#geometria-comună-a-tablei)

Dialogul recomandării preia lățimea tablei sursă înainte de deschidere, prin adaptorul comun rememberBoardSize. Chenarul adaugă doar spațierea și bordurile acelui pătrat, limitat de fereastra curentă și de reperul comun al Tablei de analiză. Lățimea fixă a dialogurilor informative nu mai micșorează această redare. Taburile și Înapoi/Înainte reutilizează dimensiunea capturată; redeschiderea citește din nou sursa curentă.

Când sunt disponibile două sau trei opțiuni de indiciu, butoanele împart lățimea redării pe un singur rând. Textul rămâne pe un singur rând și se poate trunchia doar dacă fereastra este mai îngustă decât eticheta; controlul păstrează înălțimea minimă de 48 px. Regula este limitată la redare și nu schimbă împachetarea celorlalte grupuri de linii. Acțiunea de comparație apare sub tablă doar pentru o mutare și o semimutare verificate într-o variantă disponibilă. Liniile live fără dovadă tactică păstrează navigarea și tabul selectat.

Regula se aplică numai redării recomandării. Selecția lecției, istoricul și explicațiile își păstrează limitele existente. Ferestrele înguste ori scunde pot limita pătratul sau derula dialogul când conținutul lizibil complet nu încape. [Componente](../testing/README.md#componente-pentru-reutilizarea-analizei) · [Adaptorul de dimensiune](../../web/src/main/web/study-board-size.mjs)

</details>
