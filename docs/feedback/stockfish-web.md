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
- Adversarul selectabil și reluabil și corecția deciziei cu limită sunt livrate pe Web și Android 0.18.0. Pages păstrează commitul static `0c501218ebfa5e1b447c6e4c9c48e52ffef69a7a` în [rularea 46171239008](https://github.com/crististefanita/chess/actions/runs/46171239008), cu toate cele 47 fișiere servite verificate. Pe APK-ul semnat, ambele contexte originale blocate se încheie cu bestmove legal real; trec separat 37 verificări de analiză exactă și 8 de adversar. Build/lint, min API 26, semnarea și descărcările complete din README sunt calificate.

- Corecția MultiPV respinge rădăcini duplicate și păstrează ultima adâncime cu alternative distincte. Linia salvată de șase semimutări reproduce defectul și verifică agregarea fără căutări în plus; mutarea repetată nu devine recomandare distinctă.

## Lucrul rămas în ordinea priorității

Opririle Catalană/Petroff sunt reproduse din checkpointuri: 200k se termină cu bestmove legal și scor doar limită inferioară. Jocul acceptă ENGINE_BESTMOVE separat, fără scor; indiciile/review resping acel payload. Erorile păstrează context/UCI înainte de închidere. Fixture-urile și proba Web reală aparțin [suitei focalizate](../testing/lite-opponent.md). Se închide defectul adversarului, nu coaching incomplet. Livrarea Android semnată este calificată separat în 0.18.0. Setup/locuri/meniuri păstrează Stockfish Lite/STOCKFISH_LITE.

Calibrarea Lite distinctă are **13 victorii, 9 remize, 8 înfrângeri, 10 neterminate** contra Stockfish 19 desktop UCI_Elo3190/4M. Lite păstrează repertoriul și politica 200k. Performanța pe jocuri rezolvate este **3248**, cu anvelopă descriptivă cluster/cenzurare95% **3101…3411** și sensibilitate **3146…3327**. Prefixele formează trei clustere, nu cinci familii independente. Toate tentativele/piloții însumează **98 jocuri**. Este dovadă Web/WASM relativă la configurație, nu Elo uman/FIDE, Android sau câștig Native. Registrele și rating-clustered.json corectat sunt în .studii/lite-opponent sub C:\work\sah; fitul nominal original rămâne separat. [Metodă și reluare](../testing/lite-opponent.md)

| Prioritate | Lipsă | Dovadă de închidere |
|---|---|---|
| P1 | Persistența lucrului parțial Android | Salvați și revalidați observațiile liber/jucat după moartea procesului. RAM curent și review complet durabil sunt distincte. Negative pentru lucru lipsă, ramură, scriere eșuată, istoric/furnizor și agregare. |
| P1 | Completarea coaching exact | Captura erorii și separarea disponibilității sunt implementate. Reproduceți indiciile/review Advanced încă incomplete cu context original, limită și motiv; completați fără a admite decizie neevaluată ca scor. Vechiul 4/6 păstrează domeniul; jocul adversarului nu înlocuiește admiterea la învățare. [Măsurare anterioară](../testing/current-profile-calibration.md#eșecurile-colectorului-și-continuarea-tehnică) |
| P1 | Calibrarea calității Lite | Comparați contexte/sacrificii/recapturi independente cu profesor mai puternic identificat; CP/mat/WDL și incertitudine. Dimensiunea nu dovedește echivalență Full sau Elo Native. |
| P2 | Matrice lifecycle/randare | RO/EN, text mărit, rotație, replay deschis și anulare/restart pe APK semnat și Web. Componentele au domeniu propriu. |

## Dovezi și promovare

[Ediția 0.18.0](../../release/0.18.0/reports/README.md) închide livrarea adversarului Android și ambele opriri: 807 componente, 75 aserțiuni native pe APK-ul exact, Extent randat și descărcări complete public/autentificat/browser din README. Dovezile păstrate pentru 0.17.1 își mențin domeniul original. Matricea extinsă, persistența review-ului parțial și completarea analizei exacte rămân deschise.

Buildurile, UCI brut, recepțiile originale și Extent autonome stau sub `C:\work\sah`. Studiul livrării semnate este `.studii/release-0.18.0`; `.studii/lite-opponent` păstrează colecția fiabilitate/calibrare. Eșecurile Full și compilările anterioare patchului rămân intrări istorice, fără calificare Lite nouă.

Procesul cere candidat curat, pachet verificat independent, componente/guvernanță, sanity limitat, EN/RO și descărcare integrală. Pages păstrează runtime imuabil și verifică octeții serviți. [Proces](../release/README.md#calificare-și-publicare) · [Publicare Web](../../web/parity.md#publicarea-linkului)

Închideți doar acceptarea demonstrată. Lifecycle/persistența/calitatea rămân aici; comportamentul stabil aparține ghidului. Forța Native Hard păstrează măsurătorile sale distincte.
