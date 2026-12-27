# Tabla de joc

## Pe scurt

[Harta surselor de analiză](analysis-sources.md) indică referințele de deschidere memorate, analiza calculată prin Stockfish Lite pe Android și Web și dovezile salvate pentru analiza partidei.

- **Domeniu.** Motorul comun decide legalitatea mutărilor. Android și Web redau poziția prin adaptoarele lor. [Adaptorul Web și contractul comun](../../web/README.md)
- **Probe.** `BoardPanelLayoutTest` verifică geometria, `QuestHintTest` verifică indiciile, iar `MatchActionsTest` verifică comenzile partidei. `ChessWebQuestStudyTest` verifică comenzile de studiu fără Android.
- **Acces rapid.** [Probleme](#tactică-și-puncte) · [Indicii](#comenzile-de-indiciu-și-explicație) · [Reia o problemă](#reia-o-problemă) · [Deschideri](openings.md#alege-o-lecție) · [Tablă de analiză](#tablă-de-analiză) · [Partidă cu calculatorul](#partidă-cu-calculatorul).


| Scopul cititorului | Ghid responsabil |
|---|---|
| Înțelege identitatea și selecția problemelor | [Contractul catalogului](quest-curation.md) |
| Interpretează alegerile AI și limitele dovezilor | [Evaluarea AI](ai-quality.md) |
| Înțelegerea căutării experimentale Hard A și a porților sale | [Contractul Hard A](hard-candidates.md) |
| Urmărește starea și navigarea analizei | [Game Review](game-review.md) |
| Salvează sau redeschide o partidă | [Partide salvate și încheiate](#partide-salvate-și-încheiate) |
| Înțelege recuperarea listei de partide încheiate | [Recuperarea arhivei](#recuperarea-listei-de-partide-încheiate) |
| Alege proba de componentă sau de platformă | [Strategia de testare](../testing/README.md) |

## Tactică și puncte

Alege un capitol din **Probleme**. Capitolele de mat cer să forțezi matul. În **Tactică** și **Antrenament tactic**, du combinația de material până la finalul cerut. În **Mutarea intermediară**, caută mutarea de forțare înaintea recapturii.

[Folosește un indiciu](#comenzile-de-indiciu-și-explicație) · [Reia o problemă](#reia-o-problemă) · [Salvarea progresului și punctelor](#salvarea-progresului-și-a-punctelor)

<details>
<summary><strong>Obiectivele capitolelor și punctajul</strong></summary>

- **Tactică.** Un exercițiu jucabil continuă cu răspunsurile adversarului. Când exercițiul cere doar mutarea-cheie, **Studiul apărării** poate arăta replica aleasă de Stockfish. **Explicația** arată linia, capturile și schimbarea de material.
- **Antrenament tactic.** Caută combinații de turn, mutări intermediare și promovări pregătite prin sacrificiu. O captură mai devreme sau promovarea la altă piesă poate încheia exercițiul dacă asigură același câștig de material după orice răspuns legal. [Catalog și verificare](quest-curation.md#antrenament-tactic-și-lot-de-verificare)
- **Câștig forțat.** Captura finală poate încheia exercițiul și când o continuare scurtă asigură câștigul după orice răspuns legal. Deschide **Explică** pentru a urmări continuarea.
- **Mutarea intermediară.** Un șah sau o captură de forțare poate veni înaintea recapturii așteptate. Capitolul crește în dificultate pe trei trepte. [Catalog și punctaj](quest-curation.md#mutarea-intermediară)
- **Puncte.** Prima rezolvare valorează 10 puncte. O serie fără ajutor adaugă câte 2 puncte de la a doua rezolvare, până la 20 pe problemă. Flacăra urmărește seria între capitole. O greșeală sau un indiciu încheie seria, iar prima rezolvare primește punctele de bază. [Modelul Puzzle Points](https://support.chess.com/en/articles/9681952-what-are-puzzle-points-on-chess-com)

</details>

## Tablă și indicii

Atinge o piesă ca să vezi destinațiile legale, apoi alege destinația. La promovare, aplicația îți cere să alegi piesa. **Întoarce tabla** schimbă orientarea, iar marcajul arată cine mută.

<details>
<summary><strong>Afișare, accesibilitate și așteptarea replicii</strong></summary>

- Pătratele verzi și crem încadrează piesele Staunton. Crestătura deschisă și
  silueta mai înaltă deosebesc nebunul de pion. Coordonatele stau pe margine,
  iar ultima mutare marchează plecarea și destinația.
- La intrarea în capitol, orientarea pornește cu partea care trebuie să rezolve problema jos. **Precedentă** și **Următoarea** păstrează orientarea și coordonatele. Marcajul „la mutare” urmărește culoarea activă. Folosește **Întoarce tabla** pentru a schimba orientarea.
- Etichetele și mesajele au loc rezervat. La aceeași dimensiune de fereastră și același font, tabla își păstrează poziția și dimensiunea când se schimbă problema, mutarea din istoric sau analiza. Pe ferestre scunde, tabla rămâne pătrată și se micșorează pentru a păstra locul comenzilor.
- În probleme și în **Explică**, tabla folosește toată lățimea disponibilă când încape pe înălțime. Mesajul și progresul sunt sub tablă. Dacă spațiul este scurt, zona de detalii se poate derula, iar comenzile rămân la vedere.
- Fiecare pătrat poate primi focus și anunță coordonata, piesa și destinația legală când există. Bara de stare anunță cine mută și rezultatul detectat de motor.
- O încercare greșită păstrează poziția. Dacă mutarea dă șah, aplicația arată replica adversarului și următorul răspuns, plus câștigul net de material sau finalul când linia se termină în mat ori pat. Când mai multe replici au același scor, mesajul arată câte sunt și indică o alternativă. Atinge mesajul pentru a-l citi integral. Patul direct are un mesaj propriu.
- În Mat în 2 și Mat în 3, mutarea corectă se vede imediat. Apărarea de referință urmează după 650 ms cât timp tabla e în prim-plan. În pauză se vede culoarea adversarului la mutare, iar tabla și indiciile așteaptă răspunsul. Apoi marcajul revine la jucător și ultima mutare scoate în evidență apărarea.

</details>

### Comenzile de indiciu și explicație

Folosește butonul de sub tablă. Întâi afli piesa, apoi mutarea. Alege **Explică** pentru a vedea cum funcționează linia.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la indiciul de piesă la explicație
    accDescr: Butonul marchează întâi piesa, apoi desenează mutarea. Următoarea apăsare explică linia. O problemă rezolvată deschide direct explicația.
    Piece["Arată piesa"] -->|apoi| Move["Arată mutarea"]
    Move -->|apoi| Explain["Explică"]
    Solved["Problemă rezolvată"] -->|deschide| Explain
```

<details>
<summary><strong>Legendă — ce arată fiecare apăsare</strong></summary>

- **Arată piesa** marchează și anunță pătratul de plecare. **Arată mutarea** adaugă destinația, săgeata și, la promovare, piesa necesară.
- Cât timp răspunde adversarul, butonul arată **Așteaptă**. Din poziția următoare, indiciul începe iar cu piesa. Cererea unui indiciu la o problemă neterminată încheie seria.
- **Explică** deschide o redare separată. Pentru o problemă rezolvată, redarea arată finalul jucat dacă acesta a fost salvat. Închide redarea ca să revii la problemă cu progresul păstrat.

</details>

<details>
<summary><strong>Referințe — indiciu și redare</strong></summary>

- [Comenzile de indiciu](../../chess-core/src/main/java/ro/atf/chess/puzzle/QuestHint.java) · [Testele indiciilor](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestHintTest.java)
- [Redarea problemei](../../chess-core/src/main/java/ro/atf/chess/puzzle/QuestReplay.java) · [Testele de redare](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java)

</details>

<details>
<summary><strong>Redare, geometria săgeții și accesibilitate</strong></summary>

- Vârful geometric al săgeții se oprește la 12% din latura pătratului înaintea centrului destinației, pe direcția mutării. Originea, dimensiunea capului și grosimea păstrează aceleași proporții pe APK și Web. Android folosește centrele măsurate ale celulelor prin [`HintArrow`](../../chess-core/src/main/java/ro/atf/chess/board/HintArrow.java), inclusiv când rotunjirea la pixeli întregi produce lățimi ușor diferite pentru celulele vecine.
- Cititorul de ecran anunță culoarea și piesa la **Indiciu**, apoi include destinația la **Arată mutarea**. La atingerea unui prag, confirmarea matului include și pragul. Bara de progres păstrează pragul vizibil la revenire.
- În **Mat în 1**, **Explică** deschide poziția de mat pe o tablă separată. În **Mat în 2** și **Mat în 3**, săgețile parcurg linia câte o semimutare. În timpul rezolvării, linia pornește de la poziția curentă. După rezolvare pornește de la început și arată finalul jucat, inclusiv un mat alternativ acceptat. La ultimul pas apar explicația șahului și câmpurile de fugă.
- În explicație, mutarea curentă apare prima sub tabla fixă, deasupra motivului derulabil. **Pericol**, între săgeți, conturează regele aflat în mat sau câmpul piesei capturate și anunță motivul. Pentru o captură, calculează câștigul minim de material rămas după orice replică legală. Recaptura care șterge câștigul, matul advers și patul opresc marcajul. Săgețile îl sting la fiecare schimbare de poziție. Butonul **OK** din antet revine la problemă cu progresul și punctele păstrate.

- Modelul de ajutor în două trepte pornește de la Daily Puzzle. Explicația rămâne o acțiune separată, la fel ca dezvăluirea explicită a soluției în antrenamentul Lichess. [Chess.com Daily Puzzle](https://support.chess.com/en/articles/8708990-how-does-the-daily-puzzle-work) · [Lichess Puzzle Training](https://lichess.org/training/daily)

</details>

### Dovezi pentru fluxul problemelor

[Probleme](#tactică-și-puncte) → [Indiciu](#comenzile-de-indiciu-și-explicație) → [Următoarea problemă](#dificultate-și-progres).

Verificările JVM folosesc ID-uri salvate și o singură mutare fixă. Acoperă reluarea problemei, comenzile pentru piesă, mutare și explicație, pătratele dezvăluite de indiciu și deblocarea după rezolvarea problemei curente. [Cerințele de dovezi pe platforme](../testing/android/ui-promotion.md) acoperă comenzile randate și gesturile.

<details>
<summary><strong>Selectorii JUnit și comparațiile exacte Extent</strong></summary>

Deschide `TEST BODY → Assertions` în Extent pentru metoda indicată. Liniile de după selector sunt etichetele exacte ale comparațiilor.

<!-- chess-pair: example -->
```text
puzzles
ro.atf.chess.puzzle.progress.QuestProgressTest#restartAndReorderRetainCurrentAndAllSolvedIdentities(ro.atf.chess.audit.Checks)
Resume the same quest now at a different index
The selected unfinished quest remains unfinished

hint-levels
ro.atf.chess.puzzle.QuestHintTest#labelsTheNextActionWithoutChangingTheHintStage(ro.atf.chess.audit.Checks)
The visible action names what the next press will reveal
A completed puzzle always offers the explanation
The pending defense disables guidance at every level

hint-squares
ro.atf.chess.puzzle.QuestHintTest#displayMappingPreservesHintRolesInBothOrientations(ro.atf.chess.audit.Checks)
The piece-only hint leaves no destination after a flip
White below anchors the same piece at row 1 column 4 and destination at row 5 column 8

next-puzzle
ro.atf.chess.puzzle.progress.QuestProgressTest#unlocksNextOnlyForTheCurrentSolve(ro.atf.chess.audit.Checks)
A solve outside the chapter leaves Next locked
Solving the current puzzle unlocks the following position
Opening the next puzzle requires its own solve
```

</details>

### Redare la dimensiunea sursei

Linia calculată, Linia de mat și previzualizările AI/teorie capturează pătratul
sursei vizibile la deschidere. Navigarea schimbă piesele și textul fără să
măsoare previzualizarea ca sursă nouă. Redeschiderea măsoară sursa curentă.
`MatchViewport` selectează chenarele native compacte în ferestrele portret
înguste și în ferestrele de cel mult 480 dp înălțime, lăsând mai mult loc tablei.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Square["Pătrat sursă"] -->|capturează| Size["Latură fixă"]
    Size -->|setează px CSS| Web["Web"]
    Size -->|setează pixeli| Android["Android"]
    Web -->|aranjează| Frame["Cadru de redare"]
    Android -->|aranjează| Frame
    Step["Mutare sau ramură"] -->|actualizează| Frame
```

<details>
<summary><strong>Legendă · Sursă, adaptoare și rânduri fixe</strong></summary>

- Web păstrează `--replay-board-side`; rândurile fixe împiedică textul să
  suprapună tabla sau săgețile. Rândul indiciului AI și locul continuării se
  rezervă înaintea acțiunii. Metadatele împart un rând în ferestre scunde.
  Coloanele folosesc `minmax(0, 1fr)` pentru ca bara de derulare a explicației
  să nu lărgească zona tablei și să-i deplaseze centrul între pași.
- Android transmite `board.getWidth()` prin `MatchAnalysisView` și intrarea
  redării problemei. `ReplayBoardLayout` păstrează latura măsurată, alocă
  comenzile fixe și oferă restul explicației. O fereastră rotită sau mai îngustă
  limitează pătratul la noua zonă utilă; sursa nemăsurată folosește un calcul
  limitat de fereastră. Analiza generală a partidei își păstrează propria regulă.
- Comparați pixeli CSS utili și unități logice native, inclusiv marginile
  platformei. Contractul este afișarea echivalentă și navigarea stabilă,
  fără a cere aceiași pixeli fizici pe ecrane diferite. Componentele califică
  geometria; sanity-ul nativ califică randarea APK. [Verificare](../testing/README.md#analiza-în-partida-cu-ai)

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ReplayBoardLayout.java](../../chess-core/src/main/java/ro/atf/chess/board/ReplayBoardLayout.java)
- [AnalysisReplayDialog.java](../../android/app/src/main/java/ro/atf/chess/android/review/AnalysisReplayDialog.java)
- [ChessWebBoardSizingTest.java](../../atf-tests/src/test/java/ro/atf/chess/web/shell/ChessWebBoardSizingTest.java)

</details>

Rotația păstrează varianta aleasă și cursorul fiecărei linii. Sursa APK
recreată măsoară noua latură înainte să redeschidă aceeași continuare.
Indiciul AI simplu rămâne simplu; Back închide redarea și revine la sursă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Open["Deschide redarea"] -->|pune pauză| Save["Salvează redarea"]
    Save -->|recreează| Source["Sursă și linii"]
    Source -->|compară| Match{"Corespund exact?"}
    Match -->|da| Restore["Reface cursorii"]
    Match -->|nu| Drop["Respinge redarea"]
```

<details>
<summary><strong>Legendă · Restaurare · identitatea sursei și cursorii independenți</strong></summary>

- `ReplayCheckpoint` validează sursa, modul, semnăturile UCI ordonate, varianta și limitele cursorilor.
- `MatchAnalysisView` deține anularea calculului și restaurarea liniilor exacte.
- `ChessActivity` și `AnalysisActivity` salvează valori mici în starea instanței; niciun obiect UI nu este reținut.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ReplayCheckpoint.java](../../chess-core/src/main/java/ro/atf/chess/match/storage/ReplayCheckpoint.java)
- [QuestReplayTest.java](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java)

</details>


## Reguli și probleme

- [`chess-rules.yaml`](../../chess-core/src/main/resources/chess-rules.yaml) declară vectorii pieselor, deplasarea pe rază sau prin salt, sensul pionului, captura, promovarea și configurația celor două rocade. Motorul aplică blocajele, alternarea culorilor, protecția regelui și expirarea dreptului en passant. Condițiile de siguranță rămân obligatorii la încărcarea profilului standard.

- [`tactical-analysis.yaml`](../../chess-core/src/main/resources/tactical-analysis.yaml) fixează orizontul la cel mult trei mutări individuale. Mesajul din joc folosește două, începând cu replica adversarului. Fiecare parte alege cea mai bună continuare pentru ea. Matul primează, patul valorează zero, iar restul pozițiilor se compară după materialul de la capătul liniei. Câștigul afișat este diferența de material față de poziția de după încercarea jucătorului. Scorurile egale la acest orizont rămân în același grup, iar ordinea UCI alege linia afișată. Repetarea, regula mutărilor fără captură sau pion și evaluarea pozițională țin de o analiză cu istoric și orizont mai lung.

- [`quests.yaml`](../../chess-core/src/main/resources/quests.yaml) păstrează poziția FEN, soluția UCI și tema fiecărei probleme. Setul are 500 de poziții, câte 250 cu fiecare culoare la mutare. Catalogul include compoziții pentru mat prin rocadă, en passant, promovare la cal și apărare din șah.

| ID | Indiciu | Soluție |
|---|---|---|
| `mate-101` | Nebunul de pe `h6` | `Nd2#` oprește șahul turnului negru și deschide coloana h pentru dama albă. |
| `mate-102` | Pionul de pe `h3` | `hxg4#` capturează calul care dă șah și eliberează coloana h pentru turnul alb. |

- [`mate-in-two.yaml`](../../chess-core/src/main/resources/mate-in-two.yaml) are 300 de poziții cu o singură mutare inițială care forțează matul. După acea mutare, aplicația joacă apărarea de referință și acceptă orice mat legal din poziția rezultată. Indiciile urmează mutarea curentă, iar explicația arată linia completă. [Selecție și proveniență](quest-curation.md#mat-în-două-mutări)

- [`mate-in-three.yaml`](../../chess-core/src/main/resources/mate-in-three.yaml) conține 200 de poziții de mat exact în trei, cu o singură primă mutare câștigătoare. Jocul aplică cele două apărări de referință, afișează câte mutări au mai rămas după prima apărare și acceptă orice mat legal pe ultima mutare. [Selecție și proveniență](quest-curation.md#mat-în-trei-mutări)

- [`tactics.yaml`](../../chess-core/src/main/resources/tactics.yaml) adaugă 100 de poziții cu o singură mutare care câștigă material la orizontul capitolului. Selecția include furculițe, legări, atacuri descoperite și devieri.

## Tablă de analiză

Deschide **Studiu → Tablă de analiză** ca să joci ambele culori. Dintr-o partidă, lupa de lângă istoric deschide poziția afișată și păstrează mutările partidei disponibile pentru navigare.

O tablă nouă pornește de la poziția inițială. Pe Web, tabla independentă poate redeschide propriul studiu salvat. Studiul deschis dintr-o partidă păstrează separat partida sursă.

### Urmărește o variantă și revino

Cu **Analiză AI** activă, atinge becul. Deschide eticheta liniei de sub tablă, alege o variantă și folosește săgețile de redare. Alege **Înapoi** din redare ca să revii la poziția de studiu.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum revii din redare la aceeași poziție de studiu
    accDescr: Redarea începe din poziția de studiu selectată. Fiecare variantă își păstrează pasul de redare. Înapoi revine la poziția și selecția din istoric de la care ai pornit.
    Position["Poziție de studiu"] -->|deschide| Replay["Redarea variantei"]
    Replay -->|alege| Cursor["Variantă și pas"]
    Cursor -->|Înapoi| Restored["Aceeași poziție"]
```

<details>
<summary><strong>Legendă — poziția de studiu și pasul de redare</strong></summary>

- Mutarea selectată în studiu rămâne fixă cât timp parcurgi redarea. Fiecare variantă disponibilă își amintește pasul propriu până închizi fereastra.
- Teoria poate oferi până la trei variante. Eticheta arată dacă linia vine din teorie sau din analiza calculată. Ghidul Deschiderilor explică ce sursă furnizează linia.
- **Înapoi** revine la aceeași poziție de studiu și la mutarea selectată în istoric. Ca să joci indiciul, revino la tablă și atinge destinația marcată, inclusiv dacă mutarea indică o promovare.

</details>

<details>
<summary><strong>Referințe — variante și revenire</strong></summary>

- [Teorie și variante de rezervă](openings.md#indicii-de-teorie-pe-tabla-de-analiză) · [Sursele analizei](analysis-sources.md#linii-selectabile)
- [Verificarea stării redării](../../atf-tests/src/test/java/ro/atf/chess/match/storage/ReplayCheckpointTest.java) · [Revenirea din studiul Web](../../web/tests/study/analysis/analysis-study.test.mjs)

</details>

| Acțiune | Ce obții |
|---|---|
| **Înapoi** din redare | Poziția și mutarea selectată de la care ai deschis varianta. |
| **Resetează linia** | Poziția și continuarea de la intrarea pe tablă. |
| Joacă altă mutare din istoric | O continuare nouă de studiu de la poziția aleasă. |

<details>
<summary><strong>Mutări manuale, analiză și salvarea studiului</strong></summary>

- Rândurile imediat deasupra și dedesubtul tablei arată piesele capturate și avantajul material în poziția selectată. Folosesc același proprietar, aceleași siluete și același spațiu fix ca partida cu AI. Navigarea, întoarcerea tablei și restaurarea recalculează rândurile din linia de studiu; redarea separată a unui indiciu le ascunde până la revenirea la poziția studiului.

- După abandon sau remiză prin acord, ultima poziție rămâne jucabilă în analiză. Matul și finalurile automate rămân finale. Poți explora de la o poziție anterioară.
- În **Opțiunile tablei de analiză**, bifa **Analiză AI** controlează bara, becul și **Analizează toate mutările**. Raportul parcurge întreaga linie curentă, chiar dacă săgețile te-au dus la o poziție anterioară. Compară albul și negrul prin grafic, categorii și precizie. Din detaliul oricărei mutări poți reveni pe tablă sau porni din poziția de dinaintea mutării.
- **Continuă ca partidă salvată** păstrează istoricul până la poziția selectată și folosește un loc liber dintre cele zece. Bifează **Lasă AI-ul să mute** pentru replici automate. Debifează pentru a juca ambele culori. Partida din care ai intrat în studiu își păstrează salvarea. Dacă toate locurile sunt ocupate, tabla păstrează linia deschisă. [Proba capacității la continuarea studiului](../../atf-tests/src/test/java/ro/atf/chess/match/storage/MatchSlotsTest.java#L75)

- Navigarea și mutările manuale pentru ambele culori urmează fluxul de analiză individuală. [Tabla de analiză Chess.com](https://support.chess.com/en/articles/8583825-how-do-i-use-the-analysis-board)

</details>

### Ce rezultat deschide analiza?

Raportul partidei cere linia originală a unei partide încheiate.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Raportul partidei sau studiul pe culori
    accDescr: Analiza deschide raportul partidei când linia păstrează mutările partidei încheiate. O ramură editată sau o linie jucată manual deschide un studiu pe culori.
    Analyze["Analizează linia"] -->|verifică sursa| Source{"Final cu linie intactă?"}
    Source -->|da| Review["Analiza partidei"]
    Source -->|nu| Study["Studiu pe culori"]
```

<details>
<summary><strong>Legendă — raport, Elo și arhivă</strong></summary>

- **Analiza partidei** arată jucătorul, AI-ul, graficul, toate mutările și estimările Elo disponibile. Raportul se salvează în intrarea partidei dacă aceasta există în arhivă.
- **Studiul pe culori** arată precizia și categoriile pentru ramura editată sau linia jucată manual. O continuare salvată cu prefix de studiu păstrează graficul și precizia la final. Elo rămâne indisponibil pentru acea linie.

</details>

<details>
<summary><strong>Referințe — sursa raportului și continuarea</strong></summary>

- [Proba liniei păstrate și a ramurii editate](../../atf-tests/src/test/java/ro/atf/chess/analysis/AnalysisLineTest.java#L124) verifică alegerea și când cursorul se află în istoric.

</details>

- Dacă alegi **Continuă de aici** direct din istoricul partidei, [locul de salvare depinde de sursa poziției](#pornire-reluare-și-navigare).

### Dovezi pentru tabla de analiză

Rulați aceste componente pentru istoric, legalitate în poziții terminale, capacitatea de salvare și revenirea pe Web. Adaptorul Web include aserțiunile Node originale pentru răspunsuri întârziate, marcaje separate, revenirea focusului și stocarea indisponibilă. Verificați randarea sau focusul nativ când se schimbă acea limită.

[Dovezile pentru deschideri și tablă de analiză](../../artifacts/study/openings-analysis-verification.md)

<details>
<summary><strong>Selectori și comparații Extent</strong></summary>

<!-- chess-pair: example -->
```text
analysis-history
ro.atf.chess.analysis.AnalysisLineTest#exploresBothColorsFromHistoryAndPreservesTheOriginalCheckpoint(ro.atf.chess.audit.Checks)
Both colors are playable and the divergent move replaces only the study suffix
Previous, next and reset address exact positions
The checkpoint and result of the saved game are unaffected

terminal-study
ro.atf.chess.analysis.AnalysisLineTest#historyKeepsSpecialMoveRightsAndRejectsIllegalOrTerminalPlay(ro.atf.chess.audit.Checks)
An attempted move for the inactive color is rejected
A new move at mate is rejected
Earlier positions in a finished game can start a playable analysis branch

save-study
ro.atf.chess.match.storage.MatchSlotsTest#aStudyContinuationOccupiesOnlyTheFreeSlotAndCannotDisplaceTenGames(ro.atf.chess.audit.Checks)
The continuation takes the tenth place
A full list has no replacement target for a study line

study-web-return
ro.atf.chess.web.study.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser(ro.atf.chess.audit.Checks)
The script covers session recovery, localized feedback and Analysis board controls
```

</details>

## Partidă cu calculatorul

- Meniul principal grupează **Partidă nouă**, **Partide salvate** și **Partide încheiate** în secțiunea **Partide**. Problemele, deschiderile și tabla de analiză sunt în **Studiu**, iar numele jucătorului este în **Profil**. Ambele liste de partide se deschid ca ecrane dedicate, în stilul meniului **Probleme**. **Înapoi** rămâne vizibil când derulezi și revine la ecranul de unde ai venit.

### Partide salvate și încheiate

Partida se salvează pe măsură ce joci. Deschide **Partide salvate** ca să continui jocul sau **Partide încheiate** ca să revezi rezultatul și analiza.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Unde ajunge partida ta
    accDescr: Fiecare mutare acceptată salvează partida. O partidă în curs se redeschide la ultima poziție. După salvarea rezultatului, arhiva deschide tabla și istoricul.
    Move["Mutare jucată"] -->|salvează| Saved["Partidă salvată"]
    Saved -->|redeschide| Resume["Reia jocul"]
    Saved -->|la final| Finished["Partide încheiate"]
    Finished -->|deschide| History["Tablă și istoric"]
```

<details>
<summary><strong>Legendă — salvare, redeschidere și continuare</strong></summary>

- Aplicația salvează împreună mutările, culoarea la mutare, setările partidei și orientarea tablei. Redeschiderea restabilește ultima salvare reușită.
- La final, aceeași salvare înregistrează rezultatul și mută partida în **Partide încheiate**. Partidele salvate urmează ordinea creării. Arhiva afișează de obicei primele rezultatele cele mai recente.
- Fiecare listă păstrează până la zece partide. Continuarea dintr-o poziție arhivată folosește un loc liber și păstrează partida inițială și analiza ei.

</details>

<details>
<summary><strong>Referințe — stocare și navigare</strong></summary>

- [Stocarea partidelor](../../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java)
- [Contractul de recuperare](../../atf-tests/src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- [Intrarea și analiza partidei](game-review.md)

</details>

| Ce vrei să faci | Ce deschizi | Ce revine |
|---|---|---|
| Continui jocul | **Partide → Partide salvate** | Ultima poziție salvată și culoarea la mutare. |
| Revezi rezultatul | **Partide → Partide încheiate** | Rezultatul, tabla și mutările. |
| Citești sau termini analiza | Analiza partidei respective | Selecția salvată sau calculele rămase. [Cum reiei analiza](game-review.md#salvare-și-verificare) |

- **Partidă nouă.** Aplicația folosește primul loc gol, apoi un loc arhivat. Dacă toate sunt active, configurarea anunță înlocuirea celei mai vechi partide salvate.
- **Limita arhivei.** Al unsprezecelea rezultat elimină cel mai vechi rezultat și analiza, marcajul și jurnalul lui.
- **Recuperare.** Dacă ordinea salvată nu poate fi citită, lista partidelor salvate folosește ordinea locurilor. Intrările vechi fără dată păstrează titlul și numărul mutărilor.

### Recuperarea listei de partide încheiate

Arhiva păstrează mutările și rezultatul fiecărei partide separat de ordinea listei. Dacă ordinea se pierde, **Partide încheiate** poate afișa în continuare partidele care se pot deschide.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum se ordonează partidele încheiate
    accDescr: Lista folosește ordinea salvată când aceasta este utilizabilă sau o reface din partidele încheiate lizibile. Următoarea finalizare salvată înregistrează ordinea aleasă împreună cu rezultatul.
    Open["Partide încheiate"] -->|verifică| Order{"Ordine utilizabilă?"}
    Order -->|da| List["Afișează partidele"]
    Order -->|nu| Rebuild["Reface ordinea"]
    Rebuild -->|afișează| List
    Rebuild -->|la finalizare| Save["Rezultat și ordine"]
```

<details>
<summary><strong>Legendă — ordinea salvată și recuperarea</strong></summary>

- **Ordine utilizabilă.** Păstrează succesiunea salvată dacă aceasta corespunde ID-urilor recunoscute din arhivă sau subsetului de partide încheiate care se pot deschide.
- **Reface ordinea.** Folosește partidele încheiate lizibile, cu finalizările recente primele. Partidele fără dată urmează după cele datate, iar ID-ul partidei dă o ordine stabilă când datele coincid sau lipsesc.
- **Rezultat și ordine.** Deschiderea listei citește arhiva. Următoarea finalizare salvată înregistrează rezultatul și ordinea aleasă împreună. Dacă scrierea este refuzată, datele anterioare rămân disponibile pentru reîncercare.

</details>

<details>
<summary><strong>Referințe — stocarea și recuperarea arhivei</strong></summary>

- [Stocarea arhivei](../../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java)
- [Criterii de recuperare](../testing/ATF_TestingStrategy.md#alegerea-nivelului)

</details>

### Dovezi pentru fluxul partidei

[Partidă nouă](#pornire-reluare-și-navigare) → [Partide salvate și încheiate](#partide-salvate-și-încheiate) → [Analiza partidei](#analiza-partidei-și-indiciile).

Selectează componenta pentru regula pe care o verifici. Proba de deschidere se oprește după răspunsul albului. Persistența pornește din checkpointuri, o capitulare sau un rezultat deja arhivat. Pentru navigare pe dispozitiv, randare și reluarea după restart de proces, consultă [cerințele de dovezi pe platforme](../testing/android/ui-promotion.md).

<details>
<summary><strong>Selectorii JUnit și comparațiile exacte Extent</strong></summary>

Deschide `TEST BODY → Assertions` în Extent pentru metoda indicată. Linia de după fiecare selector este eticheta exactă a comparației.

<!-- chess-pair: example -->
```text
new-game
ro.atf.chess.match.MatchSetupTest#resumesAfterTheComputersWhiteOpeningForABlackPlayer(ro.atf.chess.audit.Checks)
The same match resumes on the human's Black turn

saved-games
ro.atf.chess.match.storage.MatchStoreRecoveryTest#damagedSavedGameOrderStillLetsThePlayerResumeTheExactGame(ro.atf.chess.audit.Checks)
A new store resumes the same game, position and orientation

finished-games
ro.atf.chess.match.storage.MatchStoreTest#movesCompletedGamesOutOfSavedAfterCommitAndRestart(ro.atf.chess.audit.Checks)
Restart keeps active and finished games in disjoint menus

game-review
ro.atf.chess.match.storage.MatchStoreTest#reopensAnArchivedReviewBookmarkWithoutRewritingTheGameOrReport(ro.atf.chess.audit.Checks)
Reopening with a new store restores the exact branch and step
```

</details>

### Comenzi și preferințe

- Numele și configurarea unei partide noi sunt disponibile din meniul principal.
  Bara partidei urmează același inventar de acțiuni pe Android și Web.

- Bifa **Lasă AI-ul să mute** stă în antet, pe același rând cu meniul. Debifeaz-o
  pentru a juca mutările legale ale ambelor culori. Opțiunea se salvează separat
  pe fiecare partidă, iar bifarea în tura AI-ului pornește replica. În istoricul
  unei partide active, bifa rămâne vizibilă și dezactivată. După rezultat, antetul
  afișează doar meniul. Când schimbi partida, o
  replică aflată în calcul se anulează și poate fi recalculată la revenire. Dacă
  ai jucat pentru AI, analiza afișează precizia și categoriile pe culori, iar
  estimările Elo sunt indisponibile pentru acea partidă.

- Butonul cu trei linii deschide **Opțiunile partidei**. De aici întorci tabla,
  revii în **Meniu principal**, deschizi **Partide salvate** și trimiți poziția
  curentă în **Tablă de analiză**. În timpul jocului, poți oferi remiză la mutarea
  ta. AI-ul refuză când are avantaj material și acceptă în celelalte poziții.
  **Renunță la partidă** cere confirmare și salvează victoria AI-ului. Revenirea
  în meniul principal păstrează partida pentru reluare. În istoric sunt disponibile
  comenzile de navigare, orientare și studiu.

- Din meniul principal, **Probleme** grupează capitolele și progresul. În **Profil**, atinge numele pentru a-l edita sau reseta. Numele are cel mult 10 caractere și apare la locul jucătorului, inclusiv în partida reluată.

- Tot acolo, **Setări** deschide selectorul **Română / English**. Alege limba
  și apasă **Salvează**. Limba se aplică imediat și se păstrează la redeschidere.
  Până la prima alegere, aplicația folosește limba dispozitivului. Același
  profil, aceleași partide și același progres sunt disponibile în ambele limbi.

### Pornire, reluare și navigare

- În **Partidă nouă**, alege culoarea Alb, Negru sau Aleatoriu și nivelul AI. Jocul rezolvă alegerea aleatorie o singură dată și așază culoarea jucătorului jos. Când joci cu negrul, calculatorul deschide cu albele. Alex joacă la Basic, Mira la Advanced și Atlas la Hard. Basic caută două semimutări în pozițiile obișnuite și trei în finalurile elementare de turn sau damă contra regelui; Advanced caută patru. Hard obișnuit încearcă șase, pornind de la 100.000 de noduri suplimentare și cu o rezervă adaptivă până la 200.000. Căile explicite din repertoriu își păstrează alocația configurată. Schimbarea liderului la adâncimea finală păstrează rezultatul complet anterior, cu excepția unui rezultat nou care dovedește matul câștigător. În finalurile de turnuri Hard poate extinde cu încă o semimutare, până la șapte, folosind istoricul repetițiilor și aceeași alocație activă. La egalitate, motorul preferă pozițiile vizitate mai rar și mutările care dezvoltă piesele sau ocupă centrul. Replica apare după cel puțin 650 ms. [Politica și validarea Stockfish](ai-quality.md)

- Redeschide partida din **Partide salvate** sau lasă aplicația să reia partida activă. Dacă urmează o replică automată a calculatorului, aceasta pornește din nou de la poziția salvată și se joacă o singură dată. Salvările mai vechi revin cu Alb și nivelul Basic.

- Într-o partidă cu AI, pe mobil, tabla are latura maximă care încape după
  barele sistemului, rândurile jucătorilor și comenzi. Când analiza este
  activă, bara ocupă o fâșie în stânga, pe toată înălțimea tablei. Mutările
  din istoric schimbă poziția afișată fără să deplaseze tabla. Becul rămâne
  lângă săgeți, cu o zonă de atingere de cel puțin 48 dp.
  [Proba compactă RO/EN](../testing/README.md#analiza-în-partida-cu-ai)

- Sub tabla partidei, săgețile parcurg fiecare mutare. Între ele apare doar mutarea selectată; **Start** numește poziția inițială. Ambra marchează prima mutare, iar turcoazul ultima, cu descrieri accesibile corespunzătoare. O mutare unică are ambele indicii. Pe Android, săgeata cu opritor revine la ultima mutare. Controalele păstrează ținte de 48 dp, iar pozițiile anterioare sunt blocate. O replică adăugată în timpul consultării actualizează limita fără a înlocui poziția selectată. Tabla de analiză păstrează separat banda istoricului complet. [Navigarea între mutări pe Chess.com](https://support.chess.com/en/articles/10328363-how-do-i-use-game-review-on-the-app)

- Alege o poziție din istoric și apasă **Continuă de aici** sub tablă. Confirmarea păstrează poziția și mutările care duc la ea. Mutările de după poziția aleasă sunt eliminate din partida salvată. Bifa **Lasă AI-ul să mute** pornește replica atunci când e rândul calculatorului. Poți continua și dintr-o partidă terminată. Din arhivă, continuarea folosește un loc liber.

### Analiza partidei și indiciile

- **Analiza partidei** ocupă fereastra aplicației din timpul calculului, cu butonul **Închide** în antet. Derulează graficul, precizia, estimările Elo, tabelul și lista mutărilor în același ecran. În tabel, coloana **Jucător** este mereu prima dintre cele numerice, inclusiv când joci cu negrul. Fiecare categorie are un rând, cu zero când lipsește. [Reperul Game Review](https://support.chess.com/en/articles/10328363-how-do-i-use-game-review-on-the-app)

[Schemele și formulele analizei](game-review.md)

- La final, deschide **Analiza partidei** din **Opțiunile partidei** sau de sub
  rezultat. Cu **Analiză AI** activată, raportul este disponibil și după prima
  mutare a unei partide în curs; replica automată așteaptă până îl închizi.

- Alegerea unei mutări din listă sau din grafic sincronizează tabla, scorul,
  notația și categoria. Comenzile permit navigarea și saltul la următorul moment-cheie.
- **De ce?** explică diferența dintre mutarea aleasă și recomandare. Poți parcurge
  ambele linii cu săgețile. Becul indică următoarea mutare din varianta recomandată.
- O analiză arhivată se redeschide la ultima mutare, linie și pas consultat.
  **Vezi pe tablă** revine la poziția selectată în partidă.
- **Reîncearcă mutarea** propune reluarea din poziția anterioară. După confirmare,
  partida din arhivă rămâne disponibilă și ramura folosește un loc separat.
- Reperul AI și estimarea Elo apar în analiza unei partide încheiate, când
  sunt aplicabile. [Metoda de analiză și estimare](game-review.md)

- Bifează **Analiză AI** înainte de pornire. Bara verticală reflectă evaluarea poziției afișate, inclusiv în istoric. Segmentul mai lung indică partea în avantaj, iar la întoarcerea tablei segmentele își schimbă capetele. Textul arată scorul pozițional în unități de pion. `+1,25 · Alb` favorizează albul, iar `−1,25 · Negru` favorizează negrul. Bara folosește o scară vizuală progresivă: +1 pion ocupă 60%, +4 ocupă 75%, iar +8 aproximativ 83%. Doar estimarea de mat sau victoria finală umple bara; remiza rămâne la mijloc. Indicatorul exprimă avantajul, nu probabilitatea de câștig. [Convenția de evaluare Chess.com](https://support.chess.com/en/articles/8379354-computer-evaluation-numbers-on-chess-com)

- Apasă becul din bara de sub tablă pentru linia recomandată curentă și săgeata primei mutări. Când controlezi culoarea la mutare, atinge destinația indicată ca să joci prima mutare. În istoric poți consulta varianta și alege **Continuă de aici** pentru a juca din poziția afișată. În tura AI-ului poți aștepta replica sau debifa **Lasă AI-ul să mute** pentru a juca acea mutare.

- Indiciul folosește nucleul de căutare Hard, independent de nivelul adversarului.
  Căutarea inițială, schimburile tactice și comparația împart plafonul de 200.000
  de noduri. Până la 150.000 dintre ele compară alternativele la adâncime comună.
  Becul parcurge cel mult trei variante aflate la maximum 0,25 pioni sub lider.
  Căutarea evaluează capturile și recapturile înaintea ordonării variantelor.
  La mat demonstrat, variantele au același rezultat și aceeași distanță.
  [Evaluarea AI](ai-quality.md)

- După bec, **Vezi linia** deschide tabla la poziția consultată. Prima săgeată
  înainte joacă recomandarea și a doua arată replica. Rejucarea urmează exact
  continuarea evaluată, inclusiv schimburile verificate, fără o mutare adăugată
  după ordonare. Sub tablă apar scorul inițial,
  scorul final și diferența, din perspectiva culorii care muta la început.
  Avantajul poate veni din evaluarea poziției, iar matul și patul au rezultat
  propriu. Săgețile parcurg toate semimutările disponibile.

- Indiciile calculate și teoria deschiderilor folosesc aceeași suprafață de
  redare pe tot ecranul Android. Tabla și săgețile își păstrează dimensiunile
  când detaliile se derulează dedesubt. Fiecare linie își reține pasul când schimbi varianta.

- Prima variantă din bec și linia recomandată coincid. Atingerea destinației
  joacă exact mutarea marcată. **Înapoi la poziție** restaurează cursorul și
  indiciul, inclusiv pe tabla manuală. Schimbarea poziției și terminarea partidei
  ascund indiciul. Opțiunea **Analiză AI** se păstrează la reluare.

### Material și rezultate

- Piesele capturate și avantajul material +N urmează semimutarea afișată, inclusiv în istoric și după redeschidere. În APK, fiecare rând rămâne lângă numele jucătorului; în Web, rândurile cu înălțime fixă stau imediat deasupra și dedesubtul tablei. Rândurile urmăresc locul jucătorului când tabla se întoarce, grupează piesele repetate cu un număr și își păstrează înălțimea când sunt goale, astfel încât tabla să nu sară. [Referința Chess.com](https://support.chess.com/en/articles/8708638-how-can-i-see-the-captured-pieces-and-material-count)

- Motorul aplică rocada, en passant și alegerea la promovare. Partida se oprește la mat, pat, configurațiile uzuale de material insuficient, a cincea apariție a poziției sau 75 de mutări de fiecare parte fără captură ori mutare de pion. Remizele la cerere fac parte din regulile de competiție. [Regulile FIDE](https://handbook.fide.com/chapter/e012023)

## Dificultate și progres

Fiecare capitol reține ce problemă ai deschis. Bara de progres arată câte probleme ai rezolvat în capitolul curent.

### Reia o problemă

Deschide din nou același capitol din **Probleme**. Aplicația reface ultima problemă deschisă și poziția la care ai ajuns.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum redeschizi problema salvată dintr-un capitol
    accDescr: Capitolul reface problema și etapa salvată. Dacă replica adversarului era în așteptare, aplicația o joacă o singură dată înainte să îți vină rândul.
    Chapter["Redeschide capitolul"] -->|reface| Saved["Poziție salvată"]
    Saved -->|verifică| Pending{"Replică în așteptare?"}
    Pending -->|da| Reply["Joacă replica"]
    Pending -->|nu| Board["Revino la tablă"]
    Reply -->|o singură dată| Board
```

<details>
<summary><strong>Legendă — ce revine la redeschidere</strong></summary>

- **Aceeași problemă.** ID-ul salvat identifică problema chiar dacă i se schimbă numărul. Dacă a fost retrasă, capitolul alege prima problemă nerezolvată sau prima din capitol dacă toate sunt rezolvate.
- **Aceeași etapă.** O problemă neterminată revine la ultima poziție salvată. Dacă replica adversarului era în așteptare, pauza reîncepe când tabla e în prim-plan, iar replica se aplică o singură dată.
- **Același final.** O problemă rezolvată arată mutarea finală salvată. Rezolvările mai vechi sau incompatibile folosesc linia de referință. La redeschiderea unei probleme neterminate, indiciul pornește din nou de la piesă.

</details>

<details>
<summary><strong>Referințe — identitatea și restaurarea problemei</strong></summary>

- [Stocarea problemelor](../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestStore.java) · [Restaurarea etapei](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestStepTest.java)
- [ID-urile stabile ale problemelor](../../chess-core/src/main/resources/quest-retired.yaml) · [Testele de restaurare](../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java)

</details>

### Salvarea progresului și a punctelor

Progresul se salvează pe măsură ce joci. O mutare intermediară corectă salvează etapa. La rezolvare, aplicația salvează împreună finalul și punctele.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Când se salvează progresul și punctele
    accDescr: O mutare intermediară corectă salvează etapa. La rezolvare se salvează împreună finalul și punctele. Următoarea problemă se deblochează după o salvare reușită dacă mai este disponibilă în capitol.
    Move["Mutare acceptată"] -->|nu| Finished{"Obiectiv atins?"}
    Finished -->|încă nu| Stage["Salvează etapa"]
    Finished -->|da| Save["Rezolvare și puncte"]
    Save -->|deblochează| Next["Următoarea problemă"]
```

<details>
<summary><strong>Legendă — ce se păstrează în stocare</strong></summary>

- Aplicația reține ID-ul și ultima etapă acceptată pentru fiecare problemă, precum și selecția din capitol. Dacă scrierea nu reușește, ultima poziție salvată rămâne disponibilă.
- Prima rezolvare salvează împreună finalul jucat, ID-ul rezolvat și punctele. Redarea sau redeschiderea soluției păstrează recompensa originală.
- Bara numără ID-urile rezolvate din catalogul curent. Pragurile sunt 5, 15, 30, 50 și 75, când se aplică, plus finalul capitolului. **Următoarea** rămâne în același capitol când mai este disponibilă o problemă.

</details>

<details>
<summary><strong>Referințe — progres și punctaj</strong></summary>

- [Progres și praguri](../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestProgress.java) · [Regulile punctajului](../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestRewards.java)
- [Verificarea problemelor](../testing/engine/puzzles/verification.md#progresul-problemelor)

</details>

<details>
<summary><strong>Ordinea din catalog și pragurile</strong></summary>

- Mat în 1 începe cu matul nebunului și continuă în ordinea strict crescătoare a scorului intern. Profilul YAML stabilește ponderile pentru numărul de mutări legale, șahurile înșelătoare, apărările unice, mutările speciale și matul pornit din șah. Ordinea derivată se încarcă din `quest-order.yaml`. Mat în 2 și Mat în 3 urmează ratingurile din cataloage, iar Tactică urmează câmpul `difficulty`. [Profil YAML](../../chess-core/src/main/resources/quest-difficulty.yaml) · [Cum se întrețin cataloagele](quest-curation.md#configurarea-capitolelor)
- O rezolvare dintr-o salvare mai veche primește punctele de bază dacă recompensa inițială lipsește. Totalul activ numără ID-urile care sunt încă în catalog. ID-urile retrase rămân în istoricul salvării.
- [Regulile de șah și poziția inițială](https://handbook.fide.com/chapter/e012023)

</details>

## Antet și navigare

Înapoi stă lângă titlu; opțiunile contextuale rămân în dreapta. Același contract se aplică la capitole, partide salvate, deschideri și reluare. Comenzile mutărilor rămân centrate fără schimbarea tablei sau cursorului. [Politică și verificări comune](../testing/README.md#antet-și-navigare-comune)
