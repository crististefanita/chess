# Motorul Chess Lab în browser

## Pe scurt

Browserul rulează motorul Java comun într-un worker TeaVM. Adaptorul Web gestionează interacțiunile, layoutul și stocarea locală. [Analiză Stockfish](stockfish.md) · [Contracte APK–Web](parity.md#contracte-și-probe) · [Feedback deschis](../docs/feedback/web-parity.md)

## Build și verificare

Alege profilul cel mai restrâns care poate observa schimbarea. Păstrează aceeași poziție, limbă și același pachet când compari randarea.

| Profil | Selector executabil sau traseu în browser | Dovada păstrată |
| --- | --- | --- |
| JVM și interfață Web simulată | [ChessWebShellTest](../atf-tests/src/test/java/ro/atf/chess/ChessWebShellTest.java) · [ChessWebOpeningStudyTest](../atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java) | Aserțiunile de meniu, lecție și focus în Extent. |
| Worker TeaVM din pachet | [ChessWebParityPublication](../atf-tests/src/test/java/ro/atf/chess/ChessWebParityPublication.java), cu `chess.web.bundle` | Rezultatele JVM și worker pentru aceleași resurse și poziții. |
| Browser MCP · 1280 × 720, EN/RO | Deschideri → lecția italiană → redă o recomandare → închide și reîncarcă. [Proba de studiu](study.md#verificarea-studiului) | Identitatea pachetului, geometria sursei și a redării, taburile de 48 px, derularea și semimutarea reluată. |
| Chromium · 740 × 420, text 130%, EN/RO | [ChessWebOpeningLandscapePlaywrightE2e](../atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningLandscapePlaywrightE2e.java) | Panourile alăturate ale lecției, tabla fixă, încadrarea și capturile în Extent dedicat. |
| Browser cu pachet local · partide salvate și încheiate | [ChessWebMatchListPlaywrightE2e](../atf-tests/src/test/java/ro/atf/chess/ChessWebMatchListPlaywrightE2e.java) | Aserțiuni, acțiuni și capturi pentru liste, reload și navigarea în studiu. |
| Browser MCP · Studiu, 360 × 640 și 1280 × 900 | [ChessWebStudyPublication](../atf-tests/src/test/java/ro/atf/chess/ChessWebStudyPublication.java) importă recepțiile capturilor. | Profilul, revizia și amprentele capturilor originale. Capturile APK arhivate servesc ca repere. |
| Pages · pachet publicat | [PagesWorkflowComponentTest](../atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java) și [verificarea livrării Pages](parity.md#publicarea-linkului) | Verdictul componentei, apoi execuția Actions și comparația HTTPS pentru arborele static selectat. |

[Rețeta de build](verification.md#paritatea-web-a-motorului) · [Pachete de teste](tests/README.md) · [Dovezile edițiilor publicate](../release/README.md)

### Identitatea pachetului Web

Manifestul ordonat al runtime-ului determină calea `runtime/<SHA-256>/`. [Resurse versionate și verificarea reîncărcării](verification.md#actualizarea-pachetului-web)

## Motor comun și adaptoare de platformă

Android și Web folosesc aceleași reguli, cataloage și contracte Java de
partidă din `chess-core`. Ecranele, tabla și navigarea aparțin adaptorului
fiecărei platforme.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Core["Java și YAML"] -->|împachetează| Native["Android APK"]
    Core -->|compilează| Bundle["Pachet TeaVM"]
    Bundle -->|încarcă workerul| Browser["Web UI"]
    Native -->|persistă| Prefs["SharedPreferences"]
    Browser -->|persistă| Local["localStorage"]
```

<details>
<summary><strong>Legendă · De la motor la cele două aplicații</strong></summary>

- Gradle include resursele YAML în APK. Adaptorul nativ redă prin Android
  `View` și conectează `MatchStore` la preferințele aplicației.
  [Gradle](../android/app/build.gradle) · [Stocarea nativă](../android/app/src/main/java/ro/atf/chess/android/AndroidGamePreferences.java)
- Generatorul Web citește aceleași YAML-uri în timpul buildului. TeaVM
  compilează motorul și adaptorul Java într-un modul ES, iar browserul
  îl execută în worker. Interfața convertește intrările în comenzi și
  salvează starea pe originea Web. [Build](Build-ChessWeb.ps1) · [Worker](src/main/web/engine-worker.mjs)
- Cazurile portabile compară rezultatele pe JVM și în workerul împachetat.
  Testele adaptoarelor măsoară poziția, comenzile și accesibilitatea pentru
  fiecare interfață. [Contracte și probe](parity.md#contracte-și-probe)

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Build-ChessWeb.ps1](Build-ChessWeb.ps1)
- [engine-worker.mjs](src/main/web/engine-worker.mjs)
- [build.gradle](../android/app/build.gradle)

</details>

## Partida cu AI

[Configurarea AI și profilul](games.md#partida-cu-ai)

### Controlul replicilor AI

[Replici automate și manuale](games.md#controlul-replicilor-ai)

### Analiza în partida cu AI

[Evaluare, indicii și redare](games.md#analiza-în-partida-cu-ai)

### Culorile mutărilor din analiza partidei

[Calificative și culori](game-review.md#culorile-mutărilor-din-analiza-partidei)

### Tabla din Probleme și din partidă

[Dimensiunea tablei și navigarea](study.md#tabla-din-probleme-și-din-partidă)

## Partide salvate și încheiate

[Partide salvate și istoric](games.md#partide-salvate-și-încheiate)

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

[Probleme, Deschideri și Tabla de analiză](study.md#studiu)

### Explicațiile și progresul la actualizare

[Explicații, progres și actualizare](study.md#explicațiile-și-progresul-la-actualizare)

### Opțiunile partidei cu AI

[Meniul partidei și focusul](games.md#opțiunile-partidei-cu-ai)

## Partida locală și o analiză nouă

[Partidă locală și analiză nouă](games.md#partida-locală-și-o-analiză-nouă)

## Analiza partidei

[Importul și verificarea analizei](game-review.md#analiza-partidei)
