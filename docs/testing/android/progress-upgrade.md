# Verificarea progresului salvat pe Android

## Pe scurt

Progresul urmează ID-urile capitolelor și problemelor când se schimbă catalogul. Porniți de la testele de stocare. Instalarea peste versiunea anterioară verifică dacă APK-ul nou deschide starea reală de pe disc. [Contractul progresului](../README.md#progresul-problemelor) · [Calificarea ediției](../../release/README.md#calificare-și-publicare)

## Alegerea componentei

- `QuestStoreTest#trainingExpansionRestoresAnExistingCursorAndAwardById` verifică ID-ul memorat, marcajul și punctele după extinderea catalogului.
- `QuestStoreTest#restoresLegacyPliesAndMigratesOnlyTheSelectedQuest` verifică migrarea checkpointului și păstrarea înregistrărilor vecine.
- `QuestStoreTest#aRejectedFinishDoesNotPublishPartialProgressOrRewards` verifică refuzul scrierii. `QuestStoreTest#intermezzoKeepsItsCursorAndOnlyAwardsTheFirstCompletion` verifică punctajul la repetarea problemei. [Testele de stocare](../../../atf-tests/src/test/java/ro/atf/chess/QuestStoreTest.java)

## Proba de upgrade semnat

1. Rezervați un emulator curat. Folosiți APK-ul publicat și candidatul cu același ID de aplicație și același certificat de semnare. Notați ambele versiuni și identitatea binarelor.
2. Instalați APK-ul publicat și creați un profil de test scurt. Notați ID-urile curente și rezolvate, pozițiile în catalogul YAML, punctele, seria, o încercare asistată și o apărare în așteptare. Includeți un capitol completat dacă s-a schimbat catalogul.
3. Opriți procesul. Instalați candidatul peste pachetul existent cu `adb install -r` și deschideți-l într-un proces nou. Verificați codul versiunii candidate, timpul inițial de instalare și PID-urile distincte. Căutați ID-ul memorat în catalogul nou și comparați punctele, cursorul, apărarea restantă și comanda **Următoarea**.
4. Păstrați observațiile originale, identitățile APK-ului și procesului, și valorile comparate. [Criteriul din feedback](../../feedback/README.md#priorități-de-verificare-a-produsului) se închide când un upgrade semnat păstrează starea observată. Instalarea curată și restartul aceluiași APK au dovezi proprii.

## Note istorice de upgrade

<details>
<summary><strong>Dovezile 0.9.0 → 0.10.0 consemnate în ghidul inițial</strong></summary>

- La upgrade-ul de la 0.9.0 la 0.10.0, problema `mate-008` s-a redeschis la `23/500`, cu două rezolvări și 20 de puncte. În vechiul catalog avea rangul 3.
- Faza Android pentru restartul aceleiași versiuni verifică rangul 3 pentru datele pregătite în acea versiune. O probă de upgrade verifică ID-ul memorat și rangul lui din noul YAML.

Pe API 28, un profil de probă salvat de 0.9.0 a păstrat după upgrade 105 ID-uri rezolvate, 1.072 de puncte, seria de trei, încercarea asistată și mutarea finală salvată. La prima deschidere, Mat în 3 a executat a doua apărare restantă și a ținut **Următoarea** blocată până la mat.

- Verificați și un capitol de mat completat anterior. `mate-129`, `mate2-024nn` și `mate3-02YEp` rămân ultimele în capitolele lor, iar toate pozițiile noi din aceste capitole sunt înaintea lor.
- În APK-ul 0.10.0 publicat, Mat în 1 afișa `500/500` cu `102/500` rezolvate și **Următoarea** dezactivată. **Precedentă** deschidea problema de la `499/500`.

</details>
