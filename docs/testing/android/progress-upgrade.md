# Verificarea progresului salvat pe Android

## Pe scurt

Progresul urmează ID-urile capitolelor și problemelor când se schimbă catalogul. Porniți de la testele de stocare. Instalarea peste versiunea anterioară verifică dacă APK-ul nou deschide starea reală de pe disc. [Contractul progresului](../README.md#progresul-problemelor) · [Calificarea ediției](../../release/README.md#calificare-și-publicare)

## Alegerea componentei

- `QuestStoreTest#trainingExpansionRestoresAnExistingCursorAndAwardById` verifică ID-ul memorat, marcajul și punctele după extinderea catalogului.
- `QuestStoreTest#restoresLegacyPliesAndMigratesOnlyTheSelectedQuest` verifică migrarea checkpointului și păstrarea înregistrărilor vecine.
- `QuestStoreTest#aRejectedFinishDoesNotPublishPartialProgressOrRewards` verifică refuzul scrierii. `QuestStoreTest#intermezzoKeepsItsCursorAndOnlyAwardsTheFirstCompletion` verifică punctajul la repetarea problemei. [Testele de stocare](../../../atf-tests/src/test/java/ro/atf/chess/QuestStoreTest.java)

## Proba de upgrade semnat

Rezervați un emulator curat și pregătiți APK-ul publicat și candidatul. Instalarea peste versiunea anterioară folosește același ID de aplicație și același certificat de semnare. Păstrați identitatea ambelor binare cu măsurătorile.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: Compararea progresului la upgrade-ul semnat
    accDescr: APK-ul publicat salvează profilul, candidatul se instalează peste același pachet și restaurează starea după ID-ul problemei.
    participant A as APK publicat
    participant D as Date Android
    participant B as APK candidat
    A->>D: Salvați profilul și notați starea inițială
    Note over A,D: Notați timpul instalării inițiale, versiunea și PID-ul
    Note over A,D: Opriți procesul vechi înainte de upgrade
    Note over D,B: Instalați candidatul cu adb install -r
    B->>D: Citiți datele aceluiași pachet dintr-un proces nou
    D-->>B: Restaurați progresul și cursorul după ID
    Note over D,B: Comparați versiunea și PID-ul cu instalarea inițială
```

<details>
<summary><strong>Legendă — identitate, catalog și observații exacte</strong></summary>

- **Instalare.** Verificați codul versiunii candidate, timpul inițial de instalare și PID-urile distincte. Repornirea aceluiași APK măsoară recuperarea procesului. Instalarea curată măsoară inițializarea.
- **Înainte și după.** Comparați ID-urile curente și rezolvate, pozițiile în YAML, punctele, seria, încercarea asistată, cursorul și apărarea în așteptare. Includeți un capitol complet dacă se schimbă catalogul. Verificați **Următoarea** după restaurare.
- **Catalog schimbat.** Un ID existent își păstrează cursorul chiar dacă se schimbă rangul. Dacă ID-ul a dispărut, stocarea preferă capitolul lui când acesta mai există și alege prima problemă nerezolvată din ordinea selectată sau prima intrare dacă toate sunt rezolvate. Fără ID salvat, pornește de la prima intrare.
- **Dovezi.** Păstrați observațiile originale cu identitățile APK-ului și ale proceselor. Instalarea peste versiunea semnată, cu restaurare observată, îndeplinește [criteriul din feedback](../../feedback/README.md#priorități-de-verificare-a-produsului).

</details>

<details>
<summary><strong>Referințe — starea restaurată și cazurile de regresie</strong></summary>

- [QuestStore.java](../../../chess-core/src/main/java/ro/atf/chess/QuestStore.java) · [QuestProgress.java](../../../chess-core/src/main/java/ro/atf/chess/QuestProgress.java)
- [QuestStoreTest.java](../../../atf-tests/src/test/java/ro/atf/chess/QuestStoreTest.java)

</details>

## Note istorice de upgrade

<details>
<summary><strong>Dovezile 0.9.0 → 0.10.0 consemnate în ghidul inițial</strong></summary>

- La upgrade-ul de la 0.9.0 la 0.10.0, problema `mate-008` s-a redeschis la `23/500`, cu două rezolvări și 20 de puncte. În vechiul catalog avea rangul 3.
- Faza Android pentru restartul aceleiași versiuni verifică rangul 3 pentru datele pregătite în acea versiune. O probă de upgrade verifică ID-ul memorat și rangul lui din noul YAML.

Pe API 28, un profil de probă salvat de 0.9.0 a păstrat după upgrade 105 ID-uri rezolvate, 1.072 de puncte, seria de trei, încercarea asistată și mutarea finală salvată. La prima deschidere, Mat în 3 a executat a doua apărare restantă și a ținut **Următoarea** blocată până la mat.

- Verificați și un capitol de mat completat anterior. `mate-129`, `mate2-024nn` și `mate3-02YEp` rămân ultimele în capitolele lor, iar toate pozițiile noi din aceste capitole sunt înaintea lor.
- În APK-ul 0.10.0 publicat, Mat în 1 afișa `500/500` cu `102/500` rezolvate și **Următoarea** dezactivată. **Precedentă** deschidea problema de la `499/500`.

</details>
