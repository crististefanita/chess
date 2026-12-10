# Proceduri de sanity Android

## Pe scurt

Selectați cea mai mică fază nativă care verifică schimbarea. Instrumentarea deține observațiile pe dispozitiv. Publicatorul admite recepțiile originale ale acelei execuții. [Strategia de testare](../README.md)

## Sanity Android

Folosiți emulatorul pentru observațiile care cer Android. Porniți dintr-un checkout dedicat sub `TEMP`. Scriptul cere PowerShell 7, ADB, seria dispozitivului și fișierul comun de rezervare. Instalați SDK Platform 36 și pregătiți APK-ul și APK-ul de instrumentare corespunzător înainte de a selecta faza.

<details>
<summary><strong>Verifică serverul ADB, pornirea și API-ul</strong></summary>

Înainte de build, verifică dispozitivul prin același server ADB pe care îl va folosi runnerul. Folosește valorile lui `-AdbHost` și `-AdbPort`, implicit `localhost` și `5037`. Cere starea `device`, boot complet (`1`) și un API cel puțin egal cu `minSdk` din [Gradle](../../../android/app/build.gradle).

<!-- chess-pair: example -->
```powershell
$adbHost = 'localhost'
$adbPort = 5037
$adbServer = @('-H', $adbHost, '-P', "$adbPort")
& $adb @adbServer devices -l
& $adb @adbServer -s $serial get-state
& $adb @adbServer -s $serial shell getprop sys.boot_completed
& $adb @adbServer -s $serial shell getprop ro.build.version.sdk
```

Aceste comenzi doar citesc starea dispozitivului. Rezultatul sanity se stabilește din instrumentare, recepții și capturi.

</details>


```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cele cinci faze native ale verificării tablei
    accDescr: Restaurează progresul problemelor după oprire, resetează pachetul de test și observă replica AI în așteptare și apoi confirmată, în procese separate.
    Prepare["prepare"] -->|oprire forțată| Restore["restore"]
    Restore -->|reset date test| Match["match-prepare"]
    Match -->|oprire forțată| Resume["match-restore"]
    Resume -->|oprire forțată| Settled["match-settled"]
    Settled -->|citește 5 faze| Report["Verdict Extent"]
```

<details>
<summary><strong>Legendă — două scenarii, cinci procese și un raport</strong></summary>

- **Probleme.** `prepare` salvează progresul cu o apărare în așteptare. `restore` redeschide după oprirea forțată, reia apărarea și verifică progresul capitolelor. După o restaurare reușită, scriptul oprește și șterge datele pachetului de test pentru scenariul de partidă.
- **Partidă.** `match-prepare` salvează mutarea omului înaintea replicii AI. `match-restore` verifică exact o replică și inspectează istoricul. `match-settled` deschide după încă o oprire forțată și confirmă că replica deja salvată nu se joacă din nou.
- **Admitere.** Scriptul avansează după trecerea fiecărei faze. Publicatorul citește aserțiunile și capturile originale, verifică ID-ul rulării, cere cinci PID-uri distincte și consemnează eșecul pentru dovezi incomplete.
- **Build.** Dezvoltarea folosește `ro.atf.chess.android.sanity`. Rularea semnată folosește `ro.atf.chess.android` cu SHA-ul sursei revizuite. `AndroidStockfishCoachingTest` verifică rutarea adaptorului fără instrumentare Android.

</details>

<details>
<summary><strong>Referințe — build, executor și publicator</strong></summary>

- [Buildul aplicației](../../../android/app/build.gradle)
- [Scriptul sanity](../../../scripts/run-android-sanity.ps1) · [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java)
- [Publicatorul recepțiilor](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)
- [Testele offline ale recepțiilor](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidReceiptTest.java)

</details>

### Selectarea fazei native

| Ce vreți să observați | Cu ce începeți |
|---|---|
| Analiza partidei instalate, cu repornire reală | `-AnalysisOnly` |
| Analiza compactă în ambele limbi | `-AnalysisOnly -CompactMatchAnalysisOnly` |
| Sanity complet al tablei, cu raport Extent propriu | Rulați fără selector de fază. |
| Analiza partidei cu repornire reală | [`-GameReviewOnly` și cele trei recepții](apk-review.md#calificarea-android-a-analizei-partidei) |
| Redare compactă și dovezi UI suplimentare | [Domeniile dovezilor UI](ui-promotion.md#selectori-și-recepții-android) |

<details>
<summary><strong>Construiți APK-urile și rulați pe dispozitivul rezervat</strong></summary>

Folosiți aceleași valori pentru `$adbHost` și `$adbPort` ca la verificarea ADB de mai sus. Rulați exemplul de dezvoltare sau cel semnat din checkout-ul TMP. Furnizați `$adb`, `$serial` și `$leaseFile` pentru dispozitivul rezervat. Încărcați configurația de semnare înainte de buildul variantei semnate. [Semnare și calificare](../../release/README.md#calificare-și-publicare)

<!-- chess-pair: example -->
```powershell
Push-Location android
try {
    .\gradlew.bat :app:assembleSanity :app:assembleSanityAndroidTest
    if ($LASTEXITCODE) { exit $LASTEXITCODE }
} finally { Pop-Location }
./scripts/run-android-sanity.ps1 -Adb $adb -AdbHost $adbHost -AdbPort $adbPort -Serial $serial -LeaseFile $leaseFile -AnalysisOnly
```

<!-- chess-pair: example -->
```powershell
$sourceCommit = (git rev-parse HEAD).Trim()
Push-Location android
try {
    .\gradlew.bat -Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest
    if ($LASTEXITCODE) { exit $LASTEXITCODE }
} finally { Pop-Location }
./scripts/run-android-sanity.ps1 -Adb $adb -AdbHost $adbHost -AdbPort $adbPort -Serial $serial -LeaseFile $leaseFile -Distribution -SourceCommit $sourceCommit
```

Scriptul refuză o instalare existentă a pachetului de distribuție. Pentru compatibilitatea surselor, rulați separat `gradlew.bat :app:lintDebug` din `android`. Aplicația acceptă API 26 și versiunile ulterioare. Jocul și lecțiile folosesc navigarea de sistem pe API 26–32 și callback-ul platformei de la API 33.

</details>

<details>
<summary><strong>Inspectați sau republicați dovada board sanity</strong></summary>

1. `prepare` verifică meniul, culoarea, cele două trepte ale indiciului și încadrarea în română la 1,3×. Consemnează două poziții din Tactică, poziția în așteptare din Antrenament tactic, pauza de cel puțin 650 ms din Mat în 2 și a doua apărare în așteptare din Mat în 3.
2. După oprirea forțată, `restore` observă răspunsul restant, pragul de cinci rezolvări, poziția și punctele restaurate din Tactică și a doua problemă nerezolvată din Antrenament tactic. Cele trei faze de partidă verifică pregătirea, reluarea și finalizarea în procese separate.
3. Corelați cele cinci recepții și capturile cu `execution.json`. Extent verifică 58 de perechi ID–etichetă în `prepare`, 26 de comparații în `restore` și recepțiile de partidă. O rulare `-AnalysisOnly` are recepții proprii și se încheie înaintea publicatorului board sanity.

Pentru republicare, copiați grupul original de recepții într-un dosar nou, fără un `android-board-sanity.html` existent. Folosiți `-Dtest=AndroidSanityPublication#publishBoardSanity`, indicați `prepare.txt` prin `chess.android.receipt` și preluați `chess.android.runId` din `execution.json`.

`AndroidReceiptTest` verifică raportul offline și respinge aserțiunile lipsă, ID-urile duplicate, etichetele substituite și fazele străine. Cazul de reluare respinge o etichetă străină din Antrenament tactic chiar și când totalul coincide.

</details>

## Upgrade al progresului

Verificați datele vechi, retenția și scrierea refuzată în componente JVM. Folosiți [procedura de upgrade semnat](progress-upgrade.md#proba-de-upgrade-semnat) când contractul trece prin două versiuni APK instalate.

## Redare comună pe ecran compact

Folosiți [proba Android compactă](android-replay.md#proba-compactă-de-release) pentru APK-ul semnat, text 1,3× și ambele limbi. Pentru păstrarea cursorului după rotație, folosiți [proba cu redarea deschisă](android-replay.md#rotația-în-timpul-redării).

## Proba TalkBack

Alegeți dovada după ceea ce observă proba.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alegerea dovezii TalkBack pentru gesturi sau vorbire
    accDescr: Proba gesturilor folosește evenimente Android de focus accesibil. Proba vorbirii folosește sinteza observată în intervalul acțiunii marcate.
    Input["Acțiune TalkBack"] -->|glisare| Gesture["Evenimente de focus"]
    Input -->|vorbire review| Speech["Recepție de sinteză"]
    Gesture -->|marcaje ordonate| Trace["Raport gesturi"]
    Speech -->|intervale| Review["Raport vorbire"]
```

<details>
<summary><strong>Legendă — focus, sinteză și domeniul dovezii</strong></summary>

- Proba gesturilor verifică ordinea culoare la mutare → piesă sugerată → destinație, în ambele orientări. Focusul accesibil Android și cadrele aferente dovedesc secvența tactilă. Raportul consemnează dacă ancora a fost pusă programatic sau atinsă prin explorare.
- Proba vorbirii în Game Review leagă aceeași partidă arhivată, recepțiile pe limbă și capturile de o singură rulare. Observatorul furnizează textul TalkBack și PCM-ul acceptat în intervalele acțiunilor marcate. Raportul verifică acele intervale.
- Verificările JVM probează proiecția indiciului, selecția din grafic și formatarea. Cele două rapoarte native păstrează dovezile originale și răspund unor întrebări diferite.

</details>

<details>
<summary><strong>Referințe — verificarea gesturilor și recepțiile de vorbire</strong></summary>

- [Publicatorul TalkBack](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/TalkBackPublication.java) · [Cititorul dovezilor de vorbire](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/review/GameReviewSpeechEvidence.java)
- [Testul proiecției indiciului](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestHintTest.java) · [Testul graficului](../../../atf-tests/src/test/java/ro/atf/chess/review/layout/GameReviewGraphLayoutTest.java)

</details>

<details>
<summary><strong>Probe și limite — Proba TalkBack</strong></summary>

1. Activați TalkBack pe emulator. În **Mat în 1**, deschideți **Indiciu**, apoi **Arată mutarea**. Atingeți culoarea la mutare și glisați de două ori spre dreapta prin intrarea tactilă a emulatorului. După fiecare gest, capturați evenimentul Android `TYPE_VIEW_ACCESSIBILITY_FOCUSED` și cadrul cu focusul. Repetați după **Întoarce tabla**. [Intrarea tactilă a emulatorului](https://developer.android.com/studio/run/emulator-console)
2. Folosiți o poziție deterministă cu negrul la mutare și regina neagră pe d8, apoi navigați la h4 cu oricare culoare jos. Înregistrați dispozitivul, API-ul, evenimentele de focus și capturile în execuția Extent. Nu reutilizați rezultatul altei rulări.
3. `QuestHintTest` verifică proiecția în ambele orientări. Sanity-ul verifică actualizarea legăturilor native. Proba glisărilor are propriul raport și folosește evenimentele de focus ca dovadă.

Pentru republicare, rulați `TalkBackPublication#publishTalkBackGestures` din copia TMP și indicați logul prin `-Dchess.talkback.gestures`. Logul unei singure probe conține evenimentele `J7FocusProbe` și markerii `J7ProbeMarker`, de la `BLACK_ANCHOR_START` la `WHITE_DESTINATION_END`. În același director puneți `emulator.json`, capturile `BLACK-color.png`, `BLACK-PIECE.png`, `BLACK-DESTINATION.png` și echivalentele `WHITE-*`.

- Pentru vorbire, activați **Display speech output**. La a cincea rezolvare, comparați mesajul unic de mat și prag cu ce se anunță după întoarcere, revenirea din meniu și repornire.
- Păstrați PCM-ul sintetizat numai pentru investigarea vorbirii; înregistrați textul anunțat și tranzițiile focusului în execuția Extent curentă.

### Game Review

- Activați TalkBack și **Explore by touch** pe emulator. Rulați fazele native `talkback-review-ro` și `talkback-review-en` din copia TMP.
- Fiecare folosește aceeași partidă arhivată. Focalizați graficul, apoi mutarea selectată.
- Intrați în **De ce?** și reveniți prin **Înapoi**. Verificați focusul pe butonul de deschidere și semimutarea salvată.

Pe API 28, TalkBack 7.2 a sintetizat o dată pe limbă poziția 3 din 4 și scorul albului de 0 la sută. Proba a capturat audio și la mutarea selectată și la revenirea pe **De ce?**. `GameReviewGraphLayoutTest` verifică offline același punct al graficului și formatarea scorului. [Cititorul de ecran Web](../../../web/README.md#cititorul-de-ecran-în-analiza-partidei)

- Pentru auditul vorbirii, rulați `TalkBackPublication#publishGameReviewTalkBack` cu `-Dchess.talkback.review` către directorul `run-<id>`. Pentru fiecare limbă, păstrați în același director recepția nativă, metadatele execuției și cele trei capturi.
- Jurnalul comun `talkback.log` conține limitele acțiunilor `J7ReviewProbe` și recepțiile `J7ReviewSpeech` cu text și audio PCM acceptat de observator pentru procesul TalkBack. Extent verifică identitatea, digesturile și anunțurile în fiecare interval.
- [Proba Web](../../../web/README.md#cititorul-de-ecran-în-analiza-partidei)

[Tabla de joc](../../board/README.md) · [Procesul de release](../../release/README.md)

</details>
