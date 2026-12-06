# Feedback · Chess Lab

## Pe scurt

Registrul păstrează criterii neîndeplinite. Forța Native Hard este prima prioritate de dezvoltare; [prioritățile Hard](hard.md) dețin pașii ordonați. [Regulile RAG și documentație](../testing/documentation-lifecycle.md) separă navigarea de calificare.

[Ghidul tablei](../board/README.md) deține comportamentul produsului. [Stockfish Lite](stockfish-web.md) deține îndrumarea calculată, iar [paritatea platformelor](web-parity.md) deține acceptarea randării și ciclului de viață. Eșecurile istorice ale indiciilor Native nu devin defecte Stockfish prin schimbarea profesorului. Folosiți [dovezile fluxului deschiderilor](../board/openings.md#dovezi-pentru-fluxul-deschiderilor) pentru a diagnostica indiciul lecției și rejucarea la nivel JVM.

[Investigația runnerului Pages](web-parity.md#transport-web-și-dovezi) urmărește limita de timp a componentei separat de deploy-ul live.

## Priorități de verificare a produsului

| Prioritate | Zonă | Observație | Criteriu de închidere |
|---|---|---|---|
| P2 | Probleme · focus TalkBack în opțiuni | Dovada vorbirii pentru focusul opțiunilor este încă incompletă. | Capturați traseul focusului din meniu în ambele limbi; componentele singure nu închid acceptarea vorbirii. |
| P2 | Android · gest Back predictiv | Anularea și reluarea necesită încă un emulator compatibil. | Verificați ambele trasee pe API 33+ cu dovezi originale ale ciclului de viață. |
| P2 | Progres · upgrade Android | Proba progresului la upgrade semnat rămâne deschisă. | Păstrați ID-uri, soluții și puncte după upgrade și restart. |
| P2 | Calibrarea problemelor | Benzile dificultăților importate se suprapun. | Comparați încercările și timpul pe un lot amestecat înghețat separat. |
| P2 | Calibrarea problemelor · numerele contractului actualizat | Numerele istorice ale celor patru profiluri folosesc traseul canonic. Cele 17 divergențe Lite auditate nu dovedesc probleme invalide, iar contractul material admite acum finaluri alternative sigure. | Fixați o nouă rulare a catalogului complet după schimbarea contractului, raportați prima mutare/traseul pe capitol și profil și comparați cu recepțiile imuabile 0.18.1. Înlocuiți numai obiective invalidate de analiza cu istoric exact; păstrați dificultatea, proveniența și regresia. |

## Responsabilitatea diagnosticelor

[Lecțiile transferabile](hard-learning.md) rămân deschise. [Referința diagnosticelor Native](../testing/native-diagnostics.md) definește procedura de rejucare și verificarea cu oracol. Criteriile curente rămân la proprietari; reparațiile încheiate sunt explicate prin contractul tehnic și dovezile originale.

Folosiți [protocolul schimbării testelor](../testing/README.md#schimbarea-testelor-față-de-o-bază-git) înainte de modificarea unui contract de test existent. O componentă eșuată, o recepție parțială sau un scor de probleme mai bun nu închide criterii de forță sau platformă.
