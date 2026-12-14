# Chess Lab 0.18.3 · Dovezi

## Pe scurt

Rapoartele identifică APK-ul semnat, sursa și execuțiile originale. Deschideți HTML-ul Extent pentru valorile așteptate, observațiile și verdictele.

| Dovadă | Ce s-a verificat |
| --- | --- |
| [Componente](components.html) · [Execuție](governance/component-execution.json) · [GitHub Actions](https://github.com/crististefanita/chess/actions/runs/48136346407) | 891 cazuri JVM, inclusiv matul în una, două și trei mutări, anularea în timpul unei rafale și salvarea analizei complete. |
| [Android](android-game-review.html) · [Execuție](game-review-execution.json) · [Setările emulatorului](android/transition-settings.txt) | 30 aserțiuni pe API 28 și APK-ul exact, inclusiv repornirea procesului. |
| [Calificare](qualification.json) · [Verdict](qualification-gate.txt) · [Build](build-artifact.json) | Sursa, hashul APK-ului, identitatea execuției și rezultatele calificării. |
| [RAG](rag.txt) · [Plan](governance/rag-plan.yaml) · [Candidat](governance/rag-candidate.json) · [Reconciliere](governance/rag-evidence.txt) | Selectorii exacți și recepțiile originale ale suitelor, legate de candidatul semnat. |
| [Execuția controalelor](governance/test-changes-proof.html) · [Revizuire Git](governance/test-changes.html) · [Preflight](governance/preflight.txt) · [Paritate EN/RO](governance/documentation-pair.txt) | Suitele obligatorii, fișierele modificate și documentația pereche a candidatului. |
| [Lint](android/lint.html) · [Semnătura APK](android/apksigner.txt) · [Continuitatea semnării](android/signing-continuity.json) | Verificările buildului Android și certificatul păstrat din 0.18.2. |

## Verificarea publicării

- [Metadatele ediției GitHub](github-release.json) identifică tagul, ID-ul și hashul APK-ului.
- [HTTP public](public-download.json) · [API autentificat](distribution-verification.json) · [Rutele README din main și main_RO](publication/readme-routes.json).

## Reluare offline

- [Inventarul arhivelor](receipt-archives.json) · [Componente](component-receipts.zip) · [Android](native-receipts.zip) · [Preflight](governance/preflight-receipts.zip) · [RAG](governance/rag-receipts.zip)
- [Ediția și APK-ul semnat](../README.md) · [Procesul de release](../../../../docs/release/README.md)
