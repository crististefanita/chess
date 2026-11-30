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

SAH_STUDY_ROOT indică C:\work\sah. Urmați [contractul admiterii în arhivă](learning-archive.md) pentru a localiza colecția cu sursă verificată prin README-ul său extern. Colecția păstrează ratings.json, registrele și PGN-urile, încercările tuturor problemelor și Extent. Ghidul deține metoda; rezultatele și obiectivele deschise rămân în colecție și feedback.

Rulați suita după colectare:

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
```

Pregătiți buildul extern și classpathul documentat. league, puzzles și summarize primesc directorul extern, executabilul ancorei fixate și încărcătorul Lite. Clasele de joc rămân înghețate. league-resume este exclusiv o continuare tehnică documentată; nu suprascrie rezultate.

Importul respinge octeți modificați, rulări străine și faze străine cu hash recalculat. Rejoacă mutările și rezultatele, apoi recalculează problemele și ratingul. PASS validează observațiile, nu rezolvarea tuturor problemelor, creșterea Elo sau randarea.

Reevaluarea curentă se păstrează separat în `C:\work\sah\.studii\capture-profile\measurement`, legată din indexul evaluării active. Colectorul înghețat păstrează jucătorii obișnuiți ai produsului și toate cele 1.238 de probleme ale fiecărui profil. Lotul declarat înainte conține 96 de partide, douăsprezece perechi cu culorile inversate pentru fiecare profil, pe familiile folosite anterior. Profilurile Native păstrează ancora 1500/6k; Lite folosește ancora 3190/4M aleasă anterior pentru a evita comparația saturată. Sunt configurații relative distincte, nu aceeași scară Elo umană ori un câștig al candidatului. Păstrați adaptarea colectorului, identitățile sursei/claselor, rezultatele originale, sensibilitatea la partide neterminate și intervalul pe familii structurale lângă rezultate. Nu combinați lotul nou cu estimări anterioare.

Reevaluarea încheiată arată saturație la Basic și multe partide Lite cenzurate. Estimarea de verosimilitate maximă cu numai înfrângeri sau numai victorii nu este rating finit, iar bootstrapul degenerat nu se prezintă ca interval de încredere fiabil. Păstrați ieșirea matematică originală pentru replay, afișând estimarea ca indisponibilă. Loturile viitoare cer pilot separat, cu eligibilitatea ancorei și cenzurării stabilită înaintea rezultatelor finale. Punctul finit calculat dintr-un subset mic încheiat rămâne diagnostic; plafonul și rezultatele neterminate nu se reetichetează după observarea scorului.

## Recalibrarea separată a ancorei

[AnchorCalibration](../../atf-tests/src/test/java/ro/atf/chess/AnchorCalibration.java) colectează Basic și Lite fără a modifica jucătorii. [Politica YAML](../../atf-tests/src/test/resources/anchor-refresh.yaml), exclusiv pentru teste, numără fiecare încercare pilot, fallback și finală în același plafon de 100 partide. Cele două ramuri pilot sunt excluse structural din lotul final. Selecția vede numai rezultatele pilotului: minimum 75% partide încheiate și scor între 20% și 80% pe cele încheiate. Remizele sunt informație utilă în pilot; un pilot cu remize nu implică incertitudine zero în lotul final mai mare. Rezerva declarată se încearcă o singură dată; un pilot neeligibil nu poate furniza implicit ancora finală.

Lotul final are douăsprezece perechi Basic și douăzeci și șase Lite cu culorile inversate, selectate determinist din catalogul de deschideri. Etichetele înrudite sunt grupate după primele două semimutări efective; nu reprezintă familii independente. Plafonul de 400 semimutări se fixează înaintea colectării și nu devine remiză. Bugetul cerut mai mic al ancorei schimbă condițiile măsurării, nu forța jucătorului sau un Elo uman certificat. Păstrați și nodurile UCI raportate: motorul poate depăși cererea la încheierea unei iterații. Datele finale nu participă la selecția ancorei și nu se combină cu pilotul ori loturile vechi în alte condiții.

Rulați [AnchorCalibrationSuite](../../atf-tests/src/test/java/ro/atf/chess/suites/AnchorCalibrationSuite.java) cu `-Dchess.anchorRefresh=<director-extern-partide>` și o cale externă `chess.extent`. Suita reia întregul istoric original, leagă ancora și deschiderea de plan, respinge fazele străine, octeții modificați și contoarele inventate, apoi recalculează selecția, ratingul și cenzurarea. Extent include rezultatele, PGN-urile finale complete și intrările calculului. Registrele UCI/native pentru fiecare mutare rămân separat pentru replay automat, fiind prea mari pentru un raport uman concis. PASS de integritate este distinct de dovada statistică finită și suficient încheiată. Rezultatele noi se află în `SAH_STUDY_ROOT/.studii/anchor-refresh`, lângă protocol și identitățile sursei/claselor.

Colectorul verifică octeții JS/WASM și licențele față de manifestul produsului înaintea unei rulări noi; eticheta furnizorului nu este suficientă. Negativele de componentă substituie separat loaderul și WASM. Pregătiți classpath-ul și dependențele verificate conform pașilor anteriori, apoi folosiți un director extern nou:

```powershell
java -cp $classpath ro.atf.chess.AnchorCalibration $evidence $anchor $lite
mvn -o -B -ntp -pl atf-tests test '-Dtest=AnchorCalibrationSuite' `
  "-Dchess.anchorRefresh=$evidence" "-Dchess.extent=$report" `
  "-DargLine=-Djava.io.tmpdir=$scratch"
```

Păstrați `$scratch` sub `SAH_STUDY_ROOT`. Sunt PGN-uri de calibrare, nu partide admise automat la învățare: indiciul maxim după fiecare semimutare și Game Review complet au propriul contract de admitere. [Interpretarea ratingului Stockfish](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish) explică de ce eticheta ancorei nu certifică Elo uman la bugete arbitrare.

Al patrulea argument opțional importă un pilot sigilat fără să-l rejoace. Cere amendament explicit înaintea **oricărei** partide finale, identitatea originală a sursei/rulării, manifestul complet al amprentelor și toate recepțiile încercate. Diagnosticele plafonate sau întrerupte operațional rămân numărate în plafonul de 100. Setările sunt alese numai din pilotul inițial, fără rezultatele rezervelor nefolosite. Încercările importate și partidele finale noi păstrează ID-uri distincte și contabilizare recalculată. Auditul final respinge în continuare bootstrapul de lățime zero și oprirea finală anticipată; acceptarea remizelor în pilot nu relaxează aceste reguli.

În timpul unei măsurări înghețate, refolosiți dependențele deja verificate prin build doar pe modul. Bootstrapul rădăcinii reinstalează JAR-urile private ATF; pe Windows se poate ciocni de cititoarele altui JVM de măsurare. Nu opriți măsurări străine și nu ocoliți dependențe lipsă. Pregătirea inițială trebuie încheiată înainte sau făcută într-un depozit izolat populat; îmbunătățirea cititorilor de build rămâne deschisă la infrastructură.

### Lotul separat măsurat

Cu motorul de joc 0.18.0 neschimbat, reevaluarea păstrează 20 de încercări pilot/diagnostic originale și 76 de partide finale: **96 de încercări în total**, inclusiv un diagnostic nefolosit oprit explicit. Corectarea regulii care acceptă remizele pilotului a fost înregistrată înaintea oricărei partide finale; toate recepțiile originale rămân sigilate. Basic joacă împotriva Stockfish 19 la nominal 1320/1.024 noduri cerute și încheie cu 3 victorii, 1 remiză, 20 înfrângeri: punct relativ **1.013**, interval 95% pe familii **723–1.218**. Lite joacă împotriva nominalului 3190/250.000 noduri cerute și încheie cu 20 victorii, 24 remize, 5 înfrângeri, 3 neterminate: punct **3.300**, interval **3.221–3.411**, sensibilitate la neterminate **3.272–3.315**.

Cenzurarea Lite scade de la 13/24 la 3/52; lățimea intervalului descriptiv scade de la 818 la 190 puncte. Sunt condiții diferite de ancoră/plafon, nu un câștig măsurat al motorului sau aceeași scară umană; reperele aplicației rămân neschimbate. Ambele intervale finale sunt finite și trec regula declarată pentru fracția încheiată. Colecția din `SAH_STUDY_ROOT/.studii/anchor-refresh` deține PGN-urile complete, 16.335 semimutări jucate, 15.663 decizii originale, replay-ul independent chess.js, ATF Extent și identitățile publicării. Astfel se închide problema de măsurare prin saturație/cenzurare, fără a închide prioritățile de calitate ale jocului Native.

## Contractul rezultatului adversarului

O iterație întreruptă poate restaura o rădăcină anterioară sau termina doar cu o limită. Jocul folosește bestmove legal real, legat de istoric și furnizor, ca ENGINE_BESTMOVE fără scor. Nu împrumută scorul altei rădăcini sau adâncimea. Indiciile și Game Review cer în continuare observații exacte. Cazurile Catalană/Petroff și runtime-ul Web compilat reproduc opririle. [Contract și reluare](lite-opponent.md)
