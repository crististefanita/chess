# Chess Lab

Chess Lab este o aplicație de șah pentru Android și browser. Poți juca împotriva unui adversar AI, rezolva probleme și studia deschideri. Regulile și progresul sunt partajate prin codul Java comun.

Native Basic, Advanced și Hard folosesc căutarea proprie. Stockfish Lite oferă analiză calculată și o opțiune separată de adversar pe Web și Android. Adversarul Lite folosește repertoriul Hard comun înainte să caute.

<a id="play"></a>
<a id="jocul"></a>

## Jocul

- [Descarcă APK Chess Lab 0.18.5](https://github.com/crististefanita/chess/releases/download/v0.18.5/ChessLab-0.18.5.apk)
- [Joacă în browser](https://crististefanita.github.io/chess/)

## Pe scurt

<a id="overview"></a>
<a id="pe-scurt"></a>
<a id="at-a-glance"></a>

| Zonă | Ce oferă |
|---|---|
| Joc | Mutări legale, replici AI, partide salvate și redare. |
| Studiu | Probleme selectate, deschideri, indicii și analiza poziției. |
| Comportament comun | Reguli Java și resurse YAML compilate pentru JVM, Android și workerul Web. |
| Verificare | Aserțiuni de componentă, probe explicite de platformă, dovezi Extent și proveniența livrării. |

Stiva de mai jos separă jocul livrat de uneltele de build și verificare. Declarațiile legate dețin versiunile și scope-urile dependențelor.

[Contractul analizei](web/stockfish.md) · [Protocolul A/B și Elo pentru Native Hard](docs/testing/hard-ab-elo.md) · [Fiabilitatea și calibrarea Stockfish Lite](docs/testing/engine/calibration/lite-opponent.md)

<a id="technology-stack"></a>
<a id="tehnologii-folosite"></a>
<details>
<summary><strong>Tehnologii folosite — execuție, raportare și verificare</strong></summary>

| Tehnologie | Rol în Chess Lab | Owner sau declarație |
|---|---|---|
| Java 21 / Java 17 | JDK 21 construiește uneltele și testele JVM; Android și sursele Web portabile țintesc Java 17. | [POM rădăcină](pom.xml), [opțiuni Android](android/app/build.gradle), [build Web](web/tools/Build-ChessWeb.ps1) |
| Maven | Reactor: **2** module, `release-tools` și `atf-tests`; JAR de release independent (RAG / ReleaseGate) și verificare JVM. | [POM rădăcină](pom.xml), [POM teste](atf-tests/pom.xml) |
| Gradle / Android SDK | Aplicație nativă și instrumentare; minim API 26, țintă API 36. ADB conduce sanity-ul Android explicit. | [Build Android](android/app/build.gradle), [runner sanity](scripts/run-android-sanity.ps1) |
| TeaVM | Compilează motorul Java comun în workerul browserului; jocul nu cere un JVM la distanță. | [Dependențe compilator](web/tools/teavm-dependencies.xml), [intrare build](web/tools/Build-ChessWeb.ps1) |
| Stockfish Lite | Analiză calculată locală și adversarul Stockfish opțional; profilurile Native păstrează căutarea proprie. | [Motor Web fixat](web/src/main/web/stockfish/manifest.json), [împachetare Android](android/stockfish-package.gradle), [contract furnizor](web/stockfish.md) |
| HTML / CSS / JavaScript | Ecrane Web, mesaje worker și persistență locală; WebAssembly execută motorul Stockfish fixat. | [Surse Web](web/src/main/web), [contract platformă](web/README.md) |
| SnakeYAML / JSON | YAML definește cataloage și politici; JSON structurat transportă starea, observațiile furnizorului și dovezile. | [Cataloage](chess-core/src/main/resources), [dependențe teste](atf-tests/pom.xml), [dependențe release](release-tools/pom.xml) |
| ATF Reporting / Test Kit | Reporting publică aserțiuni în HTML Extent/fallback; Test Kit integrează JUnit. Consumatorul de teste le selectează împreună cu Governance Kit în scope `test`. Validatorul independent de release folosește și Governance Kit cu nucleul neutru Core ca dependențe de tooling. | [POM teste](atf-tests/pom.xml), [POM release](release-tools/pom.xml), [mecanisme comune](lib/README.Governance.md), [adaptor audit](atf-tests/src/test/java/ro/atf/chess/audit/ExtentAudit.java) |
| ExtentReports / Spark | Rendererul Reporting folosește șabloane FreeMarker și inspecție HTML Jsoup, prin dependența consumată în scope `test`. | [POM Reporting fixat](lib/atf-reporting-1.0.0-j34.pom), [adoptare Reporting](lib/README.Reporting.md) |
| JUnit 5 / JUnit Platform | Suite de componente, guvernanță și benchmark, cu contracte explicite de aserțiuni și dovezi. | [POM teste](atf-tests/pom.xml), [owneri suite](atf-tests/src/test/java/ro/atf/chess/suites) |
| Playwright for Java | Interacțiuni browser și verificări Web randate explicite, în scope `test`. Probele Android folosesc ADB/instrumentare. | [POM teste](atf-tests/pom.xml), [strategia de testare](docs/testing/README.md) |
| Node.js | Componente DOM/worker cu mock, teste de protocol, împachetare și recepții originale importate în Extent. | [Componente Web](web/tests), [punte de aserțiuni](web/tests/support/atf-node.mjs) · [dependențele pilotului](release-tools/langgraph/package.json) |
| PowerShell | Builduri Web externe, pregătirea workspace-ului și sanity Android focalizat. | [Build Web](web/tools/Build-ChessWeb.ps1), [workspace de release](release-tools/scripts/ReleaseWorkspace.ps1) |
| Git / GitHub Releases | Surse versionate, ramuri de documentație aliniate și APK-uri semnate, cu verificarea descărcării complete. | [Proces de release](docs/release/README.md), [verificator de download autentificat](release-tools/scripts/verify-authenticated-download.ps1) |
| GitHub Actions / GitHub Pages | Publică commitul Web calificat după validarea cererii și a identității arborelui static. | [Workflow Pages](.github/workflows/chess-pages.yml), [cerere de publicare](web/publication.request), [rulări Actions](https://github.com/crististefanita/chess/actions) |
| Markdown / Mermaid | Ghiduri de owner, hărți de arhitectură, diagrame și legendele lor. | [Reguli de documentație](docs/README.md), [atlas de arhitectură](docs/architecture.md) |

Reporting publică dovezile primite. Componentele protejează granița declarată; randarea browserului și acceptarea ciclului de viață Android cer probele explicite ale platformei.

</details>

<a id="chess-architecture"></a>
<a id="arhitectura-chess"></a>

## Arhitectura Chess

### Reguli comune, interacțiune deținută de platformă

Android și Web transmit comenzi aceluiași contract de motor. Mutările legale, deciziile catalogului și tranzițiile partidelor salvate rămân în Java; fiecare adaptor deține interacțiunea cu ecranul, integrarea stocării locale și randarea.

Jocul Web și aplicația Android semnată includ adversarul Stockfish Lite. Calificarea ediției 0.18.1 a verificat motorul inclus și ambele poziții anterior blocate pe APK-ul semnat exact.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Android["UI Android"] -->|trimite comenzi| Engine["Chess Core"]
    Web["UI Web"] -->|trimite cereri| Worker["Worker TeaVM"]
    Worker -->|execută| Engine
    Android -->|rulează| Lite["Stockfish Lite"]
    Worker -->|solicită| Lite
    Engine -->|proiectează| Position["Poziție legală"]
```

<details>
<summary><strong>Legendă — motor comun și limitele adaptoarelor</strong></summary>

- Android și workerul TeaVM execută regulile Java comune. Clientul Web trimite cereri cu revizie workerului local.
- Fiecare adaptor apelează propriul transport Stockfish Lite. Java validează mutările legale și variantele întoarse.
- O aserțiune comună verifică o tranziție de stare. Probele de platformă verifică aspectul, accesibilitatea și restartul.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ChessGameSession.java](chess-core/src/main/java/ro/atf/chess/match/ChessGameSession.java)
- [AndroidStockfish.java](android/app/src/main/java/ro/atf/chess/android/AndroidStockfish.java)
- [engine-worker.mjs](web/src/main/web/engine-worker.mjs)

</details>

<a id="module-map"></a>
<a id="harta-modulelor"></a>
<details>
<summary><strong>Harta modulelor — responsabilități, builduri și verificare</strong></summary>

Zonele de surse și modulele de build au roluri diferite. Numai cele două rânduri marcate `Maven` sunt module ale reactorului; `chess-core` este un arbore comun de surse, iar Android și Web au puncte proprii de construire.

| Zonă | Deține | Granița de build și verificare | Ghid responsabil |
|---|---|---|---|
| [chess-core](chess-core/src/main) | Reguli, poziții, căutare, cataloage YAML și progres pe identități stabile. | Surse comune compilate de cele trei builduri; componentele JVM protejează regulile și tranzițiile. | [Ghidul motorului](chess-core/README.md) · [Tabla și învățarea](docs/board/README.md) · [Evaluarea AI](docs/board/ai-quality.md) |
| [android](android/app/src/main) | Meniuri, tablă, accesibilitate și adaptorul nativ de persistență. | Gradle `:app`; recepțiile instrumentării stabilesc comportamentul observat pe Android. | [Ghidul buildului Android](android/README.md) · [Modulul aplicației](android/app/README.md) · [Verificări Android](docs/testing/README.md) |
| [web](web) | UI browser, stocare locală, worker de reguli și integrarea analizei Stockfish. | Build TeaVM; componentele cu mock și verificarea workerului împachetat preced acceptarea explicită în browser. | [Build Web și paritate](web/README.md) · [Stockfish](web/stockfish.md) |
| [atf-tests](atf-tests) | Componente JVM, guvernanță și publicarea recepțiilor de platformă. | Modul `Maven`; suitele și aserțiunile importate păstrează scopul lor de verificare. | [Ghidul modulului](atf-tests/README.md) · [Strategia de testare](docs/testing/README.md) |
| [release-tools](release-tools/src/main) | Selecția ghidurilor afectate, identitatea candidatului, calificare și porți de publicare. | JAR/CLI `Maven`; guvernanța offline și promovarea candidatului folosesc dovezi separate. | [Ghidul modulului](release-tools/README.md) · [Proces de livrare](docs/release/README.md) |
| Dependențe | Artefacte ATF versionate, scope-uri Maven și proveniență. | Adoptare de binare JAR/POM; implementarea bibliotecilor comune rămâne la producător. | [Indexul local al bibliotecilor](lib/README.md) |

</details>

### Compunerea surselor și dovezile

[POM-ul rădăcină](pom.xml) declară două module Maven: `release-tools` produce biblioteca și CLI-ul de release, iar `atf-tests` consumă acel artefact. Android și Web își păstrează punctele proprii de construire.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Core["Java și YAML"] -->|alimentează| Android["Android"]
    Core -->|alimentează| Web["Worker Web"]
    Core -->|alimentează| Tests["Teste JVM"]
    Tools["Unelte release"] -->|furnizează JAR| Tests
    Tests -->|publică| Extent["Extent"]
    Extent -->|susține| Gate["ReleaseGate"]
    Android -->|fixează APK| Gate
```

<details>
<summary><strong>Legendă — builduri, rapoarte și scopul acceptanței</strong></summary>

- **Gradle** împachetează `:app` cu `chess-core/src/main/java` și `chess-core/src/main/resources`.
- **Maven** construiește `release-tools` din `release-tools/src/main/java`. Consumatorul `atf-tests` compilează și `chess-core/src/main/java` și încarcă `chess-core/src/main/resources`.
- **Biblioteci ATF** oferă `atf-reporting`, `atf-test-kit`, `atf-governance-kit` și `atf-core` cu scope `test` în consumatorul de teste.
- Extent prezintă aserțiunile JVM și recepțiile de platformă identificate. ReleaseGate verifică APK-ul și dovezile calificate.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [pom.xml](pom.xml)
- [Build-ChessWeb.ps1](web/tools/Build-ChessWeb.ps1)
- [ReleaseGate.java](release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java)

</details>

<a id="verification"></a>
<a id="verificare"></a>

## Verificare

Folosește JDK 21 și Maven într-o copie izolată de studiu, cu ieșiri și cache Maven proprii. Această intrare focalizată verifică reguli comune, limitele suitelor și contractul documentației; nu construiește un APK și nu exercită un browser.

<details>
<summary><strong>Rulează verificările focalizate</strong></summary>

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=ChessWebRulesComponentTest,SuiteGovernanceTest,DocumentationGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

</details>

| Nivel | Demonstrează | Acceptanță separată |
|---|---|---|
| Componentă JVM | Reguli, tranziții de salvare, cataloage și proiecții controlate. | Randare nativă și comportament în browser. |
| Guvernanță | Limite de cod, linkuri de ghiduri, identitatea dovezilor și contracte de publicare. | Comportamentul efectiv al unui scenariu neexecutat. |
| Paritate Web și browser | Comportamentul workerului împachetat și UI observat pe profilurile selectate. | Instrumentare Android și ciclul de viață pe dispozitiv. |
| Sanity Android | Legarea Activity, interacțiune pe dispozitiv, capturi și persistență prin restart. | Calificare mai largă a livrării și forță AI măsurată. |

Jocul legal și corectitudinea analizei nu demonstrează forța de joc. Benchmarkurile cer pozițiile, bugetele și dovezile adversarului independent declarate; vezi [evaluarea AI](docs/board/ai-quality.md) și [strategia de testare](docs/testing/README.md).

### O schimbare guvernată

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Change["Schimbare"] -->|arată| Owner["Responsabil"]
    Owner -->|alege| Check["Verificare"]
    Check -->|înregistrează| Review["Revizuire"]
    Review -->|actualizează| Guide["Ghid"]
    Review -->|deschide| Gap["Feedback activ"]
    Gap -->|trimite la| Owner
```

<details>
<summary><strong>Legendă — selecție, dovezi și feedback concis</strong></summary>

- RAG mapează schimbarea la ghidurile și verificările afectate. Selecția ajută alegerea dovezilor; reușita doar a etapei de selecție nu demonstrează comportamentul selectat.
- Revizuiește rezultatele componentelor și recepțiile de platformă necesare înainte de a actualiza contractul responsabil. Păstrează informațiile de implementare și comenzile aliniate cu codul live.
- Elimină elementele de feedback îndeplinite după documentarea contractului durabil acolo unde este util. Edițiile EN/RO păstrează aceleași căi, exemple și topologie a diagramelor.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ReleaseRag.java](release-tools/src/main/java/ro/atf/chess/release/rag/ReleaseRag.java)
- [documentation-lifecycle.md](docs/testing/documentation-lifecycle.md)

</details>

<a id="published-release"></a>
<a id="ediția-publicată"></a>

## Ediția publicată

- [Chess Lab 0.18.5 · note de versiune](https://github.com/crististefanita/chess/releases/tag/v0.18.5)

## Puncte de intrare

<a id="entry-points"></a>
<a id="puncte-de-intrare"></a>

| Întrebare | Ghid responsabil |
|---|---|
| Cum se compun motorul, adaptoarele și sesiunile? | [Atlasul arhitecturii](docs/architecture.md) |
| Cum sunt definite regulile, problemele și starea învățării? | [Tabla și învățarea](docs/board/README.md) |
| Ce verificări și recepții demonstrează acceptanța? | [Strategia de testare](docs/testing/README.md) · [Build Web și paritate](web/README.md) |
| Cum sunt calificate și publicate artefactele? | [Proces de livrare](docs/release/README.md) |
| Ce artefacte sunt publicate și unde le pot audita? | [Ediția curentă și rapoartele Extent](artifacts/releases/README.md) |
| Unde sunt standardele și lacunele deschise? | [Indexul documentației](docs/README.md) · [Feedback activ](docs/feedback/README.md) |
