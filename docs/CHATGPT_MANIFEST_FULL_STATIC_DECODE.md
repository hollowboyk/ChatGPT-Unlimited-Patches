# Full AndroidManifest.xml static decode — ChatGPT 1.2026.335

## Artifact and method

- Source: user-supplied APKM v5 archive, extracted `base.apk`.
- Package: `com.openai.chatgpt`
- Version: `1.2026.335` (versionCode `2633517`)
- `compileSdkVersion`: 37
- Binary manifest size: 123,080 bytes.
- Parsed the binary XML string pool and chunk stream with a Python standard-library parser, including start-element tags and typed attribute values.
- This is a structured static decode, but it has **not** been cross-checked with Google's `aapt2 dump xmltree`. Treat it as an audit aid, not a replacement for aapt2 output.

## Counts

- 88 permission declarations (`uses-permission` / `uses-permission-sdk-23`).
- 141 component/application/permission entries across the selected tags, including AndroidX, Google, Stripe and other bundled SDK components.
- 91 intent-action entries were found in the manifest event stream. They are not all app-owned actions.

## App-owned components marked exported=true

| Type | Component | Manifest permission |
|---|---|---|
| activity | `com.openai.chatgpt.MainActivity` | — |
| activity-alias | `com.openai.chatgpt.ImageEditActivity` | — |
| activity-alias | `com.openai.chatgpt.TextProcessorActivity` | — |
| activity | `com.openai.chatgpt.ChatGptDeeplinkActivity` | — |
| activity-alias | `com.openai.chatgpt.FilePreviewActivity` | — |
| activity | `com.openai.feature.assistant.impl.AssistantProxyActivity` | — |
| service | `com.openai.feature.assistant.impl.AssistantVoiceInteractionService` | `android.permission.BIND_VOICE_INTERACTION` |
| activity | `com.openai.feature.health.impl.HealthConnectRationaleActivity` | — |
| activity-alias | `com.openai.feature.health.impl.HealthConnectPermissionUsageActivity` | `android.permission.START_VIEW_PERMISSION_USAGE` |
| service | `com.openai.feature.voice.impl.quicktile.QuickTileService` | `android.permission.BIND_QUICK_SETTINGS_TILE` |
| provider | `com.openai.feature.imagedetail.impl.whatsapp.WhatsAppStickerContentProvider` | — |
| activity | `com.openai.feature.onboarding.impl.otp.OtpDeepLinkActivity` | — |
| activity | `com.openai.feature.onboarding.impl.next.deeplink.ContinueRegistrationActivity` | — |
| receiver | `com.openai.feature.widget.WidgetReceiver` | — |
| receiver | `com.openai.feature.widget.WidgetInstallBroadcastReceiver` | — |
| activity | `com.openai.feature.auth.impl.web.WebRedirectActivity` | — |

Other app-owned components are explicitly marked `exported=false` or rely on a manifest default. Library components are included in the 141-entry total but are not reproduced in this summary.

## Permission declaration highlights

The 88 declarations include internet/network state, camera, microphone, notifications, location, Bluetooth, NFC, biometric, billing, phone/call, contacts, calendar, SMS, and a large set of Health Connect read permissions. Examples include:

- `android.permission.INTERNET`
- `android.permission.CAMERA`
- `android.permission.RECORD_AUDIO`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.ACCESS_COARSE_LOCATION`
- `android.permission.ACCESS_FINE_LOCATION`
- `android.permission.BLUETOOTH_CONNECT`
- `android.permission.USE_BIOMETRIC`
- `com.android.vending.BILLING`
- `android.permission.health.READ_HEART_RATE`
- `android.permission.health.READ_STEPS`

These are declarations in the base manifest, not proof that the user granted them at runtime. The complete declaration set is available in the decoded manifest JSON generated during this analysis; it should be checked against `aapt2` before release decisions.

## Relevant app integration surfaces

- Main entry: `MainActivity`.
- Deep links / external navigation: `ChatGptDeeplinkActivity`, `WebRedirectActivity`, OTP and registration deep-link activities.
- File exchange: `FilePreviewActivity`, `ChatFileProvider`, `GlyphsFileProvider`.
- Image/text intents: `ImageEditActivity`, `TextProcessorActivity`.
- Voice-related services: assistant voice interaction service, quick settings tile, and internal voice foreground service.
- Authentication web surface: `WebAuthenticationActivity` (not exported) and `WebRedirectActivity` (exported).

## Security and compatibility cautions

- `exported=true` means a component may be reachable by other apps, subject to its filters and permissions; it does not mean every action is unauthenticated or safe to invoke.
- Declared permissions do not mean runtime grants. Dangerous permissions still require runtime consent and may be denied.
- A manifest does not reveal the full authentication flow, subscription enforcement, server-side authorization, or implementation semantics.
- Do not alter authentication, billing, entitlement, signature, or server-access controls. Do not infer that a component is a safe patch hook solely because it is exported.
- No behavior patch or account/subscription bypass was produced from this analysis.

## Next verification

Run `aapt2 dump xmltree base.apk --file AndroidManifest.xml` with Android Build Tools and compare the output against this parser's decoded component attributes, especially `exported`, intent filters, provider authorities, and permission declarations. Then inspect only documented, non-sensitive integration points for legitimate companion features.
