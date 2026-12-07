# Chess Lab 0.18.2 · Dovezi

## Pe scurt

Verificările de mai jos leagă APK-ul semnat de sursă și de recepțiile originale. Descarcă rapoartele Extent HTML pentru a consulta valorile așteptate, observațiile și verdictele.

| Dovadă | Ce s-a verificat |
| --- | --- |
| [Componente](components.html) | 887 cazuri JVM, cu recepțiile suitei originale și pachetul Web construit din aceeași sursă. |
| [Android](android-game-review.html) | 30 aserțiuni pe API 28, pe APK-ul exact, inclusiv repornirea procesului. |
| [Web compact EN și RO](web/compact.html) · [Recepții](web/compact-receipts.zip) | Meniu, tablă, navigarea în Deschideri și Analiză, la 360 × 640 și font 130%. |
| [Calificare](qualification.json) · [Verdict](qualification-gate.txt) · [Build](build-artifact.json) | Commit, APK semnat, execuție și rezultate. |
| [Publicare](github-release.json) · [HTTP public](public-download.json) · [API autentificat](distribution-verification.json) | Identitatea asset-ului, ruta de descărcare și integritatea binarului complet. |
| [RAG](rag.txt) · [Plan](governance/rag-plan.yaml) · [Reconciliere](governance/rag-evidence.txt) · [LangGraph](governance/langgraph-resume.json) | Selectorii, execuția exactă și recepțiile originale reconciliate. |
| [Revizuirea Git](governance/test-changes.html) · [Testul de versiune](governance/test-changes-proof.html) · [Preflight](governance/preflight.txt) | Cele patru fișiere de versiune și verificările obligatorii. |
| [Lint](android/lint.html) · [Continuitatea semnării](android/signing-continuity.json) · [Execuția Android](game-review-execution.json) | Compatibilitate API, certificat și execuții originale. |
| [Execuție GitHub Actions](https://github.com/crististefanita/chess/actions/runs/47799475399) · [Receipt](governance/component-execution.json) | Suita completă a rulat pe GitHub Actions, pe commitul care a produs APK-ul semnat. |

## Verificarea publicării

- [Rutele README din main și main_RO](publication/readme-routes.json), [descărcarea API autentificată](distribution-verification.json) și [descărcarea din Browser MCP](publication/browser-download.json) confirmă același APK complet.
- [Paritate EN/RO](governance/documentation-pair.txt) · [Guvernanță EN](governance/documentation-en.html) · [Guvernanță RO](governance/documentation-ro.html).
- [Retenție](publication/retention.json) confirmă ediția disponibilă pe GitHub și arhivarea ediției precedente.

## Reluare offline

Folosește [inventarul](receipt-archives.json) și arhivele originale. APK-ul este disponibil în [pagina ediției](../README.md). [Procedura de release](../../../docs/release/README.md) descrie ordinea verificărilor.

- [Componente](component-receipts.zip) · [Android](native-receipts.zip) · [Preflight](governance/preflight-receipts.zip) · [RAG](governance/rag-receipts.zip)
