# Deprecated: GliaOpenTelemetry ships inside the GliaWidgets Swift package, so there are no OpenTelemetry pods to relink.
# Kept so that existing Podfiles still load and `pod install` reaches the podspec's SPM-only message.
def open_telemetry_force_dynamic_linkage(installer); end
