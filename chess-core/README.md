# Chess Core

## Pe scurt

Chess Core deține regulile, pozițiile, starea partidei, AI-ul Native și cataloagele de învățare comune pentru Android, Web și testele JVM. Furnizează sursele Java și resursele YAML buildurilor existente.

- [Verificarea motorului](verification.md) · [Verificarea comună a partidei și tablei](ui-verification.md)

## Surse și configurație

| Domeniu | Proprietar |
|---|---|
| Mutări legale, istoricul pozițiilor și rezultatul partidei | [ChessPosition](src/main/java/ro/atf/chess/position/ChessPosition.java) · [ChessMatch](src/main/java/ro/atf/chess/match/ChessMatch.java) · [reguli](src/main/resources/chess-rules.yaml) |
| Căutare Native și profilurile configurate | [TacticalAnalysis](src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java) · [profiluri AI](src/main/resources/match-ai.yaml) · [politica runtime Hard](../docs/board/hard-candidates.md) |
| Conținutul problemelor și al deschiderilor | [QuestCatalog](src/main/java/ro/atf/chess/puzzle/QuestCatalog.java) · [resurse YAML](src/main/resources) · [reguli de selecție](../docs/board/quest-curation.md) |

- **Continuări forțate.** Hint și Game Review au [o matrice comună cu martorii studiului Native](../docs/board/ai-quality.md#regula-forcing-comună-pentru-hint-și-game-review).

Păstrează ID-urile problemelor când editezi catalogul, deoarece progresul salvat le referă. Schimbările de legalitate și stare ajung în ambele adaptoare. Stockfish Lite rulează în runtime-ul platformei. Codul Java comun îi validează observațiile înainte de utilizare. [Atlasul arhitecturii](../docs/architecture.md) · [Contractul Stockfish](../web/stockfish.md)

## Build și verificare

[Modulul de teste JVM](../atf-tests/pom.xml), [aplicația Android](../android/app/build.gradle) și [buildul TeaVM](../web/tools/Build-ChessWeb.ps1) folosesc aceste surse și resurse. Folosește suita JVM de componente pentru reguli și cataloage. Pentru afirmații despre forța de joc, folosește protocolul offline pereche, iar pentru randare sau ciclu de viață, dovezile platformei. [Suite JVM](../docs/testing/README.md#suite-jvm) · [Protocolul Elo pereche](../docs/testing/hard-ab-elo.md)
