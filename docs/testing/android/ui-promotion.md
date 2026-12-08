# Dovezi UI la promovare

## Pe scurt

`ReleaseGate qualification` derivă domeniile UI compacte obligatorii din diff-ul Git efectiv revizuit. RAG rămâne consultativ: citează lucrul afectat, dar nu poate califica un release sau excepta o recepție obligatorie. Candidatul curat, strămoșul distinct, execuțiile preflight, APK-ul, rezultatele componente și observațiile UI originale trebuie să corespundă.

## Politica domeniilor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Selectarea și validarea dovezilor UI suplimentare
    accDescr: Poarta verifică sursa curată și preflightul, derivă domeniile din diff, validează baza și dovezile UI, apoi reverifică sursa și APK-ul.
    Candidate["Candidat + strămoș"] -->|preflight| Diff["Diff Git revizuit"]
    Diff -->|reunește domenii| Check{"Chei UI valide?"}
    Check -->|chei greșite| Reject["Respinge promovarea"]
    Check -->|toate cerute| Baseline["APK + dovezi de bază"]
    Baseline -->|leagă ID rulare| UI["Recepții UI declarate"]
    UI -->|verifică sursa| Result["Rezultat calificat"]
```

<details>
<summary><strong>Legendă — selecție și admitere</strong></summary>

- **Intrări.** Checkoutul trebuie să fie curat la commitul candidat, cu un strămoș revizuit distinct. Preflightul aparține acelei revizuiri. La redenumire, diff-ul ia în calcul calea veche și calea nouă.
- **Reuniunea domeniilor.** Cererea trebuie să declare toate domeniile obligatorii. O cheie necunoscută sau obligatorie lipsă oprește promovarea. Domeniile opționale declarate trec prin aceleași verificări.
- **Dovezi.** Poarta verifică APK-ul, analiza nativă Game Review și rezultatele componentelor. Fiecare recepție UI declarată aparține aceleiași rulări de calificare. Înainte de acceptare, poarta reverifică sursa, căile modificate și APK-ul. RAG oferă citări consultative.

</details>

<details>
<summary><strong>Referințe — selector, recepții și cazuri de refuz</strong></summary>

- [PromotionQualification](../../../release-tools/src/main/java/ro/atf/chess/release/PromotionQualification.java) · [UiPromotionEvidence](../../../release-tools/src/main/java/ro/atf/chess/release/UiPromotionEvidence.java)
- [UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java)

</details>

| Proprietar modificat | Domenii suplimentare obligatorii |
|---|---|
| Java sau resurse UI Android de producție. `AndroidStockfish.java` și `ChessProgressStore.java` sunt exceptate din această regulă. | `analysis-compact`, `replay-compact` |
| Java Web de producție, surse Web statice sau `web/tools/` | `web-compact` |
| Layout, viewport, chrome, grafică, prezentarea indiciilor, controlul partidei sau lecția, teoria ori catalogul comun de deschideri | Toate cele trei domenii |
| Documentație, unelte generale, teste sau logică de motor în afara acestor selectori | Niciun domeniu UI suplimentar. Baza de componente și Game Review se aplică în continuare. |

Verificările funcționale, de accesibilitate și de motor pentru funcționalitatea afectată completează baza compactă.

### Selectori și recepții Android

Alegeți proba pentru funcționalitatea afectată. Folosiți `-Distribution -SourceCommit <sha>` pentru dovezi semnate. Furnizați același `-QualificationRunId` la analiza partidei în APK semnat sau la probele compacte de analiză și redare. Alte faze au propria identitate de rulare.

<details>
<summary><strong>Selectați parcursurile Android afectate</strong></summary>

- **Tabla și marcajul de pericol.** Folosiți `-PuzzleDangerOnly` pentru marcaj. Pentru geometrie rulați separat `-PuzzleMateReplayOnly` la 720 × 1280 și 320 dpi și la 1080 × 1920 nativ, ambele la font 1,3×. Publicați Extent din ambele recepții și comparați commitul și APK-ul. [Probe pentru Probleme](../README.md#progresul-problemelor)
- **Antet, punctaj și comenzi.** Folosiți `-PuzzleUxOnly` cu `-PuzzleLanguage ro` pe profilul compact și `-PuzzleLanguage en` pe profilul fizic, ambele la 1,3×. Publicați `puzzle-ux.txt` prin `AndroidSanityPublication#publishPuzzleUxSanity` și păstrați amprentele celor șase capturi pe profil. [Contractul celor șase capitole](../README.md#progresul-problemelor)
- **Deschideri.** Adăugați `-IncludeOpenings` la proba semnată. Runnerul o execută după reluarea partidei. Publicați `openings/openings.txt` și asociați ambele rapoarte aceluiași commit și APK. Pentru Teoria deschiderilor sau **De ce?** păstrați probele compacte RO și EN la 1,3×. [Deschideri](../README.md#deschideri)
- **Geometria compactă a partidei cu AI.** Folosiți `-AnalysisOnly -CompactMatchAnalysisOnly` cu APK-ul semnat. Publicați din `analysis-compact-prepare-ro/analysis-compact-prepare-ro.txt`. Verificați același ID pentru pregătirea și reluarea în RO și EN. Păstrați raportul, recepția agregată și amprentele celor șase capturi în `additionalAndroidChecks.analysis-compact`. [Partidă și istoric](../README.md#partidă-și-istoric) · [Reluare](android-replay.md#proba-compactă-de-release)
- **Analiza partidei.** Folosiți [procedura de calificare semnată](apk-review.md#calificarea-android-a-analizei-partidei) pentru opțiuni, recepții de fază și Extent.
- **Tabla de analiză și Elo.** Folosiți `-ManualAnalysisOnly` în dezvoltare și `-IncludeManualAnalysis` pentru proba semnată. Publicați `manual-analysis/manual-analysis.txt` și verificați APK-ul prin `manual-analysis/execution.json`. Pentru schimbări Elo păstrați cele trei perechi raport și TSV de replay verificate de `GameReviewGovernanceTest`. [Tabla de analiză](../README.md#tablă-de-analiză) · [Protocolul ancorei](../../board/ai-quality.md#rezultatele-ancorei-externe)
- **Indicii pe mai multe ecrane.** Folosiți `-AnalysisOnly -IncludeManualAnalysis` cu APK-ul semnat. Păstrați structura originală a directoarelor și ambele rapoarte Extent. Cele trei faze folosesc același ID, iar publicatoarele compară sursa, APK-ul și amprentele instrumentării. [Partidă și istoric](../README.md#partidă-și-istoric)
- **Listele partidelor salvate și încheiate.** Folosiți `-MatchMenusOnly` cu APK-ul semnat pentru ambele meniuri. Runnerul păstrează instalarea și resetează datele de test între faze. Calificați fiecare Extent prin identitatea APK-ului. `MatchStoreTest` acoperă persistența. Pentru verificarea combinată a analizei, sloturilor și arhivei, folosiți `-AnalysisOnly -IncludeManualAnalysis -IncludeMatchSlots -IncludeMatchArchive`.

</details>

## Contractul recepțiilor

Runnerul Android acceptă un `-QualificationRunId` explicit pentru analiza semnată și ambele grupuri compacte. Folosiți același ID ca la componente; probele independente primesc în continuare identități noi. ID-urile invalide eșuează înaintea instrumentării. `AndroidNativeRunIdentityTest` execută helperul PowerShell comun.

- Domeniile compacte native folosesc instrumentarea și publicatoarele Extent existente la 720×1280, 320 dpi și font 1.3, în RO și EN. Analiza include pregătire și restart de proces cu formatul geometriei 2. Toate fazele leagă sursa, APK-ul release, rularea de calificare, rândurile originale, amprentele recepțiilor și PNG-urile unice capturate. Fazele lipsă, profilurile greșite, rândurile eșuate și capturile randate ori brute substituite blochează admiterea.
- Dovada compactă din browser folosește `ro.json` și `en.json`, un viewport 360×640 și scara fontului `"1.3"`. Fiecare recepție originală a driverului înregistrează `scope`, `sourceCommit`, `runId`, `bundleSha256`, `browser`, `process` distinct, `viewport`, `observations` și `captures`. Observațiile acoperă ID-urile ordonate `menu-fit`, `game-board-square`, `opening-navigation-stable`, `review-navigation-stable`, `controls-visible`, `no-document-overflow`, cu comparații așteptat/observat trecute. Driverul capturează `menu.png`, `game.png`, `opening.png`, `review.png`; fișierele sunt salvate ca `ro-menu.png` etc. Hărțile capturilor conțin valori nume-fișier–SHA-256. Amprenta pachetului acoperă fiecare fișier relativ sortat și amprenta lui. Recepția browserului leagă pachetul servit, nu o instalare Android.
- [CompactUiProofPublisher](../../../atf-tests/src/test/java/ro/atf/chess/CompactUiProofPublisher.java) validează observațiile originale din browser și include comparațiile, identitățile și PNG-urile în Extent. Randează dovada; nu execută browserul. Cele șapte argumente sunt `version commit APK run raw-root bundle extent`, folosind classpath-ul ATF de test.

Recepțiile native înregistrează suplimentar `replayPhysicalWidth`, `replayPhysicalHeight` și `replayCaptureMode`, măsurate de instrumentare și legate prin amprenta recepției. Pe API 28 cu afișaj suprascris, `screencap-full` cere rasterul fizic complet cu raportul de aspect logic: de exemplu 1080×1920 pentru 720×1280 logic. Dovada decupată la 720×1280 este respinsă în acel caz. Fără acest remediu, `ui-automation` păstrează rasterul logic. Alt API nu poate pretinde remediul. Geometria fizică și modul capturii trebuie să coincidă între fazele de limbă/restart ale domeniului și să apară nemodificate în Extent.

Calificarea nu redimensionează imagini. Dimensiunile lipsă/duplicate, profilul logic sau raportul de aspect străin, nepotrivirea mod/API, PNG-urile substituite și identitatea randată modificată blochează admiterea. [Controalele de componentă](../../../atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java) compară promovarea cu politica nativă și regenerează hash-uri/publicatoare concordante pentru rasterele invalide. Promovarea nouă cere câmpurile; publicatoarele/cititoarele istorice își păstrează contractele originale. Dovada sintetică offline nu pretinde o execuție nouă pe emulator.

Cererea de calificare este YAML cu schema 1; se acceptă și JSON. Căile se rezolvă relativ la cerere. Preflight și calificarea folosesc ID-uri de rulare declarate separat. Directorul preflight conține recepțiile celor trei suite de guvernanță și recepția efectivă `TestChangeReview` pentru candidatul curat și strămoșul declarat. Cititoarele release-urilor istorice își păstrează contractele originale.

```yaml
schema: 1
checkout: ../candidate
reviewBase: <full ancestor SHA>
governance: preflight/surefire-reports
preflightRunId: <32 lowercase hex characters>
components: components/surefire-reports
componentExtent: components/components.html
nativeRun: android/game-review
nativeExtent: android/game-review/android-game-review.html
ui:
  analysis-compact:
    root: android/analysis-compact
    extent: android/analysis-compact/android-analysis-compact.html
  replay-compact:
    root: android/replay-compact
    extent: android/replay-compact/android-replay-compact.html
  web-compact:
    root: browser/compact
    extent: browser/compact/web-compact.html
    bundle: browser/qualified-bundle
```

Folosiți `ui: {}` când diff-ul nu cere dovezi UI suplimentare. Nu sintetizați observații trecute ale driverului pentru a satisface poarta unui release.

<details>
<summary><strong>Auditați o recepție arhivată pentru indicii</strong></summary>

Arhiva de indicii include două fișiere Extent și `hint-analysis-execution.json`. Când `qualification.json` declară `hintAnalysisExecutionSha256`, comparați valoarea cu amprenta recepției originale. Cititorul arhivei reconciliază cele trei faze, identitatea rulării și a APK-ului și amprentele HTML-ului și PNG-urilor încorporate. Auditați fiecare ediție prin contractul ei original de recepție.

</details>

## Comenzi

<details>
<summary><strong>Validează cererea de promovare</strong></summary>

<!-- chess-pair: example -->
```powershell
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate qualification $version $commit $apk $promotionRequest
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate publication $version $commit $apk $tagCommit $readmeCommit $readmeFile $repository $assetUrl $channel $httpStatus $downloadedApk $promotionRequest
```

</details>

Publicarea repetă aceleași verificări de admitere. Adaptorul de descărcare autentificată cere `-PromotionRequest` și verifică calificarea înainte să contacteze GitHub. Păstrați checkout-ul înghețat al producătorului și cererea până la încheierea publicării. O comandă veche de calificare/publicare doar cu recepții brute este respinsă. `ReleaseGate verify-evidence` păstrează forma anterioară cu opt argumente pentru verificarea brută componente/native și raportează explicit `promotion is NOT_RUN`; nu poate califica sau publica.

## Verificare

[UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java) folosește depozite Git temporare reale și recepții sintetice de driver. Verifică acceptarea fără UI, domenii/limbi omise, substituirea sursei/APK-ului/rulării, contoare false, rânduri eșuate, pachete și PNG-uri modificate, sursa murdară, redenumiri și ocolirea prin comenzi vechi. Publicatoarele ATF efective generează HTML-ul fixture-urilor. Acestea sunt teste offline de admitere, nu acceptare de randare Android sau browser. [Strategia de testare](../README.md)

## Ordinea observațiilor native

Pregătirea compactă înregistrează geometria înaintea indiciului istoric; restaurarea înregistrează geometria înaintea scorului localizat. Admiterea păstrează fiecare rând original numerotat în ordinea observată, inclusiv valoarea așteptată, valoarea efectivă și verdictul. Rândurile cu etape schimbate eșuează chiar după recalcularea amprentei și republicare. O recepție simulată generată numai din etichetele admiterii nu poate arăta o nealiniere cu producătorul nativ; confruntați recepția Android originală înaintea publicării.

Pentru sanity prin atingere, folosiți View-ul vizibil al activității curente ca să deschideți opțiunile după tranziția dintre activități. Cache-ul rădăcinii de accesibilitate pe API 28 poate fi gol la tranziție. O atingere reușită nu demonstrează activarea sau vorbirea TalkBack. Păstrați separat acele probe de acceptare.

Cititorul reconciliază și spațierea nesemnificativă din listele JSON scalare cu previzualizarea compactă ATF. Valorile schimbate și spațierea modificată în text liber rămân respinse; recepțiile originale nu sunt rescrise.
