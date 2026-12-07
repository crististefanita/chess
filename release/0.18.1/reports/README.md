# Chess Lab 0.18.1 · Dovezi

## Pe scurt

Patchul semnat păstrează comparațiile Stockfish încheiate după restart real de proces și agregă analiza finală fără căutări suplimentare. Meniul, analiza și navigarea din Deschideri păstrează comenzile vizibile la text mărit.

Dovezile sunt grupate după scop. [Acceptare](#acceptare) duce la verificările executate, [Proveniență și audit offline](#proveniență-și-audit-offline) la recepțiile originale, iar [Publicare](#publicare) identifică livrarea APK-ului.

## Acceptare

Descărcați de pe GitHub raportul Extent relevant și deschideți fișierul HTML local. În **TEST BODY → Assertions** găsiți valoarea așteptată, valoarea observată și verdictul. Pentru verificarea identității sau reluarea offline, folosiți execuția asociată și arhiva recepțiilor originale.

| Dovadă | Rezultat și domeniu |
|---|---|
| [Componente](components.html) | 828 trecute, fără eșecuri sau omiteri; sursa aplicației înghețate păstrează identitatea originală. |
| [Guvernanță înainte de build](governance.html) | 61 trecute; reguli de documentație/release, revizuirea sursei și controale negative pentru recepții. |
| [Analiza partidei pe Android](android-game-review.html) | 30 de aserțiuni originale, inclusiv De ce și restaurare reală de proces pe API 28. |
| [Recuperarea analizei semnate](signed-review.html) | 23 de aserțiuni pe APK-ul exact: două comparații salvate înainte de întrerupere, prefix recuperat, căutări doar pentru sufix și agregare finală fără căutări noi. |
| [Analiza Stockfish compactă](android-analysis-compact.html) | 32 de aserțiuni, RO/EN la font 1,3, indicii istorice, pătrat maxim, navigare și restaurare în proces distinct. |
| [Reluarea compactă](android-replay-compact.html) | 12 aserțiuni, RO/EN la font 1,3. Rendererul YAML păstrat este pregătit explicit pentru compatibilitate; intrarea Stockfish actuală este verificată separat mai sus. |
| [Web servit](web/served-web.html) · [Manifest HTTP](web/served-web.json) | 47/47 fișiere publice curente corespund pachetului calificat, inclusiv worker, motor, WASM și licențe. |
| [Browser compact](web-compact.html) | 12 observații la 360 × 640 și text 130% în RO/EN; capturi MCP reale, navigare fixă și document fără depășiri. |
| [Controale negative ale instrumentării](android/instrumentation-components.html) | Aserțiunile native originale lipsă sau schimbate nu pot deveni PASS; indiciul afișat este legat de cohorta UCI originală validată. |
| [Guvernanță după publicare EN](publication-governance-en.html) · [RO](publication-governance-ro.html) | 34/34 trecute pe fiecare ramură, inclusiv parserul real, descărcările curente, ediția anterioară, revizuirea Git exactă și contractele Extent. |
| [Regresia promovării](governance/promotion-regression.html) · [controale negative noi](governance/promotion-updates.html) | 18 cazuri de regresie și 3 verificări focalizate trecute. Ordinea nativă și formatarea JSON rămân stricte; valorile schimbate și etapele mutate sunt respinse. |
| [Guvernanța cererii Web](web/web-request-governance.html) | 2 teste execută parserul real pe cererea curentă și pe cazuri LF/CRLF, rânduri suplimentare, duplicate și intrări incorecte. |

### Identitățile execuțiilor și probele înlocuitoare

| Dovadă | Ce conține |
|---|---|
| [Execuția preflight](governance-execution.json) · [probele înlocuitoare](governance.html.proof.html) | Baza Git revizuită, deciziile pentru testele schimbate și metodele înlocuitoare executate. |
| [Execuția analizei partidei](game-review-execution.json) · [execuția recuperării semnate](signed-review-execution.json) | Identitatea fazelor și a proceselor Android, inclusiv observația separată pe APK-ul semnat. |
| [Execuția analizei compacte](analysis-compact-execution.json) · [sursa instrumentelor](android/analysis-tool-source.json) · [execuția reluării](replay-compact-execution.json) | Identitatea probelor compacte Android și revizia instrumentelor de audit. |
| [Profilul Web](web/web-profile.json) · [echivalența sursei](web/web-source-equivalence.json) | Rezoluția și mărimea textului din browser, alături de legătura cu pachetul de producție servit. |
| [Execuția publicării](publication-governance-execution.json) · [proba EN](publication-governance-en.html.proof.html) · [proba RO](publication-governance-ro.html.proof.html) | Reviziile verificate la publicare și comparațiile din revizuirea Git pentru fiecare ediție. |

## Proveniență și audit offline

Producătorul aplicației este `7c71dc5e13eed97193732806634c0b4adb42686e`. Reviziile oracolelor native și instrumentelor de calificare sunt înregistrate separat în recepții. Intrările comune ale aplicației și simbolurile generate ale resurselor țintă sunt identice. [Continuitatea sursei](source-continuity.json) · [Calificare](qualification.json) · [Build](build-artifact.json) · [Continuitatea semnării](signing-transition.json)

Pachetul semnat exact păstrează certificatul anterior, codul 43, min API 26 și target API 36. [Execuția semnată originală](signed-review-execution.json) identifică APK-ul instalat și cele două procese reale. Studiile anterioare păstrează sursa și pachetul proprii, fără reetichetare drept această ediție.

- Citiți întâi rapoartele Extent autonome; capturile originale, valorile așteptate/efective și diagnosticul sunt incluse.
- Folosiți [inventarul arhivelor](receipt-archives.json) pentru reconciliere offline independentă: [XML JVM](component-receipts.zip), [recepții native](native-receipts.zip) și [observații browser](web-receipts.zip). APK-ul se descarcă separat din asset-ul ediției și furnizează `distribution.apk` la reluarea colecției semnate.
- [Recepția release-ului GitHub](github-release.json) consemnează tagul, commitul sursă și identitatea APK-ului publicat.
- [Poarta înainte de build](preflight-gate.txt) · [Poarta calificării](qualification-gate.txt) · [Procesul de release](../../../docs/release/README.md). Dosarul ediției păstrează dovezile acceptate.

## Publicare

Ruta README publicată a trecut [HTTP public](public-download.json), [API GitHub autentificat](distribution-verification.json) și [descărcarea reală MCP și inspecția rapoartelor](publication/browser-audit.html). Fiecare fișier complet corespunde APK-ului calificat și trece verificarea ZIP CRC. [Recepția browserului](publication/browser-download.json) distinge browserul anonim observat de API-ul autentificat.

[Recomandările RAG](rag.txt) păstrează domeniile afectate. Prima încercare Pages a respins un rând gol suplimentar înaintea publicării; cererea a fost corectată, iar parserul real are acum un test executabil de guvernanță. Arborele static calificat rămâne identic. Catalogul păstrează 0.18.0 numai pentru comparație offline.

[Identitățile execuțiilor de publicare](publication-governance-execution.json) păstrează separat sursele documentației/instrumentelor și amprentele probelor înlocuitoare. [Retenția](publication/retention.json) confirmă o singură ediție/etichetă GitHub curentă; asset-ul anterior și metadatele rămân recuperabile în afara proiectului.

[Rularea Pages reușită](https://github.com/crististefanita/chess/actions/runs/46317502470) a publicat același arbore static calificat după eroarea și timeoutul anterioare ale furnizorului. Rularea nouă a folosit identitatea main finală; reușita nu demonstrează cauza eșecurilor anterioare.
