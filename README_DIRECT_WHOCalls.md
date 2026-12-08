# Direct WhoCalls call protection

Wa0f Knight's call-screening service makes direct HTTPS read-only requests to WhoCalls from the Android device. No backend server URL or embedded API key is required for basic lookups.

To enable it, open Call Protection and choose **Set as call-screening app**. Android must grant the call-screening role; installing the app alone does not grant it. Grant notification permission if you want alerts.

The feature fails open when WhoCalls is unavailable or returns no meaningful evidence. Online blocking is opt-in and should be tested carefully. WhoCalls reports can be unverified, and caller ID can be spoofed.

Provider docs and licensing: https://whocalls.app/developers
