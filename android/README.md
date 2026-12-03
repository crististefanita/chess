# Chess Lab pentru Android

## Pe scurt

Acest build Gradle împachetează Chess Lab pentru Android. Fișierul de setări declară modulul `:app`, iar buildul platformei folosește sursele și resursele comune Chess Core. [Setări Gradle](settings.gradle) · [Modulul aplicației](app/README.md) · [Chess Core](../chess-core/README.md)

## Build și verificare

Rulează Gradle din acest director, în checkout-ul izolat descris în ghidul de release. Modulul aplicației deține țintele SDK, tipurile de build și instrumentarea. Scriptul de împachetare Stockfish verifică executabilele folosite în aplicație. [Împachetare Stockfish](stockfish-package.gradle) · [Lansator de sanity Android](../scripts/run-android-sanity.ps1) · [Ghidul de release](../docs/release/README.md)
