# Chess Lab 0.18.0 · Dovezi

## Pe scurt

Pachetul Android semnat include Stockfish Lite ca adversar selectabil. Ambele opriri originale Catalană/Petroff întorc mutări legale fără scor inventat. Analiza exactă rămâne un contract separat.

## Acceptare

| Dovadă | Rezultat și domeniu |
|---|---|
| [Componente](components.html) | 807 trecute, zero omise; comportament comun, Web compilat, motor real pe gazdă și negative pe fixture-uri. |
| [Guvernanță EN](governance.html) · [RO](governance-ro.html) | 57 și 56 trecute; reguli documentare/release, negative pe recepții brute și ierarhia informativă Extent. |
| [Verificări finale EN](publication-governance.html) · [Documente RO](publication-documents-ro.html) | 63 și 18 trecute după recepțiile descărcării; repetări selectate de guvernanță și negative pentru livrarea locală. |
| [Stockfish Android](android-stockfish.html) | 37 verificări de analiză exactă plus 8 de adversar în cele două contexte originale. |
| [Game Review Android](android-game-review.html) | 30 aserțiuni, inclusiv restart real de proces, pe API 28 și APK-ul semnat exact. |
| [Rapoarte randate](report-render.html) | HTML real deschis în Chromium; capturile și verificările așteptat/observat rămân incluse. |
| [Fiabilitate/calibrare Lite anterioară](lite-reliability.html) | Studiu suport cu 53 verificări; jocurile Web/WASM originale și ratingul relativ la configurație nu devin măsurare Android sau Elo Native nou. |

## Proveniență și reluare

Producătorul APK este `c2be15f62c0132ff4b946b44a8b16a6c428db1fd`. Intrările componentelor sunt `b3b5da87dcc23d02586bcee5591864e2a872406e`; calificatorul corectat este `b55b36da4c41c089ce99bdfd68d39ecbd576fa87`. Sursele aplicației și instrumentării native sunt identice; commiturile ulterioare repară compatibilitatea test/audit și cititorul raportului. Recepțiile originale păstrează identitățile reale.

- [Calificare](qualification.json) · [Build](build-artifact.json) · [Continuitatea semnării](signing-transition.json)
- [Execuție Game Review](game-review-execution.json) · [Execuție Stockfish](stockfish-execution.json) · [Execuție guvernanță](governance-execution.json)
- [Arhivele recepțiilor originale](receipt-archives.json): [XML](component-receipts.zip) și [recepțiile native](native-receipts.zip) permit reluare offline independentă; capturile incluse se citesc în Extent.
- [RAG](rag.txt) · [Poarta de calificare](qualification-gate.txt) · [Procesul de release](../../../docs/release/README.md)

## Descărcare și retenție

Ruta din README-ul principal a trecut [descărcarea reală în Chromium](browser-download.html), [HTTP public](public-download.json) și [API autentificat](distribution-verification.json). Fiecare fișier complet coincide cu APK-ul calificat; CRC ZIP este verificat. [Recepția browserului](browser-download.json) păstrează numele fișierului și identitatea browserului. Catalogul păstrează ediția curentă și 0.17.1 pentru comparație offline; GitHub păstrează release-ul curent. Tentativele eșuate originale și uneltele de lucru rămân în afara Git sub `C:\work\sah`, în `.studii/release-0.18.0`.
