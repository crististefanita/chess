# Stockfish Lite · criterii deschise de îndrumare și livrare

## Pe scurt

[Contractul furnizorului](../../web/stockfish.md) deține identitatea Lite, MultiPV complet, perspectiva scorului, anularea și analiza salvată. [Recuperarea Android](../testing/android/apk-review.md) deține replay-ul durabil al analizei; [dovezile ediției](../../release/0.18.1/reports/README.md) dețin rezultatele livrării semnate. Comportamentul implementat și recepțiile edițiilor nu se repetă ca sarcini deschise.

Native Hard este un adversar separat. [Prioritățile Hard](hard.md) dețin forța lui de joc; schimbarea profesorului sau calibrarea Lite nu măsoară Elo Native.

## Lucrul rămas în ordinea priorității

| Prioritate | Lacună | Dovada închiderii |
|---|---|---|
| P1 | Completarea îndrumării exacte | Reproduceți indiciile/analizele Advanced incomplete cu contextele originale, limita brută și motivul opririi. Completați îndrumarea exactă fără a transforma un bestmove nescoreat în evaluare. Disponibilitatea adversarului nu este admitere la învățare. [Limitele originale](../testing/engine/calibration/current-profile-calibration.md#eșecurile-colectorului-și-continuarea-tehnică) |
| P1 | Calibrarea calității Lite | Comparați contexte independente și sacrificii/recapturi cu un profesor mai puternic identificat separat. Păstrați diferențele CP/mat/WDL, configurația și incertitudinea; dimensiunea pachetului nu înseamnă forță Full sau Elo Native. |
| P2 | Matricea ciclului de viață și randării | Completați rotația RO/EN la text mărit, restaurarea replay-ului deschis și anularea/restartul pe APK-ul semnat identificat și bundle-ul Web servit. Componentele își păstrează domeniul propriu. |
| P2 | Calificare · intrarea în replay | Mutați fixture-ul YAML de randare păstrat în compatibilitatea componentelor Android. Acceptarea release-ului rămâne pe intrările curente ale utilizatorului și Why, cu aceleași negative de proveniență; fixture-ul nu demonstrează o rută curentă de îndrumare. |

## Închidere și dovezi

Închideți doar criteriul demonstrat de rularea legată de sursă. Păstrați eșecurile brute și recepțiile originale; o rută de restart reparată nu completează altă cerere de scor. [Responsabilitatea calibrării](../testing/engine/calibration/four-profile-calibration.md) separă disponibilitatea, ratingul relativ și admiterea la învățare.

Păstrați buildurile și Extent auditabil în `C:\work\sah`. [Ciclul documentației](../testing/documentation-lifecycle.md) guvernează căile istorice și recepțiile încheiate. [Procesul de release](../release/README.md#calificare-și-publicare) rămâne proprietarul promovării și descărcării.
