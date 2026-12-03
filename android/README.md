# Chess Lab for Android

## Overview

This Gradle build packages Chess Lab for Android. The settings file declares the `:app` module, and the platform build consumes the shared Chess Core sources and resources. [Gradle settings](settings.gradle) · [App module](app/README.md) · [Chess Core](../chess-core/README.md)

## Build and verification

Run Gradle from this directory in the isolated checkout described by the release guide. The app module owns its SDK targets, build types and instrumentation. The Stockfish packaging script verifies the executables used by the app. [Stockfish packaging](stockfish-package.gradle) · [Android sanity launcher](../scripts/run-android-sanity.ps1) · [Release guide](../docs/release/README.md)
