# Patru profiluri de joc: calibrare și reluarea problemelor

[Strategia de testare](README.md) · [Reperul Native precedent](current-profile-calibration.md) · [Priorități deschise](../feedback/hard.md)

## Ce măsurăm

Opțiunile produsului sunt **Basic**, **Advanced**, **Hard** și **Stockfish Lite**. Primele trei folosesc adversarul Java Native. Lite folosește repertoriul Hard, apoi motorul WASM fixat: 200.000 de noduri solicitate, un fir, hash 32 MiB și MultiPV 1. Identitatea STOCKFISH_LITE se păstrează separat de dificultatea istorică HARD. Analiza calculată păstrează politica MultiPV 3.

Colectorul offline este [FourProfileMeasurement](../../atf-tests/src/test/java/ro/atf/chess/FourProfileMeasurement.java). [Suita de calibrare](../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) combină matematica ratingului, controalele negative, catalogul și aserțiunile Node originale importate în Extent. Nu execută Android sau randare în browser.

## Plan diagnostic înghețat

- Douăsprezece familii existente, câte o pereche cu culorile inversate pentru fiecare profil: 96 de partide. Familiile au fost studiate; nu constituie transfer independent.
- Native joacă împotriva Stockfish 19 desktop la UCI_Elo 1500; Lite, la 2600. Ambele ancore cer 6.000 de noduri, un fir și hash 16 MiB. Configurațiile diferite nu reprezintă Elo uman/FIDE sau ΔElo direct al unui candidat.
- La 220 de semimutări, jocurile active rămân neterminate. Se păstrează deciziile, UCI, checkpointurile și PGN înainte de estimare. Continuarea tehnică păstrează prefixul și setările exacte și declară noua sesiune a ancorei.
- Estimarea punctuală folosește doar jocurile terminate. Se raportează intervalul bootstrap pe familii și sensibilitatea neterminatelor considerate toate pierderi/toate victorii. Saturarea poate produce valori infinite; nu inventăm un rating finit.
- Fiecare problemă este încercată fără a furniza ID-ul, cheia sau obiectivul adversarului. Decizia se verifică abia după înregistrare. Prima cheie și traseul complet se măsoară separat; prima etapă neacceptată oprește încercarea.
- Rezolvarea traseului autorului nu dovedește toate apărările libere. O alternativă puternică poate fi neacceptată de catalog; clasificarea ca eroare cere arbitraj independent.

Colecția Lite inițială MultiPV 3 a expus o eroare de rutare și este exclusă din ratingul Web. A doua, MultiPV 1, păstrează 20 de jocuri terminate și patru continuări tehnice cu prefix exact: două terminate, două indisponibile. Prefixele și erorile originale rămân intacte. [Corecția deciziei și calibrarea separată](lite-opponent.md) nu rescriu acea rulare. Algoritmii adversarului Native nu au fost modificați.

## Reluare și dovezi

SAH_STUDY_ROOT indică C:\work\sah. Intrarea stabilă este .studii/active-j7-offline-evaluation/README.md. Colecția păstrează ratings.json, registrele și PGN-urile, încercările tuturor problemelor și Extent. Ghidul deține metoda; rezultatele și obiectivele deschise rămân în colecție și feedback.

Rulați suita după colectare:

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
```

Pregătiți buildul extern și classpathul documentat. league, puzzles și summarize primesc directorul extern, executabilul ancorei fixate și încărcătorul Lite. Clasele de joc rămân înghețate. league-resume este exclusiv o continuare tehnică documentată; nu suprascrie rezultate.

Importul respinge octeți modificați, rulări străine și faze străine cu hash recalculat. Rejoacă mutările și rezultatele, apoi recalculează problemele și ratingul. PASS validează observațiile, nu rezolvarea tuturor problemelor, creșterea Elo sau randarea.

Reevaluarea curentă se păstrează separat în `C:\work\sah\.studii\capture-profile\measurement`, legată din indexul evaluării active. Colectorul înghețat păstrează jucătorii obișnuiți ai produsului și toate cele 1.238 de probleme ale fiecărui profil. Lotul declarat înainte conține 96 de partide, douăsprezece perechi cu culorile inversate pentru fiecare profil, pe familiile folosite anterior. Profilurile Native păstrează ancora 1500/6k; Lite folosește ancora 3190/4M aleasă anterior pentru a evita comparația saturată. Sunt configurații relative distincte, nu aceeași scară Elo umană ori un câștig al candidatului. Păstrați adaptarea colectorului, identitățile sursei/claselor, rezultatele originale, sensibilitatea la partide neterminate și intervalul pe familii structurale lângă rezultate. Nu combinați lotul nou cu estimări anterioare.

Reevaluarea încheiată arată saturație la Basic și multe partide Lite cenzurate. Estimarea de verosimilitate maximă cu numai înfrângeri sau numai victorii nu este rating finit, iar bootstrapul degenerat nu se prezintă ca interval de încredere fiabil. Păstrați ieșirea matematică originală pentru replay, afișând estimarea ca indisponibilă. Loturile viitoare cer pilot separat, cu eligibilitatea ancorei și cenzurării stabilită înaintea rezultatelor finale. Punctul finit calculat dintr-un subset mic încheiat rămâne diagnostic; plafonul și rezultatele neterminate nu se reetichetează după observarea scorului.

## Contractul rezultatului adversarului

O iterație întreruptă poate restaura o rădăcină anterioară sau termina doar cu o limită. Jocul folosește bestmove legal real, legat de istoric și furnizor, ca ENGINE_BESTMOVE fără scor. Nu împrumută scorul altei rădăcini sau adâncimea. Indiciile și Game Review cer în continuare observații exacte. Cazurile Catalană/Petroff și runtime-ul Web compilat reproduc opririle. [Contract și reluare](lite-opponent.md)
