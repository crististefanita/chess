# Documentația Chess Lab

## Pe scurt

Află cum funcționează Chess Lab, cum verifici o schimbare sau cum consulți o ediție publicată.

| Vreau să… | Încep aici |
| --- | --- |
| Înțeleg aplicația | [Atlasul arhitecturii](architecture.md) |
| Explorez partidele și puzzle-urile | [Tabla și jocul](board/README.md) |
| Înțeleg o mutare sau o analiză | [Calitatea AI](board/ai-quality.md#control-la-fiecare-schimbare) · [Analiza partidei](board/game-review.md) · [Matricea forcing](board/ai-quality.md#regula-forcing-comună-pentru-hint-și-game-review) |
| Revizuiesc o schimbare de cod | [Calitatea codului](code-quality.md) |
| Rulez o verificare | [Execuția testelor](testing/execution/README.md#pe-scurt) |
| Pregătesc sau verific o ediție | [Ghidul de livrare](release/README.md#calificare-și-publicare) · [Ediții publicate](../artifacts/releases/README.md) |
| Găsesc ce mai este de făcut | [Feedback](feedback/README.md) |

Când se schimbă un comportament, actualizează ghidul care îl descrie și indică verificarea care îl confirmă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum ajunge o schimbare în documentație
    accDescr: Schimbarea duce la ghidul responsabil. Ghidul indică testul, iar un rezultat nerezolvat ajunge în feedback.
    Change["Schimbare"] -->|indică| Owner["Ghid responsabil"]
    Owner -->|trimite la| Check["Test executabil"]
    Check -->|deschide| Gap["Feedback deschis"]
```

<details>
<summary><strong>Legendă — de la schimbare la responsabil</strong></summary>

- Ghidurile de arhitectură și de joc arată cine răspunde de comportament.
- Testele susțin afirmațiile din ghid. Un rezultat nerezolvat merge în feedback împreună cu un caz reproductibil.

</details>

<details>
<summary><strong>Referințe — ghiduri înrudite</strong></summary>

- [Arhitectura Chess](../README.md#arhitectura-chess) · [Motor și adaptoare](../web/README.md#motor-comun-și-adaptoare-de-platformă) · [Bibliotecile ATF](../lib/README.md)
- [Harta responsabililor și a testelor](architecture.md#harta-ownerilor-și-a-testelor)
- [Catalogul de puzzle-uri](board/quest-curation.md) · [Verificarea cu motorul nativ](testing/engine/puzzles/hard-puzzle-study.md) · [Recuperarea analizei pe APK](testing/android/apk-review.md)
- [Alegerea nivelului de testare](testing/README.md#alegerea-nivelului) · [Rapoartele Extent](testing/README.md#raportare-extent) · [Ghidul Web](../web/README.md) · [Matricea de paritate](../web/parity.md)
- [Revizia cu LangGraph](release/README.md#pilotul-langgraph) · [Comenzile pilotului](../release-tools/README.md#pilotul-langgraph)
- [Guvernanța documentației](governance/README.md) · [Ciclul dovezilor](testing/documentation-lifecycle.md)

</details>

## Reguli de întreținere

[Guvernanța documentației](governance/README.md#reguli-de-întreținere) deține regulile de format, responsabilitate, identitate și dovezi.

## Verificarea documentației

[Comenzile și limitele verificării](governance/README.md#verificarea-documentației) identifică garda efectivă și revizia umană rămasă. [Ciclul feedbackului](testing/documentation-lifecycle.md) definește promovarea și dovezile istorice.
