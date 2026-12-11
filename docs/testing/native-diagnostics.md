# Diagnosticul Native Hard

Folosiți procedura pentru a investiga o decizie a motorului Native Hard curent. Verificați [criteriile deschise](../feedback/hard.md) și urmați [protocolul partidelor pereche](hard-ab-elo.md) pentru forța de joc.

## Reproducerea deciziei

1. Rejucați prefixul legal cu starea repetărilor și a drepturilor de joc. Înghețați sursa, politica efectivă, ordinea rădăcinilor, cache-ul și bugetul total al comparației.
2. Urmăriți mutarea jucată și o alternativă la același orizont. Notați dacă replica relevantă a fost generată, vizitată, întreruptă sau încheiată. Păstrați fereastra, limita, varianta principală și costul.
3. Pentru o ipoteză de evaluare, comparați întâi aceleași poziții finale încheiate. Pentru ordonare, schimbați numai ordinea și măsurați ce comparații se încheie în bugetul inițial.

## Frontiera Native de recaptură

Fie `s` starea după ultima mutare legală `m` și `q` destinația ei. Predicatul `P(s,m)` cere o țintă ocupată a capturii și o parte la replică aflată în afara șahului. Raza pe coloana regelui trebuie să conțină regele și calul aliați, urmați de un turn sau o damă adversă, fără piese interpuse.

Examinați cel mult o semimutare din `R(s,q)` și taxați vizitele din bugetul inițial. Păstrați orizontul nominal în raport. Memorați scorul exact al recapturii cu `q` în cheie. O frunză obișnuită are cheie fără țintă. [Definițiile frontierei](../board/ai-quality.md#frontiera-căutării-și-evaluarea-schimburilor)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Frontiera Native de recaptură
    accDescr: Predicatul de legare selectează recapturile legale, iar bugetul rămas determină dacă iterația se încheie.
    Horizon["Orizont h"] -->|verifică| Pin{"Declanșator P?"}
    Pin -->|nu| Leaf["Frunză obișnuită"]
    Pin -->|da| Capture["Recapturi pe q"]
    Capture -->|taxează vizite| Complete{"Complet?"}
    Complete -->|da| Bound["Scor sau limită"]
    Complete -->|nu| Last["Ultima iterație"]
```

<details>
<summary><strong>Legendă — domeniu, buget și încheiere</strong></summary>

- **Predicatul P** verifică mutarea de captură, raza regelui și partea la replică.
- **Pătratul q** limitează semimutarea suplimentară la recapturile legale pe destinația capturii.
- **Cache-ul exact** împarte capacitatea configurată între frontieră și frunzele obișnuite. O reutilizare consumă în continuare o vizită.
- **Încheierea comparației** stabilește ce poate păstra căutarea din bugetul comun.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [NativeHardFilePinTest.java](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardFilePinTest.java)
- [NativeHardQueenFileTest.java](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardQueenFileTest.java)

</details>

## Ordonarea la orizont comun

La H5, folosiți replica memorată pentru a ordona primele două niveluri după o mutare la rădăcină când partea la mutare are un cal legat pe coloana regelui. Verificați dacă replica apare între mutările legale generate. Dacă apare, căutați-o prima. Mutarea memorată nu furnizează scor sau limită.

Numărați o rădăcină doar după ce căutarea întoarce un scor sau o limită validă. Raportați pentru fiecare orizont totalul rădăcinilor legale și comparațiile încheiate. Tăierea produce o limită tipizată. La întrerupere, rămâne ultimul rezultat eligibil după regula de stabilitate existentă.

Calificați separat căutarea fixă și cea adaptivă, cu aceeași capacitate de cache. Verificați ambele culori, familii independente, controalele pentru turn și WDL la rece pentru alegerile schimbate. [Verificare executabilă](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierWitnessTest.java)

Pentru mutări la egalitate, recăutați fiecare mutare la aceeași adâncime, cu o fereastră completă proaspătă. Dacă egalitatea persistă, verificați adâncimea următoare în bugetul inițial. Confirmați o mutare doar când fiecare alternativă are scor exact sau o limită care dovedește că rămâne sub ea. Păstrați întreruperile și comparația ulterioară pe perechi. [Dovezile departajării](../../artifacts/engine/calibration/hard-root-ties.md)

Urmăriți captura instabilă de la frontieră până la replica legală, apoi rejucați întregul catalog înainte de comparația de forță pe perechi. [Studiul frontierei în Antrenament](../../artifacts/engine/calibration/hard-training-frontier.md)

Când extindeți ordonarea dincolo de predicatul legării, comparați costul aceluiași orizont înainte de a număra rădăcinile câștigate. Testați separat ordinea replicilor, ordinea rădăcinilor și rezerva de buget. Mutarea preferată oferă o informație de ordonare. Căutarea trebuie să dovedească scorul sau limita în fereastra curentă. [Selecția mutărilor în Stockfish 19](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/movepick.cpp)

## Oracol independent

Rulați căutări la rece, libere și forțate, pe istoricul exact la fiecare orizont fixat. Înregistrați identitatea motorului, opțiunile, adâncimea atinsă, WDL și linia legală. Un candidat cu acoperire incompletă sau mixtă rămâne necalificat. O pierdere mare cere atingerea pragului stabilit la ambele adâncimi.

Pentru o rădăcină, scorul așteptat este `E = pV + pR / 2`. Comparați două rădăcini forțate prin diferența scorurilor așteptate la fiecare orizont fix. Căutarea liberă oferă reperul pierderii absolute. Raportați cele două valori înainte de agregare.

Înghețați familiile independente, ambele culori, contraexemplele apropiate și apărările alternative înainte de reglaj. Notați alegerile și costul pe poziție înainte de verdict. Îmbunătățirea unei decizii și schimbarea măsurată a forței de joc trec prin porți distincte.

| Observație | Interpretare |
|---|---|
| Valoarea rădăcinii este aceeași la orizont comun, iar ultimele orizonturi complete diferă | Explicați alegerea prin încheierea căutării înainte de a modifica evaluarea. |
| Valoarea rădăcinii diferă la același orizont și același contract | Urmăriți prima replică legală, limită sau valoare de frunză care diferă. |
| Diferențele oracolului au semne opuse la adâncimile fixe | Păstrați cazul pentru diagnostic și calificați schimbarea pe martorii înghețați. |

## Transferul legării pe coloană

Rejucați [cazurile de geometrie pereche](../../atf-tests/src/test/resources/native-hard-file-pins.yaml) în ambele culori. Colecția acoperă legarea cu turn sau damă, regele în afara coloanei, o piesă interpusă, șahul și recaptura ilegală care expune regele celui care recapturează.

[Cazurile de decizie](../../atf-tests/src/test/resources/native-hard-file-pin-transfer.yaml) păstrează poziția legală, alternativa, replica și ambele faze ale oracolului la rece. Comparați politica activă cu proba în care este dezactivată, la același buget. Verificați mutarea, adâncimea și nodurile Advanced. Grupați culorile inversate și ramurile apropiate în familia de origine când verificați transferul independent.

Folosiți [familia independentă și martorii ei](../../atf-tests/src/test/resources/native-hard-independent-file-pins.yaml) pentru a reproduce confirmarea și explorarea. Un semn diferit între adâncimile oracolului rămâne o observație de diagnostic. Calificarea cere păstrarea fiecărui caz înghețat la ambele adâncimi.

## Schimbul la orizontul nominal

Stabiliți orizontul nominal înainte de a schimba evaluarea frunzei. Comparați aceleași rădăcini legale la adâncime comună, cu fereastră completă proaspătă și aceeași capacitate a cache-ului.

| Observație | Comparație necesară |
|---|---|
| Bugetele publică orizonturi diferite | Aliniați adâncimea și comparați rădăcinile încheiate și tipul de dovadă. |
| O captură încheie linia vizibilă | Rejucați replicile legale relevante. Comparați valoarea statică și o recaptură țintită, taxată la aceeași frontieră. |
| Rădăcina preferată se schimbă | Verificați fiecare nouă mutare aleasă cu Stockfish la H17/H19. Păstrați ambele culori, familiile independente, martorii de turn și paritatea Advanced. |

Legați FEN-ul, prefixul legal, tipul limitei și identitatea oracolului de [martorul de componentă](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeDutchFrontierTest.java). Dovada recapturii rămâne separată de varianta nominală. [Căutarea și liniștirea în Stockfish 19](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp)

Compară garda în interiorul fiecărui buget și bugetele în interiorul fiecărei revizii. Pentru mutări impuse la rădăcină, cu scor exact în aceeași poziție, notează `E = V + R/2` în miimi. Calculează separat `Δgardă = E(live) − E(reper)` și `Δbuget = E(adaptiv) − E(fix)` la H17 și H19. Schimbarea unei replici ulterioare sub aceeași mutare publicată nu este suficientă pentru a trece poarta pe poziții.

Pentru două replici din același nod, compară scorurile exacte la H5 în fereastră completă și exprimă frunza din perspectiva apărătorului. Când rândul trece la cealaltă culoare, folosește `1000 − E` pentru WDL și schimbă semnul centipawnilor. Căutarea nouă din frunză poate descoperi un orizont mai scurt sau altă continuare. Rezultatul replicii impuse în nodul părinte este comparația de referință pentru ordonare. [Componenta H5](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardHorizonReplyTest.java)

## Dovezi executabile

| Ce se verifică | Responsabil |
|---|---|
| Istoricul jucat, oracolul original la rece și contraexemplul de legalitate | [Componenta martorilor din partide noi](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/league/NativeHardLiveGameTest.java) |
| Activarea legării, recapturile legale și dovezile la buget fix | [Componenta legării pe coloană](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardFilePinTest.java) |
| Cheia recapturii, vizita taxată și scorurile la orizont comun | [Componenta căutării cu legare de damă](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardQueenFileTest.java) |
| Intrările portabile, acoperirea incompletă a oracolului și apărările la frontieră | [Componenta diagnosticelor Native](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/evidence/NativeHardDiagnosticTest.java) |
| Ramurile de recaptură, criteriul de la rădăcină și contraexemplele în ambele culori | [Martorul frontierei schimbului](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeDutchFrontierTest.java) |
| Activări noi ale gărzii, WDL în ambele culori, efectul bugetului și martorii de turn | [Componenta de transfer a recapturii](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardRecaptureTransferTest.java) |
| Poziția candidatului, comenzile și rezultatul exact reprodus | [Ciclul documentației](documentation-lifecycle.md) |

Folosiți selectorul componentei pentru un raport Extent auditabil. Benchmarkul opțional raportează fiecare ID și observație pe baza intrărilor executabile. Păstrați cel mai mic istoric reproductibil și recepția originală lângă testul responsabil. Fișele individuale rămân în datele testelor.
