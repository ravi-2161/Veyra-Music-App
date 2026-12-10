# Veyra — Music Lives Here (Android Edition)

A high-fidelity music streaming application for Android built with **Kotlin** and **Jetpack Compose (Material 3)**, featuring live 320kbps audio streaming, 18 customizable aesthetic themes, interactive audio waveform player, synchronized karaoke lyrics, and offline support.

## Features
- **18 Aesthetic Themes:** Neon Green, Sunset Orange, Purple Galaxy, Blue Ocean, Rose Pink, Dark Red, Cyan Teal, Golden Yellow, Midnight Violet, Forest Green, Ice Blue, Magenta, Midnight Navy, Pastel Lavender, Charcoal Grey, Aqua Mint, Warm Coral, and Ultra Violet.
- **Dual Playback Engine:** Live streaming via Android `MediaPlayer` from JioSaavn CDN and harmonic synthesizer fallback via `AudioTrack`.
- **48-Bar Waveform Scrubber:** Interactive musical frequency scrubber with seeking.
- **Karaoke Lyrics:** Live synchronized lyrics highlighting in real-time.
- **Docked Mini-Player & Full-Screen Player:** Seamlessly hides the mini-player in full-screen view.
- **Offline & Bundled Web Hybrid:** Includes the original web application inside `assets/web/` for direct WebView previewing alongside the native Jetpack Compose UI.
- **Material You Launcher Icon:** Adaptive launcher icon featuring the Veyra Gopuram V letterform.

## Build and Run
- **Compile Debug APK:** `gradle assembleDebug`
- **Run Unit & Robolectric Tests:** `gradle :app:testDebugUnitTest`
