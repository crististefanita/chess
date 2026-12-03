# Aplicația Android Chess Lab

## Pe scurt

Modulul Gradle `:app` deține ecranele native, accesibilitatea, persistența pe dispozitiv și transportul Stockfish. Chess Core furnizează regulile și starea comună. [Surse native](src/main/java) · [Motorul comun](../../chess-core/README.md)

## Build și verificare

[Buildul aplicației](build.gradle) declară nivelurile SDK, ID-ul separat al aplicației de sanity și configurația de semnare pentru distribuție. [Sursele instrumentării](src/androidTest/java) verifică comportamentul observat pe Android. Folosește componentele JVM pentru regulile și starea comună și instrumentarea țintită pentru randare, accesibilitate și ciclul procesului. [Strategia de testare](../../docs/testing/README.md) · [Dovezi de release](../../docs/release/README.md)
