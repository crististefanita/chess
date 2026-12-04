# Chess Lab

Chess Lab permite partide cu AI, probleme și studiul deschiderilor pe Android și în browser. Codul Java comun deține jocul legal și starea învățării. Analiza calculată folosește Stockfish Lite pe Web și Android. Jocul Web publicat oferă adversarii Native Basic, Advanced și Hard, precum și opțiunea jucabilă separată Stockfish Lite, care folosește repertoriul Hard comun înaintea căutării. Ediția Android semnată 0.18.1 include aceeași opțiune de adversar. Adaptoarele prezintă jocul, iar testele și livrarea fac auditabile comportamentul și artefactele.

[Contractul analizei](docs/feedback/stockfish-web.md) guvernează indiciile, bara și Analiza partidei pe ambele platforme. Îmbunătățirea Native Hard are un [protocol A/B și Elo](docs/testing/hard-ab-elo.md) separat.

[Fiabilitatea și calibrarea Elo Stockfish Lite](docs/testing/engine/calibration/lite-opponent.md) documentează deciziile legale fără scor, analiza exactă, suita focalizată și măsurarea pilot/final cu plafon declarat.

<a id="play"></a>
<a id="jocul"></a>

## Jocul

- [Descarcă APK Chess Lab 0.18.1](https://github.com/crististefanita/chess/releases/download/v0.18.1/ChessLab-0.18.1.apk)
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

<a id="technology-stack"></a>
<a id="tehnologii-folosite"></a>
<details>
<summary><strong>Tehnologii folosite — execuție, raportare și verificare</strong></summary>

| Tehnologie | Rol în Chess Lab | Owner sau declarație |
|---|---|---|
| Java 21 / Java 17 | JDK 21 construiește uneltele și testele JVM; Android și sursele Web portabile țintesc Java 17. | [POM rădăcină](pom.xml), [opțiuni Android](android/app/build.gradle), [build Web](web/Build-ChessWeb.ps1) |
| Maven | Reactor: **2** module, `release-tools` și `atf-tests`; JAR de release independent (RAG / ReleaseGate) și verificare JVM. | [POM rădăcină](pom.xml), [POM teste](atf-tests/pom.xml) |
| Gradle / Android SDK | Aplicație nativă și instrumentare; minim API 26, țintă API 36. ADB conduce sanity-ul Android explicit. | [Build Android](android/app/build.gradle), [runner sanity](scripts/run-android-sanity.ps1) |
| TeaVM | Compilează motorul Java comun în workerul browserului; jocul nu cere un JVM la distanță. | [Dependențe compilator](web/tools/teavm-dependencies.xml), [intrare build](web/Build-ChessWeb.ps1) |
| Stockfish Lite | Analiză calculată locală și adversarul Stockfish opțional; profilurile Native păstrează căutarea proprie. | [Motor Web fixat](web/src/main/web/stockfish/manifest.json), [împachetare Android](android/stockfish-package.gradle), [contract furnizor](web/stockfish.md) |
| HTML / CSS / JavaScript | Ecrane Web, mesaje worker și persistență locală; WebAssembly execută motorul Stockfish fixat. | [Surse Web](web/src/main/web), [contract platformă](web/README.md) |
| SnakeYAML / JSON | YAML definește cataloage și politici; JSON structurat transportă starea, observațiile furnizorului și dovezile. | [Cataloage](chess-core/src/main/resources), [dependențe teste](atf-tests/pom.xml), [dependențe release](release-tools/pom.xml) |
| ATF Reporting / Test Kit | Reporting publică aserțiuni în HTML Extent/fallback; Test Kit integrează JUnit. Consumatorul de teste le selectează împreună cu Governance Kit în scope `test`. Validatorul independent de release folosește și Governance Kit cu nucleul neutru Core ca dependențe de tooling. | [POM teste](atf-tests/pom.xml), [POM release](release-tools/pom.xml), [mecanisme comune](lib/README.Governance.md), [adaptor audit](atf-tests/src/test/java/ro/atf/chess/ExtentAudit.java) |
| ExtentReports / Spark | Rendererul Reporting folosește șabloane FreeMarker și inspecție HTML Jsoup, prin dependența consumată în scope `test`. | [POM Reporting fixat](lib/atf-reporting-1.0.0-j25.pom), [adoptare Reporting](lib/README.Reporting.md) |
| JUnit 5 / JUnit Platform | Suite de componente, guvernanță și benchmark, cu contracte explicite de aserțiuni și dovezi. | [POM teste](atf-tests/pom.xml), [owneri suite](atf-tests/src/test/java/ro/atf/chess/suites) |
| Playwright for Java | Interacțiuni browser și verificări Web randate explicite, în scope `test`. Probele Android folosesc ADB/instrumentare. | [POM teste](atf-tests/pom.xml), [strategia de testare](docs/testing/README.md) |
| Node.js | Componente DOM/worker cu mock, teste de protocol, împachetare și recepții originale importate în Extent. | [Componente Web](web/tests), [punte de aserțiuni](web/tests/support/atf-node.mjs) |
| PowerShell | Builduri Web externe, pregătirea workspace-ului și sanity Android focalizat. | [Build Web](web/Build-ChessWeb.ps1), [workspace de release](release-tools/scripts/ReleaseWorkspace.ps1) |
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

Jocul Web publicat și ediția Android semnată 0.18.1 includ adversarul jucabil Stockfish Lite. Calificarea Android verifică motorul inclus și ambele poziții anterior blocate pe APK-ul semnat exact.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Android["Android UI"]
    Web["Web UI"]
    Worker["TeaVM worker"]
    Engine["chess-core<br/>reguli și stare"]
    Stockfish["Stockfish Lite<br/>analiză și adversar"]
    Projection["Poziție și acțiuni legale"]
    Android -->|transmite comenzi| Engine
    Android -->|rulează analiza separat| Stockfish
    Web -->|trimite cereri cu revizie| Worker
    Worker -->|rulează motorul compilat| Engine
    Worker -->|cere analiză| Stockfish
    Stockfish -->|întoarce variante evaluate| Worker
    Engine -->|întoarce proiecția publică| Projection
```

<details>
<summary><strong>Legendă — motor comun și limitele adaptoarelor</strong></summary>

- Diagrama urmărește comenzile la execuție. Workerul Web conține motorul compilat cu TeaVM; nu apelează un JVM la distanță pentru a decide mutările legale.
- Java deține regulile, căutarea adversarului Native, interpretarea catalogului și salvările. Brokerul Web și procesul Android rulează Stockfish Lite; Java validează variantele independent de căutarea adversarului. [surse, opțiuni și verificări](web/stockfish.md).

- O aserțiune JVM sau de worker demonstrează o tranziție de stare. Pixelii nativi, layoutul browserului, accesibilitatea și restartul procesului cer proba de platformă corespunzătoare. [Atlasul arhitecturii](docs/architecture.md)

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
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Source["Motor Java + YAML"]
    Android["Android :app"]
    Worker["TeaVM worker"]
    Tests["atf-tests<br/>JVM"]
    Tools["release-tools"]
    Receipts["Recepții de platformă"]
    Extent["Extent HTML"]
    Gate["ReleaseGate"]
    Source -->|Gradle împachetează| Android
    Source -->|TeaVM compilează| Worker
    Source -->|Maven compilează| Tests
    Tools -->|furnizează JAR-ul| Tests
    Receipts -->|publică observații verificate| Tests
    Tests -->|înregistrează aserțiuni| Extent
    Android -->|identitate candidat| Gate
    Extent -->|dovezi calificate| Gate
```

<details>
<summary><strong>Legendă — builduri, rapoarte și scopul acceptanței</strong></summary>

- **Gradle** declară `:app` și include `chess-core/src/main/java` și `chess-core/src/main/resources` în buildul Android.
- **Maven** declară `release-tools` și `atf-tests`; compilează `release-tools/src/main/java` într-un JAR independent. Consumatorul compilează `chess-core/src/main/java` și încarcă `chess-core/src/main/resources`.
- **Biblioteci ATF** oferă `atf-reporting`, `atf-test-kit`, `atf-governance-kit` și `atf-core` cu scope `test` în consumatorul de teste. Validatorul independent de release folosește și mecanismele comune de guvernanță; aceste dependențe nu intră în codul jocului. [POM-ul testelor](atf-tests/pom.xml) · [POM release](release-tools/pom.xml) · [Gradle Android](android/app/build.gradle)
- Buildul Web pregătește aceleași resurse de catalog pentru TeaVM. Paritatea workerului compară comportamentul pachetului efectiv cu așteptările JVM; este o verificare explicită, fără a fi dedusă din sursele comune.
- Extent înregistrează aserțiunile selectate și dovezile de platformă importate. Recepțiile absente, străine sau incomplete nu trebuie transformate în rezultate acceptate de dispozitiv/browser.
- `ReleaseGate` verifică identitatea candidatului și dovezile publicării. Un fișier de raport nu califică singur o livrare. [Contract de livrare](docs/release/README.md)

</details>

<a id="verification"></a>
<a id="verificare"></a>

## Verificare

Folosește JDK 21 și Maven într-o copie izolată de studiu, cu ieșiri și cache Maven proprii. Această intrare focalizată verifică reguli comune, limitele suitelor și contractul documentației; nu construiește un APK și nu exercită un browser.

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=ChessWebRulesComponentTest,SuiteGovernanceTest,DocumentationGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

| Nivel | Demonstrează | Acceptanță separată |
|---|---|---|
| Componentă JVM | Reguli, tranziții de salvare, cataloage și proiecții controlate. | Randare nativă și comportament în browser. |
| Guvernanță | Limite de cod, linkuri de ghiduri, identitatea dovezilor și contracte de publicare. | Comportamentul efectiv al unui scenariu neexecutat. |
| Paritate Web și browser | Comportamentul workerului împachetat și UI observat pe profilurile selectate. | Instrumentare Android și ciclul de viață pe dispozitiv. |
| Sanity Android | Legarea Activity, interacțiune pe dispozitiv, capturi și persistență prin restart. | Calificare mai largă a livrării și forță AI măsurată. |

Jocul legal și corectitudinea analizei nu demonstrează forța de joc. Benchmarkurile cer pozițiile, bugetele și dovezile adversarului independent declarate; vezi [evaluarea AI](docs/board/ai-quality.md) și [strategia de testare](docs/testing/README.md).

### O schimbare guvernată

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Requirement["Comportament<br/>schimbat"]
    Owner["Responsabil motor<br/>sau adaptor"]
    Selection["Verificări și<br/>ghiduri afectate"]
    Review["Revizuire<br/>dovezi"]
    Contract["Contract<br/>actual"]
    Gap["Feedback<br/>activ"]
    Requirement -->|localizează| Owner
    Owner -->|urmărește| Selection
    Selection -->|verifică| Review
    Review -->|acceptat| Contract
    Review -->|lacună| Gap
    Gap -->|corectează| Owner
```

<details>
<summary><strong>Legendă — selecție, dovezi și feedback concis</strong></summary>

- RAG mapează schimbarea la ghidurile și verificările afectate. Selecția ajută alegerea dovezilor; reușita doar a etapei de selecție nu demonstrează comportamentul selectat.
- Revizuiește rezultatele componentelor și recepțiile de platformă necesare înainte de a actualiza contractul responsabil. Păstrează informațiile de implementare și comenzile aliniate cu codul live.
- Elimină elementele de feedback îndeplinite după documentarea contractului durabil acolo unde este util. Edițiile EN/RO păstrează aceleași căi, exemple și topologie a diagramelor.

</details>

<a id="published-release"></a>
<a id="ediția-publicată"></a>

## Ediția publicată

- [Chess Lab 0.18.1 · note de versiune](https://github.com/crististefanita/chess/releases/tag/v0.18.1)

## Puncte de intrare

<a id="entry-points"></a>
<a id="puncte-de-intrare"></a>

| Întrebare | Ghid responsabil |
|---|---|
| Cum se compun motorul, adaptoarele și sesiunile? | [Atlasul arhitecturii](docs/architecture.md) |
| Cum sunt definite regulile, problemele și starea învățării? | [Tabla și învățarea](docs/board/README.md) |
| Ce verificări și recepții demonstrează acceptanța? | [Strategia de testare](docs/testing/README.md) · [Build Web și paritate](web/README.md) |
| Cum sunt calificate și publicate artefactele? | [Proces de livrare](docs/release/README.md) |
| Ce artefacte sunt publicate și unde le pot audita? | [Ediția curentă și rapoartele Extent](release/README.md) |
| Unde sunt standardele și lacunele deschise? | [Indexul documentației](docs/README.md) · [Feedback activ](docs/feedback/README.md) |
