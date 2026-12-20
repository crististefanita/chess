# Chess Core

## Overview

Chess Core owns the rules, positions, match state, Native AI and learning catalogs shared by Android, Web and the JVM tests. It provides Java sources and YAML resources to the existing builds.

- [Engine verification](verification.md) · [Shared game and board verification](ui-verification.md)

## Source and configuration

| Concern | Owner |
|---|---|
| Legal moves, position history and game results | [ChessPosition](src/main/java/ro/atf/chess/position/ChessPosition.java) · [ChessMatch](src/main/java/ro/atf/chess/match/ChessMatch.java) · [rules](src/main/resources/chess-rules.yaml) |
| Native search and its configured profiles | [TacticalAnalysis](src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java) · [AI profiles](src/main/resources/match-ai.yaml) · [Hard runtime policy](../docs/board/hard-candidates.md) |
| Puzzle and opening content | [QuestCatalog](src/main/java/ro/atf/chess/puzzle/QuestCatalog.java) · [YAML resources](src/main/resources) · [curation rules](../docs/board/quest-curation.md) |

Keep stable puzzle IDs when editing catalogs because saved progress references them. Changes to legality or match state flow through both platform adapters. Stockfish Lite runs in the platform runtime. The shared Java code validates its observations before using them. [Architecture atlas](../docs/architecture.md) · [Stockfish contract](../web/stockfish.md)

## Build and verification

The [JVM test module](../atf-tests/pom.xml), [Android app](../android/app/build.gradle) and [TeaVM build](../web/tools/Build-ChessWeb.ps1) consume these sources and resources. Use the JVM component suite for rules and catalog changes. Use the paired offline protocol for claims about playing strength, and platform evidence for rendering or lifecycle changes. [JVM suites](../docs/testing/README.md#jvm-suites) · [Paired Elo protocol](../docs/testing/hard-ab-elo.md)
