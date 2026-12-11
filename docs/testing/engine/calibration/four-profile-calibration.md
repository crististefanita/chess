# Cele patru profiluri de joc: calibrare Elo și puzzle-uri

[Calibrarea motorului](README.md) · [Dovezile măsurărilor păstrate](../../../../artifacts/engine/calibration/README.md)

## Pe scurt

Chess Lab oferă **Basic**, **Advanced**, **Hard** și **Stockfish Lite**. Primele trei folosesc adversarul integrat, scris în Java. Stockfish Lite urmează repertoriul de deschideri Hard, apoi joacă printr-o versiune fixată a motorului Stockfish.

| Întrebarea cititorului | Unde găsește răspunsul |
|---|---|
| Cât de bine joacă profilul o partidă? | Perechi de partide cu un adversar de referință |
| Cât de bine rezolvă un exercițiu? | Prima mutare acceptată și parcurgerea traseului din catalog |
| Pot verifica o cifră publicată? | Sursa exactă, setările și înregistrările originale din indexul de dovezi |

## Cum obținem estimarea Elo din partide

O **ancoră** este un adversar de referință cu setări fixate pentru test. Estimarea descrie cum joacă profilul împotriva acelei ancore, în condițiile respective.

```mermaid
flowchart LR
    accTitle: Cum obținem estimarea Elo din perechi de partide
    accDescr: Setările fixate definesc partide cu culori inversate. Rejucarea separă partidele încheiate de cele neterminate pentru estimare.
    A["Setări fixate"] -->|pregătesc| B["Ambele culori"]
    B -->|joacă| C["Partide originale"]
    C -->|rejoacă| D["Partide încheiate"]
    D -->|estimează| E["Elo relativ"]
    C -->|separă| F["Partide neterminate"]
```

<details>
<summary><strong>Legendă — De la partide la Elo</strong></summary>

- **Ambele culori.** Fiecare profil joacă aceeași deschidere cu albele și cu negrele. Pozițiile înrudite rămân împreună când calculăm incertitudinea.
- **Partide neterminate.** O partidă oprită la limita convenită de mutări rămâne neterminată. Analiza de sensibilitate arată cum se schimbă estimarea dacă le tratăm pe toate ca înfrângeri sau pe toate ca victorii.
- **Elo relativ.** Citiți estimarea împreună cu intervalul. Dacă un adversar obține toate punctele, rezultatul nu are o estimare finită. Fiecare ancoră și buget definesc propria comparație, iar ratingurile umane folosesc altă scară.

</details>

<details>
<summary><strong>Referințe — Jocuri și estimare</strong></summary>

- [Colectorul de partide](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java)
- [Calculul ratingului](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/AiProfileRating.java)

</details>

## Cum verificăm un puzzle

Jucătorul vede poziția și alege o mutare înainte ca verificatorul să citească soluția. Raportul numără separat primele mutări acceptate și traseele parcurse până la capăt.

```mermaid
flowchart LR
    accTitle: Cum verificăm mutarea într-un puzzle
    accDescr: Jucătorul decide înainte de verificarea în catalog. O mutare acceptată continuă traseul. O mutare diferită încheie încercarea și poate fi analizată separat.
    P["Poziția de puzzle"] -->|alege mutarea| M["Mutarea înregistrată"]
    M -->|apoi verifică| C{"Catalogul acceptă?"}
    C -->|da| N["Următorul pas sau final"]
    C -->|nu| S["Oprire și analiză"]
```

<details>
<summary><strong>Legendă — De la mutare la rezultatul unui puzzle</strong></summary>

- **Prima mutare.** Numărăm decizia luată din poziția inițială.
- **Traseul complet.** Numărăm parcurgerea apărărilor din catalog. Dovada împotriva tuturor apărărilor legale cere o verificare proprie.
- **Mutare diferită.** Păstrăm poziția exactă și mutările deja jucate. Un motor independent poate ajuta să stabilim dacă mutarea a pierdut valoare sau a oferit o alternativă bună la traseul din catalog.

</details>

<details>
<summary><strong>Referințe — Rejucarea puzzle-urilor</strong></summary>

- [Verificarea prefixului și a verdictului](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileEvidenceTest.java)

</details>

## Recalibrarea separată a ancorei

O probă scurtă arată dacă adversarul de referință este potrivit. Măsurarea principală folosește poziții de start diferite și ancora aleasă în probă.

- Fixăm proba, opțiunea de rezervă, limita de partide și lotul principal înainte de joc. Fiecare încercare contează în bugetul declarat.
- Alegem ancora pe baza probei. Cerem suficiente partide încheiate și un scor aflat la distanță de ambele extreme.
- Raportăm separat rezultatele lotului principal. O probă neeligibilă duce la o oprire consemnată conform planului.

[Regulile de selecție a ancorei](../../../../atf-tests/src/test/resources/anchor-refresh.yaml) · [Explicația Stockfish despre Elo-ul motoarelor](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish)

## Reluare și dovezi

Păstrăm colecțiile într-un director separat de studiu. Arhivăm împreună identitatea sursei, regulile, deschiderile, mutările, scorurile, partidele neterminate și rapoartele originale. Rejucarea verifică dacă observațiile salvate susțin cifrele raportate.

| Afirmație | Verificare |
|---|---|
| Partidele, ratingurile și rezultatele puzzle-urilor corespund colecției | [Suita de rejucare a celor patru profiluri](../../../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) |
| Proba a ales ancora conform regulilor și a rămas separată | [Suita de rejucare a ancorei](../../../../atf-tests/src/test/java/ro/atf/chess/suites/AnchorCalibrationSuite.java) |
| Lite a returnat o mutare jucabilă sau o analiză exactă | [Contractul adversarului Lite](lite-opponent.md) |
| Verificările de release au dovezile corespunzătoare | [Revizuirea de release cu LangGraph](../../../release/README.md#pilotul-langgraph) |

<details>
<summary><strong>Rejucarea unei colecții păstrate</strong></summary>

Dezarhivează [colecția portabilă de calibrare](../../../../artifacts/engine/calibration/four-profile-replay.zip) într-un director temporar și setează `$evidence` la rădăcina lui. Asamblează [colecția separată a ancorei](../../../../artifacts/engine/calibration/anchor-final.md#rejucare) și indică directorul de măsurare prin `$anchorEvidence`. Scrieți fiecare raport la o cale unică într-un director extern de lucru, de exemplu un subdirector din `$env:TEMP`.

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
mvn -o -B -ntp -pl atf-tests test '-Dtest=AnchorCalibrationSuite' `
  "-Dchess.anchorRefresh=$anchorEvidence" "-Dchess.extent=$anchorReport"
```

Pentru o colecție nouă folosiți [FourProfileMeasurement](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java) sau [AnchorCalibration](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/anchor/AnchorCalibration.java), cu clasele de joc și binarele motoarelor pregătite și fixate înainte de colectare. Reluați o partidă întreruptă numai conform regulii prefixului exact și păstrați încercarea originală.

</details>

Rejucarea verifică o colecție. O creștere a forței cere o [comparație pereche a candidatului](../../hard-ab-elo.md). Execuția pe Android și Web are propriile [dovezi de testare](../../README.md).
