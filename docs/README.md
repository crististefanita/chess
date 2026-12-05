# Documentația Chess Lab

## Pe scurt

Porniți de la ghidul care răspunde întrebării. Verificați afirmațiile despre comportament în surse și în testele proiectului.

| Întrebare | Ghid |
|---|---|
| Cum se leagă motorul, aplicația și testele? | [Arhitectura Chess](../README.md#arhitectura-chess) · [Atlas de context](architecture.md) · [Motor și adaptoare](../web/README.md#motor-comun-și-adaptoare-de-platformă) · [Bibliotecile ATF](../lib/README.md) |
| Cum păstrez clare responsabilitățile și dependențele codului? | [Contractul de calitate a codului](code-quality.md) · [Harta ownerilor și testelor](architecture.md#harta-ownerilor-și-a-testelor) |
| Cum se joacă și cum se configurează problemele? | [Tabla și jocul](board/README.md) · [Catalogul](board/quest-curation.md) |
| Cum se măsoară adversarii AI și cum se interpretează analiza unei partide? | [Protocolul AI](board/ai-quality.md#control-la-fiecare-schimbare) · [Analiza partidei](board/game-review.md) · [Recuperarea analizei APK](testing/android/apk-review.md) |
| Ce trebuie verificat înaintea unei schimbări? | [Alegerea nivelului de testare](testing/README.md#alegerea-nivelului) · [Raportare Extent](testing/README.md#raportare-extent) |
| Cum se verifică o funcție pe Web și APK? | [Ghidul Web](../web/README.md) · [Matricea de paritate](../web/parity.md) |
| Cum pregătesc revizuirea unei ediții sau rulez instrumentele? | [Procesul de livrare](release/README.md#calificare-și-publicare) · [Instrumentele de release și LangGraph](../release-tools/README.md#pilotul-langgraph) · [Ediții publicate](../release/README.md) |
| Ce ipoteze mai cer dovezi? | [Feedback](feedback/README.md) |

Adversarul Hard și solverele cu obiectiv de puzzle au dovezi distincte: [studiu puzzle nativ](testing/engine/puzzles/hard-puzzle-study.md).

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Change["Schimbare"] -->|arată| Guide["Ghid responsabil"]
    Guide -->|citează| Source["Sursă"]
    Source -->|indică| Check["Verificare"]
    Check -->|actualizează| Guide
    Check -->|deschide| Gap["Feedback"]
```

<details>
<summary><strong>Legendă — identifică responsabilul înaintea alegerii dovezilor</strong></summary>

- Aceasta este o hartă de lectură și întreținere, fără a reprezenta dependențe de build.
- Ghidul responsabil leagă afirmația de codul actual și de nivelul de test care o observă; acceptanța nerezolvată rămâne în feedback.
- Linkurile de mai sus către module, arhitectură, testare și livrare conduc la contractele detaliate.

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [docs/governance](governance/README.md)
- [documentation-lifecycle.md](testing/documentation-lifecycle.md)

</details>

## Reguli de întreținere

[Guvernanța documentației](governance/README.md#reguli-de-întreținere) deține regulile de format, responsabilitate, identitate și dovezi.

## Verificarea documentației

[Comenzile și limitele verificării](governance/README.md#verificarea-documentației) identifică garda efectivă și revizia umană rămasă. [Ciclul feedbackului](testing/documentation-lifecycle.md) definește promovarea și dovezile istorice.
