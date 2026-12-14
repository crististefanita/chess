# Verificări Android

## Pe scurt

Porniți de la comportamentul modificat. Folosiți componentele JVM pentru reguli portabile sau logica adaptorului. Folosiți aplicația instalată când împachetarea, randarea, accesibilitatea sau o tranziție între procese fac parte din contract.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alegerea dovezii JVM sau Android
    accDescr: Componentele JVM verifică regulile portabile. APK-ul instalat produce recepțiile originale de pe dispozitiv.
    Change["Schimbare"] -->|logică| JVM["JVM"]
    Change -->|aparat| APK["APK"]
    JVM -->|testează| JUnit["JUnit"]
    APK -->|scrie| Receipt["Recepție"]
```

<details>
<summary><strong>Legendă — alegeți unde observați rezultatul</strong></summary>

- JVM poate verifica rutarea Stockfish în adaptorul Android și transportul UCI al procesului fără emulator.
- Instrumentarea observă buildul instalat, capturează ecranul și dovedește tranzițiile din ciclul de viață cu ID-urile proceselor.
- Publicatorul Extent verifică și importă recepțiile originale. Calificarea ediției le leagă de candidatul semnat și ID-ul rulării.

</details>

<details>
<summary><strong>Referințe — adaptor, executor și publicator</strong></summary>

- [AndroidStockfishCoachingTest](../../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/AndroidStockfishCoachingTest.java)
- [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java)
- [AndroidSanityPublication](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

## Alegeți ghidul Android

| Ghid | Dovezi de păstrat |
|---|---|
| 📦 [Build Android](../../../android/app/README.md#build-și-verificare) | Identitatea APK-ului și rezultatul Gradle sau lint. |
| 🧪 [Sanity Android](sanity.md) | Fazele selectate, ID-ul rulării și observațiile originale pentru tablă, analiză sau TalkBack. |
| 📐 [Probe de redare](android-replay.md) | Viewportul, scara textului, limba, dreptunghiurile și starea focusului sau a cursorului. |
| ♟️ [Analiza partidei în APK](apk-review.md) | APK-ul candidat, recepțiile de pregătire și reluare, capturile și raportul Extent. |
| 🔄 [Upgrade semnat](progress-upgrade.md) | Identitatea ambelor APK-uri și starea înainte și după instalarea peste versiunea existentă. |
| 🛡️ [Politica dovezilor UI](ui-promotion.md) | Domeniile selectate prin diff-ul Git și identitățile de rulare pentru promovare. |

Folosiți [matricea executabilă](../../../atf-tests/test-matrix.md) pentru selectorul JVM, [strategia de testare](../ATF_TestingStrategy.md) pentru nivelul de observare și [dovezile publicate](../../../artifacts/releases/README.md) pentru rezultatele păstrate.
