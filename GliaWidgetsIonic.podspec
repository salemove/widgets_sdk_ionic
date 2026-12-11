# GliaWidgets is no longer published to CocoaPods, so this plugin ships through Swift Package Manager only
# (see Package.swift). The podspec stays so that a CocoaPods app fails with a clear message.
raise 'GliaWidgetsIonic supports only Swift Package Manager. In the iOS app, set IPHONEOS_DEPLOYMENT_TARGET ' \
      'to 16.0 or later for both the Xcode project and the App target, then migrate the app with ' \
      '`npx cap spm-migration-assistant`'
