# Strategia de testare

## Pe scurt

[Strategia de testare](ATF_TestingStrategy.md) stabilește nivelul, acceptanța și dovezile. Folosește indexul pentru fluxurile funcționale, selecțiile suitelor și probele pe platformă.

### De la schimbare la dovadă

[De la schimbare la dovadă](ATF_TestingStrategy.md#de-la-schimbare-la-dovadă)


<details>
<summary><strong>Unde continui</strong></summary>

- **Aleg verificarea** · [Niveluri de testare](#alegerea-nivelului) · [Suite JVM](#suite-jvm)
- **Verific platforma** · [Android](#sanity-android) · [Web](#paritatea-web-a-motorului)
- **Măsor forța** · [Priorități Hard](engine/search/hard-progress.md) · [Transfer și Elo pe perechi](hard-ab-elo.md)
- **Revizuiesc o schimbare** · [Baza Git](#schimbarea-testelor-față-de-o-bază-git) · [Guvernanța documentației](../governance/README.md)
- **Auditez ediția** · [Extent](#raportare-extent) · [Calificare](../release/README.md#calificare-și-publicare) · [Dovezi publicate](../../release/README.md#ediția-publicată)

</details>

### Grupuri de ghiduri

- [Execuția testelor](execution/README.md#pe-scurt) · găsește selectorul, proba pentru platformă sau criteriul de acceptare a dovezii.
- [Ghidul de testare](../../atf-tests/ATF_TestingGuide.md) · alege runnerul și localizează dovezile.
- [Selectori executabili pe module](../../atf-tests/test-matrix.md) · consultați harta de acoperire ✅ și deschideți selectorii exacți.
- [Verificări Android](android/README.md) deține procedurile de redare, analiză finală și upgrade.
- [Verificări și studii ale motorului](engine/README.md) leagă dovezile Hard curente, calibrarea, experimentele de căutare și curarea problemelor.
- [Calificarea UI](android/ui-promotion.md) și [ciclul documentației](documentation-lifecycle.md) dețin admiterea și păstrarea dovezilor.

## Alegerea nivelului

[Alegerea nivelului](ATF_TestingStrategy.md#alegerea-nivelului)

## Acoperire pe flux funcțional

| Ce vrea jucătorul | Prima verificare | Când e necesară proba de platformă |
|---|---|---|
| Mută legal și ajunge la rezultat | [Legalitatea pozițiilor și rezultatele](../../chess-core/verification.md#invariantele-legalității-poziției) | Un gest sau control nativ dacă se schimbă intrarea |
| Creează, salvează și analizează o partidă | [Dovezi pentru fluxul partidei](../board/README.md#dovezi-pentru-fluxul-partidei) | Restart instalat sau reîncărcare Web dacă se schimbă integrarea cu stocarea |
| Rezolvă o problemă și deblochează următoarea | [Dovezi pentru fluxul problemelor](../board/README.md#dovezi-pentru-fluxul-problemelor) | Focus TalkBack sau upgrade semnat când observația depinde de platformă |
| Urmează o deschidere și îi reia linia | [Dovezi pentru deschideri](../board/openings.md#dovezi-pentru-fluxul-deschiderilor) | Un control real dacă se schimbă tastatura, intrarea sau randarea |
| Explorează istoricul și salvează un studiu separat | [Dovezi pentru tabla de analiză](../board/README.md#dovezi-pentru-tabla-de-analiză) | Sursa, cursorul și focusul după revenirea din analiză pe platforma afectată |
| Schimbă limba sau profilul | [Meniu și piese](../../web/README.md#meniul-principal-și-piesele) | Etichete randate sau accesibilitate dacă se schimbă adaptorul |

Pentru fiecare comportament schimbat, numiți acțiunea jucătorului, rezultatul observabil și cazul apropiat de refuz sau recuperare. Raportați separat comportamentele verificate și observațiile de platformă rămase.

JaCoCo arată ce ramuri de cod au fost parcurse de teste. Rejucarea verifică ce s-a întâmplat într-o partidă, iar calibrarea estimează forța într-o comparație stabilită. [Metoda de calibrare](engine/calibration/README.md) · [Dovezile măsurărilor](../../artifacts/engine/calibration/README.md)

## Motor și proiecție

[Reguli, proiecții și oracole independente](../../chess-core/verification.md#motor-și-proiecție)

### Invariantele legalității poziției

[Poziții legale și seturi de mutări](../../chess-core/verification.md#invariantele-legalității-poziției)

### Buget adaptiv Hard

[Buget și controale tactice](../../chess-core/verification.md#buget-adaptiv-hard)

### Integritatea indiciului și deschiderile comune

[Indicii legale și selecția repertoriului](../../chess-core/verification.md#integritatea-indiciului-și-deschiderile-comune)

### Colecția offline de indicii

[Comparații la orizont fix și Node](../../chess-core/verification.md#colecția-offline-de-indicii)

### Auditul nativ al partidelor Hard

[Recepția partidei native](../../chess-core/verification.md#auditul-nativ-al-partidelor-hard)

### Analiză Stockfish și transport Android

[Transportul motorului și analiza](../../chess-core/verification.md#analiză-stockfish-și-transport-android)

## Paritatea Web a motorului

[Contracte și comenzi în browser](../../web/verification.md#paritatea-web-a-motorului)

### Intrarea în meniul Web

[Meniul inițial și limba](../../web/verification.md#intrarea-în-meniul-web)

### Paritatea meniurilor și indiciilor

[Meniuri și comenzi comune pentru indicii](../../web/verification.md#paritatea-meniurilor-și-indiciilor)

### Geometria comună a tablei

[Dimensiunea tablei și geometria](../../web/verification.md#geometria-comună-a-tablei)

### Controlul replicilor AI

[Preluare manuală și anularea rezultatului](../../web/verification.md#controlul-replicilor-ai)

### Analiza în partida cu AI

[Analiză și istoric în partida curentă](../../web/verification.md#analiza-în-partida-cu-ai)

### Sanity nativ la dimensiunea sursei

[Redare nativă și Web la dimensiunea sursei](../../web/verification.md#sanity-nativ-la-dimensiunea-sursei)

### Actualizarea pachetului Web

[Împachetare și integritate](../../web/verification.md#actualizarea-pachetului-web)

### Orientarea tablei în partidă

[Culoarea jucătorului și orientarea tablei](../../web/verification.md#orientarea-tablei-în-partidă)

### Partide salvate, arhivă și continuare

[Stocare și continuare](../../web/verification.md#partide-salvate-arhivă-și-continuare)

### Studiu Web

[Trasee de studiu](../../web/verification.md#studiu-web)

### Reluarea Game Review pe Android și Web

[Reluare durabilă a analizei](../../web/verification.md#reluarea-game-review-pe-android-și-web)

## Tactică și punctaj

[Punctaj, recompense și obiective exacte](engine/puzzles/verification.md#tactică-și-punctaj)

## Reluarea explicațiilor din puzzle

[Continuare, explicații și indicii](engine/puzzles/verification.md#reluarea-explicațiilor-din-puzzle)

## Progresul problemelor

[Progres local și migrare](engine/puzzles/verification.md#progresul-problemelor)

## Suite JVM

[Selectori de suită și comenzi Extent](../../atf-tests/test-matrix.md#suite-jvm)

[Verificarea automată](../../.github/workflows/chess-components.yml) rulează separat `ChessComponentSuite` și `ChessGovernanceSuite` pentru push-urile și pull request-urile selectate de workflow. Fiecare job păstrează commitul executat, raportul Extent și XML-urile Surefire. Calificarea Android și a site-ului împachetat folosește porțile de platformă.

Suita de guvernanță verifică dimensiunea pachetelor și organizarea directoarelor
direct din sursele Java. Raportul numește pachetele și fișierele de revizuit. [Coeziunea pachetelor](../code-quality.md#coeziunea-pachetelor)

### Porțile dovezilor externe

[Intrări explicite și refuzul dovezilor nevalide](../../atf-tests/test-matrix.md#porțile-dovezilor-externe)

## Schimbarea testelor față de o bază Git

[Schimbarea testelor față de o bază Git](ATF_TestingStrategy.md#schimbarea-testelor-față-de-o-bază-git)

## Raportare Extent

Citiți mai întâi comparația originală. Scenariul și faza o leagă de execuția care a produs-o. Extent măsoară rularea JUnit de la pregătire până la închidere.

### Cum se citește o comparație

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Citirea unei comparații în Extent
    accDescr: Deschideți scenariul, selectați TEST BODY și verificați Assertions.
    Scenario["Scenariu"] -->|deschide| Body["TEST BODY"]
    Body -->|extinde| Assertions["Assertions"]
```

<details>
<summary><strong>Legendă — ce verificăm în raport</strong></summary>

- **Scenariul** identifică metoda sau proba nativă și afișează starea execuției.
- **TEST BODY** conține aserțiunile necesare unui PASS JVM auditat. Pregătirea și închiderea rămân vizibile în fazele lor.
- **Assertions** arată valorile așteptate, observate și verdictul. Acțiunile și capturile native rămân la pasul observat.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [ExtentAudit.java](../../atf-tests/src/test/java/ro/atf/chess/audit/ExtentAudit.java)
- [ExtentGovernanceTest.java](../../atf-tests/src/test/java/ro/atf/chess/governance/audit/ExtentGovernanceTest.java)

</details>

- **Verdict JVM.** Un test încheiat normal cere cel puțin o aserțiune evaluată în corp. `ExtentGovernanceTest` acoperă PASS, FAIL, SKIP, lipsa aserțiunilor și păstrarea diagnosticului în rulări directe și în suită.
- **Checkpoint nativ.** Partidele salvate și încheiate leagă acțiunea, poziția observată și ultima mutare evidențiată de captura PNG. O captură lipsă, invalidă, substituită sau repetată produce FAIL cu diagnostic.
- **Dovezi de release.** Păstrați împreună recepția Analizei partidei, identitatea APK-ului și Extent. Verificați commitul și amprentele, apoi comparațiile capturate în dosarul ediției. [Calificarea ediției](../release/README.md#calificare-și-publicare)

<details>
<summary><strong>Stocarea dovezilor și coordonatele din capturi</strong></summary>

- **Stocare.** Păstrează identitatea producătorului, fișierele PGN sau jurnalele UCI și recepțiile originale împreună cu execuția. Datele de semnare rămân în spațiul lor protejat. [Ciclul și arhivele](documentation-lifecycle.md#stocarea-dovezilor-și-căile-arhivate)
- **Proiecția imaginii.** Captura UI Automation poate avea dimensiuni raster mai mici decât ecranul. Comparațiile folosesc dimensiunea reală a ecranului pentru coordonatele bitmapului. Vizibilitatea elementelor se verifică în limitele native.

</details>

### Identitatea recepțiilor și comparațiile evaluate

- **Admiterea componentelor.** `ComponentQualification` verifică sursa, rularea, suita, inventarul testelor și recepțiile brute trecute. `ReleaseGovernanceTest` exercită respingerile.
- **Inspecția randată.** `ReportArtifactInspector.inspect(path, profile)` primește un inventar declarat independent. Inspectați panoul **Tests** activ în MCP. Șabloanele ascunse și copiile proiectate au DOM-uri separate.
- **Starea la extindere.** Închiderea unui părinte ascunde descendenții. Redeschiderea reface starea lor anterioară.

## Sanity Android

[Faze native și publicarea recepțiilor](android/sanity.md#sanity-android)

## Upgrade al progresului

[Verificarea upgrade-ului de release](android/sanity.md#upgrade-al-progresului)

## Tabla de analiză dintr-o partidă

[Importul poziției și comenzile](../../chess-core/ui-verification.md#tabla-de-analiză-dintr-o-partidă)

## Deschideri

[Lecții și probe de repornire](../../chess-core/ui-verification.md#deschideri)

## Partidă și istoric

[Trasee pentru salvate, încheiate și analiză](../../chess-core/ui-verification.md#partidă-și-istoric)

## Tablă de analiză

[Studiu manual și verificări randate](../../chess-core/ui-verification.md#tablă-de-analiză)

## Redare comună pe ecran compact

[Redare compactă și rotită](android/sanity.md#redare-comună-pe-ecran-compact)

## Proba TalkBack

[Focus, gesturi și vorbire](android/sanity.md#proba-talkback)

### Game Review

[Focusul și anunțurile din Game Review](android/sanity.md#game-review)

### Studii de puzzle cu Hard nativ

[Studii offline și dovezi](engine/puzzles/verification.md#studii-de-puzzle-cu-hard-nativ)

## Antet și navigare comune

[Politica comună și adaptoarele](../../chess-core/ui-verification.md#antet-și-navigare-comune)

## Componente pentru reutilizarea analizei

[Analiză incrementală și reluată](../../chess-core/ui-verification.md#componente-pentru-reutilizarea-analizei)
