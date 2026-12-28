# Evaluarea AI în Chess Lab

## Pe scurt

Fiecare rută are buget, rezultat și dovezi proprii. Legăturile duc la implementarea activă. [Sursele analizei](analysis-sources.md)

| Zonă | Punct de intrare |
|---|---|
| Joc nativ și rezervă adaptivă | [Motor și căutare](#motor-și-căutare) |
| Repertoriu și obiective demonstrate | [Deschideri și probleme](#deschideri-și-probleme) |
| Analiză Stockfish și indicii Native offline | [Indicii și analiză](#indicii-și-analiză) |
| Audit Stockfish, Elo, Extent și LangGraph | [Dovezi și calificare](#dovezi-și-calificare) |

- **Politică activă.** Hard în prim-plan pornește cu 100.000 de noduri suplimentare și poate ajunge adaptiv la 200.000. [Configurația căutării](../../chess-core/src/main/resources/hard-adaptive.yaml)
- **Bugetele indiciului.** Bugetul ordinar al studiului nativ este de 200.000 de noduri. Dovada tactică activată are rezervă separată de până la 5.000.000 și stare proprie de finalizare. [coaching-proof.yaml](../../chess-core/src/main/resources/coaching-proof.yaml)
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
- **Rădăcini comparabile.** Folosiți același orizont, mod de extindere și buget. Separă scorul exact de limită. Numără o rădăcină doar când comparația se încheie, iar bugetul taxează și vizitele întrerupte.
- **Linia raportată.** Scorul și varianta provin din aceeași căutare. Orizontul nominal exclude vizitele suplimentare de frontieră. [Componente de frontieră](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java) · [Diagnostic Native](../testing/native-diagnostics.md)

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
- [AiDocumentationBudgetTest.java](../../atf-tests/src/test/java/ro/atf/chess/governance/source/AiDocumentationBudgetTest.java)

</details>

| Decizie | Regulă |
|---|---|
| Continuarea la limita de bază | Acordați rezerva dacă orizontul minim e incomplet, regele e expus, cache-ul e rece după suficiente observații sau există o probă de schimb în curs. |
| Păstrarea lucrului | Refolosiți stiva recursivă, ordinea rădăcinilor și transpozițiile deciziei. Taxați lucrul rezervat din același buget. |
| Acceptarea unui lider final schimbat | Cereți dovada aplicabilă de [promovare](#confirmarea-promovării-prin-schimb-închis), [replică a damei](#verificarea-replicii-damei-după-captura-de-la-rădăcină) sau [pion exterior](pawn-race.md). |

[Componentele bugetului adaptiv și ale întreruperii](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/HardAdaptivePolicyTest.java)

#### Calificarea istorică a bugetului de 47.000

- **Perimetru.** Studiul compară 44.000 de noduri cu un candidat care adaugă până la 3.000 pentru dovada de mat. [Bugetul nativ curent](#buget-adaptiv-în-prim-plan) identifică separat profilul ediției.
- **Transfer.** Din 52 de poziții Lichess fixate înaintea rulării, matul în trei a trecut de la 12/14 la 14/14, iar liniile complete de la 28/52 la 30/52. Rezultatul material a rămas 16/38.
- **Turnuri.** Martorul istoric testează locul în care rezerva este taxată. [Bugetul și repetiția în era curentă](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/RookRootReentryTest.java) au propriul contract.
- **Duel.** Cele 16 perechi A/B au avut trasee identice până la rezultat sau plafon. Intervalul diferenței de latență a inclus zero. [Comparația pe perechi](../testing/hard-ab-elo.md#partide-pereche-și-elo)

#### Cinci decizii Hard în trei partide istorice

| Poziție | Hard · H, noduri | Stockfish H17/H19 |
| --- | --- | --- |
| Lasker–Bauer, adăpost | `13...a6` · H4 · 44.000 | `13...g6` +6/+10 cp. `13...a6` −219/−236 cp. |
| Lasker–Bauer, după `14...Nxh5` | `Qxh5+` · H4 · 44.000 | `15.Bxh7+` +676/+667 cp. `Qxh5+` 0/+9 cp. |
| Rotlewi–Rubinstein, deflecție | `Qxh2+` · H4 · 47.000 | `...Rxc3` +740/+795 cp. `...Qe7` câștigă și ea cu +450/+445 cp. |
| Rotlewi–Rubinstein, după `...Rxc3 gxh4` | `...Re3` · H4 · 47.000 | `...Rd2` +1319 cp și mat în 10. `...Re3` +14/0 cp. |
| Byrne–Fischer, atacul asupra damei | `Nd1` · H5 · 29.752 | `...Be6` +291/+285 cp. Mutarea Hard −434/−460 cp. |

- **Domeniu.** Verdictul H17/H19 este comparația Stockfish observată pentru fiecare poziție. Matricea următoare măsoară separat rădăcinile Hard la cache fix.

- [Lasker–Bauer, Amsterdam 1889](https://classicchess.com/games/lasker-emanuel-vs-bauer-johann-hermann-1889-1/) arată atât condiția de adăpost a regelui (`13...g6` față de `13...a6`), cât și continuarea sacrificiului de nebun.
- [Rotlewi–Rubinstein, Łódź 1907](https://classicchess.com/annotated/edward-lasker-chess-strategy-1921/rotlewi-georg-vs-rubinstein-akiba-1907/) leagă deflecția `...Rxc3` de pătratul e4 și de precizia `...Rd2` după acceptarea sacrificiului.
- [Byrne–Fischer, 1956](https://www.chesshistory.com/winter/extra/byrnefischer.html) arată când `...Be6` poate lăsa atacul asupra damei pentru a câștiga tempo cu șah.

#### Matricea Hard cu bugete extinse · 21 noiembrie 2026

- **Studiu istoric.** Cinci poziții, cache fix de 22.000 de intrări și patru trepte suplimentare, 44.000, 88.000, 200.000 și 300.000. [Politica nativă a ediției](#buget-adaptiv-în-prim-plan) identifică separat profilul activ.

| Orizont măsurat | Rezultat |
| --- | --- |
| H7 exploratoriu | Niciuna dintre cele cinci poziții nu termină toate rădăcinile la 300.000. În Rotlewi, 200.000 termină H6 și găsește `Rd2`, mat în 11 confirmat la H17/H19. |
| H5 în calea de joc din studiu | La 200.000 și 300.000 se termină toate rădăcinile H5. Mutările și costurile coincid între cele două trepte. |

**Cum verificăm acoperirea orizontului?**

Urma păstrează rădăcinile așteptate și pe cele efectiv terminate.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Acoperirea orizontului
    accDescr: Comparația terminării rădăcinilor distinge o iterație încheiată de una parțială.
    Budget["Treaptă de buget"] -->|înregistrează| Trace["Urma rădăcinilor"]
    Trace -->|compară| Gate{"Toate terminate?"}
    Gate -->|confirmă| Complete["Orizont complet"]
    Gate -->|marchează| Partial["Orizont parțial"]
```

<details>
<summary><strong>Legendă — buget, urmă și verdict</strong></summary>

- Acoperirea cere `rootsCompleted == rootsExpected`. Păstrați scorul și tipul de limită din comparația încheiată.
- La Byrne–Fischer, H6 complet a ales `Qc5`, iar Stockfish a preferat `Be6`. Aprecierea mutării și ΔElo cer probe distincte.

</details>

<details>
<summary><strong>Referințe — diagnostic și politică</strong></summary>

- [Diagnostic Native](../testing/native-diagnostics.md)
- [Proba contorizării Native](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/evidence/NativeHardDiagnosticTest.java)
- [Politica adaptivă a ediției](../../chess-core/src/main/resources/hard-adaptive.yaml)

</details>

### Recaptura la frontiera Hard

Garda de la rădăcină este eligibilă când un pion și o damă pot captura legal **același pion advers** de pe linia a șasea relativă. Dacă `P(s)` și `Q(s)` sunt casetele țintă ale acelor capturi legale, condiția este `P(s) ∩ Q(s) ≠ ∅`.

- Verificați recaptura cu turnul ori dama după capturarea pionului de pe penultima linie, sau recaptura cu un pion după schimbul a două piese ușoare.
- Taxați replica din bugetul comun. Păstrați varianta nominală H5 și memorați separat valorile exacte ale recapturii după caseta țintă.
- Comparați pozițiile la același orizont și apoi rădăcinile publicate de căutarea normală. [Martori executabili](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeDutchFrontierTest.java) · [Căutarea Stockfish 19](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp)

### Cache exact pentru Hard

Memorați o linie exactă folosind poziția, adâncimea rămasă, distanța de la rădăcină, obiectivul și modul de extensie. Păstrați pătratul țintă când recaptura are țintă fixată. O citire din cache consumă în continuare o vizită. [Componente de recaptură și întrerupere](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardQueenFileTest.java)

**Când poate căutarea Hard reutiliza un rezultat?**

Fereastra, adâncimea și contextul poziției determină dacă o valoare poate fi folosită.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cache exact și limite în căutarea Hard
    accDescr: Cheia fixează contextul. Intrarea exactă furnizează linia, iar o limită taie numai în fereastra compatibilă.
    Found["Intrare găsită"] -->|compară| Kind{"Valoare exactă?"}
    Kind -->|reia| Line["Scor și linie"]
    Kind -->|verifică| Limit{"Atinge limita?"}
    Limit -->|taie| Cut["Tăiere validă"]
    Limit -->|caută| Search["Căutare normală"]
```

<details>
<summary><strong>Legendă — cheie, valoare și fereastră</strong></summary>

- Recaptura cu țintă fixată păstrează și caseta țintă în cheie.
- O limită inferioară are nevoie de beta, iar o limită superioară de alfa.
- O intrare întreruptă lasă rezultatul neîncheiat. Citirea contabilizează o vizită.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Componentele frontierei](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java)

</details>

| Intrare | Utilizare validă |
|---|---|
| Limită inferioară | Tăiere la beta sau peste beta. |
| Limită superioară | Tăiere la alfa sau sub alfa. |
| Exactă | Refolosește scorul ferestrei complete și linia legală. |
| Întreruptă | Lasă ramura și iterația neîncheiate. |

[Componentele frontierei](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java)

### Intrarea turnului după Rd4

- **Martor istoric.** În [0IeST](https://lichess.org/training/0IeST), Hard a găsit Rd4 la 40.712 noduri. La …Qe8 urmează Rd8, cu Rxe8+ după interpunerea turnului.
- **Apărarea critică.** …Rb8 oprește intrarea. Stockfish favorizează e5 (+468 cp) față de Rd7 (+7 cp). [Continuarea studiului](#pârghia-e5e6-după-apărarea-turnului)

**Ce separă intrarea de pârghie?**

```mermaid
flowchart LR
    accTitle: Apărările la intrarea turnului
    accDescr: Apărarea aleasă după Rd4 determină continuarea studiată.
    Move["Rd4"] -->|amenință| Reply{"Apărarea?"}
    Reply -->|permite| Entry["Qe8 și Rd8"]
    Reply -->|oprește| Lever["Rb8 și pârghia e5"]
```

<details>
<summary><strong>Legendă — amenințare și apărare</strong></summary>

- …Qe8 păstrează traseul turnului. …Rb8 cere compararea unei alte continuări din aceeași poziție.
- Studiul măsoară răspunsuri la o poziție istorică. Profilul ediției urmează politica bugetului adaptiv.

</details>

<details>
<summary><strong>Referințe — poziție și politică</strong></summary>

- [Detectorul pârghiei](../../chess-core/src/main/java/ro/atf/chess/engine/tactics/pawn/PawnLeverPolicy.java)
- [Studiul frontierei Hard](../testing/engine/puzzles/hard-puzzle-study.md)

</details>

### Pârghia e5–e6 după apărarea turnului

- **Studiu istoric.** Comparația a folosit Hard cu 44.000 de noduri și o rezervă de 12.000 pentru pârghie. [Bugetul nativ curent](#buget-adaptiv-în-prim-plan) are propria politică.
- **Responsabil.** [Detectorul pârghiei](../../chess-core/src/main/java/ro/atf/chess/engine/tactics/pawn/PawnLeverPolicy.java) definește geometria. [Parametrii pârghiei](../../chess-core/src/main/resources/hard-pawn-lever.yaml) fixează pragurile.

**Când acceptă studiul pârghia în locul liderului?**

Comparația caută ambele alternative la același orizont din poziția măsurată.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Admiterea pârghiei în studiul Hard
    accDescr: Rezerva verifică o alternativă legală unică. O probă incompletă păstrează liderul și resursele rămase.
    Gate{"Geometrie validă?"} -->|rezervă| Pair{"Comparație completă?"}
    Gate -->|continuă| Search["Căutare normală"]
    Pair -->|respinge| Search
    Pair -->|confirmă| Lever["Acceptă pârghia"]
```

<details>
<summary><strong>Legendă — alternativă, rezervă și rezultat</strong></summary>

- Căutarea cere un avantaj de cel puțin 1 cp fără pierdere de material la orizont.
- Corecția reia căutarea din același punct după refuz și taxează vizitele deja folosite.
- Regresiile se verifică pe ID. Succesul pe poziții este distinct de estimarea pe partide.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Detectorul pârghiei](../../chess-core/src/main/java/ro/atf/chess/engine/tactics/pawn/PawnLeverPolicy.java)
- [Parametrii pârghiei](../../chess-core/src/main/resources/hard-pawn-lever.yaml)

</details>

| Lot istoric la 44.000 | Referință | Politică inițială | Corecție |
|---|---:|---:|---:|
| Catalog și lot intern, linii complete | 1.206/1.244 | 1.206/1.244 | 1.206/1.244 |
| Lot public de regresie, prima mutare | 195/293 | 194/293 | 201/293 |
| Lot public prospectiv, prima mutare | 5/30 | 6/30 | 6/30 |

- **Refuzuri reproduse.** `…Qxc5` în `WUeGv` și `…Qf2` în `jo8oy` infirmă pârghiile propuse.
- **Transfer observat.** Corecția recuperează șapte ID-uri pierdute și păstrează cele șase câștiguri. În cele 16 partide ulterioare, traseele UCI au coincis. [Date Lichess CC0](https://database.lichess.org/#puzzles) · [Dovezi pe poziții și partide](#dovezi-și-calificare)

### Calibrarea Basic cu adâncime selectivă

Basic caută două semimutări în poziții obișnuite. Contra unui rege singur, folosiți încă o semimutare pentru conversia elementară cu turn sau damă. Păstrați controalele de mat și pozițiile obișnuite din familii noi la recalibrare. [Configurația căutării](../../chess-core/src/main/resources/match-ai.yaml) · [Protocolul de calibrare](#rezultatele-ancorei-externe)

### Recaptura Hard la orizont

Auditul frontierei păstrează separat orizontul ordinar și bugetul recapturii legale. Păstrați scorurile acceptate pe capitole și verificați familii noi înaintea calificării. [Diagnostice Native](../testing/native-diagnostics.md) · [Pragurile problemelor](../testing/engine/puzzles/hard-puzzle-study.md)

- **Studiu istoric.** Recaptura selectivă a păstrat 2,4‰ pierdere în lotul fix, însă în cele 24 de poziții independente a urcat de la 53,0‰ la 68,0‰. Prima probă încălcase și pragul Intermezzo pe `intermezzo-012`.
- **Duel pereche.** Estimarea a fost +73 Elo, cu intervalul −137…+307. Statutul din studiu a rămas experimental. [Protocolul pe perechi](../testing/hard-ab-elo.md#partide-pereche-și-elo)

### Captura imediată de pion în căutarea Hard

Un orizont par poate păstra captura imediată dacă următorul orizont impar complet amână captura aceluiași pion. Pionul rămâne pe aceeași casetă, iar linia capturii imediate păstrează cel puțin echilibrul material. Matul demonstrat are prioritate. [Configurația orizontului](../../chess-core/src/main/resources/match-ai.yaml)

- **Martori istorici.** Cele patru poziții din Siciliana cu pion expus au trecut de la `Nc3` la `Nxe5`. Martorii cu pion apărat sau damă pe c7 au păstrat dezvoltarea.
- **Limita rezultatului.** Poarta fixă a rămas la 10/10, iar cele 12 trasee de pe deschiderile neutre au coincis. [Martorii de frontieră ai ediției](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeDutchFrontierTest.java) își păstrează propriul contract.

### Verificarea schimburilor după o captură de pion

Pentru rădăcini concurente, verificați schimbul de pion prin comparații încheiate la același orizont. Admiteți captura când câștigă comparația și demonstrează avantajul material în rezerva configurată. [Configurația orizontului](../../chess-core/src/main/resources/match-ai.yaml)

### Conversia după Nxc6 și bugetul studiului

Comparațiile istorice de mai jos folosesc Hard la 44.000 de noduri suplimentare. [Bugetul nativ curent](#buget-adaptiv-în-prim-plan) are propriul contract.

| Poziție din studiu | `d3` | `e5` |
| --- | ---: | ---: |
| Siciliana cu `…h6`, după `…dxc6` | +250 cp | +100 cp |
| Martorul cu `…bxc6`, `…Nf6` și `h3` | +175 cp | +248 cp |

- Stockfish 19 la adâncimea 20 a comparat rădăcinile forțate. După `…dxc6`, `d3` a depășit `e5` în 10 din 10 poziții, iar căutarea liberă a ales `d3` în 8.
- Bugetul fix de 60.000 a păstrat `e5` în poziția de referință. Ambele plafoane au produs 1.185/1.220 linii complete pe catalog, cu rezultate diferite pe două ID-uri.
- Pentru o schimbare a bugetului, păstrați aceleași familii, cache și contabilizare. [Diagnosticul Native](../testing/native-diagnostics.md) · [Dovada pereche și intervalul](../testing/hard-ab-elo.md#partide-pereche-și-elo)

### Readmiterea calificată a rădăcinilor pentru mat

1. Încheiați orizontul configurat pentru turnuri.
2. Dacă nu există mat câștigător, căutați cu prag de mat o rădăcină omisă.
3. Acceptați-o doar după confirmarea cu fereastră completă la același orizont, buget și context de repetiție. Altfel păstrați rezultatul încheiat.

Raportați orizontul care a demonstrat matul. [Martori de buget și repetiție](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/RookRootReentryTest.java)

#### Reperul calificării maturilor cu turnuri

Verificați prima alegere și fiecare apărare legală fără să transmiteți cheia problemei motorului nativ. Evaluați separat etapele de material nerezolvate și legați prima pierdere WDL confirmată independent de prefixul legal. [Benchmarkul exhaustiv de mat](../testing/engine/puzzles/hard-puzzle-study.md)

### Dovada generică de mat · reper din 21 noiembrie 2026

**Când se acceptă linia din dovada de mat?**

Studiul istoric pornește din poziție și admite linia după rejucarea legală.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Admiterea dovezii istorice de mat
    accDescr: Căutarea certifică linia și o rejucă legal. Dacă proba rămâne deschisă, Hard păstrează căutarea ordinară.
    Root["Poziție"] -->|selectează| Trigger{"Două șahuri?"}
    Trigger -->|caută| Replay{"Mat la replay?"}
    Trigger -->|continuă| Normal["Căutare Hard"]
    Replay -->|admite| Mate["Linie dovedită"]
    Replay -->|revine| Normal
```

<details>
<summary><strong>Legendă — eligibilitate, rejucare și consum</strong></summary>

- Regula istorică cere cel puțin două șahuri legale. Rezerva are cel mult 3.000 de vizite și cinci semimutări.
- Admiteți linia completă după verificarea legalității, matului și câștigătorului. O întrerupere duce la căutarea obișnuită.

</details>

<details>
<summary><strong>Referințe — certificat și martori</strong></summary>

- [Certificatul de mat din ediția curentă](../../chess-core/src/main/java/ro/atf/chess/engine/hard/HardMateCertificate.java)
- [Buget și reluare în finalul de turnuri](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/RookRootReentryTest.java)
- [Benchmarkul exhaustiv](../testing/engine/puzzles/hard-puzzle-study.md)

</details>

- **Catalogul studiului.** Prima alegere acceptată a urcat de la 1.209/1.238 la 1.214/1.238. Liniile materiale complete au rămas la 142/185.
- **Forță.** Pe 12 starturi pereche, diferența a fost −17 Elo, cu intervalul [−206, +152]. Cele cinci partide neterminate ale candidatului limitează estimarea. [Protocol pereche](../testing/hard-ab-elo.md#partide-pereche-și-elo)

- **Limită de interpretare.** Cele 1.000 de poziții de mat au fost rezolvate la H5. Maximul observat a fost 7.660 de vizite și 86.835 de poziții generate.
- **Întrerupere.** Păstrați starea bugetului și rezultatul distinct pentru mat, pat și repetiție. [Căutarea care produce dovada](../../chess-core/src/main/java/ro/atf/chess/engine/mate/ForcedMateSearch.java)

### Învățarea tiparelor tactice

- **Martori istorici.** `training-078` verifică recaptura după șahul de turn. `training-107` verifică promovarea contra unui singur turn, inclusiv cazul în care recaptura lipsește.
- **Controale ale ediției curente.** Frontiera, promovarea și transferul au selecții proprii. [Studiul frontierei native](#studiul-frontierei-native-și-auditul-puzzle-urilor)

**Când poate dovada unui tipar schimba liderul?**

Comparați candidații la același orizont în bugetul de decizie.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Proba tiparului
    accDescr: Comparați candidații la același orizont în bugetul de decizie.
    Rule["Tipar eligibil"] -->|compară| Proof{"Dovadă completă?"}
    Proof -->|admite| Changed["Mutare confirmată"]
    Proof -->|păstrează| Completed["Ultima completă"]
```

<details>
<summary><strong>Legendă — proba tiparului</strong></summary>

- Geometria selectează proba. Dovada verifică rădăcinile și răspunsul advers.
- Întreruperea păstrează ultimul rezultat eligibil. Transferul se măsoară separat pe familii independente.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Martorii frontierei](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierWitnessTest.java)
- [Verificarea promovării](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PromotionExchangePolicyTest.java)

</details>

### Confirmarea promovării prin schimb închis

Când iterația mai adâncă schimbă liderul, verificați schimbul de promovare pe baza rezultatelor încheiate. Comparați ambele rădăcini la aceeași adâncime și confirmați replica adversă în bugetul inițial. Păstrați liderul anterior dacă dovada rămâne incompletă. [Verificarea promovării](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PromotionExchangePolicyTest.java)

### Conversia limitată a finalurilor de pioni

Derivați planurile de promovare din poziție și din replicile legale. Căutați în bugetul curent și raportați distinct dovada, remiza și întreruperea. [Algoritmul curselor de pioni](pawn-race.md) · [Proba de componentă](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PawnPushProofTest.java)

### Verificarea mutărilor secundare native

Cu PVS activ, o mutare secundară începe cu o probă în fereastră nulă. Căutarea la lățime completă urmează când proba crește alfa în interiorul ferestrei curente. [Componente minimax independente](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/HardPrincipalVariationTest.java)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Verificarea unei mutări secundare
    accDescr: Fereastra nulă testează dacă mutarea poate depăși alfa. O îmbunătățire strict în interior cere căutare la lățime completă.
    Move["Mutare secundară"] -->|probează| Narrow["Fereastră nulă"]
    Narrow -->|în fereastră| Full["Fereastră completă"]
    Narrow -->|în afară| Bound["Limită tipizată"]
    Full -->|încheie| Score["Scor și PV"]
    Full -->|întrerupe| Last["Ultimul eligibil"]
    Narrow -->|întrerupe| Last
```

<details>
<summary><strong>Legendă — Verificarea unei mutări secundare</strong></summary>

- O probă la sau sub α furnizează o limită superioară. O probă la sau peste β furnizează o limită inferioară.
- O îmbunătățire strict între α și β se recaută la lățime completă. Păstrează împreună scorul, tipul limitei și varianta principală.
- Când iterația epuizează bugetul, păstrează ultimul rezultat eligibil.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Implementarea căutării](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java)
- [Verificări de minimax și limite](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/HardPrincipalVariationTest.java)

</details>

[Martori portabili](../../atf-tests/src/test/resources/hard-continuation-witnesses.yaml) · [Verificările frontierei](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/TacticalFrontierCheckTest.java)

### Închiderea recapturii de pion la orizontul complet

O captură de piesă fără mat, la orizont impar, poate lăsa o recaptură legală imediată de pion nerezolvată. Confirmați captura și rădăcina concurentă în același mod înainte de a accepta un lider nou.

- Refolosiți ordonarea separat de scor. Identitatea cache-ului păstrează orizontul, modul și exactitatea.
- Taxați confirmarea din același buget. Păstrați rezultatul eligibil dacă dovada se întrerupe.
- Legați varianta evaluată și starea de mat sau remiză de comparația lor.

[Componente de recaptură](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/FrenchRecaptureTest.java) · [Componente de cache](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/FrontierCacheTest.java) · [Fazele portabile ale oracolului](../../atf-tests/src/test/resources/french-recapture-witnesses.yaml)

### Verificarea replicii damei după captura de la rădăcină

O captură la rădăcină poate lăsa dama expusă la sfârșitul orizontului impar. Reverificați candidatul eligibil la orizontul par configurat, cu același buget și regula de stabilitate aplicabilă.

- [Configurația](../../chess-core/src/main/resources/queen-reply-verification.yaml) stabilește activarea, faza minimă și fereastra de aspirație.
- Păstrați în dovadă replicile legale, fereastra comună și recepțiile originale ale oracolului.
- [Componenta](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/HardQueenReplyTest.java) acoperă configurația, egalitățile exacte și recepțiile străine.

## Deschideri și probleme

### Dezvoltarea Nimzo verificată

Folosiți repertoriul verificat pentru pozițiile exacte cu recomandare calificată. Păstrați legalitatea, culoarea la mutare și drepturile de rocadă în identitatea poziției. Auditați separat decizia adversarului și îndrumarea. [Componente Nimzo și domeniu](../../atf-tests/src/test/java/ro/atf/chess/opening/book/NimzoRepertoireTest.java)

### Controlul deschiderilor

Rejucați secvențele UCI predate și verificați poziția rezultată și culoarea la mutare. Benchmarkul păstrează alegerea Hard, recomandarea indiciului și scorurile Stockfish. [Poziții și praguri](../../atf-tests/src/test/resources/opening-ai-benchmark.yaml)

### Costul mutărilor legale și repertoriul Hard

Verificați generarea legală prin teste diferențiale și păstrați mutarea, adâncimea și nodurile când comparați timpii. Repertoriul folosește poziții legale exacte și contextul recent. [Invariante de poziție](../testing/README.md#invariantele-legalității-poziției) · [Repertoriul YAML](../../chess-core/src/main/resources/ai-repertoire.yaml)

| Întrebare | Dovadă din comparația istorică |
| --- | --- |
| Arborele legal coincide? | La patru semimutări, cele patru poziții au dat 197.281, 4.085.603, 43.238 și 2.103.487 de continuări, aceleași ca în Stockfish 19. |
| Costul s-a schimbat? | Patru rulări alternante pe 48 de poziții locale au păstrat mutarea, adâncimea și nodurile. Medianele JVM au trecut de la 879 și 934 ms la 281 și 478 ms. |
| Noile intrări au fost întâlnite? | Duelul tematic a exercitat cele șase intrări. Ambele rulări de calibrare pe deschiderile standard au avut zero întâlniri cu ele la mutarea lui Hard. |

- Citați ruta pe care ați exercitat-o. [Invariante de poziție](../testing/README.md#invariantele-legalității-poziției) · [Diagnostic Native](../testing/native-diagnostics.md) · [Protocolul ancorei](#rezultatele-ancorei-externe)

### Rezolvarea quest-urilor cu obiectiv declarat

| Obiectiv | Verificare |
|---|---|
| Mat în una, două sau trei mutări | `HardQuestSolver` verifică toate apărările legale la 1, 3 sau 5 semimutări. Epuizarea bugetului are rezultat separat. |
| Material | Căutarea la trei semimutări cere o singură linie optimă, încheiată la orizont, cu un câștig material de cel puțin 200 cp. |

Benchmarkul Hard obișnuit înregistrează mutarea înainte să consulte obiectivul sau cheia. Fiecare rută păstrează propriul contor de noduri și verdict. [Benchmarkul problemelor](../testing/engine/puzzles/hard-puzzle-study.md)

## Indicii și analiză

Folosește FEN-ul complet și istoricul mutărilor în ambele rute. Păstrează furnizorul, opțiunile, adâncimea atinsă și linia verificată împreună cu rezultatul.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Analiza din joc și studiile Native
    accDescr: Același context legal poate alimenta furnizori diferiți. Fiecare rută își păstrează rezultatul încheiat.
    Context["FEN și istoric complet"] -->|analizează| Lite["Stockfish Lite"]
    Lite -->|furnizează| UI["Indiciu, bară, analiză"]
    Context -->|rejoacă| Native["Studiu de indiciu Native"]
    Native -->|validează| Audit["Dovadă Native"]
```

<details>
<summary><strong>Legendă — Analiza din joc și studiile Native</strong></summary>

- Analiza calculată pe Web și Android folosește Stockfish Lite. Un rezultat eșuat sau incomplet rămâne indisponibil.
- Ruta Native de mai jos descrie studiile offline și dovada tactică. Contoarele și modelul de scor țin de acea rută.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Analiza Stockfish](../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java)
- [Verificări de componentă](../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishCoachingComponentTest.java)
- [Auditul indiciilor native](../testing/engine/hint-audit.md)

</details>

În joc, proiecția MultiPV oferă până la trei variante legale. Alternativele trebuie să fie la cel mult **60 cp** și **50 de puncte de scor WDL așteptat** sau să aibă aceeași distanță la mat. Schimbarea filei reutilizează rezultatul pentru acel context. [Proiecția](../../chess-core/src/main/java/ro/atf/chess/analysis/MatchHint.java) · [Contractul furnizorului](../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/ExternalEngineAnalysisTest.java)

### Verificarea schimburilor din indiciu

Bugetul indiciului nativ acoperă căutarea inițială, schimburile tactice și comparația rădăcinilor. Dovada activată are propria rezervă. [Politica partidei](../../chess-core/src/main/resources/match-ai.yaml) · [Dovada dinamică](#frontiera-dinamică-de-coaching)

- **Rezultat evaluat.** Păstrează poziția sursă, adâncimea încheiată, scorul și PV-ul legal. [Contractele indiciului](../../atf-tests/src/test/java/ro/atf/chess/analysis/MatchHintTest.java)
- **Previzualizare.** Rejoacă linia înregistrată. Estimarea statică de la rejucare este o valoare auxiliară. [Rejucare fără mutații](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintPreviewTest.java)

### Comparația selectivă a indiciului și auditul mutărilor

Păstrează liderul inițial și cel puțin o alternativă din alt orizont încheiat. Compară-i la aceeași adâncime, cu intrări compatibile în cache.

| Dacă liderul se schimbă | Verificare |
|---|---|
| Adâncime pară `h` | `h − 2` |
| Adâncime impară `h` | `h − 1` |
| Confirmare neîncheiată în același mod | Publică rezultatul inițial la adâncimea efectivă. |

Pentru arbitraj, păstrează aceeași poziție, perspectivă, adâncime și opțiuni. Evaluează separat rădăcina, prima replică și capătul variantei. [Protocol de audit](../testing/engine/hint-audit.md) · [Contractele componentei](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java)

### Corecția creditului italian și calibrarea Hard nativ

Creditul dintr-un orizont anterior poate nominaliza o mutare. Retrogradați o cedare de material când scorul brut încheiat iese din fereastra admisă. Păstrați schimburile echilibrate și alternativele pentru care limitele lasă verdictul deschis. [Verificarea creditului și a sacrificiilor corecte](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintCreditRegressionTest.java)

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

Bugetul extensiei și valoarea zero vin din [politica partidei](../../chess-core/src/main/resources/match-ai.yaml). Fiecare rută aplică propriul predicat de legalitate înainte de evaluare. [Capturi concurente](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintRecaptureRegressionTest.java) · [Închiderea schimbului evaluat](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintQueenPieceRecaptureTest.java)

### Continuitatea variantei evaluate

După comparația selectivă, publică liderul împreună cu varianta și adâncimea acelei comparații. Păstrează aceleași date la bec, tabla manuală, alegerea destinației și previzualizare.

- Poziția exactă și modul de cache.
- PV-ul legal, scorul, adâncimea încheiată și lucrul taxat.

Analiza partidei și jocul efectiv păstrează rutele proprii. [Componente de continuitate](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintQueenRecaptureTest.java) · [Dovezi și domeniu](../testing/engine/hard-hint-study.md)

### Preferința la egalitate exactă de scor

Aplicați preferința la egalitatea exactă a două valori de poziție, fără mat. Verificați trei condiții pentru apărătorul adăugat.

- Mutarea liniștită apără o piesă ușoară deja legată.
- Apărarea este legală, iar noul apărător nu poate fi capturat imediat.
- Dacă în spatele razei se află o damă, luați în calcul și legarea atacatorului.

Publicați mutarea preferată și păstrați cealaltă rădăcină în rezultatul diagnostic. [Predicat](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/HintPinSupport.java) · [Contraexemple executabile](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintPinSupportTest.java)

### Acoperirea și clasarea rădăcinilor

Într-o comparație defensivă cu două rădăcini, adăugați mutări eligibile și distincte în ordine.

1. Adăugați o singură dată mutarea de teorie care lipsește.
2. Adăugați cel mult o mutare liniștită legală a damei care atacă un pion neapărat și o piesă ușoară adversă. Ordonați după pionii atacați, piesele ușoare atacate și ordinea canonică.

Toate rădăcinile alese consumă același buget și sunt clasate prin căutarea evaluată. Evaluați separat rădăcina aleasă, prima replică adversă și capătul variantei. [Politica de acoperire](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/HintCandidateCoverage.java) · [Verificări de componentă](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintCandidateCoverageTest.java)

### Frontiera dinamică de coaching

Studiul de indicii native poate activa o dovadă tactică taxată separat. O dovadă incompletă își înregistrează starea și nu publică o continuare cu scor. [CoachingProof](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/CoachingProof.java)

| Intrare sau rezultat | Responsabil |
|---|---|
| Activare și rezervă | [Configurația probei](../../chess-core/src/main/resources/coaching-proof.yaml) |
| Continuare legală și probă incompletă | [Componentele îndrumării](../../atf-tests/src/test/java/ro/atf/chess/engine/analysis/CoachingProofTest.java) |
| Domeniu și stabilitate | [Domeniu](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/CoachingScopeTest.java) · [Stabilitate](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/CoachingStabilityTest.java) |
| Evaluare independentă | [Controale ale oracolului la rece](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/CoachingProofOracleTest.java) |

### Contrajoc liber după o linie scurtă cu șah

Când un șah liniștit eligibil conduce la o compensație materială insuficient dovedită, comparați linia cu replicile adverse libere. Păstrați candidatul și liderul anterior la același orizont și aplicați pragul de compensație.

- Păstrați ambele bilanțuri materiale, liniile comparate și motivul selecției.
- Folosiți sacrificiile confirmate și probele întrerupte ca martori.
- Păstrați recepțiile originale când citiți formate anterioare de cache.

[Componentele contrajocului](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/FrenchCoachingTest.java)

### Oferte adverse liniștite în interiorul indiciului

Dacă o piesă oferită fără captură este luată imediat în linia propusă, verificați alternativele adverse legale în poziția respectivă. Acceptați o recomandare schimbată cu dovada completă cerută de politica îndrumării.

- Reverificați separat prima replică și continuarea.
- Păstrați ordinea de generare, istoriile originale și ofertele confirmate.
- Legați adâncimea, lucrul taxat și previzualizarea de linia evaluată.

[Componente](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/RuyReplyTest.java) · [Comparația independentă](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/RuyComparisonBenchmarkTest.java)

## Dovezi și calificare

### Control la fiecare schimbare

Fixează revizia, bugetele efective, cache-ul, istoriile sursă și setările Stockfish. Alege verificarea minimă care poate observa decizia afectată.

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

Folosește un build extern curat. Pentru benchmarkul pe poziții fixe, setează `$stockfish` la executabilul fixat și `$report` la o cale Extent nouă.

<details>
<summary><strong>Rulează benchmarkul pe poziții fixe</strong></summary>

```powershell
mvn @mavenRepo -pl atf-tests -am test '-Dtest=MatchAiBenchmarkTest' `
  '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.stockfish=$stockfish" "-Dchess.extent=$report"
```

</details>

Scorul așteptat este `E = V + R/2` în miimi. Compară rădăcinile forțate la o adâncime comună încheiată. Păstrează scorul UCI brut și tipul de mat când WDL saturează. [Stockfish UCI](https://official-stockfish.github.io/docs/stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html)

### Urmărirea progresului Hard

| Afirmație | Dovadă necesară |
| --- | --- |
| Corecția unei decizii | Poziție, rădăcină, replică adversă și același orizont. [Diagnostic Native](../testing/native-diagnostics.md) |
| Transfer la poziții noi | Păstrați martorii pe ID și separați familiile de reglaj. [Auditul problemelor](#studiul-frontierei-native-și-auditul-puzzle-urilor) |
| Schimbarea forței | Starturi pereche cu culori inversate, interval și partide neterminate. [Liga offline](#liga-offline) |

- Fixați revizia, istoricul și politica efectivă. Raportați separat vizitele și latența. [Dovezi și calificare](#dovezi-și-calificare)

### Liga offline

| Profil | Orizont nativ | Noduri suplimentare |
|---|---|---:|
| Basic | H2 în poziții obișnuite, până la H3 în finaluri elementare | 0 |
| Advanced | H4 | 10.000 |
| Hard în prim-plan | Până la H6 cu lider stabil, plus extensia condiționată la turnuri | 100.000–200.000 adaptiv |
| Indiciu | Reper Native offline, până la H7 ordinar | 200.000 ordinare și [rezervă separată de dovadă](#frontiera-dinamică-de-coaching) |

`AiLeagueBenchmarkTest` joacă Basic, Advanced și Hard din aceleași prefixe, cu culorile inversate. Raportează W/D/L/U și intervalul pe perechi. Partidele plafonate păstrează starea de neterminat. [Benchmarkul ligii](../../atf-tests/src/test/java/ro/atf/chess/calibration/league/AiLeagueBenchmarkTest.java)

Testele de conversie nativă acoperă finalurile elementare de turn și damă în ambele culori. Bara din joc afișează scorul Stockfish din perspectiva albului.

**Când ajunge candidatul Hard la comparația pe partide?**

Verificarea pe poziții precedă estimarea separat raportată pe partide pereche.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Admiterea și estimarea în liga offline
    accDescr: Dovada pe poziții decide admiterea. Culorile inversate și partidele neterminate rămân în estimare.
    Fixture["Poziții fixate"] -->|rulează| Gate{"Transfer trecut?"}
    Gate -->|admite| Pairs["Duel pereche"]
    Gate -->|oprește| Hold["Elo nemăsurat"]
    Pairs -->|estimează| Result["Elo cu interval"]
```

<details>
<summary><strong>Legendă — admitere, pereche și incertitudine</strong></summary>

- Identificați revizia, orizontul și bugetul înainte de evaluare.
- O deschidere furnizează ambele culori. Partidele plafonate rămân neterminate.
- Raportați W/D/L/U și intervalul pe perechi. Ancorele de produs au dovada lor.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [Benchmarkul ligii](../../atf-tests/src/test/java/ro/atf/chess/calibration/league/AiLeagueBenchmarkTest.java)
- [Protocolul pe perechi](../testing/hard-ab-elo.md#partide-pereche-și-elo)

</details>

#### Diagnosticul deciziei

Comparați rădăcinile legale la același orizont, buget și cache. Calculați diferența de scor așteptat prin interogări Stockfish la rece, H17/H19. Numărați comparațiile încheiate și păstrați diferența dintre o limită tipizată și un scor exact. [Procedura de diagnostic Native](../testing/native-diagnostics.md)

#### Rezultatele ancorei externe

Fixează executabilul Stockfish, forța, nodurile cerute și plafonul înainte de a juca perechile. Raportează estimarea relativă la ancoră, intervalul pe perechi și efectul partidelor neterminate.

- **Ratingul afișat.** [Fixture-ul ancorei](../../atf-tests/src/test/resources/ai-anchor-observations.yaml) · [Modelul Elo din Analiza partidei](game-review.md)
- **Forța candidatului.** [Protocolul de calibrare pereche](../testing/hard-ab-elo.md#partide-pereche-și-elo)
- **Rulare nouă la ancoră.** `AiAnchorBenchmarkTest` joacă ambele culori contra Stockfish configurat. Verifică fiecare rezultat prin rejucarea checkpointului și scrie un TSV nou împreună cu Extent. [Benchmarkul ancorei](../../atf-tests/src/test/java/ro/atf/chess/calibration/anchor/AiAnchorBenchmarkTest.java)

#### Calibrarea versiunii live

Înghețați sursa de lucru, politica efectivă și executabilul de referință. Măsurați vizitele taxate separat de timpul de execuție. Comparați căutarea fixă cu cea adaptivă înainte de a testa o schimbare de resurse în partide pereche. [Procedura curentă a ancorei](#rezultatele-ancorei-externe)

#### Recalibrare pe cele 12 deschideri standard

Folosiți aceleași deschideri și inversați culorile în fiecare pereche. O comparație de repertoriu măsoară schimbarea pe starturi care ating o poziție afectată. [Procedura ancorei](#calibrarea-versiunii-live)

### Prima colecție de audit mutare cu mutare

Păstrați separat rădăcina jucată, prima replică adversă și capătul variantei. Înregistrați istoricul legal, rangul mutării și ambele recepții Stockfish la rece. [Procedura de audit](../testing/engine/hint-audit.md)

### Studiul frontierei native și auditul puzzle-urilor

Verificați apărările liniștite și schimburile neîncheiate la un orizont comun, cu un singur buget. Proba pe o rădăcină izolată explică linia, iar căutarea completă stabilește alegerea publicată. [Martorii executabili ai oracolului](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierWitnessTest.java)

Auditați problemele cu politica efectivă a adversarului. Înregistrați mutarea, adâncimea încheiată, vizitele taxate și varianta rezultată. Verificați separat plafoanele repertoriului și căutării adaptive. [Benchmarkul de probleme](../testing/engine/puzzles/hard-puzzle-study.md)

### Regula forcing comună pentru Hint și Game Review

- **Reper Native istoric · 22 noiembrie 2026.** Matricea sintetizează calificarea mecanismului comun al indiciilor și [analizei Native](game-review.md#evaluarea-unei-semimutări).
- **Politica ediției.** [Frontiera dinamică de coaching](#frontiera-dinamică-de-coaching) și [martorii Native ai ediției](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierWitnessTest.java) descriu verificările curente. Limita istorică aparține rulării de mai jos.

| Situație la orizont | Decizia motorului | Martor istoric |
| --- | --- | --- |
| Șah | Explorează răspunsurile legale la șah înaintea evaluării. Fără replică legală, returnează matul. | Evaziunea la orizont |
| Piesă mutată și lăsată atacată | Urmărește captura directă, inclusiv după o mutare liniștită. | Oferta liniștită a nebunului |
| Schimb pe pătratul urmărit | Continuă recapturile directe. La en passant identifică piesa capturată pe pătratul ei și mută urmărirea la destinația pionului care capturează. | Schimbul complet și en passant |
| Poziție liniștită fără captură directă | Încheie evaluarea. Patul se tratează ca stare terminală. | Orizontul liniștit fără consum |
| Schimb deschis la 11 semimutări, cu scor suficient pentru cutoff | Motorul studiului acceptă cutoff-ul stand-pat înaintea următoarei capturi. | [Rejucarea poziției înainte de a 12-a captură](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java#L59) |
| Schimb deschis la 11 semimutări, cu scor sub beta | Motorul studiului continuă recaptura și aplică garda la 12 dacă schimbul rămâne deschis. | **Probă principală** [HistoricalForcingTailReplayTest#replaysTheOpenExchangeAtElevenHistoricalPlies](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java#L59) |
| Schimb închis la a 12-a semimutare, cu mutări legale rămase | Motorul studiului încheie evaluarea după ultima recaptură. | [HistoricalForcingTailReplayTest#replaysTheClosedExchangeAtTheHistoricalTwelvePlyBoundary](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java#L50) |
| 12 semimutări forțate și încă o captură legală, cu noduri disponibile | Motorul studiului aplică limita înaintea cutoff-ului stand-pat. | [Rejucarea celor 12 capturi și a celei de-a 13-a](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java#L20) |
| 12 semimutări forțate, șah și o evaziune legală, cu noduri disponibile | Motorul studiului oprește ramura înainte de a cerceta evaziunea. | [Rejucarea șahului după `Qxd4+`](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java#L31) |
| Mat la a 12-a semimutare forțată | Motorul studiului acceptă rezultatul terminal înainte de controlul limitei. | [Rejucarea matului la limită](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java#L38) |
| Pat la a 12-a semimutare forțată | Motorul studiului acceptă rezultatul terminal cu scor zero înainte de controlul limitei. | [Rejucarea patului după `Rxd4`](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java#L44) |
| Buget de noduri epuizat în timpul schimbului | Motorul studiului oprește ramura la buget și refuză scorul parțial. | Schimbul neterminat și orizontul static refuzat |

**Legendă**

- **Probă principală** marchează singura declarație Java citată de `ReleaseRag`. Restul probelor rămân lângă situațiile pe care le verifică.
- Bugetul aparține aceleiași decizii. Cele 12 semimutări limitează continuarea forțată din studiul Native istoric.
- Limita continuării și epuizarea bugetului ridică `BudgetExhausted` în motorul studiului. Rejucările publicate verifică separat captura rămasă, evaziunile și matul la limită.
- Nota de calificare a studiului consemnează 53/53 teste de componentă. Rezultatul este local protocolului istoric și păstrează separat comparațiile Stockfish.
