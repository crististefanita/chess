# Verificări Android

## Pe scurt

Porniți de la comportamentul modificat. Folosiți componentele JVM pentru reguli portabile sau logica adaptorului. Colectați dovezi Android noi când împachetarea, randarea, accesibilitatea sau o tranziție între procese fac parte din contract.

| Ce verificați | Cu ce începeți | Ce dovadă păstrați |
|---|---|---|
| Împachetarea și compatibilitatea API | [Build Android](../../../android/app/README.md#build-și-verificare) | Identitatea APK-ului și rezultatul Gradle sau lint. |
| Tabla, analiza sau TalkBack | [Sanity Android](sanity.md) | Fazele selectate, ID-ul rulării și observațiile originale. |
| Dimensiunea, orientarea sau rotația redării | [Probe de redare](android-replay.md) | Viewportul, scara textului, limba, dreptunghiurile și starea focusului sau a cursorului. |
| Analiza partidei și repornirea procesului | [Analiza în APK](apk-review.md) | APK-ul candidat, recepțiile de pregătire și reluare, și raportul Extent. |
| Progresul salvat între versiuni | [Upgrade semnat](progress-upgrade.md) | Identitatea ambelor APK-uri și starea înainte și după instalarea peste versiunea existentă. |
| Promovarea după o schimbare UI | [Politica dovezilor UI](ui-promotion.md) | Domeniile selectate prin diff-ul Git și identitățile de rulare corespunzătoare. |

Folosiți [matricea executabilă](../../../atf-tests/test-matrix.md) pentru selectorul JVM, [strategia de testare](../ATF_TestingStrategy.md) pentru nivelul de observare și [dovezile publicate](../../../release/README.md) pentru rezultatele păstrate.
