# Jarvis Android AI Assistant (Kotlin)

Advanced Android assistant scaffold implementing MVVM + foreground/background services.

## Features included
- Continuous speech listening with wake word check (`Jarvis`) and automatic restart.
- Foreground `VoiceService` with persistent notification (`Jarvis is active`).
- Local command engine for flash, Wi-Fi panel, Bluetooth, app launch, call, SMS, and multi-command chaining.
- OpenAI chat integration with retry, timeout, connectivity checks, and API-key runtime loading.
- Settings panel for API key, feature toggles, and memory cleanup.
- Overlay chat-head service and accessibility automation service shell.
- Hindi + Urdu language hints for speech recognition.
- TensorFlow Lite wake word detector entry point (`WakeWordDetector`) ready for model file.

## Project structure
- `MainActivity`, `SettingsActivity`
- `VoiceService`, `OverlayService`, `MyAccessibilityService`, `JarvisVoiceService`
- `AIManager`, `CommandProcessor`
- `ApiKeyManager`, `MemoryManager`, `SettingsManager`

## Important limitations
Some capabilities (true always-on wake word in background, unrestricted Bluetooth/Wi-Fi toggles, default assistant behavior) depend on OEM permissions/system role policies. This project follows safe Android constraints and routes restricted actions to user-approved settings panels where required.

## Build
Open in Android Studio Hedgehog+/Iguana+ and run Gradle sync.
