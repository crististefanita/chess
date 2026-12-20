# Motorul Chess Lab în browser

## Pe scurt

Folosește indexul pentru a ajunge la ghidul Web potrivit. [Verificarea Web](verification.md) descrie selecția testelor și recepțiile. [Paritatea APK–Web](parity.md#contracte-și-probe) descrie contractele comune. [Analiza Stockfish](stockfish.md) descrie furnizorul și căutarea. [Feedback deschis](../docs/feedback/web-parity.md)

## Build și verificare

Fiecare rând trimite la o probă sau la ghidul care conține procedura. [Selecția testelor și a dovezilor](verification.md#pe-scurt)

| Profil | Unde rulează | Dovada păstrată |
|---|---|---|
| Node.js · navigare | [Execuție locală](tests/README.md#execuție-locală) | Ieșirea testelor pentru cazurile selectate de cursor și navigare. |
| JVM · interfață Web simulată | [Interfața Web](../atf-tests/src/test/java/ro/atf/chess/web/shell/ChessWebShellTest.java) · [Studiul deschiderilor](../atf-tests/src/test/java/ro/atf/chess/web/study/ChessWebOpeningStudyTest.java) | Comparațiile Extent pentru meniuri, lecții și focus. |
| Worker TeaVM împachetat | [Paritatea workerului](verification.md#paritatea-web-a-motorului) | Rezultatele JVM și worker pentru aceleași resurse și poziții. |
| Browser MCP · rejucarea deschiderii | [Profiluri de studiu](study.md#verificarea-studiului) | Identitatea pachetului, geometria redării, focusul și semimutarea reluată. |
| Chromium · landscape compact | [Testul landscape](../atf-tests/src/test/java/ro/atf/chess/web/evidence/study/ChessWebOpeningLandscapePlaywrightE2e.java) | Încadrarea panourilor, tabla fixă și capturile într-un raport Extent propriu. |
| Chromium · partide salvate și încheiate | [Testul listei de partide](../atf-tests/src/test/java/ro/atf/chess/web/evidence/match/ChessWebMatchListPlaywrightE2e.java) | Aserțiunile și capturile originale pentru liste, reîncărcare și studiu. |
| Chromium · Stockfish | [Proba Stockfish randată](stockfish.md#proba-stockfish-randată) | Indiciul, analiza și reîncărcarea pentru pachetul și browserul exact. |
| Browser MCP · capturi Studiu | [Publicatorul capturilor](../atf-tests/src/test/java/ro/atf/chess/web/evidence/study/ChessWebStudyPublication.java) | Amprentele capturilor originale, profilul și revizia. |
| Pachet publicat în Pages | [Testul fluxului](../atf-tests/src/test/java/ro/atf/chess/release/policy/PagesWorkflowComponentTest.java) · [Livrarea Pages](parity.md#publicarea-linkului) | Verdictul componentei, rularea Actions și comparația octeților prin HTTPS. |

[Rețeta de build](verification.md#paritatea-web-a-motorului) · [Pachete de teste](tests/README.md) · [Dovezile edițiilor publicate](../artifacts/releases/README.md)

### Identitatea pachetului Web

Manifestul ordonat al runtime-ului determină calea `runtime/<SHA-256>/`. [Resurse versionate și verificarea reîncărcării](verification.md#actualizarea-pachetului-web)

## Motor comun și adaptoare de platformă

Android și Web folosesc aceleași reguli, cataloage și contracte Java de
partidă din `chess-core`. Ecranele, tabla și navigarea aparțin adaptorului
fiecărei platforme.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Motorul Java comun în APK și în browser
    accDescr: Gradle împachetează motorul Java și YAML în APK. TeaVM compilează workerul folosit de interfața Web.
    Core["Java + YAML"] -->|Gradle| Native["APK"]
    Core -->|TeaVM| Browser["Worker"]
    Browser -->|deservește| UI["Web UI"]
```

<details>
<summary><strong>Legendă · De la motor la cele două aplicații</strong></summary>

- Gradle include resursele YAML în APK. Adaptorul nativ redă prin Android
  `View` și conectează `MatchStore` la preferințele aplicației.
  [Gradle](../android/app/build.gradle) · [Stocarea nativă](../android/app/src/main/java/ro/atf/chess/android/storage/AndroidGamePreferences.java)
- Generatorul Web citește aceleași YAML-uri în timpul buildului. TeaVM
  compilează motorul și adaptorul Java într-un modul ES, iar browserul
  îl execută în worker. Interfața convertește intrările în comenzi și
  salvează starea pe originea Web. [Build](tools/Build-ChessWeb.ps1) · [Worker](src/main/web/engine-worker.mjs)
- Cazurile portabile compară rezultatele pe JVM și în workerul împachetat.
  Testele adaptoarelor măsoară poziția, comenzile și accesibilitatea pentru
  fiecare interfață. [Contracte și probe](parity.md#contracte-și-probe)

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Build-ChessWeb.ps1](tools/Build-ChessWeb.ps1)
- [engine-worker.mjs](src/main/web/engine-worker.mjs)
- [build.gradle](../android/app/build.gradle)

</details>

## Partida cu AI

[Configurarea AI și profilul](games.md#partida-cu-ai)

### Controlul replicilor AI

[Replici automate și manuale](games.md#controlul-replicilor-ai)

### Opțiunile partidei cu AI

[Meniul partidei și focusul](games.md#opțiunile-partidei-cu-ai)

### Analiza în partida cu AI

[Evaluare, indicii și redare](games.md#analiza-în-partida-cu-ai)

### Culorile mutărilor din analiza partidei

[Calificative și culori](game-review.md#culorile-mutărilor-din-analiza-partidei)

### Tabla din Probleme și din partidă

[Dimensiunea tablei și navigarea](study.md#tabla-din-probleme-și-din-partidă)

## Partide salvate și încheiate

[Partide salvate și istoric](games.md#partide-salvate-și-încheiate)

## Analiza partidei

[Importul și verificarea analizei](game-review.md#analiza-partidei)

### Reluarea analizei unei partide arhivate

[Recuperează analiza arhivată](game-review.md#reluarea-analizei-unei-partide-arhivate)

### Continuarea din analiza partidei

[Continuă de la semimutarea analizată](game-review.md#continuarea-din-analiza-partidei)

### Graficul analizei partidei

[Graficul și semimutarea selectată](game-review.md#graficul-analizei-partidei)

### Tastatura în analiza partidei

[Focus și tastatură](game-review.md#tastatura-în-analiza-partidei)

### Cititorul de ecran în analiza partidei

[Arborele de accesibilitate și vorbirea](game-review.md#cititorul-de-ecran-în-analiza-partidei)

## Meniul principal și piesele

[Meniul principal și piesele](games.md#meniul-principal-și-piesele)

## Studiu

[Prezentarea studiului](study.md#studiu) · [Probleme](study.md#probleme) · [Deschideri](study.md#deschideri) · [Tabla de analiză](study.md#tabla-de-analiză)

### Explicațiile și progresul la actualizare

[Explicații, progres și actualizare](study.md#explicațiile-și-progresul-la-actualizare)

## Partida locală și o analiză nouă

[Partidă locală și analiză nouă](games.md#partida-locală-și-o-analiză-nouă)
