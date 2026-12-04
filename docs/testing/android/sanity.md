# Proceduri de sanity Android

## Pe scurt

Selectați cea mai mică fază nativă care verifică schimbarea. Instrumentarea deține observațiile pe dispozitiv. Publicatorul admite recepțiile originale ale acelei execuții. [Strategia de testare](../README.md)

## Sanity Android

Rezervați emulatorul pentru contractele care cer Android. La calificarea release-ului, corelați recepțiile native cu APK-ul candidat și cu dispozitivul.

<details>
<summary><strong>Pregătire, recepții de fază și verificări negative</strong></summary>

- Chess Lab acceptă API 26 și versiunile ulterioare. Jocul și lecțiile folosesc navigarea de sistem pentru API 26–32 și callback-ul platformei de la API 33.
- Proba de analiză trimite comanda Înapoi prin Android după mutarea Hard și verifică revenirea în meniu cu partida păstrată. Lint verifică API-urile și resursele din APK.

- Verificați separat compatibilitatea surselor împachetate în aplicație:
  rulați `gradlew.bat :app:lintDebug` din `android`, în TMP. Maven verifică
  motorul pe JDK 21; build-ul Gradle și lint răspund la întrebări diferite
  despre compilare și API-ul minim. Proba nativă confirmă apoi comportamentul.

Pentru calificare, folosiți un emulator rezervat și curat. Din copia TMP,
setați `ANDROID_HOME` către SDK 36, încărcați identitatea de semnare și
construiți APK-ul de distribuție și instrumentarea lui.
[Semnare și calificare](../../release/README.md#calificare-și-publicare)

```powershell
Push-Location android
.\gradlew.bat -Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest
Pop-Location
./scripts/run-android-sanity.ps1 -Adb adb -Serial <serial> -LeaseFile <registru-rezervare> -Distribution -SourceCommit <sha>
```

Runnerul refuză o instalare existentă a pachetului de distribuție.
Folosiți registrul comun de rezervare pe dispozitivele partajate. Varianta
cu alt ID de aplicație rămâne o probă de dezvoltare și nu califică APK-ul.

1. Prima instrumentare verifică meniul, culoarea, cele două trepte ale becului și încadrarea în română la font 1,3×. Rezolvă două poziții în Tactică și trece la a doua poziție nerezolvată din Antrenament tactic. În Mat în 2 observă mutarea înainte de apărare și pauza de cel puțin 650 ms. În Mat în 3 închide tabla cu a doua apărare în așteptare.
2. Runnerul oprește procesul. A doua instrumentare verifică răspunsul restant, pragul de cinci rezolvări, poziția și punctele restaurate în Tactică și reluarea celei de-a doua probleme nerezolvate din Antrenament tactic.
3. Extent cere un ID comun de rulare și PID-uri distincte pentru cele cinci faze. Verifică cele 58 de perechi ID–etichetă din `prepare`, cele 26 de comparații din `restore` și recepțiile de partidă. Diagnosticul apare lângă comparația nativă.

La modificarea instrumentării, sincronizați inventarul `prepare` și numărul de aserțiuni pe fază cu `AndroidSanityPublication`. Pentru a regenera raportul, copiați dovezile native într-un dosar nou și rulați `-Dtest=AndroidSanityPublication#publishBoardSanity` cu `-Dchess.android.receipt=<dosar>/prepare.txt` și `-Dchess.android.runId=<runId>`. Citiți `runId` din `execution.json`.

`AndroidReceiptTest` verifică offline randarea celor 58 de aserțiuni și respingerea unei aserțiuni lipsă, a unui ID duplicat, a unei etichete substituite și a unei faze din altă rulare. Proba de reluare verifică și respingerea unei etichete străine pentru Antrenament tactic, cu numărul total păstrat.

</details>

## Upgrade al progresului

Verificați datele vechi, retenția și scrierea refuzată în componente JVM. Folosiți [procedura de upgrade semnat](progress-upgrade.md#proba-de-upgrade-semnat) când contractul trece prin două versiuni APK instalate.

## Redare comună pe ecran compact

Folosiți [proba Android compactă](android-replay.md#proba-compactă-de-release) pentru APK-ul semnat, text 1,3× și ambele limbi. Pentru păstrarea cursorului după rotație, folosiți [proba cu redarea deschisă](android-replay.md#rotația-în-timpul-redării).

## Proba TalkBack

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
