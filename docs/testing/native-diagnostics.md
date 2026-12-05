# Diagnosticul Native Hard

Folosiți procedura pentru a investiga o decizie a motorului Native Hard curent. Verificați [criteriile deschise](../feedback/hard.md) și urmați [protocolul partidelor pereche](hard-ab-elo.md) pentru forța de joc.

## Reproducerea deciziei

1. Rejucați prefixul legal cu starea repetărilor și a drepturilor de joc. Înghețați sursa, politica efectivă, ordinea rădăcinilor, cache-ul și bugetul total al comparației.
2. Urmăriți mutarea jucată și o alternativă la același orizont. Notați dacă replica relevantă a fost generată, vizitată, întreruptă sau încheiată. Păstrați fereastra, limita, varianta principală și costul.
3. Pentru o ipoteză de evaluare, comparați întâi aceleași poziții finale încheiate. Pentru ordonare, schimbați numai ordinea și măsurați ce comparații se încheie în bugetul inițial.

Native Hard poate verifica o recaptură legală dincolo de orizont când o captură lasă un cal legat de rege de un turn sau de o damă pe aceeași coloană. Fiecare replică este taxată din bugetul curent. Replica suplimentară ajustează scorul la frontieră, iar varianta principală raportată își păstrează orizontul. Scorul care depinde de pătratul capturii anterioare ocolește cache-ul obișnuit al frunzelor.

## Oracol independent

Rulați căutări la rece, libere și forțate, pe istoricul exact la fiecare orizont fixat. Înregistrați identitatea motorului, opțiunile, adâncimea atinsă, WDL și linia legală. Un candidat cu acoperire incompletă sau mixtă rămâne necalificat. O pierdere mare cere atingerea pragului stabilit la ambele adâncimi.

Înghețați familiile independente, ambele culori, contraexemplele apropiate și apărările alternative înainte de reglaj. Notați alegerile și costul pe poziție înainte de verdict. Îmbunătățirea unei decizii și schimbarea măsurată a forței de joc trec prin porți distincte.

## Transferul legării pe coloană

Rejucați [cazurile de geometrie pereche](../../atf-tests/src/test/resources/native-hard-file-pins.yaml) în ambele culori. Colecția acoperă legarea cu turn sau damă, regele în afara coloanei, o piesă interpusă, șahul și recaptura ilegală care expune regele celui care recapturează.

[Cazurile de decizie](../../atf-tests/src/test/resources/native-hard-file-pin-transfer.yaml) păstrează poziția legală, alternativa, replica și ambele faze ale oracolului la rece. Comparați politica activă cu proba în care este dezactivată, la același buget. Verificați mutarea, adâncimea și nodurile Advanced. Grupați culorile inversate și ramurile apropiate în familia de origine când verificați transferul independent.

## Dovezi executabile

| Ce se verifică | Responsabil |
|---|---|
| Istoricul jucat, oracolul original la rece și contraexemplul de legalitate | [Componenta martorilor din partide noi](../../atf-tests/src/test/java/ro/atf/chess/NativeHardLiveGameTest.java) |
| Activarea legării, recapturile legale și dovezile la buget fix | [Componenta legării pe coloană](../../atf-tests/src/test/java/ro/atf/chess/NativeHardFilePinTest.java) |
| Intrările portabile, acoperirea incompletă a oracolului și apărările la frontieră | [Componenta diagnosticelor Native](../../atf-tests/src/test/java/ro/atf/chess/NativeHardDiagnosticTest.java) |
| Poziția candidatului, comenzile și rezultatul exact reprodus | [Ciclul documentației](documentation-lifecycle.md) |

Folosiți selectorul componentei pentru un raport Extent auditabil. Benchmarkul opțional raportează fiecare ID și observație pe baza intrărilor executabile. Păstrați cel mai mic istoric reproductibil și recepția originală lângă testul responsabil. Fișele individuale rămân în datele testelor.
