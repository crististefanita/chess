# Stockfish Lite în joc și analiză

[Calibrarea motorului](README.md) · [Contractul Web și Android](../../../../web/stockfish.md) · [Dovezile măsurării](../../../../artifacts/engine/calibration/lite-opponent.md)

## Pe scurt

Stockfish Lite este un adversar opțional și motorul care oferă indicii, bara de evaluare și Game Review. Adversarul are nevoie de o mutare legală pentru tura curentă. Pentru analiză, mai avem nevoie de un scor verificat și o continuare legală.

## Jocul și evaluarea sunt contracte separate

```mermaid
flowchart LR
    accTitle: Ce îi oferă Stockfish Lite jucătorului
    accDescr: Motorul primește poziția curentă. Pentru joc, verificăm mutarea legală. Pentru îndrumare, verificăm și scorul exact și continuarea. Ambele trasee păstrează schimbul original cu motorul.
    A["Poziția curentă"] -->|joacă| B["Mutare legală"]
    A -->|analizează| C["Analiză exactă"]
    B -->|păstrează| D["Schimbul original"]
    C -->|păstrează| D
```

<details>
<summary><strong>Legendă — Joc și evaluare</strong></summary>

- **Mutare legală.** Lite încearcă mai întâi repertoriul Hard. În afara repertoriului, Chess Lab verifică legalitatea mutării propuse și dacă aparține poziției și turei curente.
- **Analiză exactă.** Un indiciu sau Game Review păstrează scorul verificat, continuarea legală și adâncimea efectiv terminată. Motorul poate oferi o mutare legală chiar când ultimul scor este doar o limită.
- **Schimbul original.** Păstrăm cererea și răspunsul motorului împreună cu poziția și istoricul mutărilor, atât la succes, cât și la eșec. Dacă motorul este indisponibil, jucătorul poate reîncerca aceeași tură.

</details>

<details>
<summary><strong>Referințe — joc și analiză</strong></summary>

- [StockfishTransport](../../../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishTransport.java)
- [StockfishCoaching](../../../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java)
- [Testul modului adversar](../../../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/StockfishOpponentModeComponentTest.java)

</details>

## Suită de componente reproductibilă

| Întrebare | Verificare potrivită |
|---|---|
| Poate adversarul juca atunci când scorul este încă provizoriu? | Cazuri de componentă pentru mutări legale, expirate și ilegale |
| Pachetul Web compilat aplică același contract? | [Proba Stockfish pe Web](../../../../atf-tests/src/test/java/ro/atf/chess/web/stockfish/ChessWebStockfishTransportTest.java) cu pachetul compilat |
| Poate un proces Stockfish desktop să ofere indicii și analiză finală? | [Proba UCI nativă](../../../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/StockfishNativeTransportTest.java) cu un executabil verificat |
| Pachetul Android semnat se comportă la fel? | Verificări ale pachetului, cu dovezi separate pentru joc și analiză |

## Verificarea pachetului Android

Verificarea motorului din pachet refolosește pozițiile de referință din suita de componente. [Fluxul de release](../../../release/README.md) stabilește verdictul pachetului semnat și identitatea APK-ului.

## Cum măsurăm forța Lite

O probă alege adversarul de referință pentru un lot final separat. Ratingul este relativ la setările alese, iar raportul arată și incertitudinea și partidele neterminate.

```mermaid
flowchart LR
    accTitle: Cum folosește calibrarea Lite o probă
    accDescr: Fixăm întâi lotul și limitele. Proba alege ancora. Estimăm forța din partidele lotului final și raportăm separat partidele neterminate.
    A["Plan fixat"] -->|pregătește| B["Partide de probă"]
    B -->|aleg| C["Adversar de referință"]
    C -->|joacă| D["Lot final separat"]
    D -->|rezumă| E["Estimare și limite"]
```

<details>
<summary><strong>Legendă — Proba și lotul final</strong></summary>

- Declarăm dinainte ancorele și opțiunea de rezervă. Toate încercările intră în limita de partide. Dacă refacem planul, îl fixăm înaintea noii măsurări.
- Jucăm ambele culori. La calculul incertitudinii, păstrăm împreună pozițiile de start înrudite chiar dacă au etichete de deschidere diferite.
- Consemnăm partidele oprite la limită ca neterminate. Un scor maxim sau minim poate lăsa estimarea fără o valoare finită. O afirmație despre progresul unui candidat cere [partide pereche pe poziții rezervate](../../hard-ab-elo.md).

</details>

<details>
<summary><strong>Referințe — planul de calibrare și ratingul</strong></summary>

- [Politica de calibrare Lite](../../../../atf-tests/src/test/resources/lite-opponent-calibration.yaml)
- [LiteOpponentLeague](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentLeague.java)
- [LiteLeagueEvidenceTest](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteLeagueEvidenceTest.java)

</details>

## Dovezi și livrare

[Indexul de dovezi al calibrării](../../../../artifacts/engine/calibration/README.md) duce la rezultatele consemnate. [Ghidul de admitere în arhivă](../puzzles/learning-archive.md) explică ce condiții trebuie să îndeplinească o partidă pentru studiu.

<details>
<summary><strong>Rulați suita Lite și rejucați o ligă arhivată</strong></summary>

Folosiți o cale externă nouă pentru raport. Furnizați pachetul Web compilat, colecția originală a ligii și executabilul desktop verificat pentru probele lor. Rulați fiecare selecție cu propriul raport Extent.

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=LiteOpponentSuite' `
  "-Dchess.stockfish.bundle=$site" "-Dchess.liteLeague=$collection" `
  "-Dchess.extent=$report"
mvn -o -B -ntp -pl atf-tests test '-Dtest=StockfishNativeTransportTest' `
  "-Dchess.stockfish.executable=$engine" "-Dchess.stockfish.receipts=$uci" `
  "-Dchess.extent=$nativeReport"
```

Importul ligii reia mutările legale originale și recalculează ratingul, intervalul și sensibilitatea la partidele neterminate. Păstrăm cu rezultatul planul, identitatea sursei, PGN-urile, schimburile brute cu motorul și raportul.

</details>
