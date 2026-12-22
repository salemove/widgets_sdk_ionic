package com.glia.widgets.ionic;

import android.app.Activity;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import com.glia.telemetry_lib.FrameworkNames;
import com.glia.telemetry_lib.GliaTelemetry;
import com.glia.telemetry_lib.GlobalAttribute;
import com.glia.widgets.GliaWidgets;
import com.glia.widgets.GliaWidgetsConfig;
import com.glia.widgets.Region;
import com.glia.widgets.authentication.Authentication;
import com.glia.widgets.engagement.MediaType;
import com.glia.widgets.entrywidget.EntryWidget;
import com.glia.widgets.fcm.PushNotificationType;
import com.glia.widgets.launcher.EngagementLauncher;
import com.glia.widgets.queue.Queue;
import com.glia.widgets.visitor.VisitorInfoUpdateRequest;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.json.JSONArray;
import org.json.JSONException;

public class GliaSdk {

    private EntryWidget entryWidget;

    private Authentication authentication;

    // Getting an Authentication sets its behavior in the Core SDK, so one obtained without
    // authenticate(), such as for the token expired listener, gets the behavior of the last call.
    private Authentication.Behavior authenticationBehavior = Authentication.Behavior.FORBIDDEN_DURING_ENGAGEMENT;

    private String visitorContextAssetId;

    public String echo(String value) {
        Log.i("Echo", value);
        return value;
    }

    private final EventEmitter eventEmitter;

    public interface EventEmitter {
        void notify(String eventName, JSObject params);
    }

    public GliaSdk(EventEmitter eventEmitter) {
        this.eventEmitter = eventEmitter;

        GliaTelemetry.setGlobalAttribute(GlobalAttribute.SdkFrameworkName.INSTANCE, FrameworkNames.IONIC);
    }

    public void configure(PluginCall call, Activity activity) {
        String siteId = call.getString("siteId");
        String region = call.getString("region");
        String companyName = call.getString("companyName");
        String uiUnifiedConfig = call.getString("uiUnifiedConfig");
        String overrideLocale = call.getString("overrideLocale");
        visitorContextAssetId = call.getString("visitorContextAssetId");
        Boolean enableBubbleOutsideApp = call.getBoolean("enableBubbleOutsideApp", true);
        Boolean enableBubbleInsideApp = call.getBoolean("enableBubbleInsideApp", true);
        Boolean suppressPushNotificationsPermissionRequestDuringAuthentication = call.getBoolean(
            "suppressPushNotificationsPermissionRequestDuringAuthentication",
            false
        );

        if (siteId == null) {
            call.reject("'siteId' is missing.");
            return;
        }

        if (region == null) {
            call.reject("'region' is missing.");
            return;
        }

        GliaWidgetsConfig.Builder gliaConfigBuilder = new GliaWidgetsConfig.Builder()
            .setSiteId(siteId)
            .setRegion(regionFromString(region))
            .setCompanyName(companyName)
            .setUiJsonRemoteConfig(uiUnifiedConfig)
            .setManualLocaleOverride(overrideLocale)
            .enableBubbleOutsideApp(enableBubbleOutsideApp)
            .enableBubbleInsideApp(enableBubbleInsideApp)
            .setSuppressPushNotificationsPermissionRequestDuringAuthentication(
                suppressPushNotificationsPermissionRequestDuringAuthentication
            )
            .setContext(activity.getApplicationContext());

        GliaWidgets.init(
            gliaConfigBuilder.build(),
            () -> {
                subscribeToTokenExpired();
                subscribeToUnreadMessageCount(call);
            },
            (exception) -> {
                call.reject(exception.getMessage());
            }
        );
    }

    public void showEntryWidget(PluginCall call, Activity activity) {
        try {
            entryWidget = GliaWidgets.getEntryWidget(call.getString("queueId"));
            entryWidget.show(activity);
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not show entry widget. Error='" + e.getMessage() + "'");
        }
    }

    public void hideEntryWidget(PluginCall call) {
        if (entryWidget != null) {
            entryWidget.hide();
        }
        call.resolve();
    }

    public void startChat(PluginCall call, Activity activity) {
        try {
            EngagementLauncher engagementLauncher = GliaWidgets.getEngagementLauncher(call.getString("queueId"));
            String visitorContextAssetId = this.visitorContextAssetId;
            if (visitorContextAssetId != null && !visitorContextAssetId.isEmpty()) {
                engagementLauncher.startChat(activity, visitorContextAssetId);
            } else {
                engagementLauncher.startChat(activity);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not start chat engagement. Error='" + e.getMessage() + "'");
        }
    }

    public void startAudio(PluginCall call, Activity activity) {
        try {
            EngagementLauncher engagementLauncher = GliaWidgets.getEngagementLauncher(call.getString("queueId"));
            String visitorContextAssetId = this.visitorContextAssetId;
            if (visitorContextAssetId != null && !visitorContextAssetId.isEmpty()) {
                engagementLauncher.startAudioCall(activity, visitorContextAssetId);
            } else {
                engagementLauncher.startAudioCall(activity);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not start audio engagement. Error='" + e.getMessage() + "'");
        }
    }

    public void startVideo(PluginCall call, Activity activity) {
        try {
            EngagementLauncher engagementLauncher = GliaWidgets.getEngagementLauncher(call.getString("queueId"));
            String visitorContextAssetId = this.visitorContextAssetId;
            if (visitorContextAssetId != null && !visitorContextAssetId.isEmpty()) {
                engagementLauncher.startVideoCall(activity, visitorContextAssetId);
            } else {
                engagementLauncher.startVideoCall(activity);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not start video engagement. Error='" + e.getMessage() + "'");
        }
    }

    public void startSecureMessaging(PluginCall call, Activity activity) {
        try {
            EngagementLauncher engagementLauncher = GliaWidgets.getEngagementLauncher(call.getString("queueId"));
            String visitorContextAssetId = this.visitorContextAssetId;
            if (visitorContextAssetId != null && !visitorContextAssetId.isEmpty()) {
                engagementLauncher.startSecureMessaging(activity, visitorContextAssetId);
            } else {
                engagementLauncher.startSecureMessaging(activity);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not start secure messaging. Error='" + e.getMessage() + "'");
        }
    }

    public void clearVisitorData(PluginCall call) {
        GliaWidgets.clearVisitorData();
        call.resolve();
    }

    public void getQueues(PluginCall call) {
        GliaWidgets.getQueues(
            (response) -> {
                if (response == null) {
                    call.resolve();
                } else {
                    JSObject jsObject = new JSObject();
                    for (Queue queue : response) {
                        JSObject child = new JSObject();
                        child.put("name", queue.getName());
                        child.put("is_default", queue.isDefault());
                        child.put("status", serializedName(queue.getStatus()));

                        JSONArray mediaTypes = new JSONArray();
                        for (MediaType mediaType : queue.getMedia()) {
                            mediaTypes.put(serializedName(mediaType));
                        }
                        child.put("media", mediaTypes);

                        jsObject.put(queue.getId(), child);
                    }

                    call.resolve(jsObject);
                }
            },
            (exception) -> {
                call.reject(exception.getMessage());
            }
        );
    }

    public void showVisitorCode(PluginCall call) {
        try {
            GliaWidgets.getCallVisualizer().showVisitorCodeDialog();
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not show visitor code. Error='" + e.getMessage() + "'");
        }
    }

    public void hideVisitorCode(PluginCall call) {
        try {
            GliaWidgets.getCallVisualizer().hideVisitorCodeDialog();
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not hide visitor code. Error='" + e.getMessage() + "'");
        }
    }

    public void authenticate(PluginCall call) {
        String authRawBehaviorValue = call.getString("behavior");
        String jwtToken = call.getString("idToken");

        if (jwtToken == null) {
            call.reject("'idToken' is missing");
            return;
        }
        if (authRawBehaviorValue == null) {
            call.reject("Authentication behavior is missing.");
            return;
        }

        String accessToken = call.getString("accessToken", null);
        if (accessToken != null && accessToken.isEmpty()) {
            accessToken = null;
        }
        AuthenticationBehavior authBehavior = AuthenticationBehavior.valueOf(authRawBehaviorValue);

        authenticationBehavior = authBehavior.toSdkNativeType();
        authentication = GliaWidgets.getAuthentication(authenticationBehavior);
        authentication.authenticate(jwtToken, accessToken, call::resolve, (exception) -> call.reject(exception.getMessage()));
    }

    public void deauthenticate(PluginCall call) {
        if (authentication == null) {
            call.resolve();
            return;
        }
        boolean stopPushNotifications = call.getBoolean("stopPushNotifications", false);
        authentication.deauthenticate(stopPushNotifications, call::resolve, (exception) -> call.reject(exception.getMessage()));
    }

    public void isAuthenticated(PluginCall call) {
        call.resolve(new JSObject().put("isAuthenticated", authentication != null && authentication.isAuthenticated()));
    }

    public void refreshAuthentication(PluginCall call) {
        String jwtToken = call.getString("idToken");
        String accessToken = call.getString("accessToken");
        if (jwtToken == null) {
            call.reject("'idToken' is missing");
            return;
        }
        if (accessToken != null && accessToken.isEmpty()) {
            accessToken = null;
        }
        try {
            // Before authenticate(), the SDK rejects the refresh of the anonymous visitor.
            if (authentication == null) {
                authentication = GliaWidgets.getAuthentication(authenticationBehavior);
            }
            authentication.refresh(jwtToken, accessToken, call::resolve, (exception) -> call.reject(exception.getMessage()));
        } catch (Exception e) {
            call.reject("Could not refresh authentication. Error='" + e.getMessage() + "'");
        }
    }

    public void pauseLiveObservation(PluginCall call) {
        GliaWidgets.getLiveObservation().pause();
        call.resolve();
    }

    public void resumeLiveObservation(PluginCall call) {
        GliaWidgets.getLiveObservation().resume();
        call.resolve();
    }

    public void getVisitorInfo(PluginCall call) {
        try {
            GliaWidgets.getVisitorInfo(
                (visitorInfo) -> {
                    JSObject result = new JSObject();
                    result.put("name", visitorInfo.getName());
                    result.put("email", visitorInfo.getEmail());
                    result.put("phone", visitorInfo.getPhone());
                    result.put("note", visitorInfo.getNote());
                    result.put("externalId", visitorInfo.getExternalId());

                    JSObject customAttributes = new JSObject();
                    if (visitorInfo.getCustomAttributes() != null) {
                        for (String key : visitorInfo.getCustomAttributes().keySet()) {
                            customAttributes.put(key, visitorInfo.getCustomAttributes().get(key));
                        }
                    }
                    result.put("customAttributes", customAttributes);
                    result.put("banned", visitorInfo.getBanned());

                    call.resolve(result);
                },
                (exception) -> {
                    String message = exception.getMessage() != null ? exception.getMessage() : "Could not fetch visitor info.";
                    call.reject(message);
                }
            );
        } catch (Exception exception) {
            String message = exception.getMessage() != null ? exception.getMessage() : "Could not fetch visitor info.";
            call.reject(message);
        }
    }

    public void updateVisitorInfo(PluginCall call) {
        try {
            String name = call.getString("name");
            String email = call.getString("email");
            String phone = call.getString("phone");
            String note = call.getString("note");
            String noteUpdateMethod = call.getString("noteUpdateMethod");
            String externalId = call.getString("externalId");
            String customAttrsUpdateMethod = call.getString("customAttributesUpdateMethod");

            JSObject customAttributesObj = call.getObject("customAttributes");
            java.util.Map<String, String> customAttributes = new java.util.HashMap<>();
            if (customAttributesObj != null) {
                Iterator<String> keys = customAttributesObj.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    Object value = customAttributesObj.get(key);
                    if (value instanceof String) {
                        customAttributes.put(key, (String) value);
                    }
                }
            }

            VisitorInfoUpdateRequest updateRequest = new VisitorInfoUpdateRequest();
            updateRequest.setName(name);
            updateRequest.setEmail(email);
            updateRequest.setPhone(phone);
            updateRequest.setNote(note);
            if (noteUpdateMethod != null) {
                updateRequest.setNoteUpdateMethod(toNoteUpdateMethod(noteUpdateMethod));
            }
            updateRequest.setExternalId(externalId);
            updateRequest.setCustomAttributes(customAttributes);
            if (customAttrsUpdateMethod != null) {
                updateRequest.setCustomAttrsUpdateMethod(toCustomAttributesUpdateMethod(customAttrsUpdateMethod));
            }

            GliaWidgets.updateVisitorInfo(updateRequest, call::resolve, (exception) -> {
                call.reject(exception.getMessage());
            });
        } catch (Exception exception) {
            call.reject("Could not update visitor info. Error='" + exception.getMessage() + "'");
        }
    }

    public void endEngagement(PluginCall call) {
        GliaWidgets.endEngagement();
        call.resolve();
    }

    public void subscribeToPushNotificationTypes(PluginCall call, Activity activity) {
        JSArray pushNotificationTypes = call.getArray("types", new JSArray());
        List<PushNotificationType> types = jsArrayToArrayList(pushNotificationTypes)
            .stream()
            .map(this::toPushNotificationType)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toList());
        GliaWidgets.getPushNotifications().subscribeTo(activity, types);
        call.resolve();
    }

    public void subscribeToUnreadMessageCount(PluginCall call) {
        try {
            GliaWidgets.getSecureConversations().subscribeToUnreadMessageCount((count) -> {
                JSObject params = new JSObject();
                params.put("count", count);
                // Emit the event to the JS side
                eventEmitter.notify("gliaWidgetsUnreadMessageCountChanged", params);
            });
            call.resolve();
        } catch (Exception e) {
            call.reject("SUBSCRIPTION_ERROR", "Failed to subscribe to unread message count: " + e.getMessage(), e);
        }
    }

    /**
     * The SDK keeps one token expired listener, whichever Authentication it was set through, in an
     * object it creates when it is initialized. So the listener is set after every successful
     * configuration, without waiting for authenticate().
     */
    private void subscribeToTokenExpired() {
        try {
            GliaWidgets.getAuthentication(authenticationBehavior).setTokenExpiredListener(() -> {
                // The SDK rethrows an exception from the listener on the main thread.
                try {
                    eventEmitter.notify("gliaWidgetsTokenExpired", new JSObject());
                } catch (Exception e) {
                    Log.w("GliaWidgetsIonic", "Could not send the token expired event. Error='" + e.getMessage() + "'");
                }
            });
        } catch (Exception e) {
            Log.w("GliaWidgetsIonic", "Could not set the token expired listener. Error='" + e.getMessage() + "'");
        }
    }

    // Widgets SDK 4.0.0 removed the public string Region parser; map region strings
    // the same way the SDK did ("us"/"eu", anything else is a custom domain).
    private static Region regionFromString(String region) {
        switch (region.toLowerCase()) {
            case "us":
                return Region.US.INSTANCE;
            case "eu":
                return Region.EU.INSTANCE;
            default:
                return new Region.Custom(region);
        }
    }

    public ArrayList<String> jsArrayToArrayList(JSArray jsArray) {
        if (jsArray == null) {
            return new ArrayList<>();
        }
        ArrayList<String> arrayList = new ArrayList<>();

        try {
            for (int i = 0; i < jsArray.length(); i++) {
                arrayList.add(jsArray.getString(i)); // Assumes each element is a String
            }
        } catch (JSONException e) {
            e.printStackTrace();
            // Handle the exception based on your needs, e.g., log the error or notify the user
        }

        return arrayList;
    }

    @NonNull
    private String serializedName(Queue.Status status) {
        return switch (status) {
            case OPEN -> "opened";
            case CLOSED -> "closed";
            case FULL -> "full";
            case UNSTAFFED -> "unstaffed";
            default -> "unknown";
        };
    }

    @NonNull
    private String serializedName(MediaType mediaType) {
        return switch (mediaType) {
            case TEXT -> "text";
            case AUDIO -> "audio";
            case VIDEO -> "video";
            case PHONE -> "phone";
            case MESSAGING -> "messaging";
            default -> "unknown";
        };
    }

    @NonNull
    private VisitorInfoUpdateRequest.NoteUpdateMethod toNoteUpdateMethod(String value) {
        return switch (value.toLowerCase()) {
            case "replace" -> VisitorInfoUpdateRequest.NoteUpdateMethod.REPLACE;
            default -> VisitorInfoUpdateRequest.NoteUpdateMethod.APPEND;
        };
    }

    @NonNull
    private VisitorInfoUpdateRequest.CustomAttributesUpdateMethod toCustomAttributesUpdateMethod(String value) {
        return switch (value.toLowerCase()) {
            case "replace" -> VisitorInfoUpdateRequest.CustomAttributesUpdateMethod.REPLACE;
            default -> VisitorInfoUpdateRequest.CustomAttributesUpdateMethod.MERGE;
        };
    }

    @Nullable
    private PushNotificationType toPushNotificationType(String value) {
        return switch (value.toLowerCase()) {
            case "start" -> PushNotificationType.START;
            case "end" -> PushNotificationType.END;
            case "failed" -> PushNotificationType.FAILED;
            case "message" -> PushNotificationType.MESSAGE;
            case "transfer" -> PushNotificationType.TRANSFER;
            default -> null;
        };
    }
}
