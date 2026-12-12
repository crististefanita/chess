# Partide salvate și persistența analizei

## Pe scurt

Verificările JVM și Web au trecut în ambele ediții. Ele acoperă salvarea și redeschiderea partidei, precum și reluarea analizei de la ultima selecție sau comparație salvată.

| Domeniu | Comportament verificat |
|---|---|
| Salvare și redeschidere | Partida selectată și mutările ei revin din stocare. O scriere refuzată păstrează starea salvată anterior. Ordinea unei arhive cu index lipsă sau deteriorat se poate reface. |
| Restaurarea afișajului analizei | Un marcaj compatibil reface mutarea, linia și pasul. O selecție absentă sau indisponibilă folosește poziția de revenire prevăzută. |
| Reluarea calculului | Se cer doar comparațiile lipsă. Lucrul complet alcătuiește direct raportul. Un calcul depășit sau o scriere refuzată păstrează ultimul jurnal acceptat. |

Executat pe 12 decembrie 2026, pe reviziile de mai jos. Publicarea actualizează ghidurile și aceste dovezi.

| Ediție | Sursă | JVM | Web |
|---|---|---:|---:|
| Engleză | `66c485a182c1ceeacd539a32592ce469b387d2b1` | 62 trecute | 18 trecute |
| Română | `13111ce2ef8a8cf707cdb2c148948f5e9376cdd8` | 62 trecute | 18 trecute |

Arhiva păstrează rezultatele cazurilor Surefire, ieșirea Web în format TAP și datele execuției din fiecare ediție. Copiile publice omit proprietățile Java de execuție și scurtează căile locale. Rezultatele testelor sunt păstrate, iar manifestul leagă copiile de originale prin SHA-256.

Suitele JVM folosesc stocare și intrări de motor controlate. Cazurile Web rulează în Node cu date de test. Verificarea pe dispozitiv și acceptarea APK-ului semnat au o procedură proprie.

[Arhiva dovezilor](persistence-receipts.zip) · [Execuția testelor](../../docs/testing/execution/README.md#pe-scurt) · [Acceptarea APK-ului Android semnat](../../docs/testing/android/apk-review.md#calificarea-android-a-analizei-partidei)

**SHA-256** `cef1ad0a64131abc4d16ef26badec7a493bd52bfe713cf7a9d8ac4ab9c931aeb`
