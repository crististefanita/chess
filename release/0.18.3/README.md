# Chess Lab 0.18.3

## Overview

Candidate for Android distribution. The published APK is listed in the [release catalog](../README.md).

## Changes

- The Stockfish reader waits for queue space during bursts of UCI output near mate. The engine's final move remains available to hints and Game Review.
- Component tests replay a saved game with mate in one, two and three. They verify complete review persistence and cancellation with a full queue.

[Stockfish contract](../../web/stockfish.md)
