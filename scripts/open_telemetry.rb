# Deprecated: OpenTelemetry now comes inside the vendored Glia xcframeworks, so there are no OpenTelemetry pods to relink.
def open_telemetry_force_dynamic_linkage(_installer)
    Pod::UI.warn 'open_telemetry_force_dynamic_linkage is deprecated and does nothing. Remove it from the Podfile.'
end
