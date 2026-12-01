# Stockfish Lite pe Web și Android: analiză, adversar și lucrul rămas

## Contractul furnizorului

Lite deține indiciile calculate, bara și Game Review intermediar/final pe Web/Android. Basic/Advanced/Hard rămân Native; opțiunea Lite folosește repertoriul Hard, apoi mutări externe validate Java. Referințele de deschidere și soluțiile autorilor păstrează sursa originală. [Implementare și verificare](../../web/stockfish.md) · [Protocol Native](../testing/hard-ab-elo.md)

| Suprafață | Dovada cerută |
|---|---|
| Joc AI, ambele culori și toate nivelurile | O observație exactă cu istoric complet pentru bară și maximum trei recomandări apropiate. Analiza blocată/eșuată nu schimbă adversarul Native. |
| Adversar Stockfish Lite | Modul salvat folosește repertoriul Hard sau căutare Lite fără limitare de forță; Java verifică contextul complet și bestmove legal. Reluarea păstrează motorul. Eroarea nu selectează Native. Modul nu are Elo Native. |
| Tabla manuală și Deschideri | Ramura/cursorul nou respinge rezultate vechi, replay la dimensiunea sursei păstrează tabla și varianta. Referința absentă nu selectează analiză Native. |
| Review intermediar/final | Rădăcinile liberă/jucată au aceeași adâncime completă și furnizor; arhiva păstrează identitatea. Lucrul parțial/străin nu devine complet. |
| Explicații de probleme | Catalogul rămâne cunoaștere verificată prin reguli. Linia/scorul calculat cere furnizor Lite declarat; auditați separat mutarea greșită și câștigul. |

Bara folosește proiecția graduală comună în centipioni, independent de saturarea WDL. WDL brut rămâne dovadă de review; niciuna nu este Elo uman. Scara și adaptoarele au componente offline. PV mai lung nu înseamnă adâncime încheiată mai mare sau joc mai puternic. [Convenții de sursă](../board/analysis-sources.md)

## Ediția verificată

- Varietatea deschiderilor și cohortele MultiPV complete sunt livrate în ediția 0.18.0. Ambele adaptoare oferă maximum trei linii; întreruperea păstrează ultima cohortă exactă întreagă.
- Web livrează loader/WASM Lite fixate independent și jurnal cu namespace separat. Jurnalele Lite noi nu moștenesc Full; arhivele vechi păstrează sursa.
- Android Lite compilează ARM64/x86_64/ARMv7 la API 26 cu aliniere LOAD 16 KB. Patchul CLI native-only unique-pointer și rețeta reproductibilă însoțesc arhiva; buildul verifică pinii sursei/datelor/binarului.
- Componentele și Web compilat verifică PV legal, istoric/scor/adâncime, anulare/arhivă și progresul independent al adversarului. Folosiți numerele Extent actuale, nu PASS moștenit.
- Adversarul selectabil și reluabil și corecția deciziei cu limită sunt livrate pe Web și Android 0.18.0. Ediția a folosit commitul static `0c501218ebfa5e1b447c6e4c9c48e52ffef69a7a` ([intrarea Web calificată](https://github.com/crististefanita/chess/blob/0c501218ebfa5e1b447c6e4c9c48e52ffef69a7a/index.html); istoricul Actions a fost retras), cu toate cele 47 fișiere servite verificate. Pe APK-ul semnat, ambele contexte originale blocate se încheie cu bestmove legal real; trec separat 37 verificări de analiză exactă și 8 de adversar. Build/lint, min API 26, semnarea și descărcările complete din README sunt calificate.

- Corecția MultiPV respinge rădăcini duplicate și păstrează ultima adâncime cu alternative distincte. Linia salvată de șase semimutări reproduce defectul și verifică agregarea fără căutări în plus; mutarea repetată nu devine recomandare distinctă.

## Lucrul rămas în ordinea priorității

Fiabilitatea adversarului și calibrarea relativă la configurație aparțin [protocolului și măsurărilor originale](../testing/lite-opponent.md). Nu închid analiza exactă lipsă și nu reprezintă Elo Native Hard. Recuperarea durabilă Android are acum componente și sanity real în două procese; matricea livrării semnate rămâne separată. [Contract și dovezi](../testing/apk-review.md)

| Prioritate | Lipsă | Dovadă de închidere |
|---|---|---|
| P1 | Completarea coaching exact | Captura erorii și separarea disponibilității sunt implementate. Reproduceți indiciile/review Advanced încă incomplete cu context original, limită și motiv; completați fără a admite decizie neevaluată ca scor. Vechiul 4/6 păstrează domeniul; jocul adversarului nu înlocuiește admiterea la învățare. [Măsurare anterioară](../testing/current-profile-calibration.md#eșecurile-colectorului-și-continuarea-tehnică) |
| P1 | Calibrarea calității Lite | Comparați contexte/sacrificii/recapturi independente cu profesor mai puternic identificat; CP/mat/WDL și incertitudine. Dimensiunea nu dovedește echivalență Full sau Elo Native. |
| P2 | Matrice lifecycle/randare | RO/EN, text mărit, rotație, replay deschis și anulare/restart pe APK semnat și Web. Componentele au domeniu propriu. |

## Dovezi și promovare

[Ediția 0.18.0](../../release/0.18.0/reports/README.md) închide livrarea adversarului Android și ambele opriri: 807 componente, 75 aserțiuni native pe APK-ul exact, Extent randat și descărcări complete public/autentificat/browser din README. Dovezile 0.17.1 păstrează domeniul original. Corecția ulterioară de review are propriile surse, componente și recepții API 28; nu aparține retroactiv APK-ului publicat. Randarea semnată extinsă și completarea analizei exacte rămân deschise.

Buildurile, UCI brut, recepțiile originale și Extent autonome stau sub `C:\work\sah`. Studiul livrării semnate este `.studii/release-0.18.1`; `.studii/lite-opponent` păstrează colecția fiabilitate/calibrare. Eșecurile Full și compilările anterioare patchului rămân intrări istorice, fără calificare Lite nouă.

Procesul cere candidat curat, pachet verificat independent, componente/guvernanță, sanity limitat, EN/RO și descărcare integrală. Pages păstrează runtime imuabil și verifică octeții serviți. [Proces](../release/README.md#calificare-și-publicare) · [Publicare Web](../../web/parity.md#publicarea-linkului)

Închideți doar acceptarea demonstrată. Lifecycle/persistența/calitatea rămân aici; comportamentul stabil aparține ghidului. Forța Native Hard păstrează măsurătorile sale distincte.

## Livrarea corecției analizei

[0.18.1](../../release/0.18.1/reports/README.md) închide transportul sursei testate în distribuția semnată și reluarea prefixului pe pachetul exact, cu 23 de aserțiuni originale după restart real. Rapoartele compacte delimitează fluxul Stockfish curent de fixture-ul rendererului YAML. Edițiile anterioare păstrează dovezile și domeniul lor; acest patch nu reclasifică rezultatele Native și nu furnizează Elo nou.

| Prioritate | Domeniu | Lacună rămasă | Criteriu de închidere |
|---|---|---|---|
| P2 | Calificare · intrarea în reluare | Proba veche de Teorie presupunea că analiza manuală oferă linii Native; aplicația oferă Stockfish. Fixture-ul YAML verifică acum explicit compatibilitatea rendererului. | Mută fixture-ul reținut într-un scope de compatibilitate de componentă Android, iar poarta de release să ceară intrările actuale ale utilizatorului și Why, cu aceleași controale negative de proveniență. |
