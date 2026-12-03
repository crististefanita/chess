# Feedback · Chess Lab

## Pe scurt

Registrul păstrează criterii neîndeplinite. Forța Native Hard este prima prioritate de dezvoltare; [prioritățile Hard](hard.md) dețin pașii ordonați. [Regulile RAG și documentație](../testing/documentation-lifecycle.md) separă navigarea de calificare.

[Ghidul tablei](../board/README.md) deține comportamentul produsului. [Stockfish Lite](stockfish-web.md) deține îndrumarea calculată, iar [paritatea platformelor](web-parity.md) deține acceptarea randării și ciclului de viață. Eșecurile istorice ale indiciilor Native nu devin defecte Stockfish prin schimbarea profesorului.

## Priorități de release și documentație

| Prioritate | Zonă | Observație | Criteriu de închidere |
|---|---|---|---|
| P2 | Guvernanță · mecanisme comune | Governance Kit este deja fixat, dar verificările importurilor, Markdown și XML încă păstrează parsare generică independentă. | Deleagă mecanismele publicației comune calificate, păstrează limitele și politica legendelor Chess, precum și selectorii nativi originali și dovezile auditate de respingere/reparare în ambele ediții ale documentației. |
| P2 | Verificare · proprietarii scenariilor rămase | Cititorul de recepții Node are propriul pachet de audit. Adaptoarele browser și JVM încă folosesc descoperirea rădăcinii și ajutoare specifice rulării. | Extrage următorul domeniu coerent cu aceiași selectori, aceleași dovezi native și același comportament la intrări opționale. Păstrează adaptoarele până migrează ultimul consumator. |

## Priorități de verificare a produsului

| Prioritate | Zonă | Observație | Criteriu de închidere |
|---|---|---|---|
| P2 | Probleme · focus TalkBack în opțiuni | Dovada vorbirii pentru focusul opțiunilor este încă incompletă. | Capturați traseul focusului din meniu în ambele limbi; componentele singure nu închid acceptarea vorbirii. |
| P2 | Android · gest Back predictiv | Anularea și reluarea necesită încă un emulator compatibil. | Verificați ambele trasee pe API 33+ cu dovezi originale ale ciclului de viață. |
| P2 | Progres · upgrade Android | Proba progresului la upgrade semnat rămâne deschisă. | Păstrați ID-uri, soluții și puncte după upgrade și restart. |
| P2 | Calibrarea problemelor | Benzile dificultăților importate se suprapun. | Comparați încercările și timpul pe un lot amestecat înghețat separat. |

| P2 | Calibrarea problemelor · numerele contractului actualizat | Numerele istorice ale celor patru profiluri folosesc traseul canonic. Cele 17 divergențe Lite auditate nu dovedesc probleme invalide, iar contractul material admite acum finaluri alternative sigure. | Fixați o nouă rulare a catalogului complet după schimbarea contractului, raportați prima mutare/traseul pe capitol și profil și comparați cu recepțiile imuabile 0.18.1. Înlocuiți numai obiective invalidate de analiza cu istoric exact; păstrați dificultatea, proveniența și regresia. |

## Responsabilitatea diagnosticelor

[Lecțiile transferabile](hard-learning.md) rămân deschise. [Referința diagnosticelor Native](../testing/native-diagnostics.md) păstrează cazurile legate de sursă fără a deveni un al doilea backlog. Criteriile curente rămân la proprietari; reparațiile încheiate sunt explicate prin contractul tehnic și dovezile originale.

Folosiți [protocolul schimbării testelor](../testing/README.md#schimbarea-testelor-față-de-o-bază-git) înainte de modificarea unui contract de test existent. O componentă eșuată, o recepție parțială sau un scor de probleme mai bun nu închide criterii de forță sau platformă.


<details>
<summary>Referințe diagnostice păstrate</summary>

<a id="registrul-diagnostic-native-păstrat"></a>
- [Registrul diagnostic Native păstrat](../testing/native-diagnostics.md#registrul-diagnostic-native-păstrat)

<a id="replici-adverse-slabe-în-indiciile-publice"></a>
- [Replici adverse slabe în indiciile publice](../testing/native-diagnostics.md#replici-adverse-slabe-în-indiciile-publice)

<a id="calibrarea-analizei-complete-pe-corpusul-admis"></a>
- [Calibrarea analizei complete pe corpusul admis](../testing/native-diagnostics.md#calibrarea-analizei-complete-pe-corpusul-admis)

<a id="constatările-partidelor-complete-păstrate-ca-ținte-de-componentă"></a>
- [Constatările partidelor complete păstrate ca ținte de componentă](../testing/native-diagnostics.md#constatările-partidelor-complete-păstrate-ca-ținte-de-componentă)

<a id="dovezi-și-verificări-de-închidere"></a>
- [Dovezi și verificări de închidere](../testing/native-diagnostics.md#dovezi-și-verificări-de-închidere)

<a id="pierderi-native-din-partide-încheiate-și-martori-de-frontieră"></a>
- [Pierderi native din partide încheiate și martori de frontieră](../testing/native-diagnostics.md#pierderi-native-din-partide-încheiate-și-martori-de-frontieră)

<a id="dovada-tactică-și-liniile-afișate"></a>
- [Dovada tactică și liniile afișate](../testing/native-diagnostics.md#dovada-tactică-și-liniile-afișate)

<a id="audit-nou-de-deschidere-după-reparația-franceză"></a>
- [Audit nou de deschidere după reparația franceză](../testing/native-diagnostics.md#audit-nou-de-deschidere-după-reparația-franceză)

<a id="scoțiană-șah-câștigător-și-mat-advers"></a>
- [Scoțiană șah câștigător și mat advers](../testing/native-diagnostics.md#scoțiană-șah-câștigător-și-mat-advers)

<a id="martorul-public-al-indiciului-nimzo"></a>
- [Martorul public al indiciului Nimzo](../testing/native-diagnostics.md#martorul-public-al-indiciului-nimzo)

<a id="auditul-indienei-regelui-după-corecția-nimzo"></a>
- [Auditul Indienei Regelui după corecția Nimzo](../testing/native-diagnostics.md#auditul-indienei-regelui-după-corecția-nimzo)

<a id="închiderea-cursei-pionului-și-calibrarea-scorului"></a>
- [Închiderea cursei pionului și calibrarea scorului](../testing/native-diagnostics.md#închiderea-cursei-pionului-și-calibrarea-scorului)

</details>
