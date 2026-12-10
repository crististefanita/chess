# Patru profiluri de joc: calibrare și reluarea problemelor

Dosar istoric preluat din ghidul publicat. Pentru comportamentul și metoda întreținute, consultați [ghidul](../../../docs/testing/engine/calibration/four-profile-calibration.md).

[Strategia de testare](../../../docs/testing/README.md) · [Reperul Native precedent](native-baseline.md) · [Priorități deschise](../../../docs/feedback/hard.md)

## Ce măsurăm

```mermaid
flowchart LR
    A["Patru profiluri"] -->|folosește| B
    B["Starturi înghețate"] -->|confruntă| C
    C["Reper Stockfish propriu"] -->|auditează| D["Replay și verdict"]
```

<details>
<summary><strong>Legendă — Comparația celor patru profiluri</strong></summary>

- Reperul configurat diferă între Native și Lite.
- Replay-ul offline leagă deciziile de sursă și start.
- Un eșantion saturat are estimare nefinită.

</details>

<details>
<summary><strong>Referințe — cod și verificări</strong></summary>

- [FourProfileMeasurement](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java)
- [FourProfileEvidenceTest](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileEvidenceTest.java)
- [FourProfileQualityGoalsTest](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileQualityGoalsTest.java)

</details>

Opțiunile produsului sunt **Basic**, **Advanced**, **Hard** și **Stockfish Lite**. Primele trei folosesc adversarul Java Native. Lite folosește repertoriul Hard, apoi motorul WASM fixat: 200.000 de noduri solicitate, un fir, hash 32 MiB și MultiPV 1. Identitatea STOCKFISH_LITE se păstrează separat de dificultatea istorică HARD. Analiza calculată păstrează politica MultiPV 3.

Colectorul offline este [FourProfileMeasurement](../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java). [Suita de calibrare](../../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) combină matematica ratingului, controalele negative, catalogul și aserțiunile Node originale importate în Extent. Nu execută Android sau randare în browser.

## Plan diagnostic înghețat

- Douăsprezece familii existente, câte o pereche cu culorile inversate pentru fiecare profil: 96 de partide. Familiile au fost studiate; nu constituie transfer independent.
- Native joacă împotriva Stockfish 19 desktop la UCI_Elo 1500; Lite, la 2600. Ambele ancore cer 6.000 de noduri, un fir și hash 16 MiB. Configurațiile diferite nu reprezintă Elo uman/FIDE sau ΔElo direct al unui candidat.
- La 220 de semimutări, jocurile active rămân neterminate. Se păstrează deciziile, UCI, checkpointurile și PGN înainte de estimare. Continuarea tehnică păstrează prefixul și setările exacte și declară noua sesiune a ancorei.
- Estimarea punctuală folosește doar jocurile terminate. Se raportează intervalul bootstrap pe familii și sensibilitatea neterminatelor considerate toate pierderi/toate victorii. Saturarea poate produce valori infinite; nu inventăm un rating finit.
- Fiecare problemă este încercată fără a furniza ID-ul, cheia sau obiectivul adversarului. Decizia se verifică abia după înregistrare. Prima cheie și traseul complet se măsoară separat; prima etapă neacceptată oprește încercarea.
- Rezolvarea traseului autorului nu dovedește toate apărările libere. O alternativă puternică poate fi neacceptată de catalog; clasificarea ca eroare cere arbitraj independent.

Colecția Lite inițială MultiPV 3 a expus o eroare de rutare și este exclusă din ratingul Web. A doua, MultiPV 1, păstrează 20 de jocuri terminate și patru continuări tehnice cu prefix exact: două terminate, două indisponibile. Prefixele și erorile originale rămân intacte. [Corecția deciziei și calibrarea separată](lite-opponent.md) nu rescriu acea rulare. Algoritmii adversarului Native nu au fost modificați.

## Reluare și dovezi

Configurează `SAH_STUDY_ROOT` cu directorul extern al studiilor. Urmați [contractul admiterii în arhivă](../../../docs/testing/engine/puzzles/learning-archive.md) pentru a localiza colecția cu sursă verificată prin README-ul său extern. Colecția păstrează ratings.json, registrele și PGN-urile, încercările tuturor problemelor și Extent. Ghidul deține metoda; rezultatele și obiectivele deschise rămân în colecție și feedback.

Rulați suita după colectare:

<details>
<summary><strong>Rulează calibrarea celor patru profiluri</strong></summary>

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
```

</details>

Pregătiți buildul extern și classpathul documentat. league, puzzles și summarize primesc directorul extern, executabilul ancorei fixate și încărcătorul Lite. Clasele de joc rămân înghețate. league-resume este exclusiv o continuare tehnică documentată; nu suprascrie rezultate.

Importul respinge octeți modificați, rulări străine și faze străine cu hash recalculat. Rejoacă mutările și rezultatele, apoi recalculează problemele și ratingul. PASS validează observațiile, nu rezolvarea tuturor problemelor, creșterea Elo sau randarea.

Recalibrarea istorică 0.18.0 rămâne în `SAH_STUDY_ROOT/.studii/capture-profile/measurement`; folosește ancorele originale 1500/6k Native și 3190/4M Lite și nu se combină cu măsurarea 0.18.1.

### Rularea sursei curente 0.18.1

Cohorta 0.18.1 este un reper fixat prin commitul sursă de mai jos. Rejocarea recepțiilor originale reproduce valorile observate. Când se schimbă sursele de joc, înghețați un lot nou înainte de a folosi aceste valori ca performanță curentă.

<details>
<summary><strong>Lotul fixat și verificările ulterioare</strong></summary>

Recalibrarea din 2026-12-01 folosește commitul publicat `17c402eed06f59a5c120376dbbd4b02c20092790`. Recepțiile brute, registrele puzzle, identitățile și rapoartele sunt în `SAH_STUDY_ROOT/.studii/four-profile-source-run-20261201/README.md`. Lotul are 96 de partide: 12 familii de deschideri deja consultate, cu culori inversate pentru toate cele patru profiluri. Native joacă împotriva Stockfish 19 la UCI_Elo nominal 1500/6.000 noduri; Lite folosește WASM fixat la 200.000 noduri solicitate contra aceluiași executabil la 2600/6.000 noduri. Sunt ancore relative distincte, nu o scară Elo umană comună.

| Profil | V/R/Î finalizate | Neterminate | Punct relativ la ancoră | Interval 95% pe familii |
|---|---:|---:|---:|---:|
| Basic | 1 / 0 / 22 | 1 | 963 | −∞…1.268 |
| Advanced | 8 / 0 / 14 | 2 | 1.403 | 1.220…1.589 |
| Hard | 9 / 1 / 7 | 7 | 1.541 | 1.268…1.780 |
| Stockfish Lite | 24 / 0 / 0 | 0 | saturat | fără estimare finită |

Cele 24/24 victorii Lite arată că ancora este prea slabă pentru o estimare finită. Nu raportați infinitul ca rating și nu îl comparați direct cu Hard Native. Punctul Hard este apropiat de vechiul 1.553; intervalul larg și 7/24 neterminate nu demonstrează creștere. Toate estimările sunt diagnostice.

Același commit a încercat catalogul complet de 1.238 de probleme pe profil. Acceptarea primei mutări și încheierea traseului canonic sunt măsuri distincte:

| Profil | Prima mutare acceptată | Traseu complet |
|---|---:|---:|
| Basic | 853 / 1.238 | 772 / 1.238 |
| Advanced | 1.114 / 1.238 | 1.066 / 1.238 |
| Hard | 1.214 / 1.238 | 1.187 / 1.238 |
| Stockfish Lite | 1.236 / 1.238 | 1.221 / 1.238 |

Jucătorul obișnuit decide înainte să citească soluția, apoi urmează doar apărarea canonică și se oprește la prima etapă ratată. Nu este dovadă contra tuturor apărărilor legale. Hard ratează 24 de chei (5 tactică, 19 antrenament); Lite găsește cheia în 23/24. Lotul fixat servește lecțiilor transferabile, nu mapării ID–mutare.

Cele 17 divergențe Lite au fost redate cu Stockfish 19, FEN și prefix exacte, adâncime 14, MultiPV 4, un fir și Hash 128 MiB. Mutarea redactată este în primele trei în 16/17 cazuri. La adâncime 18, `tactic-056` este prima (+524 cp, WDL 1000/0/0), iar apărarea `training-007` câștigă (+269 cp, WDL 1000/0/0), deși alta este mai bună (+423 cp). Nicio problemă nu a fost dovedită imposibilă sau eliminată. Cifra veche 1.221/1.238 rămâne scorul traseului canonic. Componenta admite acum alternativa numai când câștigul material net imediat atinge ținta pozitivă redactată și rezistă fiecărei replici legale; altfel păstrează etapele intermediare. Dovezile sunt în `SAH_STUDY_ROOT/.studii/puzzle-oracle-feedback-20261201/README.md`; numere noi cer o rulare nouă.

[`FourProfileCalibrationSuite`](../../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) a trecut 69 verificări, fără eșecuri/erori, cu 2 probe native opționale omise. A redat cele 96 de istorii și recalculat puzzle-urile/ratingurile. Matricea separată `SAH_STUDY_ROOT/.studii/four-profile-source-run-20261201/reports/current-main-regressions.html` consemnează șapte aserțiuni deschise în Indiana regelui, Scoțiană, Ruy Lopez și navigarea analizei; 18 aserțiuni de documentație au trecut. Insetul titlului este reparat prin politica comună și `NavigationGovernanceTest`, dar matricea completă nu a fost rerulată. Maven implicit rulează componente/guvernanță; benchmarkurile externe sunt activate explicit în `ChessBenchmarkSuite`. Cele 23 de verificări finale sunt în `reports/final-documentation-governance.html` din aceeași colecție. Suita JVM amplă a fost oprită la poarta UI și nu constituie PASS complet.

O probă cu toate rezultatele câștigate sau pierdute nu are estimare maxim-verosimilă finită; păstrați ieșirea matematică brută, dar marcați ratingul indisponibil. Loturile viitoare cer pilot separat, ancoră și criteriu de neterminare fixate înainte de rezultate.

</details>

## Recalibrarea separată a ancorei

[AnchorCalibration](../../../atf-tests/src/test/java/ro/atf/chess/calibration/anchor/AnchorCalibration.java) colectează Basic și Lite fără a modifica jucătorii. [Politica YAML](../../../atf-tests/src/test/resources/anchor-refresh.yaml), exclusiv pentru teste, numără fiecare încercare pilot, fallback și finală în același plafon de 100 partide. Cele două ramuri pilot sunt excluse structural din lotul final. Selecția vede numai rezultatele pilotului: minimum 75% partide încheiate și scor între 20% și 80% pe cele încheiate. Remizele sunt informație utilă în pilot; un pilot cu remize nu implică incertitudine zero în lotul final mai mare. Rezerva declarată se încearcă o singură dată; un pilot neeligibil nu poate furniza implicit ancora finală.

Lotul final are douăsprezece perechi Basic și douăzeci și șase Lite cu culorile inversate, selectate determinist din catalogul de deschideri. Etichetele înrudite sunt grupate după primele două semimutări efective; nu reprezintă familii independente. Plafonul de 400 semimutări se fixează înaintea colectării și nu devine remiză. Bugetul cerut mai mic al ancorei schimbă condițiile măsurării, nu forța jucătorului sau un Elo uman certificat. Păstrați și nodurile UCI raportate: motorul poate depăși cererea la încheierea unei iterații. Datele finale nu participă la selecția ancorei și nu se combină cu pilotul ori loturile vechi în alte condiții.

Rulați [AnchorCalibrationSuite](../../../atf-tests/src/test/java/ro/atf/chess/suites/AnchorCalibrationSuite.java) cu `-Dchess.anchorRefresh=<director-extern-partide>` și o cale externă `chess.extent`. Suita reia întregul istoric original, leagă ancora și deschiderea de plan, respinge fazele străine, octeții modificați și contoarele inventate, apoi recalculează selecția, ratingul și cenzurarea. Extent include rezultatele, PGN-urile finale complete și intrările calculului. Registrele UCI/native pentru fiecare mutare rămân separat pentru replay automat, fiind prea mari pentru un raport uman concis. PASS de integritate este distinct de dovada statistică finită și suficient încheiată. Rezultatele noi se află în `SAH_STUDY_ROOT/.studii/anchor-refresh`, lângă protocol și identitățile sursei/claselor.

Colectorul verifică octeții JS/WASM și licențele față de manifestul produsului înaintea unei rulări noi; eticheta furnizorului nu este suficientă. Negativele de componentă substituie separat loaderul și WASM. Pregătiți classpath-ul și dependențele verificate conform pașilor anteriori, apoi folosiți un director extern nou:

<details>
<summary><strong>Actualizează reperul independent</strong></summary>

```powershell
java -cp $classpath ro.atf.chess.calibration.anchor.AnchorCalibration $evidence $anchor $lite
mvn -o -B -ntp -pl atf-tests test '-Dtest=AnchorCalibrationSuite' `
  "-Dchess.anchorRefresh=$evidence" "-Dchess.extent=$report" `
  "-DargLine=-Djava.io.tmpdir=$scratch"
```

</details>

Păstrați `$scratch` sub `SAH_STUDY_ROOT`. Sunt PGN-uri de calibrare, nu partide admise automat la învățare: indiciul maxim după fiecare semimutare și Game Review complet au propriul contract de admitere. [Interpretarea ratingului Stockfish](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish) explică de ce eticheta ancorei nu certifică Elo uman la bugete arbitrare.

Al patrulea argument opțional importă un pilot sigilat fără să-l rejoace. Cere amendament explicit înaintea **oricărei** partide finale, identitatea originală a sursei/rulării, manifestul complet al amprentelor și toate recepțiile încercate. Diagnosticele plafonate sau întrerupte operațional rămân numărate în plafonul de 100. Setările sunt alese numai din pilotul inițial, fără rezultatele rezervelor nefolosite. Încercările importate și partidele finale noi păstrează ID-uri distincte și contabilizare recalculată. Auditul final respinge în continuare bootstrapul de lățime zero și oprirea finală anticipată; acceptarea remizelor în pilot nu relaxează aceste reguli.

În timpul unei măsurări înghețate, refolosiți dependențele deja verificate prin build doar pe modul. Bootstrapul rădăcinii reinstalează JAR-urile private ATF; pe Windows se poate ciocni de cititoarele altui JVM de măsurare. Nu opriți măsurări străine și nu ocoliți dependențe lipsă. Pregătirea inițială trebuie încheiată înainte sau făcută într-un depozit izolat populat; îmbunătățirea cititorilor de build rămâne deschisă la infrastructură.

### Lotul separat măsurat

Cu motorul de joc 0.18.0 neschimbat, reevaluarea păstrează 20 de încercări pilot/diagnostic originale și 76 de partide finale: **96 de încercări în total**, inclusiv un diagnostic nefolosit oprit explicit. Corectarea regulii care acceptă remizele pilotului a fost înregistrată înaintea oricărei partide finale; toate recepțiile originale rămân sigilate. Basic joacă împotriva Stockfish 19 la nominal 1320/1.024 noduri cerute și încheie cu 3 victorii, 1 remiză, 20 înfrângeri: punct relativ **1.013**, interval 95% pe familii **723–1.218**. Lite joacă împotriva nominalului 3190/250.000 noduri cerute și încheie cu 20 victorii, 24 remize, 5 înfrângeri, 3 neterminate: punct **3.300**, interval **3.221–3.411**, sensibilitate la neterminate **3.272–3.315**.

Cenzurarea Lite scade de la 13/24 la 3/52; lățimea intervalului descriptiv scade de la 818 la 190 puncte. Sunt condiții diferite de ancoră/plafon, nu un câștig măsurat al motorului sau aceeași scară umană; reperele aplicației rămân neschimbate. Ambele intervale finale sunt finite și trec regula declarată pentru fracția încheiată. Colecția din `SAH_STUDY_ROOT/.studii/anchor-refresh` deține PGN-urile complete, 16.335 semimutări jucate, 15.663 decizii originale, replay-ul independent chess.js, ATF Extent și identitățile publicării. Astfel se închide problema de măsurare prin saturație/cenzurare, fără a închide prioritățile de calitate ale jocului Native.

## Contractul rezultatului adversarului

O iterație întreruptă poate restaura o rădăcină anterioară sau termina doar cu o limită. Jocul folosește bestmove legal real, legat de istoric și furnizor, ca ENGINE_BESTMOVE fără scor. Nu împrumută scorul altei rădăcini sau adâncimea. Indiciile și Game Review cer în continuare observații exacte. Cazurile Catalană/Petroff și runtime-ul Web compilat reproduc opririle. [Contract și reluare](lite-opponent.md)
