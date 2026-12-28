import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.glia.sdk.widgets-example',
  appName: 'Glia Ionic Example',
  webDir: 'dist',
  ios: {
    // `ios` is the CocoaPods app and `ios-spm` the Swift Package Manager one: `npm run sync:ios-spm` sets it.
    path: process.env.IOS_PROJECT_DIR ?? 'ios',
  },
  plugins: {
    SplashScreen: {
      launchShowDuration: 0,
    },
  },
};

export default config;
