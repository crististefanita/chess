# Motorul Hard experimental A

## Roluri și integrare

Nucleul `HardCandidateSearch` este un experiment explicit, separat de algoritmul public anterior. `HardMaster` adaugă istoricul partidei, cartea, politica și dovada generică de mat. [Selectorul](../../chess-core/src/main/resources/hard-runtime.yaml) rămâne `LEGACY`: nici existența codului A, nici un raport de mecanism PASS nu îl promovează în joc.

| Fișier | Responsabilitate |
|---|---|
| [Politica masterului](../../chess-core/src/main/resources/hard-master.yaml) | Reper experimental, bugete distincte pentru nucleu și certificat |
| [Politica următorului candidat](../../chess-core/src/main/resources/hard-next.yaml) | Parametri și mecanisme versionate, numai pentru comparații explicite |
| [Căutarea](../../chess-core/src/main/java/ro/atf/chess/engine/hard/HardCandidateSearch.java) | Alpha-beta iterativ, PVS opțional, quiescence și limite de rezultat |
| [Adaptorul](../../chess-core/src/main/java/ro/atf/chess/engine/hard/HardMaster.java) | Context, rezultat executabil și taxarea integrală a calculului |

Integrarea păstrează API-urile `start(setup, openingChoice)` și `openingChoice()`, checkpointul `5|`, ramificarea istoricului și repertoriul public. A reutilizează calculul ordinii capturilor din `TacticalAnalysis`. Presetul A nu înlocuiește evaluarea sau bonusurile native.

## Contractul rezultatului

Scorul este din perspectiva părții la mutare. `EXACT`, `LOWER` și `UPPER` au semantici diferite: o limită nu este un scor final exact. Întreruperea păstrează numai ultima iterație completă. Dacă nu există, analiza rămâne fără scor, iar adaptorul de joc refuză fabricarea unei mutări.

Certificatul A este izolat în `HardMateCertificate`; `ForcedMateSearch` și API-ul său nativ rămân identice cu origin/main. Dovada de mat AND/OR explorează toate apărările și nu citește soluțiile puzzle-urilor, FEN-uri memorate sau ID-uri de catalog. Numai `PROVED` înlocuiește nucleul; o probă neconcludentă își păstrează costul raportat și nu consumă din plafonul declarat separat pentru căutare.

TT numeric păstrează istoricul reversibil, contorul, distanța și orizontul. O sugestie de mutare fără scor poate fi refolosită numai după reverificarea legalității. Schimbarea evaluatorului invalidează scorurile din alt scope. Nu există memorie de învățare implicită sau transfer necondiționat între partide.

Remizele automate ale aplicației la cinci repetări/75 de mutări rămân distincte de politica experimentală de revendicare la trei/50. Extragerea numai a unei FEN poate pierde această informație.


## Frontiera tactică numită

Schema 5 declară explicit `quiet-tactics`. Schemele istorice 1–4 și constructorii anteriori păstrează `NONE`; nu primesc tacit o frontieră nouă.

| Valoare YAML | Politică | Comportamentul căutării limitate |
|---|---|---|
| `none` | `NONE` | Frontiera existentă de capturi și ieșiri din șah |
| `forcing-pins` | `FORCING_PINS` | Mode 7: două șahuri fără captură, o amenințare/întărire fără captură a legării damei și răspunsurile defensive legale corespunzătoare |

`forcing-pins` cere o identitate A nouă, v6 sau mai mare. Bugetele nucleului/certificatului rămân aceleași; toate vizitele suplimentare ale frontierei sunt taxate. Adaptorul obișnuit `HardMaster` citește politica numită. Un studiu poate suprascrie explicit modul numeric, dar aceea este dovadă diagnostică, nu calificarea candidatului configurat.

`decideObserved` întoarce acțiunea și raportul unicului său calcul real. Numai o acțiune `BOOK` fără căutare poate omite raportul. O acțiune completă trebuie să corespundă exact rădăcinii PV, orizontului, costului total, motivului opririi și certificatului. Dovezile incomplete pot fi observate fără mutare, iar adaptorul obișnuit de joc le respinge. Astfel liga nu recalculează o altă căutare doar pentru a obține PV.

## Calificarea unui mecanism de căutare

Înghețați identitatea candidatului configurat, politica de căutare și reperul pereche. Rulați adaptorul obișnuit de joc și păstrați acțiunea observată, orizontul exact încheiat, varianta principală și costul integral. Rulați diagnosticul cu suprascriere explicită într-o probă separată. Legați [intrările controalelor materiale](../../atf-tests/src/test/resources/hard-master-material-regressions.yaml) și mecanismele de poarta responsabilă.

Pentru transfer tactic, folosiți ambele culori și poziții din familii independente. Păstrați un contraexemplu apropiat în care legalitatea, replica adversă sau un singur tempo schimbă verdictul. [Procedura de diagnostic](../testing/native-diagnostics.md) descrie oracolul și dovezile. Folosiți partidele pereche pentru calificarea forței de joc.

## Confirmare reproductibilă

[Harnessul de confirmare](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationLeague.java) fixează starturi din mai multe familii de deschideri și le joacă în ambele culori. Planul înregistrează plafonul de joc și amprentează clasele compilate, resursele, runnerul, statistica și excluderile.

[Fazele studiului](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationStudyTest.java), activate explicit, sunt:

1. `freeze` fixează corpusul, identitățile și excluderile copiate înaintea primei partide a motoarelor. Fazele ulterioare resping datele de intrare schimbate.
2. `run` înregistrează o singură dată fiecare acțiune observată efectiv, inclusiv scorul `EXACT` al orizontului încheiat, PV și costul total al nucleului/certificatului. Acțiunile din carte sunt declarate separat; lipsa unui rezultat executabil rămâne explicit indisponibilă.
3. `replay` folosește snapshotul compilat înghețat pentru a reconstrui istoriile legale, PV, costurile și fiecare pereche de culori, înainte de a calcula victorii/remize/înfrângeri/neterminate, ΔElo, intervalul de 95% prin gruparea familiilor și sensibilitatea la partidele neterminate.

Cele [șapte componente de acoperire](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationCoverageTest.java) resping perechile lipsă/străine/duplicate, registrele trunchiate sau modificate, bugetele schimbate, corpusul/excluderile substituite și bytecode-ul modificat al harnessului real. Verifică și noutatea deterministă și SAN.

Publicați efectul măsurat după ce ambele faze trec fără decizii indisponibile. Raportați intervalul pe familii și sensibilitatea la partidele neterminate, în special când eșantionul conține puține familii independente.

## Compatibilitate Android a nucleului nou

Clasele A noi păstrează contractul API26 pentru colecții: indexare obișnuită în loc de `getFirst/getLast`, `Collectors.toList()` în loc de terminalul nou al streamului și `HardCollections` pentru fabrici defensive. Listele și seturile rămân imuabile; elementele null și duplicatele seturilor sunt respinse. Nu schimbăm clasele remote pentru această integrare.

[Referința Android List](https://developer.android.com/reference/java/util/List) și [Set](https://developer.android.com/reference/java/util/Set) arată că fabricile moderne sunt API30+, iar colecțiile secvențiate sunt și mai noi. Versiunea limbajului Java nu garantează disponibilitatea acestor metode pe dispozitiv.

`HardAndroidApiTest` scanează AST-ul celor nouă clase A, fără exemplele din comentarii/șiruri, și verifică semanticile helperului. Acest control focalizat nu înlocuiește lint sau sanity Android al întregii aplicații.

## Verificare și forță

Componentele nucleului compară cu minimax independent, cu și fără cache, la ferestre înguste/completă și întrerupere. Alte componente verifică păstrarea API-urilor de pe main, a metadatelor și a rutelor Basic/Advanced/Hard când selectorul este LEGACY. Toate au raport ATF/Extent și intră în suita componentelor sau a guvernanței.

Exemplu dintr-un checkout extern deja compilat, cu JDK21 și director temporar/depozit Maven configurate în rădăcina studiilor:

```powershell
mvn -pl atf-tests test '-Dtest=HardCandidateSearchTest,HardCandidatePvsTest,HardMasterRemoteCompatibilityTest,SuiteGovernanceTest#everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit' "-Dchess.extent=$studyRoot/reports/master-components-new.html"
```

Folosiți o cale Extent nouă pentru fiecare execuție. Păstrați dovada portabilă și verdictul conform [ciclului documentației](../testing/documentation-lifecycle.md).

Rezultatele obținute într-un checkout vechi nu se atribuie acestei integrări: evaluatorul și infrastructura publică pot diferi. Forța trebuie verificată pe sursa efectivă publicată, cu aceleași starturi, culori inversate, bugete explicite și intervale de încredere. Componentele de corectitudine nu sunt o măsurătoare Elo.

[Feedback și porți de promovare](../feedback/hard.md)