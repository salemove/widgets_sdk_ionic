import { GliaSdk, PushNotificationsIOS, PushNotificationType } from 'glia-widgets-ionic';
import { environment } from '../environments/environment.ts'
import uiThemeConfig from '../config/unified_config.json';

// Shows whether the visitor's JWT has expired and has not been replaced or dropped since.
const showTokenExpired = (isTokenExpired) => {
    document.getElementById('tokenExpired').textContent = isTokenExpired ? 'Yes' : 'No';
};

// An empty field means the default queue.
const selectedQueueId = () => document.getElementById("queueIdInput").value || undefined;

window.configure = (suppressPushNotificationsPermissionRequest) => {
    GliaSdk.configure({
        siteId: environment.IONIC_SITE_ID,
        region: environment.IONIC_REGION,
        pushNotifications: PushNotificationsIOS.SANDBOX,
        companyName: environment.IONIC_COMPANY_NAME,
        overrideLocale: environment.IONIC_LOCALE,
        uiUnifiedConfig: uiThemeConfig,
        suppressPushNotificationsPermissionRequestDuringAuthentication: suppressPushNotificationsPermissionRequest,
    })
        .then(() => {
            console.log('Did configure GliaSDK!');
            GliaSdk.subscribeToUnreadMessageCount((count) => {
                console.log('Unread message count changed:', count);
                document.getElementById('unreadMessageCount').textContent = count;
            });
            GliaSdk.subscribeToTokenExpired(() => {
                console.log('JWT expired. Call refreshAuthentication() with a new JWT.');
                showTokenExpired(true);
            });
            alert('Did configure GliaSDK!');
        })
        .catch((error) => {
            console.log('Configuration error:' + error);
            alert('Configuration error:' + error);
        });
}

window.subscribeToPushNotificationTypes = () => {
    GliaSdk.subscribeToPushNotificationTypes({
        types: [
            PushNotificationType.START,
            PushNotificationType.END,
        ],
    })
        .then(() => {
            console.log('Did subscribe to Push Notification types!');
            alert('Did subscribe to Push Notification types!');
        })
        .catch((error) => {
            console.log('subscribeToPushNotificationTypes error:' + error);
            alert('subscribeToPushNotificationTypes error:' + error);
        });
}

window.unsubscribeFromPushNotifications = () => {
    GliaSdk.subscribeToPushNotificationTypes({
        types: [],
    })
        .then(() => {
            console.log('Did unsubscribe to Push Notification types!');
            alert('Did unsubscribe to Push Notification types!');
        })
        .catch((error) => {
            console.log('unsubscribeFromPushNotifications error:' + error);
            alert('unsubscribeFromPushNotifications error:' + error);
        });
}

window.showEntryWidget = () => {
    GliaSdk.showEntryWidget({
        queueId: selectedQueueId(),
    });
}

window.hideEntryWidget = () => {
    GliaSdk.hideEntryWidget();
}

window.startChat = () => {
    GliaSdk.startChat();
}

window.startChatWithQueueId = () => {
    GliaSdk.startChat({
        queueId: selectedQueueId(),
    });
}

window.startAudio = () => {
    GliaSdk.startAudio();
}

window.startAudioWithQueueId = () => {
    GliaSdk.startAudio({
        queueId: selectedQueueId(),
    });
}

window.startVideo = () => {
    GliaSdk.startVideo();
}

window.startVideoWithQueueId = () => {
    GliaSdk.startVideo({
        queueId: selectedQueueId(),
    });
}

window.startSecureMessaging = () => {
    GliaSdk.startSecureMessaging({
        queueId: selectedQueueId(),
    })
}

window.endEngagement = () => {
    GliaSdk.endEngagement();
}

window.clearVisitorData = () => {
    GliaSdk.clearVisitorData()
        .then(() => showTokenExpired(false));
}

window.getQueues = () => {
    GliaSdk.getQueues()
        .then((queues) => {
            const formattedResponse = 'List queues:' + JSON.stringify(queues, null, 2); 
            console.log(formattedResponse);
            alert(formattedResponse);
        })
        .catch((error) => {
            console.error('Error list queues: ' + error);
            alert('Error list queues: ' + error);
        });
}

window.getVisitorInfo = () => {
    GliaSdk.getVisitorInfo()
        .then((visitorInfo) => {
            const formattedResponse = 'Visitor info:' + JSON.stringify(visitorInfo, null, 2);
            console.log(formattedResponse);
            alert(formattedResponse);
        })
        .catch((error) => {
            console.error('Error get visitor info: ' + error);
            alert('Error get visitor info: ' + error)
        });
}

window.updateVisitorInfo = () => {
    GliaSdk.updateVisitorInfo({
        name: 'John Doe',
        email: 'johnd@mail.com',
        phone: '+1234567890',
        note: 'This is a note',
        noteUpdateMethod: 'append',
        externalId: 'externalIonicId',
        customAttributes: {
            customKey: 'customValue',
        },
        customAttributesUpdateMethod: 'merge',
    })
        .then(() => {
            console.log('Visitor info updated');
            alert('Visitor info updated');
        })
        .catch((error) => {
            console.error('Error updating visitor info: ' + error);
            alert('Error updating visitor info: ' + error);
        });
}

window.authenticate = () => {
    const idTokenInputValue = document.getElementById("idTokenInput").value;
    const accessTokenInpuValue = document.getElementById("accessTokenInput").value;
    GliaSdk.authenticate({ 
        behavior: 'forbiddenDuringEngagement', 
        idToken: idTokenInputValue, 
        accessToken: accessTokenInpuValue 
    })
        .then(() => {
            showTokenExpired(false);
            console.log('Did authenticate!');
            alert('Did authenticate!');
        })
        .catch((error) => {
            console.error('Error while authenticate call ' + error);
            alert('Error while authenticate call' + error);
        });
}

window.deauthenticate = (stopPushNotifications) => {
    GliaSdk.deauthenticate({
        stopPushNotifications: stopPushNotifications
    })
        .then(() => {
            showTokenExpired(false);
            console.log('Did deauthenticate!');
            alert('Did deauthenticate!');
        })
        .catch((error) => {
            console.error('Error while deauthenticate' + error);
            alert('Error while deauthenticate' + error);
        });
}

window.isAuthenticated = () => {
    GliaSdk.isAuthenticated()
        .then((result) => {
            const formattedResponse = 'Is authenticated:' + JSON.stringify(result, null, 2);
            console.log(formattedResponse);
            alert(formattedResponse);
        })
        .catch((error) => {
            console.error('Error checking authentication status: ' + error);
            alert('Error checking authentication status: ' + error);
        });
}

window.refreshAuthentication = () => {
    const idTokenInputValue = document.getElementById("idTokenInput").value;
    const accessTokenInpuValue = document.getElementById("accessTokenInput").value;
    GliaSdk.refreshAuthentication({ idToken: idTokenInputValue, accessToken: accessTokenInpuValue })
        .then(() => {
            showTokenExpired(false);
            console.log('Did refreshAuthentication!');
            alert('Did refreshAuthentication!');
        })
        .catch((error) => {
            console.error('Error while refreshAuthentication call' + error);
            alert('Error while refreshAuthentication call' + error);
        });
}

window.showVisitorCode = () => {
    GliaSdk.showVisitorCode()
}

window.hideVisitorCode = () => {
    GliaSdk.hideVisitorCode()
}

window.resumeLiveObservation = () => {
    GliaSdk.resumeLiveObservation();
}

window.pauseLiveObservation = () => {
    GliaSdk.pauseLiveObservation();
}




