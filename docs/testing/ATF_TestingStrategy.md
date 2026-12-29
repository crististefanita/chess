# Strategia de testare

<!-- atf-testing-strategy-owner -->

## Pe scurt

Alege verificarea minimă care poate observa comportamentul afectat. Adaugă o probă pe platformă când contractul depinde de împachetare, randare sau ciclul de viață. [Execuția testelor și dovezile](#execuția-testelor-și-dovezile) · [Indexul testării și selecțiile executabile](README.md).

Păstrează datele și cifrele cu execuția originală. Publică dovezi pentru un reper de referință, o regresie activă sau o schimbare acceptată. [Ciclul dovezilor](documentation-lifecycle.md#stocarea-dovezilor-și-căile-arhivate) · [Revizia cu LangGraph](../release/README.md#pilotul-langgraph)

## De la schimbare la dovadă

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la schimbare la dovadă
    accDescr: Schimbarea duce la un test JVM sau la o probă pe platformă. Fiecare produce dovada specifică executorului.
    Change["Schimbare"] -->|selectează| JVM["Test JVM"]
    Change -->|cere UI| Platform["Probă UI"]
    JVM -->|consemnează| Evidence["Dovadă originală"]
    Platform -->|produce| Evidence
```

<details>
<summary><strong>Legendă — ce observă fiecare traseu</strong></summary>

- **Testul JVM** verifică o regulă, o tranziție sau un adaptor cu intrări controlate.
- **Proba UI** observă comportamentul real pe Android sau Web. Android poate furniza o recepție importată ulterior. Playwright scrie propriul raport de browser.
- **Dovada originală** leagă observația de rulare, intrări și graniță. Calificarea verifică proveniența și aria acesteia.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [test-matrix.md](../../atf-tests/test-matrix.md)
- [docs/testing/android](android/README.md)
- [web/tests](../../web/tests/README.md)

</details>

## Alegerea nivelului

Folosiți o poziție fixă, o singură tranziție de stare sau o intrare controlată în adaptor. Păstrați partidele complete pentru măsurători care cer rezultatul final.

| Nivel | Când îl folosim | Ce citim în dovadă |
|---|---|---|
| Unitar | Legalitatea mutărilor și scorul determinist | Rezultatul așteptat și cel observat pentru o regulă. |
| Componentă | Indicii, rejucare, recuperare și geometrie | Date controlate și un caz de refuz sau recuperare. [Suite JVM](README.md#suite-jvm) |
| Integrare | Paritate între motorul JVM și Web sau persistență între adaptoare | Rezultate pentru granița reală și intrările verificate. [Paritate Web](README.md#paritatea-web-a-motorului) |
| Guvernanță | Identitatea sursei și a rulării, paritate și recepții invalide | Regula verificată și contraexemplul respins. [Baza Git](#schimbarea-testelor-față-de-o-bază-git) |
| E2E sau sanity pe platformă | Împachetare, restart real, randare și accesibilitate | Recepția originală și captura aferentă. [Calificare UI](android/ui-promotion.md) |
| Benchmark | Transfer, Elo pe perechi și timpi | Bugetul fix, reperul independent și domeniul măsurat. [A/B și Elo](hard-ab-elo.md) |

- **Alege executorul.** Folosește Maven/JUnit pentru componenta de recomandări Android și instrumentarea pentru analiza din aplicația instalată. Proba Stockfish Web servește pachetul pregătit pe adresa locală a executorului. [Selecție după granița testată](#matricea-de-testare)
- **Identifică ce a rulat.** Pentru Android, notează APK-ul instalat și profilul dispozitivului. Pentru Web, notează browserul și buildul servit. Păstrează recepțiile originale și capturile necesare afirmației. [Dovezi publicate](../../artifacts/releases/README.md#ediția-publicată)
- **Găsește aserțiunile folosite.** Ghidul funcționalității descrie metoda și etichetele aserțiunilor Extent. [Fluxul partidei](../board/README.md#dovezi-pentru-fluxul-partidei) · [Puzzle-uri](../board/README.md#dovezi-pentru-fluxul-problemelor) · [Deschideri](../board/openings.md#dovezi-pentru-fluxul-deschiderilor)

<details>
<summary><strong>Exemple pentru analiza partidei și sesiunea salvată</strong></summary>

- **Game Review pe JVM** · Verificați legarea de partida arhivată, revenirea când marcajul nu se poate folosi și recuperarea după o scriere refuzată. Verificați migrarea și reanaliza externă explicită în componenta de stocare. [Acoperire Game Review](../../atf-tests/README.md#acoperirea-marcajului-game-review)
- **Deschiderea arhivei** · Verificați ID-urile lipsă, cheile invalide și rezultatele ilizibile. Confirmați că deschiderea listei păstrează datele și că următoarea finalizare salvată scrie rezultatul și ordinea refăcută împreună. [Recuperarea listei](../board/README.md#recuperarea-listei-de-partide-încheiate)
- **Restaurarea sesiunii** · Verificați ce se redeschide după un restart sau o selectare refuzată. Folosiți stocare și răspunsuri controlate ale motorului pentru legarea jurnalului de partidă. Comparați contoarele JaCoCo pe metodă cu octeți identici ai clasei și aceeași selecție de teste. [Acoperirea persistenței](../../atf-tests/README.md#acoperirea-persistenței)
- **Game Review pe Android** · Observați poziția afișată după restartul real al aplicației. [Calificarea Android](android/apk-review.md#calificarea-android-a-analizei-partidei)

</details>

<details>
<summary><strong>Trei exemple de selecție după risc</strong></summary>

| Schimbare | Verificarea minimă | Dovadă pe platformă |
|---|---|---|
| O mutare legală iese din varianta de deschidere | Verifică dacă lecția o refuză și acceptă mutarea prevăzută. | Folosiți un gest real când se schimbă interpretarea inputului în adaptor. |
| O fereastră îngustă comprimă tabla de rejucare | Verifică dacă explicațiile lungi păstrează dimensiunea tablei pătrate. | Verificați un profil afectat când se schimbă resursele de afișare. [Redare Android](android/android-replay.md#proba-compactă-de-release) |
| Analiza finală repetă o căutare salvată | Restaurează colectorul și verifică dacă solicită doar căutările lipsă. | Folosiți proba semnată când sunt vizate restartul real sau furnizorul împachetat. [Analiza partidei pe Android](android/apk-review.md#calificarea-android-a-analizei-partidei) |

- Deschidere — `OpeningLessonTest#onlyTheAuthoredMoveStartsTheLessonReply`.
- Geometria rejucării — `ReplayBoardLayoutTest#longExplanationsCannotReallocateTheMeasuredSquare`.
- Reluarea analizei — `StockfishReviewPersistenceComponentTest#processRestartResumesOnlyMissingPairsAndFinalAssemblyPerformsNoSearch`.

</details>

## Execuția testelor și dovezile

Aici găsești executorul, selecția executabilă și dovada pentru comportamentul modificat.

[Alegerea nivelului](#alegerea-nivelului) · [Matricea modul × nivel de testare](../../atf-tests/test-matrix.md)

### De la executor la dovadă

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum devine rezultatul unui test o dovadă verificabilă
    accDescr: Executorul selectat produce rezultatul original, verificat apoi față de comportamentul vizat și aria rulării.
    Runner["Executor"] -->|produce| Result["Rezultat original"]
    Result -->|susține| Review["Revizuirea ariei"]
```

<details>
<summary><strong>Legendă — citirea rezultatului original</strong></summary>

- O rulare JVM produce rezultate Surefire și comparații Extent. Testele Node.js directe au propria ieșire de test.
- O rulare în aplicația Android instalată produce observații pe dispozitiv, recepții și capturi. Playwright consemnează pachetul servit, browserul real și comportamentul observat.
- Corelați rezultatul cu sursa, intrarea și granița selectată. Un caz omis nu furnizează o aserțiune trecută.

</details>

<details>
<summary><strong>Referințe — configurare și responsabilii dovezilor</strong></summary>

- [Configurația testelor Maven](../../atf-tests/pom.xml)
- [Procedura Android sanity](android/sanity.md)
- [Verificarea Stockfish Web](../../web/stockfish.md#verificare)

</details>

### Matricea de testare

Alegeți granița afectată. Procedura legată conține selecția exactă, condițiile de rulare și dovada așteptată.

| Granița afectată | Prima verificare |
|---|---|
| Reguli, probleme sau partide | [Componente JVM](../../atf-tests/test-matrix.md#suite-jvm) |
| Navigare sau interfață Web | [Node.js sau JVM](../../web/tests/README.md#execuție-locală) |
| Worker Web împachetat | [Paritatea workerului](../../web/verification.md#paritatea-web-a-motorului) |
| Recomandări sau analiză Android | [Verificări Android](android/README.md) |
| Stockfish în browser | [Probă Web randată](../../web/stockfish.md#proba-stockfish-randată) |
| Documentație sau politica dovezilor | [Verificări de guvernanță](../governance/README.md#verificarea-documentației) |

Pentru o clasă sau o singură metodă de test, deschideți [selectorii exacți](../../atf-tests/test-matrix.md#selectori-exacți). Folosiți procedura platformei când schimbarea privește o resursă împachetată, o acțiune reală sau reîncărcarea.

### Rulează suita offline

Dintr-un checkout temporar, folosiți JDK 21, Maven și Node.js disponibile în PATH. Alocați argumentele depozitului Maven privat și o cale de raport nouă pentru fiecare rulare. [Pregătirea buildului](../../release-tools/README.md#build-și-comenzi)

<details>
<summary><strong>Rulați selecția implicită sau o suită primară</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
```

</details>

Maven fără filtru folosește `ChessJvmSuite`. Aceasta include cazurile de componentă și guvernanță selectate prin etichete. Folosiți o singură suită primară pentru a restrânge rularea. [Suite JVM și verificări activate explicit](../../atf-tests/test-matrix.md#suite-jvm)

### Citirea și păstrarea dovezii

1. **Verificați selecția.** Confirmați revizia sursei, suita sau metoda exactă, intrările și profilul platformei, când se aplică.
2. **Verificați observația.** Citiți valorile așteptate și efective din Extent cu rezultatul Surefire, recepția nativă sau captura de browser corespunzătoare. La importul unei recepții, păstrați identitatea rulării originale și verdictul acesteia.
3. **Verificați aria.** Menționați granița exercitată și verificările încă necesare. [Revizuirea opțională cu LangGraph](../../atf-tests/test-matrix.md#revizuirea-cu-langgraph) reconciliază planurile JVM cu recepțiile originale. [Dovezile publicate](../../artifacts/releases/README.md) trec prin calificarea release-ului.

Dacă un eșec cere o nouă rulare, folosiți un raport nou și păstrați eșecul original pentru comparație. [Indexul testării](README.md) · [Ciclul de viață al dovezilor](documentation-lifecycle.md)

## Schimbarea testelor față de o bază Git

Folosiți [ghidul registrului schimbărilor](../governance/ATF_Test_Changes_Baseline.md#revizuirea-unei-schimbări) pentru a revizui diff-ul protejat, a alege proba minimă și a completa [controlul YAML](test-changes.yaml).

<details>
<summary><strong>Revizuiește schimbarea față de baza Git</strong></summary>

```powershell
mvn test "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent"
```

</details>

- Setați valoarea reviewBase la SHA-ul complet al strămoșului comun ales pentru revizuire și testChangeExtent la o cale HTML nouă în TMP. Testul arhivează decizia și scrie separat Extent pentru metodele executate.
- Preflight-ul de distribuție acceptă recepția pentru un candidat Git curat și o bază distinctă. [Preflight](../release/README.md#calificare-și-publicare)
