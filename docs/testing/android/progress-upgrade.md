# Verificarea progresului salvat pe Android

## Pe scurt

Progresul urmează ID-urile capitolelor și problemelor când se schimbă catalogul. Porniți de la testele de stocare. Instalarea peste versiunea anterioară verifică dacă APK-ul nou deschide starea reală de pe disc. [Contractul progresului](../README.md#progresul-problemelor) · [Calificarea ediției](../../release/README.md#calificare-și-publicare)

## Alegerea componentei

Caută ID-ul salvat în catalogul candidat înainte să compari rangul afișat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Selectarea problemei salvate într-un catalog schimbat
    accDescr: Păstrează ID-ul existent, alege prima intrare pentru un profil nou sau caută prima problemă nerezolvată în capitolul păstrat.
    Profile["Profil salvat"] -->|citește selecția| State{"ID salvat?"}
    State -->|lipsește| First["Prima intrare"]
    State -->|încă există| Existing["Aceeași problemă"]
    State -->|retras| Order["Capitol sau ordine"]
    Order -->|caută în ordine| Fallback["Problemă de rezervă"]
```

<details>
<summary><strong>Legendă — identitate stabilă, ordinea de rezervă și progres</strong></summary>

- ID-ul salvat, ID-urile rezolvate și punctele se citesc separat de ordinea de afișare din candidat. O problemă păstrată își reține checkpointul după ID chiar dacă o intrare nouă îi schimbă rangul.
- Pentru un ID retras, caută în capitolul lui dacă mai conține intrări. Altfel, folosește ordinea primită. Alege prima problemă nerezolvată sau, dacă toate sunt rezolvate, prima intrare din acea selecție.
- Fără ID memorat, selecția pornește de la prima intrare. Componentele exercită stocarea prin preferințe și fixture-uri. Proba semnată de mai jos observă persistența între două APK-uri.

</details>

<details>
<summary><strong>Referințe — selecție, stocare și cazuri de regresie</strong></summary>

- [QuestStore.java](../../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestStore.java) · [QuestProgress.java](../../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestProgress.java)
- [QuestStoreTest.java](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java)
- **ID păstrat la extinderea catalogului** · `trainingExpansionRestoresAnExistingCursorAndAwardById`
- **ID salvat retras** · `aRetiredTrainingIdFallsBackInsideItsChapter`
- **Checkpoint vechi** · `restoresLegacyPliesAndMigratesOnlyTheSelectedQuest`
- **Scriere refuzată sau soluție repetată** · `aRejectedFinishDoesNotPublishPartialProgressOrRewards` · `intermezzoKeepsItsCursorAndOnlyAwardsTheFirstCompletion`

</details>

| Caz | Observație așteptată |
| --- | --- |
| ID păstrat la extinderea catalogului | Marcajul și punctele rămân la același ID chiar dacă se schimbă rangul. |
| ID salvat retras | Prima problemă nerezolvată se caută în același capitol dacă acesta mai există. |
| Checkpoint vechi | Migrarea actualizează checkpointul selectat și păstrează înregistrările vecine. |
| Scriere refuzată sau soluție repetată | Scrierea refuzată nu publică progres sau puncte parțiale. Repetarea păstrează cursorul și acordă punctele o singură dată. |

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
- **Verificarea catalogului.** Notează rangul candidatului pentru ID-ul restaurat și compară poziția selectată cu intrarea din YAML.
- **Dovezi.** Păstrați observațiile originale cu identitățile APK-ului și ale proceselor. Instalarea peste versiunea semnată, cu restaurare observată, îndeplinește [criteriul din feedback](../../feedback/README.md#priorități-de-verificare-a-produsului).

</details>

<details>
<summary><strong>Referințe — starea restaurată și cazurile de regresie</strong></summary>

- [QuestStore.java](../../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestStore.java) · [QuestProgress.java](../../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestProgress.java)
- [QuestStoreTest.java](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java)

</details>

## Note istorice de upgrade

[Observațiile istorice pe Android](../../../artifacts/puzzles/progress-verification.md#observații-istorice-pe-android) consemnează instalarea peste versiunea veche. Folosește proba de upgrade semnat de mai sus pentru a califica o pereche curentă de APK-uri.
