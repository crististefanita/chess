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

- [PromotionQualification](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/PromotionQualification.java) · [UiPromotionEvidence](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/UiPromotionEvidence.java)
- [UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java)

</details>

| Proprietar modificat | Domenii suplimentare obligatorii |
|---|---|
| Java sau resurse UI Android de producție ori `android/app/src/main/AndroidManifest.xml`. `AndroidStockfish.java` și `ChessProgressStore.java` sunt exceptate din această regulă. | `analysis-compact`, `replay-compact` |
| Java Web de producție, surse Web statice sau `web/tools/`. Diff-urile istorice recunosc și vechea cale `web/Build-ChessWeb.ps1` | `web-compact` |
| Layout, viewport, chrome, grafică, prezentarea indiciilor, controlul partidei sau lecția, teoria ori catalogul comun de deschideri | Toate cele trei domenii |
| Documentație, unelte generale, teste sau logică de motor în afara acestor selectori | Niciun domeniu UI suplimentar. Baza de componente și Game Review se aplică în continuare. |

Verificările funcționale, de accesibilitate și de motor pentru funcționalitatea afectată completează baza compactă.

Proba selectorilor de împachetare verifică domeniul platformei și ruta către ghidul responsabil. [PromotionPackagingEvidenceTest](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/PromotionPackagingEvidenceTest.java)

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

Runnerul Android acceptă un `-QualificationRunId` explicit pentru analiza semnată și ambele grupuri compacte. Folosiți același ID ca la componente. Probele independente primesc identități noi, iar ID-urile invalide sunt respinse înaintea instrumentării.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Legarea dovezii UI originale de candidatul de release
    accDescr: Android furnizează faze legate de APK, iar browserul recepții legate de pachet. Fiecare domeniu selectat confruntă observațiile și capturile brute cu Extent.
    Android["Faze native"] -->|APK și rulare| Native["Recepții native"]
    Browser["Rulări în browser"] -->|pachet și rulare| Web["Recepții driver"]
    Native -->|rânduri și PNG| Extent["Compară cu Extent"]
    Web -->|rânduri și PNG| Extent
    Extent -->|toate corespund| Pass["Admite dovada UI"]
    Extent -->|nepotrivire| Fail["Respinge candidatul"]
```

<details>
<summary><strong>Legendă — sursă, execuție și raport</strong></summary>

- Calea nativă leagă sursa, APK-ul release, rularea, rândurile originale, amprentele recepțiilor și PNG-urile originale unice. Analiza cere pregătire și restart de proces cu formatul geometriei 2.
- Calea Web leagă sursa, rularea și pachetul servit exact pentru fiecare limbă. Amprenta acoperă fiecare cale relativă sortată și amprenta fișierului. Fiecare limbă are propriul proces de browser.
- Extent trebuie să reproducă identitățile, observațiile și capturile domeniilor selectate. Fazele lipsă, rândurile eșuate, profilurile greșite și substituțiile blochează admiterea. Testele de componentă offline verifică regulile de respingere. Rularea pe emulator furnizează observațiile native.

</details>

<details>
<summary><strong>Referințe — schemele recepțiilor, publicator și teste</strong></summary>

- [Cititorul de calificare](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/UiPromotionEvidence.java) · [Publicatorul recepției browserului](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/CompactUiProofPublisher.java)
- [Controalele de componentă ale promovării](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java) · [Testul identității rulării native](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidNativeRunIdentityTest.java)

</details>

| Domeniu | Profil măsurat | Dovadă originală |
|---|---|---|
| `analysis-compact` | 720×1280, 320 dpi, font 1.3 | Pregătire și restart în RO și EN |
| `replay-compact` | 720×1280, 320 dpi, font 1.3 | Redarea din deschideri și analiza partidei în RO și EN |
| `web-compact` | viewport 360×640, scara fontului `"1.3"` | `ro.json` și `en.json` cu câte patru PNG-uri |

<details>
<summary><strong>Câmpuri verificate la calificare</strong></summary>

- **Raster nativ.** Instrumentarea înregistrează `replayPhysicalWidth`, `replayPhysicalHeight` și `replayCaptureMode`. Amprenta recepției leagă măsurătorile. Valorile trebuie să coincidă în fazele de limbă și restart ale domeniului și în Extent. API 28 cu afișaj suprascris folosește `screencap-full`, de exemplu 1080×1920 pentru un afișaj logic de 720×1280. Rasterul complet trebuie să păstreze raportul de aspect logic. Modul standard `ui-automation` păstrează rasterul logic.
- **Respingerea capturii native.** Dimensiunile lipsă sau duplicate, profilul străin, rasterul decupat, nepotrivirea mod/API sau modificarea imaginii ori a identității din raport blochează calificarea. Controalele de componentă regenerează amprente și rapoarte concordante pentru rastere invalide ca să verifice geometria în sine. Calificarea folosește octeții PNG originali. Promovarea nouă cere aceste câmpuri. Cititoarele și publicatoarele istorice folosesc contractele originale.
- **Identitatea browserului.** Fiecare recepție a driverului înregistrează `scope`, `sourceCommit`, `runId`, `bundleSha256`, `browser`, `process`, `viewport`, `observations` și `captures`.
- **Observațiile browserului.** Comparațiile așteptat/observat trebuie să treacă în ordinea `menu-fit`, `game-board-square`, `opening-navigation-stable`, `review-navigation-stable`, `controls-visible` și `no-document-overflow`. Harta capturilor leagă fiecare nume de amprenta SHA-256. Capturile sunt `menu.png`, `game.png`, `opening.png` și `review.png`, salvate cu prefixul limbii, de exemplu `ro-menu.png`.
- **Publicator.** `CompactUiProofPublisher` citește recepțiile driverului și include dovezile în Extent. Rulați-l cu classpath-ul ATF de test și șapte argumente în ordinea `version commit APK run raw-root bundle extent`.

</details>

- Cererea de calificare acceptă YAML sau JSON cu schema 1. Căile sunt relative la cerere.
- `governance` indică cele patru XML-uri originale și `preflight-receipt.txt` pentru candidatul curat și strămoșul declarat. Preflight și calificarea au ID-uri separate. [Recipisa preflight](../../../release-tools/README.md#recipisa-rulării-preflight)
- Cititoarele release-urilor istorice își păstrează contractele originale.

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

[UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java) folosește depozite Git temporare reale și recepții sintetice de driver. Verifică acceptarea fără UI, domenii/limbi omise, substituirea sursei/APK-ului/rulării, contoare false, rânduri eșuate, pachete și PNG-uri modificate, sursa murdară, redenumiri și ocolirea prin comenzi vechi. Publicatoarele ATF efective generează HTML-ul fixture-urilor. Acestea sunt teste offline de admitere, nu acceptare de randare Android sau browser. [Strategia de testare](../README.md)

## Ordinea observațiilor native

Fazele compacte ale partidei emit observații numerotate. Publicatorul le leagă de recepția originală, iar poarta le verifică în ordine.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Păstrarea ordinii observațiilor Android compacte
    accDescr: Pregătirea măsoară geometria înaintea indiciului istoric. Restaurarea o măsoară înaintea scorului localizat. Admiterea verifică ambele secvențe originale.
    Prepare["Pregătire"] -->|măsoară| History["Geometrie istoric"]
    History -->|apoi verifică| Hint["Indiciu istoric"]
    Restore["Restaurare"] -->|măsoară| Live["Geometrie live"]
    Live -->|apoi verifică| Score["Scor localizat"]
    Hint -->|recepție| Gate["Admitere"]
    Score -->|recepție| Gate
```

<details>
<summary><strong>Legendă — rânduri originale și admitere independentă</strong></summary>

- Pregătirea deschide tabla la poziția istorică și verifică indiciul pentru acea poziție. Restaurarea redeschide poziția live salvată, cu indiciul ascuns. Schema arată ordinea relativă a unor verificări din fiecare fază completă.
- Admiterea compară, în ordine, eticheta, valoarea așteptată, valoarea observată și verdictul. Testul de regresie schimbă ordinea rândurilor și republică amprente coerente pentru a verifica respingerea. Compară cu o recepție emisă de instrumentare pentru a detecta diferențele față de un fixture sintetic de admitere.

</details>

<details>
<summary><strong>Referințe — producător, publicator și cazuri de respingere</strong></summary>

- [BoardSanity.java](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java) · [AndroidSanityPublication.java](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)
- [UiPromotionEvidence.java](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/UiPromotionEvidence.java) · [UiPromotionGateTest.java](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java)

</details>

| Limita observației | Dovada de păstrat |
| --- | --- |
| Atingere după tranziția între activități | Deschide opțiunile prin View-ul vizibil din activitatea curentă. Cache-ul rădăcinii de accesibilitate pe API 28 poate fi gol la tranziție. [Sanity nativ](sanity.md#sanity-android) |
| Focus de accesibilitate și vorbire | Folosește probele TalkBack separate pentru a observa focusul prin gesturi sau mesajele trimise sintetizatorului. [Dovezi TalkBack](sanity.md#proba-talkback) |
| Liste de scalari JSON în Extent | Cititorul acceptă spațierea nesemnificativă din previzualizarea compactă. Valorile schimbate și modificările textului liber eșuează. Păstrează recepțiile originale. |
