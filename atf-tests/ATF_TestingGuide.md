# Ghid de testare Chess

## Pe scurt

Folosiți acest ghid pentru a porni de la un comportament modificat și a găsi executorul, selecția executabilă și dovada de inspectat. [Strategia de testare](../docs/testing/ATF_TestingStrategy.md) definește nivelurile. [Matricea modul × nivel de testare](test-matrix.md) arată selectorii disponibili și condițiile de rulare.

### De la executor la dovadă

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Cum devine rezultatul unui test o dovadă verificabilă
    accDescr: Executorul selectat produce rezultatul original, verificat apoi față de comportamentul vizat și aria rulării.
    Runner["Executor"] -->|produce| Result["Rezultat original"]
    Result -->|susține| Review["Revizuirea ariei"]
```

<details>
<summary><strong>Legendă — citirea rezultatului original</strong></summary>

- O rulare JVM produce rezultate Surefire și comparații Extent. Testele Node.js directe au propria ieșire de test.
- O rulare în aplicația Android instalată produce observații pe dispozitiv, recepții și capturi. Playwright consemnează pachetul servit, browserul real și comportamentul observat.
- Corelați rezultatul cu sursa, intrarea și granița selectată. Un caz omis nu furnizează o aserțiune trecută.

</details>

<details>
<summary><strong>Referințe — configurare și responsabilii dovezilor</strong></summary>

- [Configurația testelor Maven](pom.xml)
- [Procedura Android sanity](../docs/testing/android/sanity.md)
- [Verificarea Stockfish Web](../web/stockfish.md#verificare)

</details>

## Matricea de testare

| Ce s-a schimbat | Cu ce începeți | Când extindeți verificarea |
|---|---|---|
| Reguli de șah, probleme, deschideri sau recapitulare | `ChessComponentSuite` sau [selectorul JVM exact](test-matrix.md#selectori-exacți). | Folosiți o probă de platformă dacă schimbarea afectează o resursă împachetată, o repornire reală sau un gest în interfață. |
| Navigare Web sau analiza partidei în pachetul Web | Folosiți selectorul Node.js de navigare pentru variante. Pentru worker, rulați `ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` cu `chess.web.bundle`. [Teste Web](../web/tests/README.md) | Folosiți Playwright când afirmația depinde de randare, de o acțiune în browser sau de reîncărcare. |
| Recomandări sau analiză Android | Rulați `AndroidStockfishCoachingTest` în Maven/JUnit pentru adaptor. Folosiți [Android sanity](../docs/testing/android/sanity.md) pentru analiza în aplicația instalată. | Comparați recepția nativă originală și captura ei când contează comportamentul pe dispozitiv. |
| Parcursul complet cu Stockfish Web | Construiți pachetul și selectați `ChessWebStockfishPlaywrightE2e#realStockfishHintReviewAndReloadRemainUsable`. Testul servește pachetul local prin loopback. [Verificare Stockfish Web](../web/stockfish.md#verificare) | Păstrați raportul pentru indiciu, recapitulare și reîncărcare, cu amprenta pachetului și profilul browserului. |
| Documentație, politici sau admiterea dovezilor | Rulați `ChessGovernanceSuite`. [Revizuirea față de o bază Git](../docs/testing/ATF_TestingStrategy.md#schimbarea-testelor-față-de-o-bază-git) | Pentru schimbări bilingve, rulați poarta pe cele două commituri candidate din același depozit. [Guvernanța documentației](../docs/governance/README.md) |

## Rulează suita offline

Dintr-un checkout temporar, folosiți JDK 21, Maven și Node.js disponibile în PATH. Alocați argumentele depozitului Maven privat și o cale de raport nouă pentru fiecare rulare. [Pregătirea buildului](../release-tools/README.md#build-și-comenzi)

<details>
<summary><strong>Rulați selecția implicită sau o suită primară</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
```

</details>

Maven fără filtru folosește `ChessJvmSuite`. Aceasta include cazurile de componentă și guvernanță selectate prin etichete. Folosiți o singură suită primară pentru a restrânge rularea. [Suite JVM și verificări activate explicit](test-matrix.md#suite-jvm)

## Citirea și păstrarea dovezii

1. **Verificați selecția.** Confirmați revizia sursei, suita sau metoda exactă, intrările și profilul platformei, când se aplică.
2. **Verificați observația.** Citiți valorile așteptate și efective din Extent cu rezultatul Surefire, recepția nativă sau captura de browser corespunzătoare. La importul unei recepții, păstrați identitatea rulării originale și verdictul acesteia.
3. **Verificați aria.** Menționați granița exercitată și verificările încă necesare. [Revizuirea opțională cu LangGraph](test-matrix.md#revizuirea-cu-langgraph) reconciliază planurile JVM cu recepțiile originale. [Dovezile publicate](../release/README.md) trec prin calificarea release-ului.

Dacă un eșec cere o nouă rulare, folosiți un raport nou și păstrați eșecul original pentru comparație. [Indexul testării](../docs/testing/README.md) · [Ciclul de viață al dovezilor](../docs/testing/documentation-lifecycle.md)
