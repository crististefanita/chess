# Hard · priorități deschise

Selectorul public este LEGACY. A3 rămâne experimental: economia CPU inițială 15,5% nu s-a confirmat pe contexte dense, unde CPU crește 8,85%. Nu este promovat ca optimizare generală și nu are creștere Elo demonstrată. [Rezultate și limite](../testing/hard-current-variants.md) · [Pași ordonați](../testing/hard-progress.md) · [Protocol A/B și Elo](../testing/hard-ab-elo.md)

## Priorități curente

[Diagnosticul celor patru profiluri](../testing/four-profile-calibration.md) reia catalogul curent cu 1.238 exerciții: Basic **853 chei/772 trasee**, Advanced **1.114/1.066**, Hard **1.214/1.187**, Stockfish Lite **1.236/1.221**. Hard/Lite trec toate 1.000 trasee de mat. Diferența de un traseu Native urmează curarea training-060, nu o schimbare de motor. Hard are 51 exerciții incomplete; păstrați prima etapă eșuată înainte de reglaj.

Pilotul Native de 12 perechi estimează Advanced **1.452 [95% 1.220…1.637]**, Hard **1.516 [1.309…1.711]**, relativ la ancora 1500 configurată. Basic are 0/0/22 și două neterminate: fără estimare finită pe rezultate rezolvate. Lite are 22 victorii contra ancorei 2600 și două colecții incomplete; ratingul finit nu este calificat. Pilotul mic pe familii consumate nu dovedește ΔElo Native. Reperul mai mare și rezultatele originale rămân separate.

Pilotul Lite vechi este înlocuit pentru disponibilitate/rating de [corecția și calibrarea adversarului](../testing/lite-opponent.md): opririle cu limită sunt reparate; 40 de jocuri finale dau performanță relativă **3248 [3101…3411]**, ancora declarată 3190/4M. Basic/Advanced/Hard nu sunt modificați sau recalibrați. Zece neterminate și trei clustere corelate limitează interpretarea; Native nu moștenește rezultatul.

[Corecția selectivă](../testing/hard-selective-repair.md) păstrează opt chei și repară 056/091/096 în copilul extern cu veto coroborat: 1.222 chei/1.193 trasee față de reperul pre-curare 1.214/1.188. Meciul de 100 perechi are 140 victorii/18 remize/37 înfrângeri/5 neterminate: **ΔElo +204,17 [95% +136,97…+260,49]**, zero erori de rejucare, la **5,45×** lucrul mediu. Nu este avantaj la lucru egal sau rating absolut moștenit și nu este promovat. Transferul pe 24 surse are o singură confirmare activă; integrarea și generalizarea rămân. [Verdictele celor șase copii](../testing/hard-continuation-copies.md) și ceasurile corectate rămân.

Înainte de producție, faceți politica nominalizării/confirmării explicită și verificați activarea/dezactivarea, limitele și valorile implicite vechi. Păstrați comportamentul copilului înghețat; nu integrați constanta ascunsă 500k, switchul nefolosit sau configurația duplicată doar pentru un scor mai bun la probleme.

HARD-08 este închis prin [corecția training-060 atestată de sursă](../testing/training-060-curation.md): prefix autentic de șapte semimutări plus extensie separată de douăzeci, ambele promovări și +200 material închis. ID/progres/recompense și obiectivul global rămân. Studiile motorului păstrează catalogul și martorul vechi, fără recalificare retrospectivă.

Rețeaua NNUE Lite mai mică păstrează arhitectura Stockfish. Urmați [planul din surse](../testing/hard-stockfish-lessons.md): limite suficiente, reutilizare sigură de context, apoi evaluator Native antrenat separat cu surse excluse. O idee per copil. Păstrați intrările meciului; nu copiați constante inexplicabile sau confundați PV/noduri cu progres Elo.

| Prioritate | Pas deschis | Condiție de închidere |
|---|---|---|
| P1 | HARD-03 · pregătirea reparației măsurate pentru integrare | Reparațiile/catalogul/meciul trec domeniile declarate. Extrageți politica explicită cu activare/dezactivare, limite incomplete și compatibilitate implicită, păstrând jocul înghețat. Cereți familii sursă noi cu **veto real activ**, replici libere și conversie: lotul de 24 are o confirmare fără rădăcină diferită față de selectivul inițial. Păstrați martorii de turn/damă/sacrificiu și contabilizarea. Nu repetați schemele respinse. Închiderea frontierei în șah/PV rămâne deschisă. [Corecția curentă](../testing/hard-selective-repair.md) · [Frontieră](../testing/native-forcing-frontier.md) |
| P1 | HARD-04 · admitere completă la învățare | Înregistratorul Lite are observații pe ambele tururi și review complet pentru 4/6 jocuri. Trei indicii și două review-uri Advanced indisponibile rămân excluse. UCI eșuat și decizia de joc fără scor sunt implementate; analiza exactă completă și jocurile noi complete rămân. Nu redenumiți jurnale Native/PGN de rating drept învățare Lite. [Furnizor](stockfish-web.md) |
| P2 | HARD-06 · calificarea reutilizării | Cache-ul păstrează toate cheile/traseele, −8,98% noduri pe catalog și −22,13% pe 24 surse. Ocuparea dovezii este reparată în v2: 22 componente și 53 apeluri trec. Meciul corectat s-a oprit la **100 jocuri**: 49 perechi, două starturi singulare, șase neterminate; cinci recepții ulterioare sunt păstrate separat. Cele 11.139 cadre rejucate fără defecte nu înlocuiesc 100 perechi planificate: **ΔElo nemăsurat**. Nondegradarea training-090 rămâne FAIL la 86,5/109,5‰. Nu reluați rularea sau moșteniți Elo veto. Cereți cohortă nouă înghețată. Reutilizarea între mutări, CPU/Android general și promovarea sunt necalificate. |
| P2 | HARD-07 · lecții transferabile | Extrageți familii YAML din primele pierderi WDL: condiții generale, apărare optimă, contraexemplu și cazuri excluse. Măsurați cheia, linia și conversia separat. Memorarea unui FEN nu este progres al jocului. |

## Responsabilitate și limite

Stockfish **Lite** deține indiciile calculate, bara, deschiderile, tabla manuală, explicațiile calculate și Game Review pe Web/Android. Adversarul Lite distinct este motorul extern după repertoriul Hard, nu un candidat Native Hard; nu moștenește Elo Native. [Lacunele și verificările integrării](stockfish-web.md) aparțin furnizorului. APK/RAG/publicarea aparțin responsabilului livrării. Basic/Advanced/Hard rămân neschimbați.

Înghețarea sursei, reperul, bugetul YAML, cache-ul, familiile și regulile de audit aparțin [protocolului](../testing/hard-ab-elo.md), nu ToDo-urilor repetitive. Comparați algoritmul, bugetul și repertoriul separat. Păstrați adâncimile și replicile; timpul este măsură, nu justificare de slăbire.

A1/A2 și aspirația nereușită rămân studii. Experimentele forțate respinse sunt în [studiul frontierei](../testing/native-forcing-frontier.md); componentele corecte nu promovează forța de joc. training-078 și continuările protejate sunt în [contractul tehnic](../board/hard-candidates.md#corecția-măsurată-pentru-training-078). Redeschideți doar pentru regresie nouă.

Fereastra îngustă și coroborarea generală H4/H6 nu sunt promovate. Catalogul cu 1.238 chei scade 1.214→1.213 în prima probă; Stockfish H17/H19 confirmă training-012. NativeHorizonGuardTest păstrează tactica în ambele culori și perechea YAML schimb neterminat/sacrificiu corect. [Dosarul tehnic](../testing/hard-current-variants.md) cere repararea cauzei înainte de alte praguri.

Compatibilitatea metadatelor opționale a trecut regresia și controalele: [contractul arhivei](../testing/hard-audit.md#metadate-opționale-ale-deciziei-și-recepții-vechi). Este închisă; nu dovedește implementarea jurnalului Lite.

Rădăcină C:\work\sah; corecție .studii/selective-repair/, copii inițiale .studii/hard-continuations/, reper .studii/native-measurement/, frontieră .studii/native-frontier/. Copiii necalificați rămân externi. Nu redenumiți progresul exploratoriu sau curarea catalogului drept Elo măsurat.
