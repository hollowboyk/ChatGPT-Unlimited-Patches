# AndroidManifest.xml — preliminary static string inventory

Source: `base.apk` extracted from the user-supplied ChatGPT APKM v5 bundle, version `1.2026.335`, version code `2633517`.

## Confirmed by raw binary-manifest string scan

The manifest is Android binary XML (AXML), 123,080 bytes. A full structured decode was not available in the analysis environment, so the following is a **preliminary string inventory**, not a decoded manifest report.

### App component names visible in the manifest string pool
- `com.openai.chatgpt.MainActivity`
- `com.openai.chatgpt.ChatGptDeeplinkActivity`
- `com.openai.chatgpt.FilePreviewActivity`
- `com.openai.chatgpt.ImageEditActivity`
- `com.openai.chatgpt.LinkedElicitationActivity`
- `com.openai.chatgpt.TextProcessorActivity`
- `com.openai.chatgpt.app.MainApplication`
- `com.openai.chatgpt.SentryNdkPreloadProvider`
- `com.openai.chatgpt.firebaseinitprovider`
- `com.openai.chatgpt.mlkitinitprovider`
- `com.openai.chatgpt.com.plaid.internal.webview.PlaidFileProvider`
- `com.openai.apps.appbase.app.managedconfig.ManagedConfigurationsChangedReceiver`
- `com.openai.apps.appbase.app.startup.FirebaseInitProvider`

### Permission strings visible
The manifest string pool includes (among others):
- `android.permission.INTERNET`
- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.CAMERA`
- `android.permission.RECORD_AUDIO`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.ACCESS_COARSE_LOCATION`
- `android.permission.ACCESS_FINE_LOCATION`
- `android.permission.BLUETOOTH_CONNECT`
- `android.permission.FOREGROUND_SERVICE`
- `android.permission.FOREGROUND_SERVICE_MICROPHONE`
- `android.permission.USE_BIOMETRIC`
- `android.permission.RECEIVE_BOOT_COMPLETED`

The string pool also contains many permission names from optional Android APIs/libraries (including calendar, contacts, SMS, phone, and Health Connect). Their presence in the string pool alone does **not** prove they are declared as requested permissions or granted at runtime.

### Intent/action strings visible
- `android.intent.action.MAIN`
- `android.intent.action.VIEW`
- `android.intent.action.SEND`
- `android.intent.action.SENDTO`
- `android.intent.category.LAUNCHER`
- `android.intent.category.BROWSABLE`

### Service/provider ecosystem strings visible
- AndroidX WorkManager services/receivers
- Firebase messaging and initialization components
- AndroidX FileProvider and Custom Tabs
- Credential Manager / Google Play Services credential components
- AndroidX Health Connect SDK service references
- Telecom and voice-interaction service action strings

## Important limitations

A string-pool scan cannot establish component attributes such as `android:exported`, enabled state, intent-filter association, permission protection level, authorities, launch mode, or whether an item is an actual manifest declaration versus a referenced library string. A full AXML decode (for example with Android SDK `aapt2` or a trusted APK parser) is still required before making those claims.

No patch fingerprints or behavior modifications were derived from this inventory. Keep the package compatibility check non-invasive until a specific legitimate feature and its supported integration surface are verified.
