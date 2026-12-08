# Wa0f Knight direct WhoCalls integration

## What this version does
- Removes the backend HTTPS URL field and its save button from Call Protection.
- Uses the Android phone's own Wi-Fi/mobile-data connection to request read-only reputation data from `https://whocalls.app/api/v1/number/{digits}`.
- Checks locally reported numbers first, then performs a bounded WhoCalls lookup for other incoming numbers.
- Sends a Wa0f Knight notification only when local reports or sufficiently suspicious online evidence match.
- Fails open: if the lookup times out, fails, or returns no meaningful evidence, the incoming call is allowed.
- Keeps online blocking opt-in through the existing `block_online_scam` preference; it is not enabled by default.

## Setup on the phone
1. Install the app build on your Android phone.
2. Open Call Protection.
3. Tap **Set as call-screening app** and approve the Android system prompt.
4. Allow notifications if you want warning notifications.
5. Test with known, controlled test numbers before relying on the feature.

No separate server or backend URL is required. Basic read-only WhoCalls lookups work without an API key and are subject to the provider's published rate limit. The app does not embed a secret API key.

## Limitations and privacy
- WhoCalls receives the number submitted for lookup and ordinary request metadata, such as the network IP address. HTTPS protects the request in transit; it does not hide the connection from the provider or network operator.
- Reputation entries may be unverified and caller ID can be spoofed. A result is evidence, not proof that the person calling is a scammer.
- Unknown, low-evidence, failed, and timed-out lookups do not trigger an online warning or block.
- The call-screening callback has a strict Android response deadline. This implementation bounds the online lookup, but it must be tested on the target device and network; some slow calls will be allowed without an online result.
- WhoCalls states that free API data is CC BY 4.0 for non-commercial use and requires attribution/linking to the relevant number page. Check its current terms before distributing or using the integration commercially: https://whocalls.app/developers
- The existing URL scanner, Gmail scanner, and sign-in code are not intentionally changed by this patch.

## Verification status
The source edits were made, but a Gradle compile could not be completed in this environment because the Gradle wrapper distribution could not be downloaded. Build and test in Android Studio before installing this package.
