# Artefacte de raportare

## Pe scurt

[Fluxul de componente](../.github/workflows/chess-components.yml) salvează împreună raportul Extent, recipisa rulării și rezultatele native JUnit în `artifacts/runs`.

[Controlul comun pentru rapoarte](../.github/workflows/report-artifacts.yml) verifică destinațiile din [profilul proiectului](../config/atf-report-artifacts.json).

- [Edițiile publicate](releases/README.md) păstrează catalogul și dosarele de calificare pe versiuni.
- [Dovezile bibliotecii Reporting](reporting-j34/README.md) păstrează verificarea de acceptare în Chess.
- Copia locală verificată folosește `artifacts/published`. Inventarul și APK-ul aparțin checkoutului de sincronizare.

- [Ediția arhivată 0.18.3](archived-releases/0.18.3/README.md)
