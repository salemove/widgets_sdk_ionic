# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this repo is

`@salemove/widgets_sdk_ionic` is a Capacitor plugin that wraps the native GliaWidgets SDKs (iOS Swift, Android Java) and exposes them to Ionic/Capacitor apps via a TypeScript API. Published to GitHub Packages.

## Platform Services

> Read by Glia's engineering knowledge base and review bots. Update it when a
> dependency is added or removed.

This wrapper reaches no Glia backend service directly — it delegates to the
native Widgets SDKs, which in turn go through the Core SDKs. The Glia libraries
it depends on:

| Library | Role |
|---------|------|
| `android-sdk-widgets` | Native Widgets SDK for Android |
| `ios-sdk-widgets` | Native Widgets SDK for iOS |
| `ios-sdk` | iOS Core SDK (`GliaCoreSDK`), which the plugin also imports |
| `ios-core-sdk-dependency` | `GliaCoreDependency`, a dependency of the iOS Core SDK |
| `ios-telemetry` | `GliaOpenTelemetry`, GliaLogger / GliaTracer on the iOS side, which the plugin also imports |
| `phoenix-channels-kmm-bundle` | `PhoenixChannelsClient`, a dependency of the iOS Core SDK |
| `android-telemetry` | GliaLogger / GliaTracer on the Android side |

Under CocoaPods every iOS Glia library is a prebuilt xcframework that the pod vendors itself, pinned in `ios/glia_widgets_sdk.json` from the `Package.swift` of the `ios-sdk-widgets` release.

## Commands

```bash
npm run build          # docgen → tsc → rollup → dist/
npm run lint           # ESLint + Prettier check + SwiftLint
npm run fmt            # Auto-fix all three
npm run verify:web     # TypeScript build only
npm run verify:android # cd android && ./gradlew clean build test
npm run verify:ios     # xcodebuild -scheme GliaWidgetsIonic -destination generic/platform=iOS

# Podspec helper tests (from example-app/)
bundle exec ruby ../scripts/__tests__/glia_sdk_binaries_test.rb

# Update native dependency versions (CI also has workflows for these)
cd android && ./gradlew glia-widgets-ionic:saveGliaAndroidWidgetsSdkVersion --sdkVersion=X.Y.Z
cd android && ./gradlew glia-widgets-ionic:saveGliaTelemetryLibVersion --sdkVersion=X.Y.Z
```

## Architecture

Three layers. TypeScript is the public surface; both native layers are thin wrappers around the real GliaWidgets SDKs.

```
src/                          TypeScript API + Capacitor bridge
ios/Sources/GliaSdkPlugin/    Swift (GliaWidgets Swift package, or its prebuilt xcframeworks under CocoaPods)
android/src/main/java/        Java (com.glia:android-widgets)
example-app/                  Vite test app, not published
```

### TypeScript layer (`src/`)

`definitions.ts` defines the public `GliaSdk` interface and all types. `glia-sdk.ts` implements it in `GliaSdkImpl`, which calls through to the native Capacitor plugin registered as `'GliaSdk'`. `index.ts` exports a singleton instance.

Key non-obvious transforms in `glia-sdk.ts`:

- **`uiUnifiedConfig`** — if it's a JS object, it's `JSON.stringify`'d before calling native (native expects a string).
- **Primitive return unwrapping** — Capacitor can't resolve a promise with a bare primitive. Methods that return one use a wrapper object on the native side (e.g., `{ isAuthenticated: bool }`) and unwrap it in `GliaSdkImpl` (e.g., `isAuthenticatedInternal()` → `.isAuthenticated`).
- **Unread message count** — a single native listener for `gliaWidgetsUnreadMessageCountChanged` is registered in the `GliaSdkImpl` constructor and fans out to a JS `Set` of callbacks. `subscribeToUnreadMessageCount` / `unsubscribeFromUnreadMessageCount` are JS-only; there are no corresponding native plugin methods.

**Queue ID** — `showEntryWidget`, `startChat`, `startAudio`, `startVideo` and `startSecureMessaging` pass their options to native unchanged. Both native layers read one optional `queueId` with `call.getString("queueId")` and pass it to `getEntryWidget` / `getEngagementLauncher`. Without one, the SDK uses the site's default queue. A `queueId` that is not a string counts as absent, because Capacitor's `call.getString` returns nil/null for non-string values on both platforms.

**Token expired subscription** — native 4.0.0 keeps an authenticated visitor whose JWT expired and calls one process-wide handler (`setTokenExpiredHandler` on iOS, `setTokenExpiredListener` on Android) instead of logging the visitor out. Both platforms set it when `configure()` succeeds, through an `Authentication` obtained only for that, so it does not depend on `authenticate()`, and emit `gliaWidgetsTokenExpired`. On Android, getting an `Authentication` sets its behavior in the Core SDK, so `GliaSdk.java` passes the behavior of the last `authenticate()` call, and the Core SDK creates the object that holds the listener when it is initialized, so it is set after every successful `configure()`. The Android listener catches exceptions, because the Widgets SDK rethrows one from the listener on the main thread. Only iOS calls a handler that is set after the expiry, so `GliaSdkImpl` remembers the expiry and calls a callback subscribed later right away, on both platforms. It forgets the expiry when `authenticate()`, `refreshAuthentication()`, `deauthenticate()` or `clearVisitorData()` resolves. The native SDKs keep the authenticated session in memory only, so a relaunched app has an anonymous visitor until it calls `authenticate()` again. Without an `Authentication` from `authenticate()`, `refreshAuthentication()` gets one with the behavior of the last `authenticate()` call (`forbiddenDuringEngagement` without one), and the native SDK rejects the refresh of an anonymous visitor. The JS listener is registered once in the constructor, like the unread message count one, and the API names match the React Native SDK.

### iOS (`ios/Sources/GliaSdkPlugin/`)

`GliaSdkPlugin.swift` is a pure thin wrapper: it declares `pluginMethods` and `@objc` bridge methods, each of which does nothing but call into `GliaSdk.swift`. Logic lives exclusively in `GliaSdk.swift`.

All UIKit calls in `GliaSdk.swift` must be dispatched to `DispatchQueue.main.async`.

**iOS ships through both CocoaPods and Swift Package Manager.** Integrators' Capacitor apps use either, and one app cannot mix the two. The Swift target, and therefore the module, is named `GliaWidgetsIonic` under both (sources stay in `ios/Sources/GliaSdkPlugin/`), so apps `import GliaWidgetsIonic` for `Glia.initialize()`.

**Swift Package Manager.** Notes on `Package.swift`:
- Capacitor makes the app's `CapApp-SPM` depend on a product named after the app's npm dependency key (`fixName` in `@capacitor/cli`), and SwiftPM needs that product to exist; the package name does not matter. `Package.swift` therefore ships two products for the one target: `GliaWidgetsIonic` for the `glia-widgets-ionic` key (the example app) and `SalemoveWidgetsSdkIonic` for the published name `@salemove/widgets_sdk_ionic`. Never rename or remove either.
- `capacitor-swift-pm` is required `from: "8.0.0"`, Capacitor's plugin convention (8.x only). On `cap sync`, Capacitor rewrites a plugin's `from:` to the app's Capacitor major when the majors differ. Never use a branch: `cap sync` does not rewrite it, and it overrides the app's Capacitor version.
- The platform is `.iOS(.v16)`, although GliaWidgets requires only 15.1 and the podspec keeps 15.1. Capacitor writes the app's `CapApp-SPM` platform from only the major part of the first `IPHONEOS_DEPLOYMENT_TARGET` in `project.pbxproj` (the project-level setting), as it is when `npx cap spm-migration-assistant` or `cap sync` runs. So 15.x becomes iOS 15.0, and SwiftPM rejects a dependency with a higher minimum. SPM apps therefore set `IPHONEOS_DEPLOYMENT_TARGET` to 16.0 for both the project and the App target before they migrate or sync. Xcode's Minimum Deployments field changes only the target's setting. Declaring 16.0 makes SwiftPM's error name that version.

**iOS SDK binaries under CocoaPods.** GliaWidgets 4.0.0 and later are published through Swift Package Manager only, so the podspec does not depend on a `GliaWidgets` pod: it vendors the prebuilt xcframeworks of the package's `GliaWidgetsXcf` product, `GliaWidgets` included. On every `pod install`, `scripts/glia_sdk_binaries.rb` reads their URLs and SHA-256 checksums from `ios/glia_widgets_sdk.json`, downloads each zip with `curl` into `~/Library/Caches/CocoaPods/GliaWidgetsIonic` unless it is there, rejects a checksum mismatch, and extracts it into `glia-sdk-frameworks/<target>-<checksum>/` at the package root. That folder is gitignored. CocoaPods then links and embeds the frameworks under any linkage. `GliaOpenTelemetry` is the one static xcframework: CocoaPods force-loads it into the pod although `GliaCoreSDK` and `GliaWidgets` already contain it, so the app logs `Class … is implemented in both` for its OpenTelemetry and SwiftProtobuf classes at launch. That is accepted; the plugin imports the module, so it stays vendored. `xcodebuild build` does not catch embedding failures: launch the app to verify.

**Two podspecs, one spec.** Capacitor names the pod after the app's npm dependency key (`fixName` in `@capacitor/cli`), and CocoaPods requires the spec's name to match: `@salemove/widgets_sdk_ionic` gives `pod 'SalemoveWidgetsSdkIonic'`, the example app's `glia-widgets-ionic` gives `pod 'GliaWidgetsIonic'`. `SalemoveWidgetsSdkIonic.podspec` therefore evaluates `GliaWidgetsIonic.podspec` as itself, and the spec takes its name from its file name. Both set `module_name` to `GliaWidgetsIonic`. Never rename or remove either podspec.

The iOS SDK version is declared in **two places that must be kept in sync**:
- `ios/glia_widgets_sdk.json` — `version` and the binary targets of that `ios-sdk-widgets` release. Write it only with `.github/scripts/write_glia_widgets_sdk_binaries.rb <path to the release's Package.swift> <version>`.
- `Package.swift` — `.package(url: "...", exact: "<version>")`

The `set-ios-sdk-version.yml` workflow updates both and runs `bundle exec pod install` in `example-app/ios/App`. When bumping by hand, run that `pod install` too: the pod's `Podfile.lock` checksum hashes the stored spec, whose framework paths carry each binary's checksum, so it changes on every SDK bump.

### Android (`android/src/main/java/com/glia/widgets/ionic/`)

Same split: `GliaSdkPlugin.java` is a thin `@CapacitorPlugin` wrapper; logic lives in `GliaSdk.java`.

Android dependency versions live in `android/version.properties`, **not** in `package.json`. The `version-updater.gradle` script exposes the Gradle tasks listed above to update them.

### Example app (`example-app/`)

References the SDK locally via `"glia-widgets-ionic": "file:.."`, which exposes the whole repo rather than the published `files` of `package.json`. CI's `test-android` job therefore installs the `npm pack` tarball instead, so that an Android file left out of the package fails the build.

The environment file is gitignored — create it before running:

```typescript
// example-app/src/environments/environment.ts
export const environment = {
  IONIC_SITE_ID: 'your-site-id',
  IONIC_REGION: 'us',
  IONIC_COMPANY_NAME: 'YourCompany',
};
```

After creating it: `npm run build` (root) → `cd example-app && npm install --legacy-peer-deps && npm run build && npx cap sync`.

**Two iOS projects, one per package manager**, share the web app, its plugins and `package.json`. `capacitor.config.ts` takes the iOS folder from `IOS_PROJECT_DIR` (default `ios`); CI builds both.
- `ios/` uses CocoaPods: `npx cap sync ios`, then open `ios/App/App.xcworkspace`.
- `ios-spm/` uses SPM: `npm run sync:ios-spm`, then open `ios-spm/App/App.xcodeproj`. The App target depends on the local `ios-spm/App/CapApp-SPM` package, which the sync regenerates from the installed plugins, so never edit its `Package.swift`. Its `Package.resolved` is gitignored: the Glia dependencies are pinned exactly in the root `Package.swift`, and third-party plugin dependencies resolve within the ranges their plugins declare.

**iOS pod operations must use `bundle exec`** — always run `bundle exec pod install` / `bundle exec pod update` from inside `example-app/`, never bare `pod`. The `Gemfile` pins CocoaPods, xcodeproj, and activesupport to versions known to work; bare `pod` silently picks up whatever is installed globally.

### Ruby Podfile scripts (`scripts/`)

- `glia_sdk_binaries.rb` — downloads and vendors the iOS SDK xcframeworks for the podspec (see the iOS section). Tested by `scripts/__tests__/glia_sdk_binaries_test.rb`, which is not published.
- `glia_sdk_linkage_hook.rb` (`glia_sdk_force_dynamic_linkage`) and `open_telemetry.rb` (`open_telemetry_force_dynamic_linkage`) — deprecated no-ops that warn during `pod install`. They used to force the Glia and OpenTelemetry pods to link dynamically; vendored xcframeworks are embedded under any linkage, so there is nothing left to relink. Integrator Podfiles still `require` and call them, so they must keep loading.

## Adding a new public API method

Changes are required in 6 files across 3 languages. Missing any one breaks the method silently or at runtime. The `check-plugin-methods` job in `run-tests.yml` fails when a method that `src/glia-sdk.ts` calls on `GliaSdkIonicPlugin` is missing from iOS `pluginMethods` or from Android's `@PluginMethod` methods. Native method names must therefore match the JS call exactly, including `Internal` suffixes such as `isAuthenticatedInternal`.

1. **`src/definitions.ts`** — add to the `GliaSdk` interface. The `docgen` step (`npm run build`) only picks up types reachable from this interface; new types must be referenced here.
2. **`src/glia-sdk.ts`** — implement in `GliaSdkImpl`, call through to `GliaSdkIonicPlugin`. If the method returns a primitive, use a wrapper object and unwrap the result (see `isAuthenticated` / `isAuthenticatedInternal` as the pattern).
3. **`ios/Sources/GliaSdkPlugin/GliaSdkPlugin.swift`** — add a `CAPPluginMethod` entry to `pluginMethods` and a corresponding `@objc` method that delegates to `implementation`.
4. **`ios/Sources/GliaSdkPlugin/GliaSdk.swift`** — add the `@objc public func` implementation. Dispatch UI work to `DispatchQueue.main.async`. Resolve with `call.resolve()` or `call.resolve([key: value])`; reject with `call.reject(message)`.
5. **`android/.../GliaSdkPlugin.java`** — add `@PluginMethod public void methodName(PluginCall call)` delegating to `implementation`.
6. **`android/.../GliaSdk.java`** — add the implementation. Resolve via `call.resolve(new JSObject().put(key, value))` or plain `call.resolve()`.

### Adding a new native event (subscription)

The unread message count is the reference implementation. The pattern:
- **Native (both platforms)**: after a triggering condition, call `eventEmitter.notify("eventName", params)` (Android) or `self?.eventEmitter?("eventName", data)` (iOS).
- **TypeScript**: in the `GliaSdkImpl` constructor, register one `GliaSdkIonicPlugin.addListener("eventName", ...)` and fan out to a user-facing `Set` of callbacks. Expose `subscribeToX` / `unsubscribeFromX` methods on the interface — these are JS-only and require no native plugin method entry.

## Conventions

**Deprecated method aliases** — every deprecated method simply delegates to its replacement without any branching. When adding a new method that supersedes an old one, keep the old method as a one-liner delegate and mark it `@Deprecated` / `@deprecated`. Never duplicate logic. Major releases remove deprecated aliases. A method whose replacement changes behavior is removed, not aliased: 4.0.0 removed `clearVisitorSession`, because `clearVisitorData` also de-authenticates the visitor and ends the engagement without a survey.

**Pre-commit secret scan** — `.git-hooks/pre-commit` runs the company gitleaks hook from `~/.git-hooks` if present, and otherwise scans staged changes with gitleaks and trufflehog itself. It is not enabled automatically; to use it, run `git config core.hooksPath .git-hooks`.

**`plist` override** — `package.json` and `example-app/package.json` override `plist` to `^6.0.1`, because `@capacitor/cli`, `native-run` and `simple-plist` still ask for `plist` 3.x, which `npm audit` reports for GHSA-rwwr-mcmf-whxp. `plist` 5 and later are ES modules only, so these CommonJS tools load it through Node's `require()` of ES modules: Node 22.12 or later. Remove both overrides when `@capacitor/cli` and its dependencies ask for `plist` 5.0.1 or later themselves.

**Version PRs** — all CI workflows that bump native SDK versions or the project version open PRs targeting the `development` branch, not `master`.
