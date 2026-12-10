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
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Importul aserțiunilor Node în dovezile testelor JVM
    accDescr: Wrapperul testului selectat citește TAP din Node. Extent păstrează valorile aserțiunilor, iar Surefire păstrează recepția JVM.
    Node["TAP"] -->|intră în| JVM["Wrapper"]
    JVM -->|scrie| Extent["Extent"]
    JVM -->|produce| XML["XML"]
```

<details>
<summary><strong>Legendă — importul aserțiunilor și revizuirea recepțiilor</strong></summary>

- RAG indică `WebTestPackagesGovernanceTest` pentru căile de teste Web. Stockfish și Pages au și propriile verificări de componentă.
- Wrapperul JVM importă în Extent valorile originale ale aserțiunilor Node. Testele workerului folosesc buildul TeaVM. Randarea are o probă proprie.
- LangGraph verifică planul JVM ordonat și XML-urile Surefire originale. Rulările Node directe și probele de platformă au dovezi separate. [Revizuirea ediției](../../docs/release/README.md#pilotul-langgraph)

</details>

<details>
<summary><strong>Referințe — surse și verificări</strong></summary>

- [RagEvidenceReview.java](../../release-tools/src/main/java/ro/atf/chess/release/rag/RagEvidenceReview.java)
- [NodeTapReceipt.java](../../atf-tests/src/test/java/ro/atf/chess/audit/node/NodeTapReceipt.java)
- [WebTestPackagesGovernanceTest.java](../../atf-tests/src/test/java/ro/atf/chess/governance/structure/WebTestPackagesGovernanceTest.java)

</details>

## Execuție locală

Din rădăcina checkout-ului, rulați direct un test de navigare care nu cere pachetul. Citiți ieșirea Node a acestei rulări.

<!-- chess-pair: example -->
```powershell
node --test web/tests/navigation/line-navigation.test.mjs
```

Folosiți același [build Web extern](../verification.md#paritatea-web-a-motorului) pentru WASM-ul real și workerii de studiu împachetați. Testul WASM cere `J7_STOCKFISH_BUNDLE`. Testele workerului de studiu care folosesc `J7_STUDY_WEB_SITE` sunt omise când variabila lipsește. O omitere înseamnă că dovada execuției lipsește.

<details>
<summary><strong>Rulați selecțiile exacte pe pachet</strong></summary>

<!-- chess-pair: example -->
```powershell
$env:J7_STOCKFISH_BUNDLE = $site
$env:J7_STUDY_WEB_SITE = $site
node --test web/tests/stockfish/stockfish-integration.test.mjs web/tests/study/lessons/study-quests-worker.test.mjs
```

</details>

- **Audit JVM.** `ChessWebStockfishTransportTest#compiledPortsRunTheRealShippedEngine` citește `chess.stockfish.bundle` și o transmite către Node ca `J7_STOCKFISH_BUNDLE`. Extent păstrează valorile originale ale aserțiunilor și un diagnostic limitat la eșec. [Wrapperul JVM pentru Stockfish](../../atf-tests/src/test/java/ro/atf/chess/web/stockfish/ChessWebStockfishTransportTest.java)
- **Comportament randat.** Folosiți [procedura Playwright](../stockfish.md#proba-stockfish-randată) pentru aplicația servită, interacțiunea în browser și reîncărcare.
