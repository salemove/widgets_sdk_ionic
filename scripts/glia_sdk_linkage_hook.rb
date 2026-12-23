# Deprecated: the Glia SDKs are now vendored xcframeworks, which CocoaPods links and embeds under any linkage.
def glia_sdk_force_dynamic_linkage(_installer)
    Pod::UI.warn 'glia_sdk_force_dynamic_linkage is deprecated and does nothing. Remove it from the Podfile.'
end
