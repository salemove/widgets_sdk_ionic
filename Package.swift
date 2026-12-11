// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "GliaWidgetsIonic",
    platforms: [.iOS(.v16)],
    // Capacitor names the product it links after the app's npm dependency key:
    // `glia-widgets-ionic` gives GliaWidgetsIonic, `@salemove/widgets_sdk_ionic` gives SalemoveWidgetsSdkIonic.
    products: [
        .library(
            name: "GliaWidgetsIonic",
            targets: ["GliaWidgetsIonic"]),
        .library(
            name: "SalemoveWidgetsSdkIonic",
            targets: ["GliaWidgetsIonic"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0"),
        .package(url: "https://github.com/salemove/ios-sdk-widgets", exact: "4.0.0")
    ],
    targets: [
        // Named after the product so that apps `import GliaWidgetsIonic`, the module name the podspec also sets.
        .target(
            name: "GliaWidgetsIonic",
            dependencies: [
                .product(name: "GliaWidgets", package: "ios-sdk-widgets"),
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/GliaSdkPlugin"),
        .testTarget(
            name: "GliaSdkPluginTests",
            dependencies: ["GliaWidgetsIonic"],
            path: "ios/Tests/GliaSdkPluginTests")
    ]
)
