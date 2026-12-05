# Publicare și RAG

## Pe scurt

Acest ghid leagă commitul, APK-ul semnat, proba Android și descărcarea verificată.
[Catalogul edițiilor](../../release/README.md) indică versiunea disponibilă și dovezile ei.

Calificarea și publicarea impun dovezile UI compacte din diff-ul Git revizuit. Transmiteți cererea de promovare cu schema 1, checkout-ul curat al producătorului, strămoșul distinct și recepțiile preflight identificate. RAG rămâne consultativ; un diff fără proprietari UI nu cere probe UI suplimentare. [Domenii obligatorii, recepții brute și comenzi CLI](../testing/android/ui-promotion.md)


```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Sursă fixată"] -->|construiește| APK["APK"]
    Source -->|selectează| Tests["Probe"]
    Tests -->|înregistrează| Evidence["Recepții"]
    APK -->|leagă| Gate["ReleaseGate"]
    Evidence -->|susține| Gate
    Gate -->|admite| Publish["Publicare"]
```

<details>
<summary><strong>Legendă — identitatea candidatului, calificare și publicare</strong></summary>

- Poarta reconciliază candidatul și dovezile necesare; un build reușit sau un raport existent nu califică singur livrarea.
- RAG sugerează verificările și ghidurile afectate. Poarta de paritate verifică edițiile revizuite, iar ReleaseGate deduce dovezile UI obligatorii din diff.
- Procedura de mai jos deține semnarea, excepțiile de instalare, verificarea accesului și ordinea exactă a publicării.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ReleaseGate.java](../../release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java)
- [PromotionQualification.java](../../release-tools/src/main/java/ro/atf/chess/release/PromotionQualification.java)

</details>

## Verificări selectate din diff-ul revizuit

Fixați commitul candidat și SHA-ul complet al strămoșului revizuit. Folosiți aceeași pereche pentru diff, revizuirea testelor și promovare. Citiți ambele căi ale unei redenumiri.

Folosește [comenzile suitelor JVM](../testing/README.md#suite-jvm) pentru verificările selectate. Revizuiește [comparațiile originale din Extent](../testing/README.md#raportare-extent) alături de recepții.

| Nevoie | Selecție | Sursa dovezii |
|---|---|---|
| Actualizare de documentație | Verificați ghidurile afectate în ambele ediții și rulați poarta de paritate. | [Documentație bilingvă](#documentație-bilingvă) |
| Schimbarea unui test protejat existent | Rulați `TestChangeReview` pe baza și calea exacte. Controlul declară metoda JVM de probă. | [Registrul schimbărilor](../governance/ATF_Test_Changes_Baseline.md#controale-înregistrate) |
| Schimbare de joc, motor sau corpus | Începeți cu selectorul minim al modulului responsabil. Activați probele AI externe pentru contractul afectat și consemnați intrările. | [Matricea testelor](../../atf-tests/test-matrix.md) · [Dovezi AI](../board/ai-quality.md#control-la-fiecare-schimbare) |
| Schimbare Android, Web sau de prezentare comună | Folosiți domeniile compacte obligatorii pe care `ReleaseGate` le deduce din căile revizuite. | [Politica de domenii UI](../testing/android/ui-promotion.md#politica-domeniilor) |
| Release pentru APK-ul distribuibil | Rulați preflight, `ChessComponentSuite` și Game Review cu APK-ul semnat. Legați proba de componentă și cea nativă de același run de calificare și același APK. | [Cererea de promovare](../testing/android/ui-promotion.md#contractul-recepțiilor) |

Domeniile UI suplimentare urmează diff-ul. Preflight și proba de bază pentru componente și Android se aplică la fiecare promovare a APK-ului distribuibil.

## Calificare și publicare

Versiunea disponibilă se verifică în README-ul din `origin/main`. Dacă ramura locală conține lucrări paralele, porniți candidatul din `origin/main` în TMP și transferați doar fișierele revizuite pentru ediție.

1. Fixați strămoșul revizuit și candidatul. Folosiți [regulile de selecție de mai sus](#verificări-selectate-din-diff-ul-revizuit) pentru responsabilii, riscurile și verificările afectate.
2. Alegeți versiunea din seria 0.x. O corecție urcă patch-ul, iar o funcție nouă sau o schimbare de contract urcă minorul. Aliniați `versionName`, `versionCode`, versiunea Maven și numele APK-ului. În `release/index.json`, `currentVersion` este ediția curentă, iar `versions` conține curentul urmat de o singură ediție anterioară pentru comparație. Candidatul rămâne separat până la publicare. [Catalogul edițiilor](../../release/README.md)
3. Actualizați notele și ghidurile afectate în ambele ramuri. Mutați regulile confirmate din feedback în ghidul responsabil. În `main` folosiți **Game** și **Published Release**. În `main_RO` folosiți **Jocul** și **Ediția publicată**. Așezați linkurile APK și browser în această ordine sub titlul de joc. Puneți notele GitHub sub arhitectură. [Documentație bilingvă](#documentație-bilingvă) · [Publicarea Web](../../web/parity.md#publicarea-linkului)
4. Comiteți candidatul într-un worktree extern curat. Rulați [preflight](#identitatea-de-semnare-și-instalare-curată) cu strămoșul distinct și păstrați recepțiile originale de guvernanță și revizuire a testelor.
5. Încărcați identitatea de semnare protejată și construiți APK-ul distribuibil și testele Android. Verificați semnătura, versiunea și modul de instalare înaintea probelor pe APK. [Semnare și instalare curată](#identitatea-de-semnare-și-instalare-curată)
6. Rulați proba de bază pentru release și domeniile compacte necesare. Legați recepțiile originale, Extent și capturile de sursa exactă, APK și run înainte de [calificare](../testing/android/ui-promotion.md#comenzi). Verificați [probele de reluare afectate](../testing/android/android-replay.md#proba-compactă-de-release) și [comparațiile Extent](../testing/README.md#raportare-extent). Pentru Teoria deschiderilor sau **De ce?**, păstrați probele compacte RO și EN la font 1,3× pe același APK și commit.
7. După calificare, împingeți tagul candidat fără a rescrie istoricul și publicați asset-ul GitHub. Promovați catalogul și ambele README-uri când asset-ul canonic este disponibil. Faceți retenția după verificarea descărcării complete. [Publicare și retenție](#documentație-bilingvă)
8. Citiți README-ul din `main` pe GitHub și descărcați APK-ul de la URL-ul afișat. Verificați prin `ReleaseGate publication` tagul, canalul, statusul HTTP, octeții, SHA-256 și CRC. Salvați dovezile, împingeți commitul cu rapoartele și repetați descărcarea de pe versiunea finală a README-ului.
9. Sincronizați ediția publicată curentă în checkout-ul de dezvoltare și treceți `ReleaseGate local-delivery` înainte de a declara procesul încheiat. [Ediția publicată în checkout-ul local](#ediția-publicată-în-checkout-ul-local)

- Păstrați separat recepțiile descărcării publice și autentificate. Metadatele GitHub trebuie să identifice producătorul calificat prin `targetCommit`; recepția publică păstrează statusul HTTP observat, octeții compleți, amprenta și CRC pentru ruta canonică a asset-ului din README. O descărcare autentificată reușită, singură, nu încheie guvernanța publicării.

- După publicarea unui draft, recitiți release-ul după tag și identificați asset-ul după ID. GitHub poate returna o rută provizorie cu segmentul „untagged” în răspunsul de upload. Folosiți în README doar ruta canonică din metadatele release-ului publicat și verificați descărcarea completă.

- Trimiteți notele din fișierul UTF-8. Pentru REST, trimiteți octeții UTF-8 ai JSON-ului și recitiți corpul release-ului publicat după tag. Comparați textul cu sursa și verificați că linkul spre dovezi deschide dosarul ediției.

- Păstrați HTML-ul Extent generat la octet, inclusiv în indexul Git, pentru ca hash-urile din calificare să rămână valide. Aplicați verificarea de formatare fișierelor editate manual.

- În checkout, guvernanța ediției curente recalculează amprentele HTML pentru calificarea strictă și compară recepțiile Android cu sursa, APK-ul și totalul de aserțiuni. Căile rapoartelor și ale recepțiilor trebuie să rămână în dosarul ediției.

## Modulul de release

[Modulul release-tools](../../release-tools/README.md) deține porțile Java, adaptoarele de livrare și identitatea protejată. Construiește JAR-ul înaintea comenzilor CLI; `atf-tests` consumă acel artefact prin Maven. Testele ATF de integrare rămân în suitele auditabile. Buildul jocului și identitatea APK-ului calificat rămân neschimbate.

## Ediția publicată în checkout-ul local

Publicarea livrează ediția curentă și în directorul `release/` al checkout-ului de dezvoltare. Descărcarea reușită de pe GitHub nu încheie singură această predare locală. Sursele pot conține experimente paralele și trebuie păstrate intacte.

- Fixează commitul de publicare din ramura live, separat de sursa calificată a APK-ului. Citește catalogul și octeții originali ai rapoartelor din acel arbore Git imuabil.
- Păstrează **doar ediția curentă** în această proiecție locală, cu APK-ul semnat complet, Extent, recepțiile și README-ul ediției. Catalogul publicat poate păstra ediția anterioară pentru comparație; proiecția locală are propriul index `PUBLISHED_RELEASE_CHECKOUT`.
- Rulează [sincronizatorul](../../release-tools/scripts/sync-published-release.ps1) din worktree-ul publicării verificate. Verifică calificarea, identitatea tagului, ruta README, ambele recepții de download, dimensiunea, amprenta și CRC-ul APK-ului înainte de înlocuire.
- Pregătește copia în afara ambelor checkout-uri, sub `C:\work\sah`. Păstrează acolo vechiul director local pentru recuperare, verifică modificările concurente și înlocuiește doar `release/` de la destinație. Repetarea aceleiași sincronizări întoarce `UNCHANGED`.
- Încheie prin `ReleaseGate local-delivery`. Fișierele lipsă, modificate sau suplimentare blochează poarta. `local-sync.yaml` identifică publicarea, producătorul calificat și inventarul exact; nu califică sursele experimentale din checkout. APK-ul generat și această recepție locală rămân în afara Git.

<details>
<summary><strong>Actualizează ediția locală identificată</strong></summary>

```powershell
git fetch origin
$publication = git rev-parse origin/main_RO
$destination = Join-Path $developmentCheckout 'release'
$work = 'C:\work\sah\.studii\release-sync'
./release-tools/scripts/sync-published-release.ps1 -PublicationCommit $publication -Destination $destination `
  -WorkRoot $work -Apk $verifiedApk -Classpath $releaseClasspath
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate local-delivery . $publication $destination $verifiedApk
```

</details>

Spațiul de lucru trebuie să existe. Adaptorul citește versiunile fixate pentru Governance Kit și Core și include bibliotecile necesare la rulare copiate de Maven. `PublishedReleaseArchiveTest` rulează offline, cu aserțiuni auditabile pentru README depășit, tag mutat, APK trunchiat, Extent modificat, dovadă de download lipsă și destinații nesigure.

## Documentație bilingvă

Folosiți `main` pentru engleză și `main_RO` pentru română. Pregătiți ambele
actualizări în worktree-uri detașate în TMP. Ramura implicită deține publicarea,
iar metadatele, linkul APK și dovezile identifică aceeași ediție în ambele ramuri.

Scrieți întreaga proză Markdown redactată în engleză pe `main` și în română pe
`main_RO`, inclusiv titlurile, rezumatele, tabelele, etichetele linkurilor,
etichetele din diagrame și legendele. Păstrați același sens, aceleași fapte,
proceduri și acoperire în ambele versiuni. Identificatorii de cod, comenzile,
SAN și etichetele interfeței citate își păstrează forma cerută. HTML-ul, JSON-ul
generat și recepțiile brute de execuție păstrează octeții originali și limba
observată a interfeței; traduceți README-ul care explică dovezile, în loc să
rescrieți un artefact calificat.

1. Porniți din `origin/main` și `origin/main_RO` live. Precizați formularea
   românească și transpuneți aceeași schimbare în engleză. Aliniați căile,
   ierarhia secțiunilor, sensul comenzilor, valorile și dovezile.
2. Revizuiți formulările și etichetele reale ale interfeței în ambele limbi.
   Folosiți SAN standard în exemplele de șah EN. Consemnați localizările care
   diferă intenționat la afișare și păstrează mutarea sau comportamentul.
3. Rulați `DocumentationGovernanceTest` în fiecare worktree candidat și poarta
   perechii pe cele două SHA-uri candidate comise. Verificați regulile J0 pentru
   orientare, proză vizibilă concisă, etichetele diagramelor și legendele alăturate.
4. Împingeți împreună cele două commituri testate prin fast-forward atomic.
   Când se schimbă ediția, verificați APK-ul complet din README-ul EN de pe
   `main` și confirmați că ruta RO indică aceeași ediție.

Alocă un [depozit Maven privat](../../release-tools/README.md#build-și-comenzi) pentru fiecare worktree candidat înaintea comenzilor secvențiale. Checkout-urile pot citi simultan același cache populat, iar fiecare instalează bibliotecile ATF în depozitul său privat.

<details>
<summary><strong>Verifică perechea EN/RO comisă</strong></summary>

```powershell
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate documentation-pair . $enCommit $roCommit
git push --atomic origin "${enCommit}:refs/heads/main" "${roCommit}:refs/heads/main_RO"
```

</details>

Poarta perechii verifică inventarul Markdown urmărit, ordinea structurii,
linkurile și destinațiile titlurilor corespondente și identitatea în octeți a
dovezilor publicate. Compară și fiecare fișier non-Markdown comun după obiectul
Git și mod; diferă doar cele șase fișiere de guvernanță și RAG specifice limbii.
Sursa comună lipsă sau schimbată respinge perechea. [Contractul perechii](../../release-tools/src/main/java/ro/atf/chess/release/DocumentationPair.java)

Revizuiți fiecare bloc de proză și fiecare etichetă vizibilă
din diagrame pentru limba sa și sensul tradus; trecerea porții structurale nu
dovedește singură traducerea integrală sau fidelitatea ei. [Strategia de testare](../testing/README.md#alegerea-nivelului)

GitHub Actions livrează artefactul Web calificat dintr-un commit Git imuabil
când [cererea de publicare](../../web/publication.request), cu două linii, se
schimbă pe `main`. [Workflow-ul Pages](../../.github/workflows/chess-pages.yml)
validează cererea și amprenta arborelui static; declanșarea manuală rămâne disponibilă.
Dacă Pages nu găsește metadatele artefactului abia încărcat, porniți o declanșare
manuală nouă cu același commit al site-ului și aceeași amprentă a arborelui.
Nu reluați joburile eșuate în aceeași execuție: un al doilea upload poate crea
două artefacte `github-pages` și face deployul ambiguu. Comparați indexul și
resursele servite cu obiectele Git calificate.
Ramurile permanente sunt `main` și `main_RO`. Păstrați numai tagul ediției
curente. Commiturile Web calificate rămân accesibile prin ambele istorice
principale, fără taguri suplimentare de deployment. Păstrați deployment-ul Pages
activ și nu atingeți rulările în așteptare sau în curs. Recepțiile istorice de
comparație își păstrează octeții originali și SHA-ul complet al sursei; folosiți
acel SHA în locul tagului retras. [Publicarea Web](../../web/parity.md#publicarea-linkului)

După publicarea Web reușită, curățarea Actions cerută explicit poate păstra numai ultima rulare reușită și încheiată. Salvați inventarul rulărilor retrase și logurile necesare diagnosticării în `C:\work\sah` înainte de ștergere. Nu atingeți execuțiile active sau deployment-ul Pages curent; dovezile APK și Extent au retenția lor proprie. În ghidurile active, înlocuiți linkurile rulărilor retrase cu sursa calificată fixată; recepțiile originale de release își păstrează octeții. [Ștergerea unei rulări workflow](https://docs.github.com/en/rest/actions/workflow-runs#delete-a-workflow-run)

## Excepție strictă pentru instalarea APK-ului exact

- `ReleaseGate qualification` compară cazurile Surefire cu tabelele Extent și cele trei recepții Android, metadatele și PNG-urile.
- Calificarea cere un singur ID de rulare, sursa exactă și hash-ul APK-ului distribuibil. Rezultatele absente, altă rulare sau alt APK opresc poarta.

Excepția cere autorizare explicită de publicare, o schimbare de semnătură confirmată și date vechi de păstrat pe emulator.

<details>
<summary><strong>Dovezi obligatorii și pași de semnare</strong></summary>

Dacă semnătura s-a schimbat, singurul emulator disponibil conține instalarea veche și date care nu trebuie șterse, iar utilizatorul a cerut explicit publicarea prin README, ediția poate fi publicată numai cu starea `PUBLISHED_WITH_INSTALL_EXCEPTION`. Dosarul ediției trebuie să conțină `publication-exception.json`, o recepție de compilare verificabilă, raportul și recepția probei suplimentare de bază, tranziția de semnare, Extent-ul cu amprentă verificată, recepțiile publică și autentificată ale descărcării și metadatele ediției GitHub. Excepția este limitată la instalarea exactă: motivul, commitul și amprenta APK-ului distribuibil, amprenta diferită a APK-ului suplimentar, numărul aserțiunilor suplimentare și `CLEAN_INSTALL_REQUIRED` sunt validate separat. Nu se emite `qualification.json`, nu se afirmă că APK-ul exact a fost instalat și excepția nu relaxează testele, semnătura, integritatea fișierului publicat ori descărcarea completă. După ce există un emulator curat, rulați calificarea strictă și înlocuiți excepția cu dovezile complete.

Dot-source scriptul în sesiunea de build pentru a încărca `J7_SIGNING_STORE` și `J7_SIGNING_PASSWORD`; parola este decriptată local cu DPAPI și nu este afișată. Pentru upgrade, certificatul trebuie să coincidă exact. O semnătură diferită cere explicit modul `CLEAN_INSTALL`; Android nu poate actualiza versiunea instalată, iar datele aplicației vechi nu sunt migrate. Gradle construiește perechea semnată cu `-Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest`. Runnerul cu `-Distribution -SourceCommit <sha>` cere un emulator fără pachetul jocului și confruntă octeții instalați cu APK-ul calificat înaintea instrumentării.

</details>

## Identitatea de semnare și instalare curată

- Identificați certificatul ediției curente din [catalog](../../release/README.md):
  calificarea strictă îl păstrează în recepția de calificare; ediția publicată cu
  excepție îl păstrează în recepția de build. Dacă lipsește cheia existentă,
  recuperați-o sau decideți explicit o instalare curată cu o identitate nouă.
  Android nu migrează salvările locale peste semnături diferite.

- `Initialize-J7Signing.ps1` refuză înregistrări parțiale și păstrează cheia,
  certificatul și parola DPAPI în `infrastructure/signing` sub `-DataRoot`,
  în afara sursei și a TMP. Pentru rotația deliberată folosiți `-StartNewIdentity`.
  Poarta `signing-continuity` respinge diferența în modul `UPGRADE`; numai
  `CLEAN_INSTALL` o consemnează ca incompatibilitate.
  [Testele negative](../../atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java)
  verifică poarta.

  Chess păstrează și înregistrarea criptată cerută explicit în proiect,
  [`.atf-signing`](../../release-tools/.atf-signing/README.md). Un director existent este
  încărcat automat; `-ProjectIdentity -StartNewIdentity` inițializează unul
  lipsă numai după aprobarea explicită a schimbării certificatului. Căile din
  manifest sunt relative. Parola PKCS12 rămâne protejată prin DPAPI pentru
  contul Windows original; logurile și parolele în clar sunt excluse din Git.
  Alt cont Windows cere recuperare separată, fără rotație implicită.
  Ambele forme păstrează comparația certificatelor și cerința `CLEAN_INSTALL`.

- `ReleaseGovernanceTest#committedProjectCertificateMatchesPublishedIdentityAndRejectsTampering` compară certificatul public din `.atf-signing` cu manifestul său și cu semnatarul ediției publicate curente în preflight. Respinge octeții schimbați sau un manifest depășit. Cheia criptată și credențialul DPAPI rămân în înregistrarea protejată a proiectului; build-ul verifică separat semnătura APK-ului rezultat.

- Fără un baseline explicit, `verify-signing-continuity.ps1` caută dovada
  certificatului în dosarul ediției curente. La recuperarea unei chei absente,
  inițializarea citește și ea catalogul și oprește rotația dacă dovada ediției curente lipsește.

În copia TMP, înainte de semnare:

Porniți testele din copia Git a candidatului. Alegeți căi noi în TMP pentru
rapoartele de guvernanță și de revizuire. Preflight-ul confruntă baza și
commitul curent cu recepția TestChangeReview și cere verdict favorabil
pentru controalele de documentație, release și Extent.


<details>
<summary><strong>Capturează identitatea pentru preflight</strong></summary>

```powershell
$preflightCommit = git rev-parse HEAD
$preflightRun = [guid]::NewGuid().ToString('N')
$identity = @("-Dchess.preflight.commit=$preflightCommit", "-Dchess.preflight.runId=$preflightRun")
mvn @mavenRepo test "-Dtest=ChessGovernanceSuite" "-Dchess.extent=$governanceExtent" @identity
mvn @mavenRepo test "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent" @identity
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate preflight atf-tests/target/surefire-reports . $reviewBase $preflightRun
```

</details>

Preflight cere commitul sursei așteptate și ID-ul execuției declarat în cele trei recepții de guvernanță și recepția Git. Antetul XML nu dovedește execuția: cazurile trebuie să fie reale, unice și în acord cu suita și numărul declarat, fără descendenți failure/error/skipped. Identitatea lipsă, duplicată sau străină blochează admiterea. CLI-ul cere ID-ul rulării; intrările vechi doar cu antet nu dovedesc o execuție nouă. Cititorii arhivelor istorice rămân neschimbați. Sursa preflight este candidatul Git testat, nu producătorul APK din altă etapă identificată explicit.

- Rulați suitele din același checkout TMP și alegeți căi noi pentru rapoarte.
- Salvați directorul Surefire nou al componentelor înainte ca publicatorul Android să scrie alte XML-uri în el.
- Construiți pachetul Web din commitul candidat în TMP și furnizați-l prin `chess.study.bundle` și `chess.web.bundle`. Dacă lipsește oricare, probele workerului sau ale listelor sunt omise, iar calificarea strictă respinge suita. [Buildul Web](../../web/README.md#build-și-verificare)

<details>
<summary><strong>Colectează recepțiile ediției</strong></summary>

```powershell
$runId = [guid]::NewGuid().ToString('N')
$commit = git rev-parse HEAD
$site = ./web/Build-ChessWeb.ps1 -WorkRoot (Join-Path $env:TEMP "chess-web-qualification-$runId")
mvn @mavenRepo -pl atf-tests -am test "-Dtest=ChessComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" `
  "-Dchess.study.bundle=$site" "-Dchess.web.bundle=$site" `
  "-Dchess.extent=$componentExtent" "-Dchess.qualification.commit=$commit" "-Dchess.qualification.runId=$runId"
  # Mutați recepțiile Surefire ale suitei în $componentReceipts înainte de publicarea Android.
  # Rulați sanity-ul semnat cu -SourceCommit $commit -QualificationRunId $runId.
```

</details>

Creați [cererea de promovare](../testing/android/ui-promotion.md#contractul-recepțiilor) cu dovezile de preflight, componente și Android. Folosiți aceeași cerere în [comenzile de calificare și publicare](../testing/android/ui-promotion.md#comenzi).

Consultați [catalogul edițiilor](../../release/README.md#ediția-publicată) pentru organizarea dovezilor acceptate. Indexul ediției leagă rapoartele Extent originale, identitățile execuțiilor și arhivele compacte necesare reluării offline. Păstrați în afara ediției capturile temporare deja incluse în Extent.

<details>
<summary><strong>Tabla și marcajul de pericol din Probleme</strong></summary>

Pentru modificările la tabla sau marcajul de pericol din Probleme, rulați
`-Distribution -PuzzleDangerOnly -SourceCommit <sha>` pe APK-ul semnat.
La schimbări de layout, rulați și `-Distribution -PuzzleMateReplayOnly -SourceCommit <sha>`
pentru profilurile 720 × 1280 la 320 dpi și 1080 × 1920 nativ, ambele la font 1,3×. Publicați Extent din cele două recepții
și confruntați commitul și hash-ul APK-ului. [Probele Probleme](../testing/README.md#progresul-problemelor)

</details>

<details>
<summary><strong>Antetul, punctajul și comenzile din Probleme</strong></summary>

Pentru schimbări la antetul, punctajul sau comenzile comune din Probleme, rulați
`-Distribution -PuzzleUxOnly -SourceCommit <sha>` cu `-PuzzleLanguage ro` pe
profilul compact și cu `-PuzzleLanguage en` pe profilul fizic, ambele la font
1,3×. Publicați `puzzle-ux.txt` cu `AndroidSanityPublication#publishPuzzleUxSanity`
și păstrați rezultatul și amprentele celor șase capturi ale fiecărui profil.
[Contractul celor șase capitole](../testing/README.md#progresul-problemelor)

</details>

<details>
<summary><strong>Deschideri</strong></summary>

Pentru schimbările din Deschideri, adăugați `-IncludeOpenings` la sanity-ul semnat. Runnerul execută proba pe același APK după verificarea reluării partidei. Publicați Extent din recepția `openings/openings.txt` și folosiți același commit și hash APK la calificarea ambelor rapoarte. [Proba Deschideri](../testing/README.md#deschideri)

</details>

<details>
<summary><strong>Geometria compactă a jocului cu AI</strong></summary>

Pentru schimbări de geometrie în jocul cu AI, rulați `-Distribution -AnalysisOnly -CompactMatchAnalysisOnly -SourceCommit <sha>` pe același APK semnat. Publicați Extent din `analysis-compact-prepare-ro/analysis-compact-prepare-ro.txt`. Verificați același ID pentru pregătirea și reluarea în RO și EN și păstrați raportul, recepția agregată și amprentele celor șase capturi sub `additionalAndroidChecks.analysis-compact` în calificare. [Geometria și proba compactă](../testing/README.md#partidă-și-istoric)

</details>

<details>
<summary><strong>Analiza partidei</strong></summary>

Folosiți [procedura de calificare Android a analizei partidei](../testing/android/apk-review.md#calificarea-android-a-analizei-partidei) pentru opțiunile runnerului, faze, recepții și publicarea Extent.

</details>

<details>
<summary><strong>Tabla de analiză și reperele Elo</strong></summary>

Pentru schimbările din Tabla de analiză, folosiți `-ManualAnalysisOnly` în dezvoltare și `-IncludeManualAnalysis` pentru sanity-ul semnat. Publicați Extent din `manual-analysis/manual-analysis.txt` și verificați identitatea APK-ului prin `manual-analysis/execution.json`. Pentru schimbarea reperelor Elo, păstrați cele trei perechi de rapoarte și reluări TSV și verificați calculul cu `GameReviewGovernanceTest`. [Tabla de analiză](../testing/README.md#tablă-de-analiză) · [Protocolul ancorei](../board/ai-quality.md#rezultatele-ancorei-externe)

</details>

<details>
<summary><strong>Indicii comune</strong></summary>

Pentru indiciile comune, rulați `-Distribution -AnalysisOnly -IncludeManualAnalysis -SourceCommit <sha>`. Publicați ambele rapoarte Extent cât timp directoarele brute păstrează structura produsă de runner. Cele trei faze folosesc același ID, iar publicatoarele compară sursa, APK-ul și amprentele din instrumentare. Păstrați aceste rapoarte ca dovezi ale fluxurilor afectate alături de calificarea Game Review. [Partidă și istoric](../testing/README.md#partidă-și-istoric)

</details>

<details>
<summary><strong>Dovezile arhivate ale indiciilor</strong></summary>

Arhiva indiciilor conține cele două HTML-uri și `hint-analysis-execution.json`.
În `qualification.json`, înregistrați SHA-256 al recepției finale sub
`hintAnalysisExecutionSha256`. Guvernanța recitește cele trei faze, confruntă
identitatea rulării și APK-ului cu tabelele Extent și recalculează amprentele
HTML-urilor și ale PNG-urilor încorporate. Edițiile 0.13.5 și 0.13.6 folosesc
recepția existentă. Edițiile fără acest traseu își păstrează formatul.

</details>

<details>
<summary><strong>Meniurile partidelor salvate și încheiate</strong></summary>

Pentru schimbări la listele de partide, rulați proba semnată a celor două meniuri. Runnerul păstrează aceeași instalare și resetează datele de test între faze. Calificați separat cele două rapoarte Extent cu identitatea comună a APK-ului. Verificările de persistență rulează în `MatchStoreTest`.

</details>

<details>
<summary><strong>Rulează verificările Android necesare</strong></summary>

```powershell
./scripts/run-android-sanity.ps1 -Adb <adb> -Serial <serial> -LeaseFile <registru> `
  -Distribution -MatchMenusOnly -SourceCommit <sha>
```

</details>

Dacă ediția schimbă și tabla sau indiciile, rulați parcursul de analiză cu `-AnalysisOnly -IncludeManualAnalysis -IncludeMatchSlots -IncludeMatchArchive`.

- `ReleaseGate` expune verificările de calificare și publicare din Java. Pentru o ediție privată, citiți README-ul din `main` cu contul autentificat, reconciliați linkul cu `browser_download_url` al asset-ului din tag și descărcați prin API-ul autentificat. Înregistrați ruta, statusul, commitul, hash-ul și rezultatul CRC în dosarul ediției. Linkul din README rămâne ruta din browser pentru utilizatorii conectați. [API-ul GitHub pentru asset-uri](https://docs.github.com/en/rest/releases/assets#get-a-release-asset)

- Pentru auditarea unei publicări istorice, folosiți verificatorul din commitul calificat al ediției și README-ul identificat în recepția publicării. Pentru edițiile noi, README-ul implicit folosește **Play**, iar ramura RO folosește **Jocul**.

- După publicare, rulați verificarea cu autentificarea GitHub existentă în Git Credential Manager. Directorul de ieșire este nou și rămâne în TMP.

<details>
<summary><strong>Verifică descărcarea autentificată</strong></summary>

```powershell
./release-tools/scripts/verify-authenticated-download.ps1 -Repository crististefanita/chess `
  -Version <version> -CandidateCommit <sha> -QualifiedApk <qualified-apk> `
  -PromotionRequest <schema-1-promotion-yaml> `
  -OutputDirectory <new-external-study-directory>
```

</details>

## Context consultativ

CLI-ul `ReleaseRag` emite UTF-8 pe ambele fluxuri, inclusiv diagnosticul comenzilor eșuate. Decodează ieșirea salvată ca UTF-8; redirecționarea nativă PowerShell 7.4+ păstrează acești octeți. Fluxurile shell mai vechi necesită un cititor UTF-8 explicit. Codificarea CLI nu rescrie dovezile istorice și nu califică un candidat. [Contractul de proces](../../release-tools/README.md#build-și-comenzi)

Pentru citările noi, RAG calculează SHA-256 din textul UTF-8 după conversia
separatorilor CRLF la LF. Ancora și amprenta provin din aceeași lectură a
documentului. Citările istorice păstrează amprentele publicate la ediția lor.

După compilare, apelați `ReleaseRag` din copia TMP cu rădăcina sursei și căile afectate:

<details>
<summary><strong>Găsește ghidurile afectate de diff</strong></summary>

```powershell
$paths = @(git -C $checkout diff --name-only --no-renames $reviewBase $candidateCommit)
. "$scratch/release-tools/scripts/ReleaseWorkspace.ps1"
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Join-Path $scratch release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseRag $scratch @paths
```

</details>

- Transmiteți căile din checkout-ul Git comenzii din TMP. RAG raportează fiecare cale drept `COVERED` sau `NEEDS_REVIEW`, inclusiv listele mixte.
- Fiecare citare indică documentul, ancora, linia, hash-ul și verificarea. Citările secțiunii **Calificare și publicare** afișează și pașii în ordine.
- Păstrați ieșirea în dosarul ediției. Rulați separat verificările de calificare și publicare.

Cu o recepție de build, folosiți [planul schema 2](../../release-tools/README.md#dovezi-consultative) pentru a lega selecția JVM ordonată de diff-ul comis. Înregistrați rutele `SEPARATE_CHECK` cu propriile dovezi. Rezolvați căile `NEEDS_REVIEW` înainte de a considera selecția completă. Folosiți `--index` și `--evidence` pentru a reconcilia planul cu rezultatele Surefire originale.

### Pilotul LangGraph

[Pilotul LangGraph](../../release-tools/README.md#pilotul-langgraph) confruntă planul JVM ordonat cu diff-ul Git și XML-urile Surefire originale. Checkpointul extern arată ce recepții corespund, ce lipsește și ce este invalid. Probele de platformă păstrează dovezile proprii.

## Revizii distincte pentru aplicație și instrumentare

Păstrează înghețat commit-ul APK-ului și identifică separat revizia instrumentării. O corecție exclusivă a oracolului poate folosi instrumentare semnată nouă pe APK-ul calificat nemodificat, după compararea obiectelor Git pentru codul principal, resurse, Core și configurația Gradle. Păstrează SHA-ul instrumentării, hash-ul APK-ului de test, testele focalizate și dovada identității aplicației. Receiptele indică sursa APK-ului; nu rescrie rezultatele originale și nu prezenta o probă sanity drept instalare a distribuției. Schimbările aplicației cer calificarea noii surse.

## Verificarea cererii Web înainte de push

Rulați parserul de producție pe cererea reală de publicare cu exact două rânduri înainte de commit. Un rând gol suplimentar este respins; păstrați eșecul vizibil și corectați cererea, fără să slăbiți parserul. `WebPublicationRequestTest` execută același parser Node pe fișierul curent și pe cazuri negative LF/CRLF.

`node web/scripts/validate-publication-request.mjs web/publication.request`

Un eșec de publicare al furnizorului nu invalidează APK-ul verificat separat. Păstrează commitul static calificat și manifestul, reține rularea eșuată pe durata diagnosticării și pornește un workflow nou de pe identitatea main curentă după încheierea încercării anterioare. Verifică octeții serviți înainte să închizi publicarea Web; o rulare recuperată singură nu identifică prima cauză.
