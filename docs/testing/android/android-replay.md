# Verificarea redării pe Android

## Pe scurt

Instrumentarea Android verifică dimensiunea tablei sursă, accesul la comenzi și mutarea selectată în timpul redării. Alegeți proba în funcție de schimbare. Pentru modificări ale modelului porniți de la componentele de geometrie și cursor. [Contractul tablei](../../board/README.md#redare-la-dimensiunea-sursei) · [Strategia de testare](../README.md#alegerea-nivelului)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Verificarea redării de la sursă la raport
    accDescr: Fixture-ul verifică geometria sursei și cursorul. Proba de platformă păstrează rezultatul observat pentru Extent.
    Source["Tablă"] -->|redare| Probe["Captură"]
    Probe -->|import| Extent["Extent"]
```

<details>
<summary><strong>Legendă — alegerea dovezii</strong></summary>

- Componentele verifică geometria și cursorul cu intrări fixe.
- Probele compactă, mărită și de rotație observă contracte diferite pe dispozitiv.
- Publicatorul verifică recepția originală și leagă capturile de rularea exactă.

</details>

<details>
<summary><strong>Referințe — model și publicator</strong></summary>

- [ReplayBoardLayout.java](../../../chess-core/src/main/java/ro/atf/chess/board/ReplayBoardLayout.java)
- [AndroidSanityPublication.java](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

| Verificare | Ce observați |
|---|---|
| Componente JVM | Geometria, alegerea ramurii legale și restaurarea cursorului pe poziții fixe. |
| [APK semnat compact](#proba-compactă-de-release) | Teoria deschiderilor și ambele variante **De ce?** în portret, RO și EN. |
| [Dimensiunea sursei și text mărit](#dimensiunea-sursei-și-textul-mărit) | Tabla sursă pe trei profiluri. Proba semnată observă fiecare orientare aleasă. |
| [Rotație cu redarea deschisă](#rotația-în-timpul-redării) | Recrearea activității cu varianta selectată și cursorul vizibile. |

Folosiți `ReplayBoardLayoutTest` și `ReplayCheckpointTest` pentru verificările JVM.

La publicare, [politica domeniilor UI](ui-promotion.md) stabilește recepțiile obligatorii. [Catalogul edițiilor](../../../artifacts/releases/README.md#ediția-publicată) indică raportul arhivat.

## Proba compactă de release

Construiți aplicația semnată și instrumentarea în checkout-ul extern. Rezervați un emulator curat și setați `$adb`, `$serial` și `$leaseFile` pentru el. Folosiți commitul revizuit și ID-ul de calificare al suitei de componente.

<details>
<summary><strong>Capturează proba redării compacte</strong></summary>

<!-- chess-pair: example -->
```powershell
./scripts/run-android-sanity.ps1 -Adb $adb -Serial $serial -LeaseFile $leaseFile `
    -Distribution -ReplayCompactOnly -SourceCommit $commit -QualificationRunId $runId
```

</details>

Proba folosește portret 720 × 1280, 320 dpi și font 1,3×. Pornește cu date independente pentru RO și EN și restaurează setările anterioare. În fiecare limbă deschide Teoria deschiderilor și ambele variante **De ce?**, derulează explicația, parcurge linia și revine. Comparați tabla și comenzile între ramuri și pași. Datele de test ale redării YAML verifică geometria și navigarea. Analiza Stockfish curentă are o probă proprie. [Analiza Stockfish](apk-review.md#verificări-țintite)

Setați `$receipt` la `replay-compact-ro/replay-compact-ro.txt` din dosarul rulării afișat de runner. Păstrați împreună dosarele ambelor limbi. Publicatorul scrie lângă ele `android-replay-compact.html`.

<details>
<summary><strong>Publică recepția redării compacte</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=AndroidSanityPublication#publishReplayCompactSanity' `
    '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.android.receipt=$receipt"
```

</details>

Extent leagă 12 aserțiuni originale și patru capturi de APK, commit, profilul de afișare, dispozitiv și ID-ul comun al rulării. Procesele celor două limbi trebuie să fie distincte.

## Dimensiunea sursei și textul mărit

Rulează `run-android-sanity.ps1 -ReplayViewportOnly` din copia externă de build. Folosește rezervarea comună a emulatorului și serverul și serialul ADB explicite. Construiește `:app:assembleSanity` și `:app:assembleSanityAndroidTest`.

| Dimensiune logică | Pixeli de afișare | Densitate |
|---|---|---|
| 360 × 640 dp | 720 × 1280 px | 320 dpi |
| 740 × 420 dp | 1480 × 840 px | 320 dpi |
| 1280 × 900 dp | 1920 × 1350 px | 240 dpi |

- **Profil.** Rulează Linie calculată, indiciile din Tabla de analiză și Linia de mat în EN și RO, cu font 1.0. Profilul lat încape în limita API 28. Limitarea tacită a dimensiunilor respinge proba.
- **Geometrie.** Barele Android reduc fereastra utilă. Compară cu viewport-urile CSS folosind dp măsurați și densitatea afișajului.
- **Douăzeci de verificări ordonate.** Verifică latura sursei, toate rândurile tablei, comenzile fixe de 48 dp, Înainte/Înapoi, o ramură calculată și una teoretică reală, apoi revenirea. `ReplayViewportFixture` împarte cu componenta JVM cele două alternative calculate legale. Așteaptă indiciul activ și scorul finalizat cu setul natural de variante.
- **Restaurare.** Runnerul restabilește dimensiunea, densitatea și fontul în `finally` și eliberează rezervarea. Pachetul izolat păstrează aplicația obișnuită.

Publicați din checkoutul extern complet, cu `<run>` egal cu directorul
afișat de runner:

<details>
<summary><strong>Publică recepția redării la dimensiunea sursei</strong></summary>

```powershell
mvn -B -ntp test '-Dtest=AndroidSanityPublication#publishSourceReplaySanity' `
    '-Dchess.android.receipt=<run>'
```

</details>

`android-source-sized-replay.html` include verificările native și patru capturi
per profil/limbă. Verifică execuția, procesul, APK-ul, hashurile recepției și
capturilor și profilul exact. Aserțiunile lipsă, înlocuite sau duplicate și un
profil greșit produc FAIL în `AndroidSourceReplayReceiptTest`.
Înainte/Înapoi cer și semimutarea afișată corectă, selectarea variantei și
mutarea efectivă de mat; coordonatele neschimbate nu sunt suficiente.
Acest sanity de dezvoltare nu califică APK-ul semnat al unei ediții.
Folosiți `-Dchess.extent=<raport>` pentru un fișier nou ales explicit. Duratele
raportului descriu validarea/publicarea recepțiilor; latența acțiunilor native nu este măsurată.

Rulați publicarea Android explicită într-o comandă JUnit separată, cu o cale
nouă de raport. Nu o combinați cu testele de componentă sub același
`chess.extent`: fiecare deține propria sesiune, iar admiterea fișierului existent
trebuie să refuze suprascrierea unui raport cu celălalt.

Proba semnată cu text mărit verifică afișajul folosit efectiv de activitatea reluată. Pe API 28, verificarea corelează starea activității, viewportul de intrare primar și captura completă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Calibrarea redării după afișajul activ
    accDescr: Așteaptă activitatea cu focus și rotația cerută. Pe API 28 confruntă viewportul primar și verifică rasterul complet înainte să verifice conținutul.
    Start["Activitatea țintă"] -->|așteaptă focus| Ready["Layout stabil"]
    Ready -->|observă rotația| Api{"API 28?"}
    Api -->|da| Input["Viewport primar"]
    Api -->|alt API| Usual["Geometria capturii"]
    Input -->|afișaj identic| Full["Framebuffer complet"]
    Full -->|mapează zona| Check["Verificări la sursă"]
    Usual -->|mapează zona| Check
    Input -->|nepotrivire| Retry["Reîncearcă sau eșuează"]
    Full -->|raster greșit| Fail["Respinge captura"]
```

<details>
<summary><strong>Legendă — activitate, viewport și captura originală</strong></summary>

- Fazele cu text mărit și cu rotație în timpul redării așteaptă activitatea curentă cu focus, rotația observată și conținutul așezat. Un launcher portret poate declanșa recrearea. Verificarea reîncearcă dacă viewportul reflectă încă orientarea anterioară.
- API 28 cere o singură proiecție concordantă pentru afișajul `0`. Cadrul logic acoperă afișajul, iar cadrul fizic este întregul dreptunghi de conținut centrat. `deviceSize` și `physicalFrame` folosesc deja coordonatele de după orientare. Rotațiile acceptate sunt 0° și 90°.
- Verificările pixelilor folosesc dreptunghiul validat din PNG-ul original, inclusiv atunci când framebufferul are benzi laterale sau orizontale. Un raster decupat este respins. Un viewport care rămâne lipsă, străin, ambiguu sau nesuportat blochează calibrarea. Calea standard folosește `ScreenCaptureGeometry` și verificările sale de aspect.

</details>

<details>
<summary><strong>Referințe — calibrare și cazuri de respingere</strong></summary>

- [Instrumentarea și starea activității](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java) · [Proiecția framebufferului](../../../atf-tests/src/test/java/ro/atf/chess/capture/FramebufferProjection.java)
- [Testele de componentă ale proiecției](../../../atf-tests/src/test/java/ro/atf/chess/board/FramebufferProjectionTest.java) · [Geometria standard a capturii](../../../atf-tests/src/test/java/ro/atf/chess/capture/ScreenCaptureGeometry.java)

</details>

Coordonatele proiecției pe API 28 urmează orientarea activă. [Proiecția displayului Android](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-9.0.0_r61/services/core/java/com/android/server/display/DisplayDevice.java#L147-L208).

Pentru text mărit și rotație fizică, construiți APK-ul semnat **și** instrumentarea
cu `-Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest`.
Pe un emulator curat folosiți `-Distribution -ReplayEnlargedOnly -SourceCommit <sha>`.
Proba păstrează cele trei profiluri logice și ambele limbi la font 1.3. Cazul
portret cere rotație 0; cele două cazuri peisaj cer rotație observată 90,
cu dimensiunile displayului nerotit inversate înainte de blocarea rotației.
Setarea cerută singură nu califică rotirea fizică.
Fiecare caz pornește și se stabilizează în orientarea declarată. Matricea nu
rotește un dialog de redare deja deschis și nu califică restaurarea stării sale.

Faza mărită păstrează cele douăzeci de verificări ale geometriei și cursorului
și adaugă revenirea cu Back din dialogurile calculat, teoretic și de mat.
Back trebuie să restaureze dreptunghiul sursei și focusul de intrare în
fereastra sursă; aceasta nu califică focusul de accesibilitate TalkBack.
Textul suplimentar rămâne în viewportul explicației; tabla și comenzile
tactile rămân în afara derulării paginii. Runnerul restaurează dimensiunea,
densitatea, fontul și setările rotației utilizatorului în `finally`.

Publicați cu `AndroidSanityPublication#publishSignedSourceReplaySanity` și
același director al recepțiilor. Sunt obligatorii varianta release, certificatul
comun aplicație/test și octeții APK-ului instalat, markerii exacți de font,
rotație și profil, douăzeci și trei de aserțiuni ordonate și patru capturi
legate de fiecare limbă/profil. Intrarea separată
`publishEnlargedSourceReplaySanity` este numai pentru dezvoltare și nu
califică un APK semnat. [Identitatea de semnare](../../release/README.md#calificare-și-publicare).

## Rotația în timpul redării

Folosiți buildul semnat cu `-Distribution -ReplayRotationOnly -SourceCommit <sha>`. Proba compactă EN/RO rotește fiecare suprafață deja deschisă 0° → 90° → 0° și observă o altă Activity reluată la fiecare rotire.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Restaurarea redării după recrearea Activity
    accDescr: Starea UI se salvează înainte de suspendare. Noua Activity reconstruiește sursa și restaurează numai redarea compatibilă.
    Open["Redare deschisă"] -->|salvează starea| Saved["ReplayCheckpoint"]
    Saved -->|recreează| Source["Reface sursa"]
    Source -->|verifică sursa| Same{"Redare compatibilă?"}
    Same -->|da| Replay["Restaurează selecția"]
    Same -->|nu| Ignore["Renunță la redare"]
    Replay -->|Înapoi| Return["Sursă recreată"]
```

<details>
<summary><strong>Legendă — identitate salvată și ecrane recreate</strong></summary>

- Checkpointul păstrează identitatea sursei, modul, liniile UCI ordonate, oferta dezvăluită, ramura selectată și cursorul independent al fiecărei linii. Suspendarea salvează starea înainte să anuleze analiza. Noua Activity recreează ecranele și lucrul din datele salvate.
- Pentru redarea calculată sau de teorie, sursa se analizează din nou, iar mutarea și oferta dezvăluită trebuie să coincidă. Dialogul verifică și tipul redării și semnăturile tuturor liniilor, în ordine. Redarea de mat reconstruiește soluția din catalog și verifică sursa, tipul și linia.
- Starea acceptată restaurează selecția și cursorii. Redarea măsoară tabla sursă în noua orientare. **Înapoi** revine în fereastra sursă recreată. Rotația păstrează poziția istorică și partida stocată.

</details>

<details>
<summary><strong>Referințe — stare salvată, dialoguri și verificare</strong></summary>

- [ReplayCheckpoint](../../../chess-core/src/main/java/ro/atf/chess/match/storage/ReplayCheckpoint.java) · [MatchAnalysisView](../../../android/app/src/main/java/ro/atf/chess/android/review/MatchAnalysisView.java)
- [HintPreviewDialog](../../../android/app/src/main/java/ro/atf/chess/android/review/HintPreviewDialog.java) · [QuestPayoffDialog](../../../android/app/src/main/java/ro/atf/chess/android/puzzle/QuestPayoffDialog.java)
- [ReplayCheckpointTest](../../../atf-tests/src/test/java/ro/atf/chess/match/storage/ReplayCheckpointTest.java) · [OpenReplayRotationReceiptTest](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/replay/OpenReplayRotationReceiptTest.java)

</details>

| Dovadă | Ce stabilește |
|---|---|
| Observație | Indiciul AI dezvăluit, ramura calculată sau de teorie, fiecare cursor, semimutarea matului, tabla istorică sursă și partida stocată nemodificată. |
| Admitere | 32 de verificări pe limbă, opt marcaje ordonate de recreare per proces, fontul 1,3 și profilul măsurate, octeții APK semnați identici și 16 capturi distincte încorporate în EN/RO. |
| Domeniu | Recrearea Activity cu dialogul deschis. Moartea procesului și focusul sau vorbirea TalkBack au probe separate. |

Publicați cu `AndroidSanityPublication#publishOpenReplayRotationSanity`, `-Dchess.android.receipt=<run>` și un `-Dchess.extent=<report>` nou. Testele recepțiilor resping pași lipsă, aserțiuni înlocuite, rotații duplicate și un profil diferit.
