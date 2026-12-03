# Governance Kit

## Domeniu

Chess folosește publicația J0 `atf.api:atf-governance-kit:1.0.0-g3`.
J1 oferă un exemplu pentru aceeași repartizare între reguli comune și acceptanță locală.

| Responsabilitate | API comun | Verificare Chess |
|---|---|---|
| Captura surselor Java, sintaxă și referințe calificate | `JavaSourceContext`, `JavaSourceFacts` | [Granițele auditului](../atf-tests/src/test/java/ro/atf/chess/AuditBoundaryGovernanceTest.java) păstrează inventarul și dependențele permise între pachete. |
| Octeți JAR/POM, coordonate, POM inclus și arhivă încărcată | `PublishedLibrary`, `LibraryIdentity` | [Acceptanța publicației](../atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java) verifică toate perechile livrate și versiunile Governance Kit și Core încărcate. |

## Build și dovezi

- [POM-ul rădăcină](../pom.xml) instalează JAR-ul și POM-ul original. [POM-ul testelor](../atf-tests/pom.xml) selectează Governance Kit g3 și Core c6 cu scope `test`. Perechea Core c4 rămâne pentru descriptorii publicați ai dependențelor existente.
- [Manifestul](library-provenance.json) consemnează revizia producătoare, amprenta surselor și amprentele fișierelor livrate. Perechile calificate ale producătorului și consumerului sunt identice la nivel de octet.
- Chess păstrează gramatica legendei colapsabile și aserțiunile originale pentru diagrame. [Responsabilitate diagrame](../atf-tests/README.md)
- Ambele verificări intră în `ChessGovernanceSuite`. Biblioteca furnizează fapte despre surse și diagnostice de publicare. Chess deține selectorii JUnit, aserțiunile și raportul Extent. [Strategia de testare](../docs/testing/README.md)

[Surse și calificare în J0](https://github.com/crististefanita/atf_j0/tree/efb945f81e8703c3b957bdcb1720464aa6b5f106/atf-governance-kit) · [Ghidul consumerului în J1](https://github.com/crististefanita/atf_j1/blob/5e9b60b6ca303a7b551886e68de8d2816608954b/lib/README.Governance.md)
