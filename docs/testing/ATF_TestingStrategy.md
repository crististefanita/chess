# Strategia de testare

<!-- atf-testing-strategy-owner -->

## Pe scurt

Alege verificarea minimă care poate observa comportamentul afectat. Adaugă o probă pe platformă când contractul depinde de împachetare, randare sau ciclul de viață. [Ghidul de testare](../../atf-tests/ATF_TestingGuide.md) · [Indexul testării și selecțiile executabile](README.md).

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

Componenta de recomandări Android rulează prin Maven/JUnit, iar analiza în aplicația instalată rulează prin instrumentare. Testul E2E Stockfish Web servește pachetul pregătit prin loopback. Consultați [ghidul executorilor și al dovezilor](../../atf-tests/ATF_TestingGuide.md#matricea-de-testare) înainte de a alege proba de platformă.

Pentru E2E nativ, identifică APK-ul instalat și profilul dispozitivului. Pentru Web, consemnează browserul și buildul servit. Păstrează recepțiile originale și capturile necesare afirmației. [Dovezi publicate](../../release/README.md#ediția-publicată)

Metoda exactă și etichetele aserțiunilor Extent sunt în ghidul funcționalității. [Fluxul partidei](../board/README.md#dovezi-pentru-fluxul-partidei) · [Probleme](../board/README.md#dovezi-pentru-fluxul-problemelor) · [Deschideri](../board/openings.md#dovezi-pentru-fluxul-deschiderilor)

- **Game Review pe JVM** · Verificați formatul salvat, legarea de partida arhivată și recuperarea după o scriere refuzată. În lipsa unui marcaj valid, revizuirea se deschide la rezultatul partidei. Când varianta salvată lipsește, sesiunea revine la mutarea din istoric. La redeschiderea din arhivă, verificați că un raport inutilizabil lasă partida disponibilă, că un checkpoint vechi nu poate redeschide marcajul și că o scriere refuzată păstrează poziția salvată. Verificați amprentele lipsă în registrul portabil, refuzul migrării pentru partide active sau rapoarte de la alt checkpoint și înlocuirea atomică a raportului cu ștergerea marcajului la reanaliza externă explicită. [Acoperire Game Review](../../atf-tests/README.md#acoperirea-marcajului-game-review)
- **Deschiderea arhivei** · Verificați ID-urile lipsă, metadatele fără checkpoint și intrările ilizibile sau neîncheiate. Confirmați că partidele încheiate independente rămân lizibile și că redeschiderea păstrează datele intacte. [Acoperirea persistenței](../../atf-tests/README.md#acoperirea-persistenței)
- **Restaurarea sesiunii în MatchStore** · Verificați ținta de reluare și datele persistate după o selectare refuzată. Verificați cu stocare și răspunsuri UCI controlate recuperarea din arhivă când slotul pierde checkpointul. Verificați legarea jurnalului de partidă când o salvare veche nu are ID sau alegerea de deschidere se schimbă și păstrarea jurnalului acceptat la scrieri întârziate, mai scurte sau invalide. Comparați contoarele JaCoCo pe metodă folosind octeți identici ai clasei și aceeași selecție de teste. [Acoperirea persistenței](../../atf-tests/README.md#acoperirea-persistenței)
- **Game Review pe Android** · Observați poziția afișată după restartul real al aplicației. [Calificarea Android](android/apk-review.md#calificarea-android-a-analizei-partidei)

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
