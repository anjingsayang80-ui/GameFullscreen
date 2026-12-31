## Voice Over AI — prototype 0.1.0

Android app using the phone's installed Android Text-to-Speech engine.

### Current capabilities
- Indonesian interface.
- Lists Indonesian voices reported by the device TTS engine.
- Blocks voices marked as requiring network access.
- Preview speech, adjust speed and pitch, and choose basic reading presets.
- Requests WAV synthesis into app-specific external files.

### Limitations
- No bundled neural voice engine; available voices depend on the Android TTS engine and installed Indonesian voice data.
- Does not guarantee 15 Indonesian character voices. It lists only voices actually exposed by the phone.
- Emotion presets adjust rate and pitch; they are not true expressive emotion synthesis.
- WAV export depends on the installed TTS engine. MP3 export is not implemented.

### Build
Run `gradle assembleDebug` from this directory. APK: `app/build/outputs/apk/debug/app-debug.apk`.
