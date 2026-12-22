import type { Plugin } from '@capacitor/core';
import { registerPlugin } from '@capacitor/core';

import type {
  AuthenticationBehavior,
  Configuration,
  GliaSdk,
  Queues,
  VisitorInfo,
  VisitorInfoUpdate,
  PushNotificationType,
  UnreadMessageCountCallback,
  TokenExpiredCallback,
} from './definitions';

const GliaSdkIonicPlugin = registerPlugin<GliaSdkPluginInternal>('GliaSdk', {
  // web: () => import('./web').then((m) => new m.GliaSdkWeb()),
});

interface GliaSdkPluginInternal extends GliaSdk, Plugin {
  isAuthenticatedInternal(): Promise<{ isAuthenticated: boolean }>;
}

export class GliaSdkImpl implements GliaSdk {
  private unreadMessageCountCallbacks: Set<UnreadMessageCountCallback> = new Set();
  private unreadMessageCount: number | null = null;
  private tokenExpiredCallbacks: Set<TokenExpiredCallback> = new Set();
  // Whether the JWT has expired and no call that replaces or drops it has succeeded since.
  private isTokenExpired = false;

  constructor() {
    GliaSdkIonicPlugin.addListener('gliaWidgetsUnreadMessageCountChanged', (info: { count: number }) => {
      const count = info.count;
      if (count !== this.unreadMessageCount) {
        this.unreadMessageCountCallbacks.forEach((callback) => callback(count));
        this.unreadMessageCount = count;
      }
    });
    GliaSdkIonicPlugin.addListener('gliaWidgetsTokenExpired', () => {
      this.isTokenExpired = true;
      this.tokenExpiredCallbacks.forEach((callback) => callback());
    });
  }

  async configure(configuration: Configuration): Promise<void> {
    let uiUnifiedConfig: string | undefined;
    if (configuration.uiUnifiedConfig) {
      if (typeof configuration.uiUnifiedConfig === 'object') {
        uiUnifiedConfig = JSON.stringify(configuration.uiUnifiedConfig);
      } else if (typeof configuration.uiUnifiedConfig === 'string') {
        uiUnifiedConfig = configuration.uiUnifiedConfig;
      }
    }

    return GliaSdkIonicPlugin.configure({
      ...configuration,
      uiUnifiedConfig: uiUnifiedConfig,
    });
  }

  async subscribeToPushNotificationTypes(options: { types: PushNotificationType[] }): Promise<void> {
    return GliaSdkIonicPlugin.subscribeToPushNotificationTypes(options);
  }

  async showEntryWidget(options?: { queueId?: string }): Promise<void> {
    return GliaSdkIonicPlugin.showEntryWidget(options);
  }

  async hideEntryWidget(): Promise<void> {
    return GliaSdkIonicPlugin.hideEntryWidget();
  }

  async startChat(options?: { queueId?: string }): Promise<void> {
    return GliaSdkIonicPlugin.startChat(options);
  }

  async startAudio(options?: { queueId?: string }): Promise<void> {
    return GliaSdkIonicPlugin.startAudio(options);
  }

  async startVideo(options?: { queueId?: string }): Promise<void> {
    return GliaSdkIonicPlugin.startVideo(options);
  }

  async startSecureMessaging(options?: { queueId?: string }): Promise<void> {
    return GliaSdkIonicPlugin.startSecureMessaging(options);
  }

  async clearVisitorData(): Promise<void> {
    await GliaSdkIonicPlugin.clearVisitorData();
    this.isTokenExpired = false;
  }

  async getQueues(): Promise<Queues> {
    return GliaSdkIonicPlugin.getQueues();
  }

  async showVisitorCode(): Promise<void> {
    return GliaSdkIonicPlugin.showVisitorCode();
  }

  async hideVisitorCode(): Promise<void> {
    return GliaSdkIonicPlugin.hideVisitorCode();
  }

  async authenticate(options: {
    behavior: AuthenticationBehavior;
    idToken: string;
    accessToken?: string;
  }): Promise<void> {
    await GliaSdkIonicPlugin.authenticate(options);
    this.isTokenExpired = false;
  }

  async deauthenticate(options?: { stopPushNotifications: boolean }): Promise<void> {
    await GliaSdkIonicPlugin.deauthenticate(options);
    this.isTokenExpired = false;
  }

  async isAuthenticated(): Promise<boolean> {
    const result = await GliaSdkIonicPlugin.isAuthenticatedInternal();
    return result.isAuthenticated;
  }

  async refreshAuthentication(options: { idToken: string; accessToken?: string }): Promise<void> {
    await GliaSdkIonicPlugin.refreshAuthentication(options);
    this.isTokenExpired = false;
  }

  async pauseLiveObservation(): Promise<void> {
    return GliaSdkIonicPlugin.pauseLiveObservation();
  }

  async resumeLiveObservation(): Promise<void> {
    return GliaSdkIonicPlugin.resumeLiveObservation();
  }

  async getVisitorInfo(): Promise<VisitorInfo> {
    return GliaSdkIonicPlugin.getVisitorInfo();
  }

  async updateVisitorInfo(visitorInfo: VisitorInfoUpdate): Promise<void> {
    return GliaSdkIonicPlugin.updateVisitorInfo(visitorInfo);
  }

  async endEngagement(): Promise<void> {
    return GliaSdkIonicPlugin.endEngagement();
  }

  subscribeToUnreadMessageCount(callback: UnreadMessageCountCallback): void {
    if (this.unreadMessageCount !== null) {
      callback(this.unreadMessageCount);
    }
    this.unreadMessageCountCallbacks.add(callback);
  }

  unsubscribeFromUnreadMessageCount(callback: UnreadMessageCountCallback): void {
    this.unreadMessageCountCallbacks.delete(callback);
  }

  subscribeToTokenExpired(callback: TokenExpiredCallback): void {
    if (this.isTokenExpired) {
      callback();
    }
    this.tokenExpiredCallbacks.add(callback);
  }

  unsubscribeFromTokenExpired(callback: TokenExpiredCallback): void {
    this.tokenExpiredCallbacks.delete(callback);
  }
}
