# Capacitor names the pod after the app's npm dependency key, and CocoaPods requires the spec's name to match it:
# apps that install @salemove/widgets_sdk_ionic get `pod 'SalemoveWidgetsSdkIonic'`. This evaluates the one spec,
# GliaWidgetsIonic.podspec, as this file, so that it takes this name.
eval(File.read(File.join(__dir__, 'GliaWidgetsIonic.podspec')), binding, __FILE__)
