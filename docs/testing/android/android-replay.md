# Verificarea redării pe Android

## Pe scurt

Instrumentarea Android verifică dimensiunea tablei sursă, accesul la comenzi și mutarea selectată în timpul redării. Alegeți proba în funcție de schimbare. Pentru modificări ale modelului porniți de la componentele de geometrie și cursor. [Contractul tablei](../../board/README.md#redare-la-dimensiunea-sursei) · [Strategia de testare](../README.md#alegerea-nivelului)

| Verificare | Observație | Domeniu |
|---|---|---|
| Componente JVM | Geometrie, alegerea unei ramuri legale și restaurarea cursorului pe poziții fixe | `ReplayBoardLayoutTest` și `ReplayCheckpointTest` |
| APK semnat compact | Teoria deschiderilor și ambele variante **De ce?** în portret, în RO și EN | [Proba compactă de release](#proba-compactă-de-release) |
| Dimensiunea sursei și text mărit | Tabla sursă pe trei profiluri. Proba semnată observă fiecare orientare aleasă. | [Dimensiunea sursei și textul mărit](#dimensiunea-sursei-și-textul-mărit) |
| Rotație cu dialogul deschis | Recrearea activității cu varianta și cursorul vizibile | [Rotația în timpul redării](#rotația-în-timpul-redării) |

La publicare, [politica domeniilor UI](ui-promotion.md) stabilește recepțiile obligatorii. [Catalogul edițiilor](../../../release/README.md#ediția-publicată) indică raportul arhivat.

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

Folosiți `run-android-sanity.ps1 -ReplayViewportOnly` din copia externă de build,
cu registrul comun de rezervare și serverul/serialul ADB explicite. Construiți
atât `:app:assembleSanity`, cât și `:app:assembleSanityAndroidTest`; compilarea
aplicației singure nu verifică apelurile dialogurilor din instrumentare.

Faza focalizată deschide Linie calculată, indiciile din Tabla de analiză și
Linia de mat în EN/RO, pe profiluri logice de 360 × 640, 740 × 420 și
1280 × 900 dp: 720 × 1280 și 1480 × 840 pixeli nativi la 320 dpi, respectiv
1920 × 1350 la 240 dpi, font 1.0. Profilul mare rămâne sub limita de lățime
a emulatorului API 28; dimensiunile limitate tacit sunt respinse la preflight.
Barele Android reduc fereastra utilă; aceste dimensiuni nu afirmă identitatea
cu viewporturile CSS din Web. Folosiți profiluri Android calibrate prin densitate,
fără a trata pixelii CSS din Web drept pixeli fizici ai dispozitivului.
Runnerul restaurează dimensiunea, densitatea și fontul în `finally` și
eliberează propria rezervare. Pachetul izolat păstrează aplicația obișnuită.

Fiecare execuție cere douăzeci de verificări ordonate: latura sursei, toate
liniile tablei, comenzile fixe de 48 dp, Înainte/Înapoi, o variantă calculată
și una teoretică reale și revenirea. `ReplayViewportFixture` este comun cu
testul JVM care verifică două alternative calculate legale. Proba așteaptă
indiciul activ și evaluarea finalizată, independent de afișarea istoricului
ca mutare unică sau listă. Nu injectați o variantă suplimentară în interfață
pentru a face proba de navigare să treacă.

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

În API 28, framebufferul complet poate include benzi în jurul unui ecran
logic cu alt raport de aspect. `FramebufferProjection` acceptă maparea doar
când viewportul primar Android corespunde ecranului curent și întregului
dreptunghi de conținut centrat. Verificările pixelilor folosesc dreptunghiul
validat și păstrează PNG-ul original. Decuparea, viewportul lipsă/străin sau
rotația nesuportată produc FAIL; verificările de aspect existente din
`ScreenCaptureGeometry` rămân neschimbate.

API 28 raportează `deviceSize` și `physicalFrame` în coordonatele de după
orientare. Nu le rotiți încă o dată. După lansarea aplicației, așteptați
concordanța activității reluate curente, rotației displayului și viewportului
InputReader înainte de calibrarea atingerii sau capturilor. Launcherul portret
poate recrea aplicația; o activitate veche nu poate furniza vederile sau etichetele.
[Proiecția displayului Android](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-9.0.0_r61/services/core/java/com/android/server/display/DisplayDevice.java#L147-L208).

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

Folosiți build-ul semnat cu `-Distribution -ReplayRotationOnly -SourceCommit <sha>`.
Proba compactă EN/RO rotește fiecare suprafață deja deschisă 0° → 90° → 0°,
cerând o altă Activity reluată la fiecare rotire. Verifică indiciul AI
dezvăluit, varianta calculată/de teorie, cursorul fiecărei variante,
semimutarea matului, tabla istorică sursă și partida salvată nemodificată.
Back revine în fereastra sursă recreată. Geometria se măsoară din nou din
sursa noii orientări; dimensiunea portret în pixeli nu se reutilizează.

Publicați separat cu `AndroidSanityPublication#publishOpenReplayRotationSanity`,
`-Dchess.android.receipt=<run>` și un `-Dchess.extent=<report>` nou.
Admiterea cere 32 de verificări native per limbă, opt marcaje ordonate de
recreare per proces, fontul/profilul 1.3 măsurat, octeții APK semnați identici
și șaisprezece capturi distincte încorporate în EN/RO. Negativele de componentă resping
pași lipsă, aserțiuni înlocuite, rotații duplicate și alt profil.
Proba nu certifică moartea procesului sau focusul/vorbirea TalkBack.

`ReplayCheckpoint` păstrează într-un format mic versionat identitatea sursei,
liniile UCI ordonate, indiciul/varianta și cursorii independenți. Activity îl
salvează înainte ca pauza să anuleze workerul și recalculează analiza sursei
după recreare. Restaurarea cere aceeași sursă și toate semnăturile liniilor;
o poziție, continuare sau mod diferit respinge starea veche. Nu se reține
Activity, Dialog sau worker, iar restaurarea nu joacă în partida salvată.
