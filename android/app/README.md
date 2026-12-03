# Chess Lab Android App

## Overview

The Gradle `:app` module owns the native screens, accessibility, device persistence and Stockfish transport. Chess Core supplies the rules and shared state. [Native sources](src/main/java) · [Shared engine](../../chess-core/README.md)

## Build and verification

[The app build](build.gradle) declares the SDK levels, the separate sanity application ID and the distribution signing configuration. [Instrumentation sources](src/androidTest/java) verify observed Android behavior. Prefer JVM components for shared rules and state, and run targeted instrumentation for rendering, accessibility and process lifecycle. [Test strategy](../../docs/testing/README.md) · [Release evidence](../../docs/release/README.md)
