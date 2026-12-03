# Governance Kit

## Scope

Chess consumes the J0 publication `atf.api:atf-governance-kit:1.0.0-g3`.
J1 demonstrates the same division between shared rules and local acceptance.

| Responsibility | Shared API | Chess verification |
|---|---|---|
| Java source snapshot, syntax and qualified references | `JavaSourceContext`, `JavaSourceFacts` | [Audit boundaries](../atf-tests/src/test/java/ro/atf/chess/AuditBoundaryGovernanceTest.java) retain the admitted packages and dependency policy. |
| JAR/POM bytes, coordinates, embedded POM and loaded archive | `PublishedLibrary`, `LibraryIdentity` | [Publication acceptance](../atf-tests/src/test/java/ro/atf/chess/PlatformLibraryProvenanceTest.java) checks all delivered pairs and the loaded Governance Kit and Core pins. |

## Build and evidence

- The [root POM](../pom.xml) installs the original JAR and standalone POM. The [test POM](../atf-tests/pom.xml) selects Governance Kit g3 and Core c6 in `test` scope. The Core c4 pair is retained for existing published dependency descriptors.
- The [manifest](library-provenance.json) records the producing revision, source digest and delivered file digests. The qualified producer and consumer pairs are byte-identical.
- Chess retains its collapsed-legend grammar and the original diagram assertions. [Diagram owner](../atf-tests/README.md)
- Both consumers belong to `ChessGovernanceSuite`. The library returns source facts and publication diagnostics. Chess owns its JUnit selectors, assertions and Extent report. [Test strategy](../docs/testing/README.md)

[Source and qualification in J0](https://github.com/crististefanita/atf_j0/tree/efb945f81e8703c3b957bdcb1720464aa6b5f106/atf-governance-kit) · [Consumer guide in J1](https://github.com/crististefanita/atf_j1/blob/5e9b60b6ca303a7b551886e68de8d2816608954b/lib/README.Governance.md)
