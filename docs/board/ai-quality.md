# Evaluarea AI în Chess Lab

## Pe scurt

Fiecare rută are buget, rezultat și dovezi proprii. Legăturile duc la implementarea activă. [Sursele analizei](analysis-sources.md)

| Zonă | Punct de intrare |
|---|---|
| Joc nativ și rezervă adaptivă | [Motor și căutare](#motor-și-căutare) |
| Repertoriu și obiective demonstrate | [Deschideri și probleme](#deschideri-și-probleme) |
| Coaching nativ, Stockfish MultiPV și Analiza partidei | [Indicii și analiză](#indicii-și-analiză) |
| Audit Stockfish, Elo, Extent și LangGraph | [Dovezi și calificare](#dovezi-și-calificare) |

- **Politică activă.** Hard în prim-plan pornește cu 100.000 de noduri suplimentare și poate ajunge adaptiv la 200.000. [Configurația căutării](../../chess-core/src/main/resources/match-ai.yaml)
- **Bugetele indiciului.** Bugetul ordinar este de 200.000 de noduri. Dovada forțată activată are o rezervă separată de până la 5.000.000 de noduri și păstrează starea proprie de finalizare. [Configurația dovezii](../../chess-core/src/main/resources/coaching-proof.yaml)
- **Elo afișat.** Analiza partidei citește ancorele guvernate ale ediției. Un duel observațional înregistrează forța relativă și incertitudinea. [Ancorele Elo](../../chess-core/src/main/resources/game-review.yaml) · [Analiza partidei](game-review.md)

## Motor și căutare

Istoricul poziției determină repetiția legală și rămâne relevant la reutilizarea cache-ului. A cincea apariție încheie partida. [Martorii de repetiție](../../atf-tests/src/test/resources/repetition-regression.yaml)

### Legalitatea poziției și ocuparea tablei

`ChessPosition` păstrează ocuparea tablei într-un bitboard. Verificarea legalității proiectează schimbările de casetă, apoi verifică atacurile asupra regelui.

- Executarea unei mutări creează o poziție nouă și actualizează ocuparea din valorile finale ale casetelor.
- Primul obstacol de pe fiecare rază decide dacă atacul unei piese glisante ajunge la rege.
- Testele diferențiale acoperă ordinea, promovarea, rocada, en passant și regulile YAML. [Invariante de poziție](../testing/README.md#invariantele-legalității-poziției)

### Frontiera căutării și evaluarea schimburilor

- **Continuarea legală.** Fie `L(s)` mutările legale ale stării `s`. Pentru ținta `q`, folosiți `R(s,q) = { m ∈ L(s) | destinație(m) = q și există o piesă capturată }`.
- **Valoarea frontierei.** În șah, căutați ieșirile legale. În afara șahului, păstrați maximul dintre scorul static și scorurile negate ale copiilor eligibili. Rezultatele terminale păstrează scorurile proprii.
- **Rădăcini comparabile.** Folosiți același orizont, mod de extindere și buget. Păstrați distincte scorurile exacte și limitele și numărați numai lucrul încheiat.
- **Linia raportată.** Scorul și varianta provin din aceeași căutare. Orizontul nominal exclude vizitele suplimentare de frontieră. [Componente de frontieră](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java) · [Diagnostic Native](../testing/native-diagnostics.md)

### Buget adaptiv în prim-plan

Căutarea inițială pregătește clasamentul. Controlerul adaptiv taxează vizitele suplimentare din baza configurată de 100.000 și până la plafonul de 200.000. [Politica tipizată](../../chess-core/src/main/resources/hard-adaptive.yaml)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Deciziile Native Hard într-un singur buget
    accDescr: Fiecare vizită consumă din bugetul curent. O iterație întreruptă sau neconfirmată păstrează ultimul rezultat eligibil.
    Roots["Rădăcini legale"] -->|pornește| Iteration["Adâncime h"]
    Iteration -->|verifică| Budget{"Buget?"}
    Budget -->|continuă| Iteration
    Budget -->|întrerupe| Last["Ultimul rezultat"]
    Iteration -->|încheie| Rule{"Eligibil?"}
    Rule -->|publică| Score["Scor și linie"]
    Rule -->|păstrează| Last
```

<details>
<summary><strong>Legendă — vizite, încheiere și publicare</strong></summary>

- Controlerul poate acorda rezerva configurată cât timp stiva căutării este activă.
- O comparație încheiată furnizează un scor exact sau o limită tipizată în fereastra ei.
- La ultimul orizont, un lider schimbat cere una dintre confirmările explicite înainte de publicare.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [match-ai.yaml](../../chess-core/src/main/resources/match-ai.yaml)
- [AiDocumentationBudgetTest.java](../../atf-tests/src/test/java/ro/atf/chess/AiDocumentationBudgetTest.java)

</details>

| Decizie | Regulă |
|---|---|
| Continuarea la limita de bază | Acordați rezerva dacă orizontul minim e incomplet, regele e expus, cache-ul e rece după suficiente observații sau există o probă de schimb în curs. |
| Păstrarea lucrului | Refolosiți stiva recursivă, ordinea rădăcinilor și transpozițiile deciziei. Taxați lucrul rezervat din același buget. |
| Acceptarea unui lider final schimbat | Cereți dovada aplicabilă de [promovare](#confirmarea-promovării-prin-schimb-închis), [replică a damei](#verificarea-replicii-damei-după-captura-de-la-rădăcină) sau [pion exterior](pawn-race.md). |

[Componentele bugetului adaptiv și ale întreruperii](../../atf-tests/src/test/java/ro/atf/chess/HardAdaptivePolicyTest.java)

### Recaptura la frontiera Hard

Garda de la rădăcină este eligibilă când un pion și o damă pot captura legal **același pion advers** de pe linia a șasea relativă. Dacă `P(s)` și `Q(s)` sunt casetele țintă ale acelor capturi legale, condiția este `P(s) ∩ Q(s) ≠ ∅`.

- Verificați recaptura cu turnul ori dama după capturarea pionului de pe penultima linie, sau recaptura cu un pion după schimbul a două piese ușoare.
- Taxați replica din bugetul comun. Păstrați varianta nominală H5 și memorați separat valorile exacte ale recapturii după caseta țintă.
- Comparați pozițiile la același orizont și apoi rădăcinile publicate de căutarea normală. [Martori executabili](../../atf-tests/src/test/java/ro/atf/chess/NativeDutchFrontierTest.java) · [Căutarea Stockfish 19](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp)

### Cache exact pentru Hard

Memorați o linie exactă folosind poziția, adâncimea rămasă, distanța de la rădăcină, obiectivul și modul de extensie. Păstrați pătratul țintă când recaptura are țintă fixată. O citire din cache consumă în continuare o vizită. [Componente de recaptură și întrerupere](../../atf-tests/src/test/java/ro/atf/chess/NativeHardQueenFileTest.java)

| Intrare | Utilizare validă |
|---|---|
| Limită inferioară | Tăiere la beta sau peste beta. |
| Limită superioară | Tăiere la alfa sau sub alfa. |
| Exactă | Refolosește scorul ferestrei complete și linia legală. |
| Întreruptă | Lasă ramura și iterația neîncheiate. |

[Componentele frontierei](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java)

### Calibrarea Basic cu adâncime selectivă

Basic caută două semimutări în poziții obișnuite. Contra unui rege singur, folosiți încă o semimutare pentru conversia elementară cu turn sau damă. Păstrați controalele de mat și pozițiile obișnuite din familii noi la recalibrare. [Configurația căutării](../../chess-core/src/main/resources/match-ai.yaml) · [Protocolul de calibrare](#rezultatele-ancorei-externe)

### Recaptura Hard la orizont

Auditul frontierei păstrează separat orizontul ordinar și bugetul recapturii legale. Păstrați scorurile acceptate pe capitole și verificați familii noi înaintea calificării. [Diagnostice Native](../testing/native-diagnostics.md) · [Pragurile problemelor](../testing/engine/puzzles/hard-puzzle-study.md)

### Captura imediată de pion în căutarea Hard

Un orizont par poate păstra captura imediată dacă următorul orizont impar complet amână captura aceluiași pion. Pionul rămâne pe aceeași casetă, iar linia capturii imediate păstrează cel puțin echilibrul material. Matul demonstrat are prioritate. [Configurația orizontului](../../chess-core/src/main/resources/match-ai.yaml)

### Verificarea schimburilor după o captură de pion

Pentru rădăcini concurente, verificați schimbul de pion prin comparații încheiate la același orizont. Admiteți captura când câștigă comparația și demonstrează avantajul material în rezerva configurată. [Configurația orizontului](../../chess-core/src/main/resources/match-ai.yaml)

### Readmiterea calificată a rădăcinilor pentru mat

1. Încheiați orizontul configurat pentru turnuri.
2. Dacă nu există mat câștigător, căutați cu prag de mat o rădăcină omisă.
3. Acceptați-o doar după confirmarea cu fereastră completă la același orizont, buget și context de repetiție. Altfel păstrați rezultatul încheiat.

Raportați orizontul care a demonstrat matul. [Martori de buget și repetiție](../../atf-tests/src/test/java/ro/atf/chess/RookRootReentryTest.java)

#### Reperul calificării maturilor cu turnuri

Verificați prima alegere și fiecare apărare legală fără să transmiteți cheia problemei motorului nativ. Evaluați separat etapele de material nerezolvate și legați prima pierdere WDL confirmată independent de prefixul legal. [Benchmarkul exhaustiv de mat](../testing/engine/puzzles/hard-puzzle-study.md)

### Confirmarea promovării prin schimb închis

Când iterația mai adâncă schimbă liderul, verificați schimbul de promovare pe baza rezultatelor încheiate. Comparați ambele rădăcini la aceeași adâncime și confirmați replica adversă în bugetul inițial. Păstrați liderul anterior dacă dovada rămâne incompletă. [Verificarea promovării](../../atf-tests/src/test/java/ro/atf/chess/PromotionExchangePolicyTest.java)

### Conversia limitată a finalurilor de pioni

Derivați planurile de promovare din poziție și din replicile legale. Căutați în bugetul curent și raportați distinct dovada, remiza și întreruperea. [Algoritmul curselor de pioni](pawn-race.md) · [Proba de componentă](../../atf-tests/src/test/java/ro/atf/chess/PawnPushProofTest.java)

### Verificarea mutărilor secundare native

Hard nativ testează mutarea secundară cu fereastră nulă pentru a afla dacă îmbunătățește alfa. Dacă rezultatul rămâne în fereastra părinte, căutarea îl verifică la lățime completă înainte de a-l folosi ca valoare exactă. [Componente minimax independente](../../atf-tests/src/test/java/ro/atf/chess/HardPrincipalVariationTest.java)

| Rezultat | Tratament |
|---|---|
| În interiorul ferestrei complete | Păstrați scorul exact și continuarea lui. |
| În afara ferestrei | Păstrați limita și sensul ei. |
| Lucru întrerupt | Reveniți la ultimul rezultat eligibil. |

[Martori portabili](../../atf-tests/src/test/resources/hard-continuation-witnesses.yaml) · [Verificările frontierei](../../atf-tests/src/test/java/ro/atf/chess/TacticalFrontierCheckTest.java)

### Închiderea recapturii de pion la orizontul complet

O captură de piesă fără mat, la orizont impar, poate lăsa o recaptură legală imediată de pion nerezolvată. Confirmați captura și rădăcina concurentă în același mod înainte de a accepta un lider nou.

- Refolosiți ordonarea separat de scor. Identitatea cache-ului păstrează orizontul, modul și exactitatea.
- Taxați confirmarea din același buget. Păstrați rezultatul eligibil dacă dovada se întrerupe.
- Legați varianta evaluată și starea de mat sau remiză de comparația lor.

[Componente de recaptură](../../atf-tests/src/test/java/ro/atf/chess/FrenchRecaptureTest.java) · [Componente de cache](../../atf-tests/src/test/java/ro/atf/chess/FrontierCacheTest.java) · [Fazele portabile ale oracolului](../../atf-tests/src/test/resources/french-recapture-witnesses.yaml)

### Verificarea replicii damei după captura de la rădăcină

O captură la rădăcină poate lăsa dama expusă la sfârșitul orizontului impar. Reverificați candidatul eligibil la orizontul par configurat, cu același buget și regula de stabilitate aplicabilă.

- [Configurația](../../chess-core/src/main/resources/queen-reply-verification.yaml) stabilește activarea, faza minimă și fereastra de aspirație.
- Păstrați în dovadă replicile legale, fereastra comună și recepțiile originale ale oracolului.
- [Componenta](../../atf-tests/src/test/java/ro/atf/chess/HardQueenReplyTest.java) acoperă configurația, egalitățile exacte și recepțiile străine. [Măsurarea curentă](../testing/engine/hard-status.md#verificarea-limitată-a-replicii-damei)

## Deschideri și probleme

### Dezvoltarea Nimzo verificată

Folosiți repertoriul verificat pentru pozițiile exacte cu recomandare calificată. Păstrați legalitatea, culoarea la mutare și drepturile de rocadă în identitatea poziției. Auditați separat decizia adversarului și îndrumarea. [Componente Nimzo și domeniu](../../atf-tests/src/test/java/ro/atf/chess/NimzoRepertoireTest.java)

### Controlul deschiderilor

Rejucați secvențele UCI predate și verificați poziția rezultată și culoarea la mutare. Benchmarkul păstrează alegerea Hard, recomandarea indiciului și scorurile Stockfish. [Poziții și praguri](../../atf-tests/src/test/resources/opening-ai-benchmark.yaml)

### Costul mutărilor legale și repertoriul Hard

Verificați generarea legală prin teste diferențiale și păstrați mutarea, adâncimea și nodurile când comparați timpii. Repertoriul folosește poziții legale exacte și contextul recent. [Invariante de poziție](../testing/README.md#invariantele-legalității-poziției) · [Repertoriul YAML](../../chess-core/src/main/resources/ai-repertoire.yaml)

### Rezolvarea quest-urilor cu obiectiv declarat

`HardQuestSolver` verifică un obiectiv declarat de mat contra fiecărei apărări legale, la una, trei sau cinci semimutări. Obiectivele materiale cer o mutare-cheie unică și un câștig demonstrat în căutarea configurată. [Benchmarkul problemelor](../testing/engine/puzzles/hard-puzzle-study.md)

Epuizarea bugetului are rezultat propriu. Nodurile solverului și nodurile suplimentare ale adversarului se contabilizează separat.

## Indicii și analiză

Jocul Web și Tabla de analiză folosesc același rezultat Stockfish MultiPV 3, legat de sursă. Păstrați până la trei variante legale, cu alternative la cel mult 60 cp și 50 de puncte de scor așteptat, sau cu aceeași distanță până la mat. Schimbarea filei reutilizează rezultatul înregistrat. [Proiecția](../../chess-core/src/main/java/ro/atf/chess/MatchHint.java) · [Contractul furnizorului](../../atf-tests/src/test/java/ro/atf/chess/ExternalEngineAnalysisTest.java)

### Verificarea schimburilor din indiciu

Bugetul obișnuit al indiciului acoperă împreună căutarea inițială, schimburile tactice și comparația rădăcinilor. Citiți limitele din [politica partidei](../../chess-core/src/main/resources/match-ai.yaml). [Contractul îndrumării dinamice](#frontiera-dinamică-de-coaching) definește dovada taxată separat.

Poziția inițială comună și varianta evaluată identifică indiciul. Previzualizarea le păstrează pe ambele. Estimarea statică la rejucare este independentă de clasament. [Contractele indiciului](../../atf-tests/src/test/java/ro/atf/chess/MatchHintTest.java) · [Rejucare fără mutații](../../atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java)

### Comparația selectivă a indiciului și auditul mutărilor

Păstrați liderul inițial și cel puțin o alternativă observată la alt orizont încheiat. Comparați-i la același orizont cu intrări compatibile în cache. O valoare din interiorul ferestrei inițiale poate fi exactă chiar dacă ramurile eliminate au întors limite.

La o inversare a liderului la adâncimea `h`, folosiți cel mai recent orizont par anterior eligibil.

- **`h` par.** Folosiți `h − 2`.
- **`h` impar.** Folosiți `h − 1`.
- **Confirmare neîncheiată în același mod.** Publicați rezultatul inițial la adâncimea efectivă.

Evaluați o rădăcină cu faze libere și forțate proaspete, cu aceeași poziție, perspectivă, adâncime și opțiuni. Evaluați separat prima replică și capătul variantei. [Protocol de audit](../testing/engine/hint-audit.md) · [Contractele componentei](../../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java)

### Corecția creditului italian și calibrarea Hard nativ

Creditul dintr-un orizont anterior poate nominaliza o mutare. Retrogradați o cedare de material când scorul brut încheiat iese din fereastra admisă. Păstrați schimburile echilibrate și alternativele pentru care limitele lasă verdictul deschis. [Verificarea creditului și a sacrificiilor corecte](../../atf-tests/src/test/java/ro/atf/chess/HintCreditRegressionTest.java)

Calibrați adversarul prin ruta lui efectivă de joc, în ambele culori și cu configurația fixată. Păstrați partidele neterminate distincte de remize. [Protocolul ligii](../testing/hard-ab-elo.md)

### Analiza partidei

Analiza partidei deține clasificarea, acuratețea și Elo-ul afișat. Indexul ECO rezolvă transpozițiile către ultima poziție cu nume și marchează mutarea de repertoriu cât timp prefixul înregistrat se potrivește. [Contractul analizei](game-review.md) · [Importul deschiderilor](../../scripts/import-review-openings.cjs)

#### Indiciul pe deschiderile ligii

Rulați aceleași poziții de start prin ruta indiciului și păstrați variantele legale, nodurile taxate și scorurile oracolului. [Pozițiile ligii](../../atf-tests/src/test/resources/ai-league.yaml)

#### Calibrarea Hard și a barei

Măsurați separat pierderea în scor așteptat pentru mutare și eroarea absolută în centipioni pentru bară. Raportați bara din perspectiva albului și păstrați recepția poziției. [Lotul de calibrare](../../atf-tests/src/test/resources/opening-calibration.yaml)

### Studiul pereche nativ/indiciu și respingerea recapturii

Înregistrați decizia de joc, indiciile oferite și estimarea afișată la aceeași poziție. Evaluați fiecare prin contractul propriu și păstrați recepția originală a oracolului. O recaptură corectată local cere o decizie completă a candidatului și transfer independent înainte de promovare. [Procedura de comparație](../testing/engine/hard-hint-study.md)

### Eligibilitatea extensiei

| Condiție | Dovadă cerută |
|---|---|
| Rădăcini concurente de captură | Toate rădăcinile alese sunt capturi. Una ia un pion, iar o rădăcină care ia altă piesă permite o captură legală cu pionul și șah. |
| Varianta candidată se termină într-un schimb deschis | La orizontul inițial sau mai adânc, captura finală permite o recaptură legală conform predicatului configurat. Recalculați întreaga comparație la activare. |

Bugetul extensiei și valoarea zero vin din [politica partidei](../../chess-core/src/main/resources/match-ai.yaml). Fiecare rută aplică propriul predicat de legalitate înainte de evaluare. [Capturi concurente](../../atf-tests/src/test/java/ro/atf/chess/HintRecaptureRegressionTest.java) · [Închiderea schimbului evaluat](../../atf-tests/src/test/java/ro/atf/chess/HintQueenPieceRecaptureTest.java)

### Continuitatea variantei evaluate

După o comparație selectivă, publicați liderul cu varianta și adâncimea acelei comparații. Prefixul comun este insuficient pentru a substitui o variantă dintr-un mod anterior. Identitatea poziției, adâncimea efectivă, scorul și costul complet rămân atașate rezultatului în bec, tabla manuală, alegerea destinației și previzualizare.

Verificați continuările legale și modul exact al cache-ului înainte de schimbarea recomandării. Analiza partidei și jocul efectiv au rute de evaluare proprii. [Componente de continuitate](../../atf-tests/src/test/java/ro/atf/chess/HintQueenRecaptureTest.java) · [Dovezi și domeniu](../testing/engine/hard-hint-study.md)

### Preferința la egalitate exactă de scor

Aplicați preferința la egalitatea exactă a două valori de poziție, fără mat. Verificați trei condiții pentru apărătorul adăugat.

- Mutarea liniștită apără o piesă ușoară deja legată.
- Apărarea este legală, iar noul apărător nu poate fi capturat imediat.
- Dacă în spatele razei se află o damă, luați în calcul și legarea atacatorului.

Publicați mutarea preferată și păstrați cealaltă rădăcină în rezultatul diagnostic. [Predicat](../../chess-core/src/main/java/ro/atf/chess/HintPinSupport.java) · [Contraexemple executabile](../../atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java)

### Acoperirea și clasarea rădăcinilor

Într-o comparație defensivă cu două rădăcini, adăugați mutări eligibile și distincte în ordine.

1. Adăugați o singură dată mutarea de teorie care lipsește.
2. Adăugați cel mult o mutare liniștită legală a damei care atacă un pion neapărat și o piesă ușoară adversă. Ordonați după pionii atacați, piesele ușoare atacate și ordinea canonică.

Toate rădăcinile alese consumă același buget și sunt clasate prin căutarea evaluată. Evaluați separat rădăcina aleasă, prima replică adversă și capătul variantei. [Politica de acoperire](../../chess-core/src/main/java/ro/atf/chess/HintCandidateCoverage.java) · [Verificări de componentă](../../atf-tests/src/test/java/ro/atf/chess/HintCandidateCoverageTest.java)

### Frontiera dinamică de coaching

Îndrumarea verifică linia propusă printr-o probă taxată separat. Rezultatul public folosește o continuare legală și dovezi încheiate la orizontul declarat. [CoachingProof](../../chess-core/src/main/java/ro/atf/chess/CoachingProof.java)

| Intrare sau rezultat | Responsabil |
|---|---|
| Activare și rezervă | [Configurația probei](../../chess-core/src/main/resources/coaching-proof.yaml) |
| Continuare legală și probă incompletă | [Componentele îndrumării](../../atf-tests/src/test/java/ro/atf/chess/CoachingProofTest.java) |
| Domeniu și stabilitate | [Domeniu](../../atf-tests/src/test/java/ro/atf/chess/CoachingScopeTest.java) · [Stabilitate](../../atf-tests/src/test/java/ro/atf/chess/CoachingStabilityTest.java) |
| Evaluare independentă | [Controale ale oracolului la rece](../../atf-tests/src/test/java/ro/atf/chess/CoachingProofOracleTest.java) |

### Contrajoc liber după o linie scurtă cu șah

Când un șah liniștit eligibil conduce la o compensație materială insuficient dovedită, comparați linia cu replicile adverse libere. Păstrați candidatul și liderul anterior la același orizont și aplicați pragul de compensație.

- Păstrați ambele bilanțuri materiale, liniile comparate și motivul selecției.
- Folosiți sacrificiile confirmate și probele întrerupte ca martori.
- Păstrați recepțiile originale când citiți formate anterioare de cache.

[Componentele contrajocului](../../atf-tests/src/test/java/ro/atf/chess/FrenchCoachingTest.java)

### Oferte adverse liniștite în interiorul indiciului

Dacă o piesă oferită fără captură este luată imediat în linia propusă, verificați alternativele adverse legale în poziția respectivă. Acceptați o recomandare schimbată cu dovada completă cerută de politica îndrumării.

- Reverificați separat prima replică și continuarea.
- Păstrați ordinea de generare, istoriile originale și ofertele confirmate.
- Legați adâncimea, lucrul taxat și previzualizarea de linia evaluată.

[Componente](../../atf-tests/src/test/java/ro/atf/chess/RuyReplyTest.java) · [Comparația independentă](../../atf-tests/src/test/java/ro/atf/chess/RuyComparisonBenchmarkTest.java)

## Dovezi și calificare

### Control la fiecare schimbare

Înghețați revizia, bugetele efective, cache-ul, istoriile sursă și setările Stockfish înainte de evaluarea familiilor noi. Alegeți cea mai mică suită sau componentă care acoperă decizia schimbată.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Calificarea Native Hard
    accDescr: Dovezile din poziții preced duelul pereche. Diagrama urmărește măsurarea pentru Native Hard.
    Inputs["Intrări fixate"] -->|rejoacă| Native["Alegeri Native"]
    Native -->|compară| Oracle["H17 și H19"]
    Oracle -->|califică| Pair["Partide pereche"]
    Oracle -->|înregistrează| Proof["Dovezi"]
    Pair -->|raportează| Proof
```

<details>
<summary><strong>Legendă — dovezi pe poziții și partide pereche</strong></summary>

- Deciziile native păstrează mutarea legală, adâncimea încheiată, vizitele taxate și varianta raportată.
- Poarta pozițiilor verifică familiile noi și păstrează martorii de turn. Rezultatele calificate pot intra în partide pereche.
- Consemnează verdictul pe poziții și rezultatul pereche cu dovezile originale. Ruta pentru revizuirea ediției este separată, mai jos.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [match-ai-benchmark.yaml](../../atf-tests/src/test/resources/match-ai-benchmark.yaml)
- [hard-ab-elo.md](../testing/hard-ab-elo.md)

</details>

| Verificare | Dovezi |
|---|---|
| Poziții fixe generale | [Selectorul și datele YAML](../../atf-tests/src/test/resources/match-ai-benchmark.yaml) |
| Native la orizont comun | [Diagnostic fix/adaptiv și rădăcini forțate](../testing/native-diagnostics.md) |
| Forța de joc | [Protocolul pereche și partidele neterminate](../testing/hard-ab-elo.md#partide-pereche-și-elo) |
| Revizuirea diff-ului și a recepțiilor | [Pilotul LangGraph](../release/README.md#pilotul-langgraph) |

Rulați benchmarkul dintr-un build extern curat, cu executabilul Stockfish fixat în `$stockfish`.

<details>
<summary><strong>Rulează suita de referință</strong></summary>

```powershell
mvn @mavenRepo test '-Dtest=ChessBenchmarkSuite' "-Dchess.stockfish=$stockfish" '-Dchess.extent=target/match-ai-benchmark.html'
```

</details>

Scorul așteptat este `E = V + R/2` în miimi. Comparați rădăcinile forțate la fiecare adâncime comună încheiată. Păstrați scorul UCI și tipul de mat lângă WDL când scorul așteptat este saturat. [Stockfish UCI](https://official-stockfish.github.io/docs/stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html)

### Liga offline

| Profil | Adâncime maximă | Noduri suplimentare ordinare |
|---|---:|---:|
| Basic | 3 | 0 |
| Advanced | 4 | 10.000 |
| Hard în prim-plan | 6, cu lider stabil | 100.000 bază, până la 200.000 adaptiv |
| Indiciu | Până la 7 semimutări ordinare; dovadă forțată la activare | 200.000 ordinare; [rezervă separată de dovadă](#frontiera-dinamică-de-coaching) |

- Guvernanța cere creșterea strictă a adâncimii și bugetului între profilurile adversarilor. Indiciul are cel puțin adâncimea Hard configurată și propria alocație plafonată. În finalurile cu turn sau damă și regi, toate nivelurile, indiciul și bara folosesc aceeași evaluare a distanței dintre regi și a spațiului regelui apărat. Testele verifică transformarea avantajului în mat cu ambele culori și conservarea perspectivei albului în afișaj.

- Protocolul ligii folosește aceleași deschideri cu ambele culori și aceleași
  bugete. O partidă neterminată contribuie cu un interval, iar Elo relativ se
  raportează împreună cu incertitudinea.

#### Diagnosticul deciziei

Comparați rădăcinile legale la același orizont, buget și cache. Calculați diferența de scor așteptat prin interogări Stockfish la rece, H17/H19. Numărați comparațiile încheiate și păstrați diferența dintre o limită tipizată și un scor exact. [Procedura de diagnostic Native](../testing/native-diagnostics.md)

#### Rezultatele ancorei externe

Înghețați executabilul Stockfish, forța, nodurile cerute și plafonul de joc înainte de a porni perechi independente. Raportați rezultatele față de acea ancoră, cu intervalul de încredere și sensibilitatea la neterminate.

- **Reperul aplicației.** [Fixture-ul ancorei](../../atf-tests/src/test/resources/ai-anchor-observations.yaml) · [Modelul Elo din Analiza partidei](game-review.md)
- **Forța candidatului.** [Protocolul de calibrare pereche](../testing/hard-ab-elo.md#partide-pereche-și-elo)
- **Selectorul de dovezi.** `AiAnchorBenchmarkTest` reia perechile fixate și păstrează rezultatul lângă Extent.

#### Calibrarea versiunii live

Înghețați sursa de lucru, politica efectivă și executabilul de referință. Măsurați vizitele taxate separat de timpul de execuție. Comparați căutarea fixă cu cea adaptivă înainte de a testa o schimbare de resurse în partide pereche. [Procedura curentă a ancorei](#rezultatele-ancorei-externe)

#### Recalibrare pe cele 12 deschideri standard

Folosiți aceleași deschideri și inversați culorile în fiecare pereche. O comparație de repertoriu măsoară schimbarea pe starturi care ating o poziție afectată. [Procedura ancorei](#calibrarea-versiunii-live)

### Prima colecție de audit mutare cu mutare

Păstrați separat rădăcina jucată, prima replică adversă și capătul variantei. Înregistrați istoricul legal, rangul mutării și ambele recepții Stockfish la rece. [Procedura de audit](../testing/engine/hint-audit.md)

### Studiul frontierei native și auditul puzzle-urilor

Verificați apărările liniștite și schimburile neîncheiate la un orizont comun, cu un singur buget. Proba pe o rădăcină izolată explică linia, iar căutarea completă stabilește alegerea publicată. [Martorii executabili ai oracolului](../../atf-tests/src/test/java/ro/atf/chess/NativeFrontierWitnessTest.java)

Auditați problemele cu politica efectivă a adversarului. Înregistrați mutarea, adâncimea încheiată, vizitele taxate și varianta rezultată. Verificați separat plafoanele repertoriului și căutării adaptive. [Benchmarkul de probleme](../testing/engine/puzzles/hard-puzzle-study.md)
