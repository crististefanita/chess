# Pachetele de teste Web

## Pe scurt

Pornește de la verificarea cea mai mică ce poate reproduce comportamentul. Folosește aceleași date când compari platformele. [Verificare Web](../verification.md) · [Strategia de testare](../../docs/testing/README.md)

### Pachete funcționale

| Pachet | Responsabilitate |
|---|---|
| [Tablă](board/) | Dimensiunea tablei, rejucarea și geometria indiciilor. |
| [Partidă](match/) | Stare salvată, rând la mutare, jucători și analiză în partidă. |
| [Navigare](navigation/) | Ecrane, meniuri, profil și cursorul mutărilor. |
| [Analiza partidei](review/) | Progres, prezentare, focus și anunțuri. |
| [Stockfish](stockfish/) | Transport, evaluare, indicii și WASM fixat. |
| [Studiu](study/) | Tabla de analiză, deschideri și probleme. |
| [Publicare](publication/) | Pachet, Pages, paritate și probe randate. |
| [Suport](support/) | Audit Node, citirea fixture-urilor și adaptoare comune. |

Păstrează un responsabil funcțional pentru fiecare fișier. Ține fixture-urile lângă testele care le consumă. Împarte pachetul la opt intrări și mută în `support` doar ajutoarele comune.

## De la modificare la Extent

```mermaid
flowchart LR
    accTitle: Selecția testelor Web și dovezile
    accDescr: Diff-ul selectează verificările, runnerul înregistrează aserțiunile, iar LangGraph verifică recepțiile.
    D["Diff Git"] -->|selectează| R["Plan RAG"]
    R -->|indică| T["Selector Node sau JVM"]
    T -->|înregistrează| E["Extent și recepții"]
    R -->|leagă| L["Revizuire LangGraph"]
    E -->|furnizează| L
```

<details>
<summary><strong>Legendă · Execuția testelor și revizuirea recepțiilor</strong></summary>

- RAG indică `WebTestPackagesGovernanceTest` pentru căile de teste Web. Stockfish și Pages au și propriile verificări de componentă.
- Wrapperul JVM importă în Extent valorile originale ale aserțiunilor Node. Testele workerului folosesc buildul TeaVM. Randarea are o probă proprie.
- LangGraph verifică diff-ul, selectorii exacți și recepțiile originale. [Revizuirea release-ului](../../docs/release/README.md#pilotul-langgraph)

</details>

## Execuție locală

```powershell
node --test web/tests/navigation/line-navigation.test.mjs
```

Folosește același build extern pentru WASM și pentru workerii de studiu. [Verificarea buildului](../README.md#build-și-verificare)

```powershell
$env:J7_STOCKFISH_BUNDLE = $site
$env:J7_STUDY_WEB_SITE = $site
node --test 'web/tests/**/*.test.mjs'
```
