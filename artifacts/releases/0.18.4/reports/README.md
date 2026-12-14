# Chess Lab 0.18.4 · Dovezi

## Pe scurt

Rapoartele identifică APK-ul semnat, sursa lui și rulările originale din JVM, Android și browser.

| Dovadă | Ce verifică |
| --- | --- |
| [Componente](components.html) · [Execuție](governance/component-execution.json) | Acoperirea alegerilor salvate ale deschiderii, a regulilor comune și a comportamentului Web. |
| [Android](android-game-review.html) · [Execuție](game-review-execution.json) · [Setările emulatorului](android/transition-settings.txt) | Analiza partidei pe API 28 cu APK-ul semnat exact, inclusiv restaurarea după repornirea procesului. |
| [Browser](web/compact.html) | Meniul, tabla, deschiderile și Analiza partidei la 360×640 cu text la 130% în română și engleză. |
| [Calificare](qualification.json) · [Verdict](qualification-gate.txt) · [Build](build-artifact.json) | Revizia sursei, amprenta APK-ului, identitatea de semnare și rezultatul calificării. |
| [Revizie Git](governance/test-changes.html) · [Controale executate](governance/test-changes-proof.html) · [Preflight](governance/preflight.txt) · [Paritate EN/RO](governance/documentation-pair.txt) | Istoricul candidatului și verificarea celor două ediții. |
| [Lint](android/lint.html) · [Semnătura APK-ului](android/apksigner.txt) · [Context RAG](rag.txt) | Verificările buildului Android, semnatarul și verificările selectate pentru modificări. |

## Verificarea publicării

- [Metadatele ediției GitHub](github-release.json) · [Descărcarea publică a APK-ului](public-download.json) · [Descărcarea autentificată](distribution-verification.json) · [Rutele README din ambele ramuri](publication/readme-routes.json)

## Reluare offline

- [Inventarul arhivelor](receipt-archives.json) · [Componente](component-receipts.zip) · [Android](native-receipts.zip) · [Preflight](governance/preflight-receipts.zip) · [Browser](web/compact-receipts.zip)
- [Ediția și APK-ul semnat](../README.md) · [Procedura de publicare](../../../../docs/release/README.md)
