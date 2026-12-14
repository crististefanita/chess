# Studiu și geometria tablei pe Web

## Pe scurt

**Studiu** deschide Probleme (`#puzzles`), Deschideri (`#openings`) și Tabla de analiză (`#analysis`). Cele trei folosesc tabla, piesele și comenzile RO/EN comune cu Android. [Indexul verificării Web](README.md) · [Lecția de deschidere](../docs/board/openings.md)

## Studiu

Săgețile tastaturii parcurg celulele în ordinea afișată. SVG-ul din Studiu și Canvas-ul din Game Review folosesc [`hint-arrow.mjs`](src/main/web/hint-arrow.mjs), cu [`HintArrow`](../chess-core/src/main/java/ro/atf/chess/board/HintArrow.java) pe Android. Vârful se oprește la 12% din latura celulei înaintea centrului destinației. Verificarea păstrează originea, capul, tija și conturul în ambele orientări și pentru celule de dimensiuni sau limite rotunjite diferite.

Meniul calculează totalurile opționale ale problemelor într-un worker temporar. O partidă se poate deschide în timp ce calculul doar citește progresul. [Încărcarea analizei salvate](game-review.md#încărcarea-analizei-salvate-în-edge)

### Probleme

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: Salvarea mutării și reluarea apărării rămase
    accDescr: Coordonatorul afișează numai un răspuns actual și salvat. Apărarea folosește ID-ul și semimutarea exacte și poate continua la redeschidere.
    participant Page as Coordonatorul problemelor
    participant Engine as Worker Java
    participant Store as Progres local
    Page->>Store: Citește progresul salvat
    Page->>Engine: Trimite acțiunea și progresul salvat
    Engine-->>Page: Întoarce poziția și progresul actualizat
    alt Ecranul s-a închis sau generația s-a schimbat
        Note over Page: Ignoră răspunsul întârziat
    else Ecranul și progresul de la plecare sunt actuale
        Page->>Store: Scrie progresul schimbat înainte de afișare
        alt Salvare acceptată
            Page->>Page: Afișează tabla și progresul acceptate
            opt Există o apărare în așteptare
                Page->>Engine: După 650 ms trimite apărarea cu ID și semimutare
                Engine-->>Page: Avansează doar dacă ID-ul și semimutarea așteaptă apărarea
            end
        else Scrierea eșuează sau alt ecran a schimbat progresul
            Note over Page,Store: Păstrează afișarea veche și raportează eșecul
        end
    end
```

<details>
<summary><strong>Legendă — când avansează tabla, punctajul și problema</strong></summary>

- O mutare intermediară corectă salvează apărarea în așteptare. Workerul admite apărarea programată doar pentru același ID de problemă și aceeași semimutare. Închiderea anulează temporizatorul și invalidează răspunsurile târzii. Redeschiderea problemei poate reprograma apărarea salvată. Fiecare apărare trece prin aceeași salvare înainte de afișare.
- La rezolvare se salvează împreună mutarea finală și punctajul. **Următoarea** cere ca problema curentă să fie rezolvată și să existe o destinație eligibilă. La capăt de capitol poate reveni la prima problemă anterioară nerezolvată.
- Indiciile din Mat în 1, 2 și 3 arată întâi piesa, apoi destinația cu săgeată. Ecranul compact păstrează etichetele accesibile complete, derularea separată a explicației și ținta de 48 px pentru becul de 20 px.

</details>

<details>
<summary><strong>Referințe — coordonator, progres și observații</strong></summary>

- [Coordonatorul problemelor](src/main/web/study-quests.mjs) · [Regulile workerului](src/main/java/ro/atf/chess/study/WebQuestStudy.java) · [Modelul progresului](../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestProgress.java)
- [Testele coordonatorului](tests/study/lessons/study-quests.test.mjs) · [Dovezile fluxului](../docs/board/README.md#dovezi-pentru-fluxul-problemelor)

</details>

### Deschideri

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Păstrarea lecției și a redării AI la poziția aleasă
    accDescr: Lecția oferă indiciul predat. Analiza calculată se publică doar pentru aceeași lecție, semimutare și același FEN.
    Cursor["Poziție din lecție"] -->|indiciu lecție| Taught["Mutare predată"]
    Cursor -->|AI activ| Calc["Caută recomandări"]
    Calc -->|aceeași poziție| Ready["Scor și linii"]
    Calc -->|altă poziție| Drop["Ignoră răspunsul"]
    Ready -->|deschide linia| Preview["Redare independentă"]
    Preview -->|revine| Cursor
```

<details>
<summary><strong>Legendă — linia predată, calcul și navigare</strong></summary>

- `OpeningLesson` deține prefixul, replica din repertoriu și istoricul. Indiciul predat urmează lecția. **Joacă de aici** folosește poziția analizată. Deschide explicația lecției pentru textul complet.
- Cererea AI aparține ID-ului lecției, semimutării și FEN-ului. Coordonatorul verifică poziția și numărul cererii la revenirea Stockfish. Java verifică și revizia pregătită și cheia contextului. Același rezultat acceptat alimentează bara și recomandările.
- Redarea păstrează un cursor separat pentru fiecare variantă. Comparația sare la mutarea decisivă numai dacă dovada și semimutarea există în linia verificată. Închiderea păstrează cursorul lecției și tabla sursă.

</details>

<details>
<summary><strong>Referințe — lecție, validare și redare</strong></summary>

- [Coordonatorul lecției](src/main/web/study-openings.mjs) · [Adaptorul Java](src/main/java/ro/atf/chess/study/WebOpeningStudy.java) · [Testele lecției](tests/study/lessons/study-openings.test.mjs)
- [Dovezile lecției](../docs/board/openings.md#dovezi-pentru-fluxul-deschiderilor) · [Contractul Stockfish](stockfish.md#scoruri-indicii-și-review)

</details>

### Tabla de analiză

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Afișarea poziției de studiu înaintea evaluării
    accDescr: Vizitele independente și cele din partidă restaurează stări diferite. Tabla apare înaintea evaluării. Analiza revine la semimutarea aleasă, iar salvarea verifică un slot liber.
    Menu["Studiu independent"] -->|marcaj local| Board["Semimutare aleasă"]
    Game["Contextul partidei"] -->|istoric și pas| Board
    Board -->|cere scor| Eval["Evaluează revizia"]
    Eval -->|rezultat curent| Board
    Board -->|analiză istoric| Review["Analiza partidei"]
    Review -->|reface vizita| Board
    Board -->|continuă| Slot["Verifică slot liber"]
```

<details>
<summary><strong>Legendă — vizită, evaluare și salvare</strong></summary>

- `AnalysisLine` validează mutările, ramificarea și cursorul. Studiul independent citește și scrie marcajul local. Deschiderea din partidă preia checkpointul, semimutarea aleasă și orientarea. Vizita își păstrează marcajul în memorie.
- Workerul returnează întâi tabla funcțională. La nevoie, inițializează Stockfish pentru cererea separată `evaluate`. Schimbarea semimutării sau a rutei înlocuiește evaluarea în așteptare. Numai răspunsul vizitei curente și al celei mai recente cereri poate actualiza tabla.
- **Analizează toate mutările** deschide analiza la semimutarea aleasă. Închiderea analizei reface vizita și readuce focusul pe comanda de deschidere. Înapoi din studiul contextual revine la partida activă sau arhivată de origine.
- Coloana din stânga și banda de mutări urmează semimutarea aleasă. Zonele pieselor capturate rămân fixe și refolosesc imaginile și descrierile accesibile din partida cu AI. Redarea separată a unui indiciu golește aceste zone.
- **Continuă ca partidă salvată** cere un slot liber și salvează orientarea și opțiunea replicilor automate. Studiul se închide după ce salvarea reușește.

</details>

<details>
<summary><strong>Referințe — proprietarii stării și revenirea</strong></summary>

- [Sesiunea de analiză](src/main/web/study-analysis.mjs) · [Rutarea cererilor Stockfish](src/main/web/stockfish-analysis.mjs) · [Navigarea în studiu](src/main/web/game-review.mjs)
- [Testele sesiunii și răspunsurilor întârziate](tests/study/analysis/analysis-study.test.mjs) · [Dovezile tablei de analiză](../docs/board/README.md#dovezi-pentru-tabla-de-analiză)
- [Analiza pe semimutare](game-review.md#analiza-partidei) · [Salvarea unei partide](games.md#partide-salvate-și-încheiate)

</details>

## Tabla din Probleme și din partidă

Tabla de analiză este reperul. `board-layout.css` păstrează într-un singur loc limita pătratului, calculată în coloana `--play-column` după spațiul pentru antet, navigare, feedback și locurile jucătorilor.

| Zonă | Contract |
| --- | --- |
| Lățime | Margini și paletă comune în joc și studiu. Bara vizibilă are 8 px și spațiu de 5 px. Pătratul folosește lățimea rămasă. |
| Înălțime | Consumatorii folosesc o singură rezervă de înălțime. Tabla și comenzile de 48 px încap pe profilul standard. Detaliile se derulează intern. |
| Poziție | Rândurile pentru indiciu și continuare au spațiu rezervat. Pe scund, tura și profilul împart un rând cu text accesibil complet. Istoricul și redeschiderea păstrează pătratul. |
| Antet | Deschiderile dau reperul pentru titlu și Înapoi. Textul începe la marginea logică în coloana comună. Pe landscape compact se reduc marginile, iar panoul cu opțiuni rămâne ancorat și restabilește focusul cu Escape. |
| Rută | Schimbarea ecranului resetează derularea documentului. Pașii din același ecran păstrează derularea, iar Înapoi și Înainte refolosesc intrarea din istoric. |

`chess-controls.css` păstrează săgețile de 48 px și stilul poziției, iar `line-navigation.mjs` arată mutarea selectată. **Start**, ambră pentru prima și turcoaz pentru ultima rămân vizibile și accesibile. O singură mutare are ambele marcaje. Adaptoarele păstrează cursoarele variantelor și comenzile proprii, inclusiv indiciul sau Pericol. Adaptoarele împart 14 fixture-uri `MatchHistorySelection`, inclusiv captură, rocadă, promovare, redeschidere și ramificare. Prima configurare AI are Înapoi înainte să existe o partidă. Înapoi și Anulează păstrează jocul salvat care a deschis formularul. [Comenzile jocului](games.md#opțiunile-partidei-cu-ai)

**Reper landscape.** La **740 × 420 CSS px**, cu text **130%**, `OpeningLessonLayout` așază explicația lângă tablă, păstrează ambele etichete și permite derulare doar în detalii. Proba măsoară aproximativ **257 px** Web față de **258 de unități logice** native. Catalogul rămâne centrat și pașii păstrează dreptunghiul. [Proba compactă RO/EN](../docs/testing/README.md#analiza-în-partida-cu-ai)

`ChessWebBoardSizingTest` verifică zece cazuri independente. `BoardSizingGovernanceTest` păstrează un singur proprietar CSS și verifică limita comună. Browser MCP măsoară randarea. [Verificarea dimensiunilor](../docs/testing/README.md#intrarea-în-meniul-web)

## Explicațiile și progresul la actualizare

Fixture-ul de upgrade preia două probleme rezolvate și o poziție neîncheiată din Antrenament tactic, salvate de un pachet Pages publicat anterior.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Redeschiderea unui profil de Studiu în pachetul candidat
    accDescr: Restaurează pozițiile rezolvate și pe cea neîncheiată, consultă explicația fără scriere și acordă o singură dată punctele problemei rămase.
    Saved["Salvare anterioară"] -->|încarcă salvarea| Open["Restaurează după ID"]
    Open -->|rezolvate| Replay["Redare fără scriere"]
    Open -->|neîncheiată| Finish["Rezolvă problema"]
    Finish -->|acordă o dată| Total["30 de puncte"]
    Replay -->|păstrează datele| Open
```

<details>
<summary><strong>Legendă — redare, exercițiu în curs și punctaj</strong></summary>

- **Tactică**, **Antrenament tactic** și **Mutarea intermediară** folosesc `QuestPayoff` din catalog. Explicațiile arată mutarea, captura, bilanțul material și, când există, lecția sau apărarea. **Pericol** marchează câmpul verificat și anunță motivul separat.
- Candidatul restaurează ID-ul, semimutarea și tabla salvate în Antrenament tactic, alături de cele două rezolvări și 20 de puncte. Tablele rezolvate își păstrează starea. Explicația păstrează datele salvate, iar redarea poate începe la cadrul final.
- După rezolvarea exercițiului rămas, candidatul ajunge la trei rezolvări și 30 de puncte. Repetarea soluției aduce zero puncte.

</details>

<details>
<summary><strong>Referințe — explicațiile din catalog și profilul exportat din Pages</strong></summary>

- [QuestPayoff.java](../chess-core/src/main/java/ro/atf/chess/puzzle/QuestPayoff.java) · [study-quests.mjs](src/main/web/study-quests.mjs)
- [study-quests-worker.test.mjs](tests/study/lessons/study-quests-worker.test.mjs) · [material-progress-previous.json](tests/study/lessons/material-progress-previous.json)

</details>

| Probă | Limita observației |
| --- | --- |
| Fixture în pachetul TeaVM | Redă salvarea prin intrarea compilată `studyCommand`. Verifică ID-ul, poziția, starea de rezolvare și punctajul. |
| Upgrade în browser | Păstrează aceeași origine când schimbi pachetul servit. Reîncarcă profilul anterior și verifică în interfață aceleași poziții și totaluri. |
| Upgrade Android semnat | Observă datele originale după instalarea peste versiunea anterioară, cu același ID de aplicație și același semnatar. [Upgrade-ul progresului Android](../docs/testing/android/progress-upgrade.md#proba-de-upgrade-semnat) |

## Verificarea studiului

Rulează întâi componentele cu stocare și controale simulate în copia TMP. `ChessWebStudyShellTest` execută și comenzile workerului TeaVM prin Node când primește `$site`.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyShellTest,ChessWebQuestStudyTest,ChessWebOpeningStudyTest,ChessWebAnalysisStudyTest' "-Dchess.study.bundle=$site" "-Dchess.extent=$report"
```

| Profil Browser MCP | Ce verifici |
| --- | --- |
| Compact 360 × 640, text 130% | Mat în 1, 2 și 3, indiciile, reluarea după apărare, punctele după reload, tabla fixă la meniu și focusul după Escape. |
| Desktop 1280 × 900, text 100% | Lecția italiană și accesul la bară. În Tablă de analiză, verifică o linie lungă, semimutarea, rândul activ și revenirea din raport. |
| Implicit 1280 × 720, EN/RO | În lecția italiană, schimbă tabul și parcurge linia. Păstrează latura sursei și taburile de 48 px. După închidere și reload verifică cursorul, geometria, focusul și derularea zero. |

`ChessWebOpeningLandscapePlaywrightE2e` verifică EN/RO la 740 × 420 cu text 130%. Folosește `chess.web.bundle`, `chess.web.playwright.browser`, `chess.web.playwright.source` și o cale nouă pentru `chess.web.opening.extent`.

Verifică schimbarea adreselor între cele trei destinații și comenzile Înapoi și Înainte din browser. Pentru comparația nativă, APK 0.15.2 la 720 × 1280, 320 dpi și font 1,3× rămâne reperul documentat. Consemnează fereastra utilă și aceeași poziție și limbă în pereche.

`ChessWebStudyPublication` include capturile în Extent și verifică profilul, hashul originalului și proveniența cadrelor Android. Capturile native din alte ediții sau profiluri oferă repere, cu verdictul vizual integral deschis.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyPublication' "-Dchess.web.study.browser=$browserReceipts" "-Dchess.web.study.native=$nativeReferences" "-Dchess.web.study.source=$sourceCommit" "-Dchess.web.study.extent=$report"
```

[Matricea de paritate](parity.md#contracte-și-probe) · [Dovezile edițiilor publicate](../artifacts/releases/README.md)
