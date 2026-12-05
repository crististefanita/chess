# Dovezi UI la promovare

## Pe scurt

`ReleaseGate qualification` derivă domeniile UI compacte obligatorii din diff-ul Git efectiv revizuit. RAG rămâne consultativ: citează lucrul afectat, dar nu poate califica un release sau excepta o recepție obligatorie. Candidatul curat, strămoșul distinct, execuțiile preflight, APK-ul, rezultatele componente și observațiile UI originale trebuie să corespundă.

## Politica domeniilor

| Proprietar modificat | Domenii suplimentare obligatorii |
|---|---|
| Java sau resurse UI Android de producție | `analysis-compact`, `replay-compact` |
| Java sau UI static Web de producție | `web-compact` |
| Layout, viewport, chrome, grafică, prezentare indicii, controlul partidei sau lecție/teorie comună de deschidere | Toate cele trei domenii |
| Documentație, unelte, teste sau cod exclusiv de motor | Niciun domeniu suplimentar din această politică compactă |

`AndroidStockfish.java` și `ChessProgressStore.java` sunt exceptate de la regula proprietarului UI Android. Căile comune sunt selectate prin sufixele explicite din [PromotionQualification](../../../release-tools/src/main/java/ro/atf/chess/release/PromotionQualification.java). Redenumirea evaluează atât calea eliminată, cât și cea adăugată. Domeniile opționale declarate sunt și ele validate. Numele de domeniu necunoscute eșuează; nicio listă de căi furnizată de apelant sau ieșire RAG nu înlocuiește diff-ul Git.

Aceasta este o bază compactă obligatorie, nu selecția exhaustivă a fiecărui parcurs funcțional. Verificările funcționale, de accesibilitate și de motor afectate urmează în continuare schimbarea revizuită. Un diff doar de unelte păstrează baza existentă de componente și Game Review; nu necesită execuții UI suplimentare.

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
