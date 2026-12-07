# Ghid de testare Chess

Alege nivelul de verificare în [strategia de testare](../docs/testing/ATF_TestingStrategy.md). Ghidul arată cum selectezi runnerul și unde citești dovezile.

## Matricea de testare

| Zonă | Cu ce începi | Dovadă |
| --- | --- | --- |
| Reguli de șah, probleme, deschideri și analiza partidei | Rulează componentele JVM prin `ChessComponentSuite`. Alege o metodă din [matricea executabilă](test-matrix.md). | Rezultate Surefire și Extent pentru suita de componente. |
| Controlerul Web și workerul împachetat | Începe cu selecțiile Node.js pentru navigare. Folosește `ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` când se schimbă workerul împachetat. [Teste Web](../web/README.md) | Diagnostice Node sau rezultatul parității pe workerul împachetat. |
| Adaptorul Android și interacțiunea nativă | Începe cu `AndroidStockfishCoachingTest` pentru adaptor. Folosește [sanity Android](../docs/testing/android/sanity.md) pentru aplicația instalată. | Rezultat Gradle sau recepția și captura native originale. |
| Stockfish Web, randare și reîncărcare | Rulează selecția Playwright pe pachetul servit. [Verificare Stockfish Web](../web/stockfish.md#verificare) | Observația din browser și raportul Extent aferent. |
| Documentație, politici și admiterea dovezilor | Rulează `ChessGovernanceSuite`. Folosește [revizuirea schimbării](../docs/testing/ATF_TestingStrategy.md#schimbarea-testelor-față-de-o-bază-git) pentru un reper Git concret. | Verdicte Extent cu comparațiile evaluate și cazurile negative. |

## Rulează suita offline

Folosește o copie externă nouă cu JDK 21, Maven și Node.js. Pregătește argumentele pentru depozitul Maven separat și o cale nouă pentru fiecare raport. [Pregătirea buildului](../release-tools/README.md#build-și-comenzi)

~~~powershell
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
~~~

Compară valorile așteptate și observate în Extent cu rezultatul nativ. Runnerele de platformă și probele de benchmark au propriile intrări documentate. [Indexul testării](../docs/testing/README.md) · [Dovezi publicate](../release/README.md)
