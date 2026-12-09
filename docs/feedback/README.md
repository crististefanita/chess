# Feedback · Chess Lab

## Pe scurt

Registrul păstrează criterii neîndeplinite. Forța Native Hard este prima prioritate de dezvoltare; [prioritățile Hard](hard.md) dețin pașii ordonați. [Regulile RAG și documentație](../testing/documentation-lifecycle.md) separă navigarea de calificare.

[Ghidul tablei](../board/README.md) deține comportamentul produsului. [Stockfish Lite](stockfish-web.md) deține îndrumarea calculată, iar [paritatea platformelor](web-parity.md) deține acceptarea randării și ciclului de viață. Eșecurile istorice ale indiciilor Native nu devin defecte Stockfish prin schimbarea profesorului. Folosiți [dovezile fluxului deschiderilor](../board/openings.md#dovezi-pentru-fluxul-deschiderilor) pentru a diagnostica indiciul lecției și rejucarea la nivel JVM.

Capturile de browser și acceptarea pe platforme rămase sunt în [dovezile Web](web-parity.md#transport-web-și-dovezi).

## Priorități de verificare a produsului

Scorul din 100 ordonează criteriile după impactul asupra acceptării. Dosarele și testele responsabile decid închiderea.

| Prioritate | Zonă | Observație | Criteriu de închidere |
|---|---|---|---|
| P2 | Progres · upgrade Android · **88/100** | Proba progresului la upgrade semnat rămâne deschisă. | Păstrați ID-uri, soluții și puncte după upgrade și restart. |
| P2 | Probleme · focus TalkBack în opțiuni · **82/100** | Dovada vorbirii pentru focusul opțiunilor este încă incompletă. | Capturați traseul focusului din meniu în ambele limbi; componentele singure nu închid acceptarea vorbirii. |
| P2 | Android · gest Back predictiv · **80/100** | Anularea și reluarea necesită încă un emulator compatibil. | Verificați ambele trasee pe API 33+ cu dovezi originale ale ciclului de viață. |
| P2 | Calibrarea problemelor · numerele contractului actualizat · **78/100** | Numerele istorice ale celor patru profiluri folosesc traseul canonic. Cele 17 divergențe Lite auditate nu dovedesc probleme invalide, iar contractul material admite acum finaluri alternative sigure. | Fixați o nouă rulare a catalogului complet după schimbarea contractului, raportați prima mutare/traseul pe capitol și profil și comparați cu recepțiile imuabile 0.18.1. Înlocuiți numai obiective invalidate de analiza cu istoric exact; păstrați dificultatea, proveniența și regresia. |
| P2 | Calibrarea problemelor · **72/100** | Benzile dificultăților importate se suprapun. | Comparați încercările și timpul pe un lot amestecat înghețat separat. |

## Verificarea livrării

| Prioritate | Zonă | Observație | Criteriu de închidere |
|---|---|---|---|
| P1 | CI · rularea în GitHub · **94/100** | [Workflow-ul](../../.github/workflows/chess-components.yml) definește două joburi cu dovezi separate. Prima execuție pentru ramurile de integrare rămâne de verificat. | Păstrați pentru fiecare ediție ambele joburi reușite, SHA-ul executat, Extent și XML-urile Surefire. |
| P2 | Android · rularea curentă pe API 28 · **87/100** | Dosarul semnat 0.18.3 conține proba Game Review. Verificarea curentă are nevoie de acces ADB la dispozitivul rezervat. | Rulați [Game Review pe APK-ul calificat](../testing/android/apk-review.md) și păstrați recepția, amprenta APK-ului și observația după restart. |

## Responsabilitatea diagnosticelor

[Lecțiile transferabile](hard-learning.md) rămân deschise. [Referința diagnosticelor Native](../testing/native-diagnostics.md) definește procedura de rejucare și verificarea cu oracol. Criteriile curente rămân la proprietari; reparațiile încheiate sunt explicate prin contractul tehnic și dovezile originale.

Folosiți [protocolul schimbării testelor](../testing/README.md#schimbarea-testelor-față-de-o-bază-git) înainte de modificarea unui contract de test existent. O componentă eșuată, o recepție parțială sau un scor de probleme mai bun nu închide criterii de forță sau platformă.
