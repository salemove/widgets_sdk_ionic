# Deprecated: GliaWidgets ships through Swift Package Manager only, so there are no Glia pods to relink.
# Kept so that existing Podfiles still load and `pod install` reaches the podspec's SPM-only message.
def glia_sdk_force_dynamic_linkage(installer); end
