# Wa0f Knight — latest requested call-protection changes

- Removed the backend URL and save-URL setup workflow. The Call Protection screen does not require a backend server.
- Incoming call checks use the phone's own Wi-Fi/mobile data connection for direct read-only online reputation lookup.
- Kept the Android **Set as call-screening app** system-role action as the setup step.
- Kept local reported-number checks and warnings.
- Added an explicit opt-in **Auto-block strong online scam matches** setting. It is off by default.
- Removed the misleading **Silence unknown numbers** setting because this implementation does not apply it.
- Existing URL scanner, Gmail scanner, and account/sign-in code were not intentionally changed.

## Important
This source package was not compiled in this environment because the Gradle wrapper could not download Gradle (network/DNS unavailable). Open it in Android Studio, sync Gradle, build, and test on the target phone before relying on call protection. Direct online lookup sends the queried number and ordinary connection metadata to the reputation provider. Unknown or failed results are allowed by default.
