# Glia Widgets Ionic

GliaWidgets SDK is a simple and customizable framework built on top of GliaSDK. It provides all the necessary UI components to quickly integrate GliaSDK into your project.

## Changelog

### 4.0.0
> [!IMPORTANT]
> Ionic Widgets SDK 4.0.0 requires Capacitor 8 and changes the public API, so your app won't build until you replace the removed APIs listed under Changed. If your iOS app uses Swift Package Manager, set its iOS deployment target to 16.0 before you upgrade. `authenticate()` now fails for a visitor who is already authenticated, so call `refreshAuthentication()` to renew a token.

Updated underlying SDKs:
- [Android Widgets SDK v4.0.0](#android-widgets-sdk-v400)
- [iOS Widgets SDK v4.0.0](#ios-widgets-sdk-v400)

##### Added
- Added `clearVisitorData()`, which clears the current visitor right away: it leaves the queue or ends the ongoing engagement without a survey, de-authenticates the visitor, unsubscribes them from push notifications and starts over with a new anonymous visitor.
- Added Swift Package Manager support on iOS, next to CocoaPods.
- Added `subscribeToTokenExpired()` and `unsubscribeFromTokenExpired()`. The SDK calls your callback once for each expired JWT, so your app can get a new token and pass it to `refreshAuthentication()`.

##### Changed
- On iOS, `configure()` can be called only once per app lifetime. A second call rejects, also while the first is still running.
- `authenticate()` now rejects when the visitor is already authenticated, including when called again with the same JWT. Call `refreshAuthentication()` to renew the JWT. To authenticate another visitor, call `deauthenticate()` first.
- When the visitor's JWT expires, the visitor stays authenticated and the engagement continues, but requests fail until `refreshAuthentication()` succeeds with a new JWT. Subscribe with `subscribeToTokenExpired()` to learn when to call it.
- With CocoaPods, the plugin's pod no longer depends on the `GliaWidgets` pod, because iOS Widgets SDK 4.0.0 is published through Swift Package Manager only. The pod contains the prebuilt SDK frameworks instead.
- With CocoaPods, `pod install` downloads the SDK frameworks from GitHub and checks their checksums, so the machines that run it need access to `github.com`.
- With CocoaPods, run `npx cap sync ios` after you reinstall `node_modules`, and when your CI restores a cached `Pods` directory.
- `glia_sdk_force_dynamic_linkage` and `open_telemetry_force_dynamic_linkage` do nothing and print a warning during `pod install`. Remove them from your Podfile.
- Raised the minimum requirements to the following:
  - Capacitor 8 (`@capacitor/core` 8.0.0)
  - iOS 16.0, for both the Xcode project and the App target, in apps that use Swift Package Manager. Apps that use CocoaPods keep iOS 15.1.
- Removed from the public API:
  - The `queueIds` option of `showEntryWidget()`, `startChat()`, `startAudio()`, `startVideo()` and `startSecureMessaging()`. Use `queueId`, which takes one optional queue ID. Without a queue ID, the visitor goes to the site's default queue. JavaScript code that still passes `queueIds`, or a `queueId` that isn't a string, gets no error and the visitor goes to the default queue too.
  - `Configuration.queueIds`. Pass a `queueId` to the methods that start an engagement instead.
  - `clearVisitorSession()`. Use `clearVisitorData()`.
  - `presentEntryWidget()`. Use `showEntryWidget()`.
  - `startSecureConversation()`. Use `startSecureMessaging()`.
  - `listQueues()`. Use `getQueues()`.
  - `showVisitorCodeViewController()`. Use `showVisitorCode()`.
  - `com.glia.widgets.ionic.Application` on Android. Remove it from your `AndroidManifest.xml`, or stop extending it.

##### Fixed
- `isAuthenticated()` resolves with the visitor's authentication state on iOS instead of rejecting.
- `refreshAuthentication()` rejects when the visitor is not authenticated, instead of never resolving on iOS and crashing on Android.
- `npx cap sync ios` installs the plugin's pod in CocoaPods apps that depend on `@salemove/widgets_sdk_ionic`.
- Android apps that install `@salemove/widgets_sdk_ionic` build again. The package left out `android/version-updater.gradle` and `android/version.properties`, so Gradle failed with `Could not read script '…/version-updater.gradle' as it does not exist`.

#### Android Widgets SDK v4.0.0
##### Added
- Added `GliaWidgets.subscribeToEvents()` and `unsubscribeFromEvents()` to observe engagement lifecycle events: `EngagementStarted`, `EngagementOngoing` (also sent when the media type changes) and `EngagementEnded`.
- Added `GliaWidgets.clearVisitorData()`. It ends the engagement, leaves the queue, stops push notifications and de-authenticates the visitor, in that order, before it clears the visitor's data. It has no callback.
- Added `GliaWidgets.getPushNotifications().handlePushNotificationClick()` and `pushMessageTypeOf()`. They replace the Core SDK's `handleOnMainActivityCreate()`. `handlePushNotificationClick()` opens the Glia screen for the tapped notification.
- Added `PushNotifications.updateRegistrationId()` to register Firebase installation IDs for push notifications.
- Added `Authentication.setTokenExpiredListener()`, which the SDK calls when the integrator's JWT expires.
- Authenticated visitors can swipe down in the chat to load older messages. This works only with interactions, not with the legacy flow.
- Visitors can return to a call or end it from the call notification. The notification also appears while the visitor is in the queue, where they can cancel the queued call.

##### Changed
- Removed from the public API:
  - `GliaWidgets.onAppCreate()`
  - `GliaWidgets.init(GliaWidgetsConfig)` without callbacks. Use `init()` with the completion and error callbacks.
  - `GliaWidgets.onRequestPermissionsResult()` and `GliaWidgets.onActivityResult()`. The SDK handles both itself.
  - `GliaWidgets.getAuthentication()` with a Core SDK `Authentication.Behavior`. Use the overload with the Widgets SDK `Authentication.Behavior`.
  - `GliaWidgetsConfig.Builder.setRequestCode()`
  - `GliaWidgetsConfig.Builder.setRegion(String)` and `setBaseDomain()`. Use `setRegion(Region)`.
  - `GliaWidgetsConfig.regionString`, `GliaWidgetsConfig.Regions` and `Region.Beta`
  - `String.toRegion()`
  - `StringProvider`, `StringKey` and `StringKeyPair` in `com.glia.widgets`
  - `CallVisualizer.onEngagementStart()` and `onEngagementEnd()`. Use the lifecycle events.
  - `CallVisualizer.showVisitorCodeDialog(Context)`. Use `showVisitorCodeDialog()`.
  - `CustomCardAdapter.getItemViewType(ChatMessage)` and `shouldShowCard(ChatMessage, Int)`, `CustomCardViewHolder.bind(ChatMessage, ResponseCallback)` and `WebViewViewHolder.isWebViewType(ChatMessage)`. Use the `CustomCardMessage` variants.
- `GliaWidgets.getEngagementLauncher()` and `getEntryWidget()` take a single optional `queueId: String?` instead of a list of queue IDs. Without a queue ID, or with one that isn't a site queue, the SDK uses the site's default queue. `subscribeToQueueStateUpdates()` still accepts several queue IDs.
- `GliaWidgets.getEntryWidget()` no longer throws when the SDK isn't initialized yet.
- `CallVisualizer` moved to the `com.glia.widgets.callvisualizer` package.
- `Authentication.authenticate()` now fails with `INVALID_INPUT` when the visitor is already authenticated, including when called again with the same token. Use `refresh()` to renew the token. To authenticate another visitor, call `deauthenticate()` and wait for it to complete first.
- The SDK no longer logs out authenticated visitors when the integrator's JWT expires. It keeps the visitor and the engagement and calls the token expired listener. Call `refresh()` with a new JWT to continue. A failed `refresh()` no longer logs the visitor out, and the "Please restart the app and log in again" toast is removed.
- The SDK no longer swallows exceptions thrown in integrator callbacks. It rethrows them on the main thread.
- Deprecated `GliaWidgets.clearVisitorSession()`. Use `clearVisitorData()`, which also stops push notifications.
- Removed the unused `FOREGROUND_SERVICE_MEDIA_PROJECTION` permission from the SDK manifest. Apps no longer inherit it through manifest merging.
- The survey screen closes right after the visitor submits the answers. If the request fails, the SDK retries it in the background.
- The welcome screen of Secure Conversations hides the attachment button until uploads work.

##### Fixed
- The SDK creates the site token reliably when it expires at the same time as the backend's token.
- Anonymous visitors stay in their session when the token rotates.
- Fixed a memory leak that could occur when the visitor changed the locale and then closed the chat screen.
- The chat scrolls to a new message after the visitor sends a file. The Delivered label stays under the latest delivered message.
- An audio or video upgrade offer closes when the engagement is transferred to another queue, another operator or Secure Conversations. Before, accepting such an offer could start a call without audio or leave the call screen stuck on "An operator will be with you shortly".
- The call timer counts from when the call connected.
- The audio call screen doesn't flash the video layout before the operator connects.
- The call screen shows the operator's avatar while the operator's video is paused or the call is on hold.
- The mute button appears unmuted until the call connects.
- The call screen doesn't get stuck when the audio call drops during an ongoing engagement.
- The call screen keeps the visitor's speaker choice and the transferring state during a transfer.
- Secure Conversations messages don't appear twice after the visitor goes back and reopens the chat.
- Fixed a rare crash that could occur when the visitor code dialog was dismissed.

#### iOS Widgets SDK v4.0.0
##### Added
- Added `Glia.clearVisitorData()`, which clears the current visitor right away, even offline: it leaves the queue or ends the ongoing engagement, closes the engagement UI, de-authenticates the visitor and unsubscribes them from Secure Conversations push notifications.
- Added `Authentication.setTokenExpiredHandler(_:)`. The SDK calls it once for each expired JWT, so your app can get a new token and pass it to `refresh(with:accessToken:)`.
- Authenticated visitors see the transcripts of previous interactions in the chat, including in Secure Conversations, and pull down to load older ones.

##### Changed
- Removed from the public API:
  - The Glia Core SDK (`GliaCoreSDK`) import. Every feature is available through `GliaWidgets`.
  - `Glia.clearVisitorSession(_:)`. Use `Glia.clearVisitorData()` instead.
  - `GliaError.clearingVisitorSessionDuringEngagementIsNotAllowed`. `clearVisitorData()` works during an engagement.
  - `getEngagementLauncher(queueIds:)` and `getEntryWidget(queueIds:)`. Use `getEngagementLauncher(queueId:)` and `getEntryWidget(queueId:)`, which take one optional queue ID.
  - `AlertConfiguration.expiredAccessTokenError` and its initializer parameter, the "Authentication issue" alert and the `ios.alert.expired_access_token.*` strings.
- Starting with 4.0.0, the SDK is available only through Swift Package Manager. CocoaPods is no longer supported. Earlier versions are unaffected.
- Authenticated visitors stay authenticated when your JWT expires, and their engagement continues. Until `refresh(with:accessToken:)` succeeds with a new JWT, requests fail with `Authentication.Error.expiredAccessToken`. A failed refresh no longer logs the visitor out.
- `authenticate(with:accessToken:)` fails with an "already authenticated" error when the visitor is already authenticated. The visitor and any ongoing engagement stay as they were. To authenticate a different visitor, call `deauthenticate(shouldStopPushNotifications:)` first.
- `Glia.configure` can be called only once per application lifetime. A second call throws `GliaError.sdkIsAlreadyConfigured`.

##### Fixed
- The "Chat ongoing" item no longer stays in the Entry Widget, and starting a chat works again, after the visitor dismisses an error alert while waiting to be queued.
- Fixed Call Visualizer memory leaks and missing minimize and maximize events.
- The visitor's video appears again after the operator reconnects.
- Operator and visitor video appear on the Call screen when the engagement is accepted while the Call screen is minimized.
- Image previews in the chat upload list are sharp.
- The survey closes once the visitor's answers are valid, and the SDK retries a failed submit in the background.
- The settings alert appears only when the visitor has denied a media permission.
- Improved the reliability of SDK initialization.

### 3.6.0
> [!IMPORTANT]
> Ionic Widgets SDK 3.6.0 no longer supports API keys: both site API keys and Service Credential API keys are removed. Remove `apiKey` and `authorizationMethod` from your `configure()` call before upgrading, or your TypeScript code won't compile.

Updated underlying SDKs:
- [Android Widgets SDK v3.6.0](#android-widgets-sdk-v360)
- [iOS Widgets SDK v3.6.0](#ios-widgets-sdk-v360)

##### Changed
- Removed from the public API:
  - `Configuration.apiKey`
  - `Configuration.authorizationMethod`
  - `ApiKey`
  - `SiteApiKey`
  - `UserApiKey`
  - `AuthorizationMethod`

#### Android Widgets SDK v3.6.0
##### Changed
- You configure the SDK with the site ID and region only, so your app no longer needs to contain an API key ID and secret.
- Removed from the public API:
  - `AuthorizationMethod`
  - `SiteApiKey`
  - `GliaWidgetsConfig.Builder.setAuthorizationMethod()`
  - `GliaWidgetsConfig.Builder.setSiteApiKey()`
  - `GliaWidgetsConfig.authorizationMethod`

#### iOS Widgets SDK v3.6.0
##### Changed
- The SDK initializes with the site ID and environment only. The Service Credential API key ID and secret are no longer needed in the app.
- Removed `Configuration.authorizationMethod`, the `authorizationMethod` parameter of `Configuration.init`, and the `Configuration.AuthorizationMethod` type.
- Removed `GliaError.invalidSiteApiKeyCredentials`. Configuration failures are reported as `GliaError.internalError`.

### 3.5.8
> [!IMPORTANT]
> Ionic Widgets SDK 3.5.7 (bundling Android Widgets SDK 3.5.5) required Kotlin 2.2.0 or higher on Android and, in apps that use Jetpack Compose, `compileSdk` 37 and AGP 9.1.0. If your Android app does not build with 3.5.7, upgrade to 3.5.8.

Updated underlying SDK:
- [Android Widgets SDK v3.5.6](#android-widgets-sdk-v356)

#### Android Widgets SDK v3.5.6
##### Changed
- Lowered the minimum build requirements to the following:
  - Kotlin 2.1.0
  - `compileSdk` 36
  - Android Gradle plugin (AGP) 8.12.0
  - Gradle 8.13
  - Java 17

### 3.5.7
##### Changed
- Added compatibility with Android Gradle Plugin (AGP) 9.

Updated underlying SDKs: 
- [Android Widgets SDK v3.5.5](#android-widgets-sdk-v355)
- [iOS Widgets SDK v3.5.9](#ios-widgets-sdk-v359)  

#### Android Widgets SDK v3.5.5 
##### Changed
- Custom card web content is restricted:
  - Links: A card opens content outside the app only when the visitor taps an `http`, `https`, `tel`, or `mailto` link. Navigation started by card scripts, redirects, and all other URL schemes are blocked.
  - Iframes and forms: Iframes do not load, except inline `srcdoc` iframes. Form submissions are blocked.
  - WebView access: Cards cannot access content providers or open new windows.
##### Fixed
- File uploads work on Android 7–9. 
- Audio and video upgrade requests and diagnostic logging work on devices set to various languages.
- In Call Visualizer video calls, the call service starts with only the media types the visitor uses.
- Visitors can open a video they sent from the Photo Picker without the app crashing.
- Visitors receive operator messages reliably.

#### iOS Widgets SDK v3.5.9 
##### Changed
- Custom cards open external links only when the visitor taps a link. Links opened by card scripts are blocked.
##### Fixed
- When Glia rejects an anonymous visitor's access token, the SDK renews the token automatically and the visitor's session continues.
- Visitors receive operator messages reliably.

### 3.5.6

Updated underlying SDKs:
- [Android Widgets SDK v3.5.3](#android-widgets-sdk-v353)
- [iOS Widgets SDK v3.5.7](#ios-widgets-sdk-v357)

#### Android Widgets SDK v3.5.3
##### Fixed
- Fixed an issue where call audio could cut out when the app was moved to the background or the device screen turned off during an ongoing call.
- Fixed a crash that could occur when a background network request failed due to a temporary DNS resolution error.
- Improved TalkBack accessibility so that chat bot responses are now announced automatically as soon as they appear in the chat.

#### iOS Widgets SDK v3.5.7
##### Changed
- Upgraded the internal WebRTC dependency to the Chrome M149 branch, improving the security and stability of audio and video calls.

### 3.5.5

Updated underlying SDKs:
- [iOS Widgets SDK v3.5.6](#ios-widgets-sdk-v356)

#### iOS Widgets SDK v3.5.6
##### Fixed
- Fixed a performance issue where the app experienced a drop in frame rate during an active Live Observation session.
- Fixed a Call Visualizer crash that could occur when the operator ended a video engagement while the visitor had the video UI minimized.
- Resolved a Live Observation issue, affecting only Flutter apps, where the feed could appear distorted or go dark after the visitor logged in.

#### iOS Widgets SDK v3.5.5
##### Fixed
- Resolved an issue where a Live Observation session persisted after the visitor ended the engagement, causing the operator to continue seeing the visitor's screen.
- The SnackBar now correctly updates its styling when the SDK is reconfigured with a new theme.
- Fixed the alert background color and close button color to apply correctly from Remote Configuration JSON.

### 3.5.4

#### Fixed
- Fixed the `endEngagement()` method not working on iOS.
- Fixed the `queueIds` parameter not being passed to `startAudio()` and `startVideo()` methods.

Updated underlying SDKs:
- [Android Widgets SDK v3.5.2](#android-widgets-sdk-v352)
- [iOS Widgets SDK v3.5.4](#ios-widgets-sdk-v354)

#### Android Widgets SDK v3.5.2
##### Added
- Improved screen reader accessibility across the SDK, including adding a button role to the chat bubble, a visible label to the message input field, and hints to confirmation dialog buttons.

##### Changed
- Updated the Stay In Touch permission dialog to align with Android guidelines, replacing the two-button layout with a single Continue button.

##### Fixed
- Fixed a crash that could occur during engagement transfers when multiple operator status items shared the same identifier.
- Fixed an issue where the previous operator's connection and joined status was removed from chat history during an engagement transfer.

#### iOS Widgets SDK v3.5.4
##### Fixed
- Resolved an issue where the visitor stopped receiving operator messages after a transfer.
- Fixed an issue where the chat operator header displayed incorrect operator data after an engagement transfer.
- Fixed an issue where links in operator messages were not clickable on iOS 26.

### 3.5.3

Updated underlying SDKs:
- [iOS Widgets SDK v3.5.3](#ios-widgets-sdk-v353)

#### iOS Widgets SDK v3.5.3
##### Fixed
- Fixed an issue where the SDK UI remained open and unresponsive after ending an engagement programmatically.
- Improved VoiceOver accessibility by adding hints to several action elements, including the Deny button in the permission dialog.
- Resolved an issue where the Live Observation indicator was not displayed correctly over other UI elements.

### 3.5.2

Updated underlying SDKs:
- [iOS Widgets SDK v3.5.2](#ios-widgets-sdk-v352)

#### iOS Widgets SDK v3.5.2
##### Fixed
- Fixed a crash that could occur when a CoBrowsing session with Live Observation was initiated.

### 3.5.1

Updated underlying SDKs:
- [Android Widgets SDK v3.5.1](#android-widgets-sdk-v351)
- [iOS Widgets SDK v3.5.1](#ios-widgets-sdk-v351)

#### Android Widgets SDK v3.5.1
##### Added
- Added accessibility support for the chat attachment selector, ensuring control roles are properly announced by screen readers.
- Added accessibility hints for survey item titles, ensuring questions are properly announced on the survey dialog.

#### iOS Widgets SDK v3.5.1
##### Changed
- Removed unnecessary payload data from SDK logs to improve security and reduce log noise.

##### Fixed
- Resolved a UI freeze that occurred when ending an engagement programmatically.
- Fixed a crash that occurred during Unified Customization UI configuration.

### 3.5.0

Updated underlying SDKs:
- [Android Widgets SDK v3.5.0](#android-widgets-sdk-v350)
- [iOS Widgets SDK v3.5.0](#ios-widgets-sdk-v350)

#### Android Widgets SDK v3.5.0
### Added
- Added support for service credentials, a new capability that aligns service-to-service API keys with Glia’s access management framework.

### Changed
- Site API key is now deprecated in favor of service credentials API key authentication.
- Enhanced telemetry logging to include API key type information for better monitoring and diagnostics.

### Fixed
- Resolved a couple of issues that were caused by missing proguard rules for the `jni_zero` package to protect it from obfuscation.

#### iOS Widgets SDK v3.5.0
### Added
- Added support for service credentials, a new capability that aligns service-to-service API keys with Glia’s access management framework.
- Enhanced Live Observation to capture all key windows, including bubbles, Glia alerts, system alerts, picker menus, and more, making them visible to the operator.

### Changed
- Site API key is now deprecated in favor of service credentials API key authentication.
- 🚨 Breaking change: Removed the white label configuration (`isWhiteLabelApp`) that were deprecated in version 3.1.0.

### Fixed
- Resolved an issue where the call duration was not shown consistently for audio calls.
- Fixed a font rendering issue related to UIKit to SwiftUI conversion.
- Corrected an issue where top and bottom text alignment in CallView could not be updated via Remote Customization JSON configuration.

### 3.4.0

Updated underlying SDKs:
- [Android Widgets SDK v3.4.0](#android-widgets-sdk-v40)
- [iOS Widgets SDK v3.4.0](#ios-widgets-sdk-v340)

#### Android Widgets SDK v3.4.0
##### Added
- Added a real-time connection quality notice that appears during periods of poor or lost connectivity.

##### Changed
- Improved the file attachment functionality so that videos can now be recorded directly within the app to send as attachments.
- Updated Glia branding on dialogs.

##### Fixed
- Video engagements now automatically reestablish after the app is restarted.
- Resolved an issue where audio streaming failed to reestablish automatically after a network disconnection of up to two minutes.
- Fixed a rare `IllegalStateException` that occurred during a chat transfer while the app was in the background.
- Resolved an issue where the `enableBubbleInsideApp` setting was not functioning correctly for chat bubble configurations.
- Corrected inconsistent button states and background display issues on the Call screen for specific devices.
- Resolved an issue with taking photos to send as attachments.
- Fixed an issue where the bubble disappeared after an operator ended a live engagement that started as a Secure Conversation, even if unread messages were present.

#### iOS Widgets SDK v3.4.0
##### Added
- Added a real-time connection quality notice that appears during periods of poor or lost connectivity.

##### Changed
- Improved the file attachment functionality by ensuring that only allowed attachment type options are displayed.

##### Fixed
- Video engagements in Call Visualizer now automatically reestablish after the app is restarted.
- Resolved a delay in reestablishing Live Observation when moving the app from the background to the foreground.
- Resolved an issue where audio streaming failed to reestablish automatically after a network disconnection of up to two minutes.
- Fixed a couple of issues where audio engagements failed to restore properly, for example, after a network change.
- Corrected the text alignment of the Live Observation indicator to ensure it uses leading alignment.
- Unified the styling of survey input fields to ensure design consistency between iOS and Android.

### 3.3.3

Updated underlying SDKs:
- [Android Widgets SDK v3.3.3](#android-widgets-sdk-v333)
- [iOS Widgets SDK v3.3.3](#ios-widgets-sdk-v333)

#### Android Widgets SDK v3.3.3
##### Changed
- Improved internal logging capabilities.

##### Fixed
- Fixed a crash that occurred when navigating back from the Chat, Audio, or Video screens.

#### iOS Widgets SDK v3.3.3
##### Changed
- The minimum deployment version has been changed to iOS 15.1. (Note that in version 3.3.1, the minimum deployment version was previously increased from iOS 14 to iOS 15.5).
- Improved internal logging capabilities.

##### Fixed
- The text positioning of the Live Observation indicator (SnackBar) was corrected, ensuring its content is aligned to the left.

### 3.3.2

We identified an issue in this release, please use 3.3.3 or higher instead.

Updated underlying SDKs:
- [Android Widgets SDK v3.3.2](#android-widgets-sdk-v332)

#### Android Widgets SDK v3.3.2
##### Fixed
- Corrected a typo in the US base domain configuration.
- The outside app bubble is no longer shown when there is no engagement.
- Fixed a `ClassCastException` that occurred in the SDK due to an ID collision.

### 3.3.1

We identified an issue in this release, please use 3.3.3 or higher instead.

#### Added
- The new method `hideVisitorCode()` allows closing the Call Visualizer's visitor code dialog programmatically.

Updated underlying SDKs:
- [Android Widgets SDK v3.3.1](#android-widgets-sdk-v331)
- [iOS Widgets SDK v3.3.1](#ios-widgets-sdk-v331)

#### Android Widgets SDK v3.3.1
##### Added
- The new method `hideVisitorCodeDialog()` allows closing the Call Visualizer's visitor code dialog programmatically.
- The chat bubble now shows a pulsing halo animation when the visitor is waiting to be connected.

##### Changed
- Refactored `GliaWidgetsConfig` to use `Region` instead of `String` for region configuration, and deprecated the previous `String` type used for this setting.
- Improved the reliability and connection stability of audio and video calls.

##### Fixed
- Fixed an issue causing the SDK to crash on older devices running Android 7.0 (API 24) and Android 7.1 (API 25).

#### iOS Widgets SDK v3.3.1
##### Added
- The new method `hideVisitorCodeViewController()` allows closing the Call Visualizer's visitor code dialog programmatically.

##### Changed
- Improved the reliability and connection stability of audio and video calls.
- The minimum deployment version has been increased from iOS 14 to iOS 15.5.

##### Fixed
- Fixed an issue where messages were not delivered and the operator typing indicator animation did not work after a Secure Conversation was upgraded to a live engagement.
- Operator typing indicator animation keeps working correctly also after an attachment is uploaded.
- Fixed a bug where the visitor could not close Chat when the session timed out in the background.
- Significantly reduced memory consumption when uploading a lot of attachments to the chat.

### 3.3.0

Updated underlying SDKs:
- [Android Widgets SDK v3.3.0](#android-widgets-sdk-v330)
- [iOS Widgets SDK v3.3.0](#ios-widgets-sdk-v330)

#### Android Widgets SDK v3.3.0
##### Changed
- Significantly improved logging to enhance monitoring and diagnostic capabilities.
- Upgraded Kotlin version to 2.1.21 and the AGP (Android Gradle Plugin) version to 8.13.0.
- Upgraded the internal WebRTC dependency to the Chrome M138 branch.
- Enhanced Live Observation state management, ensuring the pause/resume status persists correctly when changed during queueing and is retained after engagement ends.

##### Fixed
- Fixed an issue where the chat screen was crashing in rare cases due to unfinished animations.

#### iOS Widgets SDK v3.3.0
##### Changed
- Significantly improved logging to enhance monitoring and diagnostic capabilities.

##### Fixed
- Fixed a bug where authentication during an ongoing audio call disabled the chat button.
- Aligned operator name display across Widgets screens to consistently show only the first name.

### 3.2.2

Updated underlying SDKs:
- [Android Widgets SDK v3.2.2](#android-widgets-sdk-v322)
- [iOS Widgets SDK v3.2.2](#ios-widgets-sdk-v322)

### Android Widgets SDK v3.2.2
#### Added
- Implemented site info caching for 10 seconds to reduce frequent API calls.

#### Changed
- Integrators can now extend the Glia SDK's built-in `GliaFcmService`.
- Improved `GliaWidgets.init()` exception causes, providing more informative messages for `com.glia.widgets.GliaWidgetsException` when the SDK fails to initialize due to credential issues.
- Updated Unified Customization for survey screen and added some configuration options.
- Replaced the custom survey view with a bottom sheet design to improve display behavior, addressing issues like full-screen expansion and background transparency.

#### Fixed
- Unified a design difference between iOS and Android related to applying styles to survey input fields.
- Corrected an error where cached locale strings failed to receive updates depending on the device's time zone relative to UTC. Locale strings now update immediately on device restart.
- Fixed an issue that caused a crash when establishing media streams.
- Addressed memory leak issues, improving overall performance and stability.
- Aligned operator name display across Widgets screens to consistently show only the first name.

### iOS Widgets SDK v3.2.2
#### Changed
- The header of the Chat screen now has a shadow.
- Updated Unified Customization for survey screen and added some configuration options.

#### Fixed
- Fixed an issue that the visitor survey was not opening after ending the chat.
- Fixed a bug where a failed engagement could not be closed.
- Fixed an issue of app crashing when uploading attachments to the chat during a Live Observation.
- Unified a design difference between iOS and Android related to applying styles to survey input fields.

### 3.2.1

Updated underlying SDKs:
- [iOS Widgets SDK v3.2.1](#ios-widgets-sdk-v321)

#### Added
- Added support for subscribing to the count of the unread secure messages.

#### iOS Widgets SDK v3.2.1
##### Changed
- Phoenix Client iOS dependency has been updated to version 5.3.5.

##### Fixed
- For authenticated visitors, the Chat screen on iOS now does not show a separate close button, only the left arrow, matching the Android UI. 
- When a visitor requests a live chat after leaving Secure Messaging, they are now automatically enqueued.
- The "Leave Current Conversation" dialog is now correctly shown when an ongoing transferred Secure Messaging engagement exists and the visitor decides to start a new engagement.

### 3.2.0

Updated underlying SDKs:
- [Android Widgets SDK v3.2.0](#android-widgets-sdk-v320)
- [iOS Widgets SDK v3.2.0](#ios-widgets-sdk-v320)

#### Android Widgets SDK v3.2.0
##### Changed
- The Add Attachment and Send Message buttons are now enabled and disabled instead of appearing or disappearing.
- All screen sharing functionality has been completely removed from both the Widget SDK and Core SDK.

##### Fixed
- Unified several design differences between iOS and Android, including dialog element sizing, confirmation dialog padding, avatar size and placeholder padding, and various survey elements.
- Fixed an issue with visitor deauthentication where the engagement would end when the authentication behavior was configured as `FORBIDDEN_DURING_ENGAGEMENT`.

#### iOS Widgets SDK v3.2.0
##### Changed
- All screen sharing functionality has been completely removed from both the Widget SDK and Core SDK.

##### Fixed
- Unified several design differences between iOS and Android, including snackbar background color on Chat and Call screens, avatar size and placeholder padding, and various survey elements.
- Fixed freezing during push notification setup when an APNs token was not passed to the SDK.
- The visitor survey now opens correctly after ending a chat.
- The default selected option can now be deselected for single-choice questions in surveys.
- Fixed an issue where the End button briefly appeared when the visitor closed Chat screen while being enqueued.
- The unread messages bubble now correctly disappears from the Chat screen after messages are read.
- Fixed a bug in SDK versions 3.1.0 and 3.1.1 where the bubble did not appear after visitor authentication during an ongoing engagement.

### 3.1.1

#### Added
- Added support for push notifications.
- Several new methods are now available: `showEntryWidget()`, `hideEntryWidget()`, `startSecureMessaging()`, `getQueues()`, `showVisitorCode()`, `getVisitorInfo()`, `updateVisitorInfo()`, `endEngagement()`, `subscribeToPushNotificationTypes()`.

#### Changed
- The `configure` method now includes several new parameters.
- The `startChat()`, `startAudio()`, and `startVideo()` methods have a new optional `queueIds` parameter.
- The `deauthenticate()` method now includes a new `stopPushNotifications` parameter.
- The following methods are now deprecated:
  - `presentEntryWidget()` - Please use `showEntryWidget()` instead.
  - `startSecureConversation()` - Please use `startSecureMessaging()` instead.
  - `listQueues()` - Please use `getQueues()` instead.
  - `showVisitorCodeViewController()` - Please use `showVisitorCode()` instead.

### 3.0.0

Glia Widgets Ionic SDK introduced.

#### Added
- Entry Widget
- Secure Conversations v2


## Documentation

For detailed documentation and API reference, please visit [Glia Knowledge Base](https://docs.glia.com/glia-mobile).

## Support

For technical support and questions, please contact [Glia Service Desk](https://glia.atlassian.net/servicedesk/customer/portal/1).
