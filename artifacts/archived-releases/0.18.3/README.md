# Chess Lab 0.18.3

## Overview

- [Signed APK](https://github.com/crististefanita/chess/releases/download/v0.18.3/ChessLab-0.18.3.apk)
- [GitHub Release](https://github.com/crististefanita/chess/releases/tag/v0.18.3)

## Changes

- The Stockfish reader waits for queue space during bursts of UCI output near mate. The engine's final move remains available to hints and Game Review.
- Component tests replay a saved game with mate in one, two and three. They verify complete review persistence and cancellation with a full queue.

[Stockfish contract](../../../web/stockfish.md)

[Qualification and delivery evidence](reports/README.md) · [Comparison edition 0.18.2](https://github.com/crististefanita/chess/blob/9c5121e0e6892c1b2fab8206a28980c792cf903f/release/0.18.2/README.md)
