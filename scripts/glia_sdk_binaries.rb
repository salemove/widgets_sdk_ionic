# GliaWidgets is published through Swift Package Manager only, so a CocoaPods app cannot get it as a pod. The pod
# therefore vendors the prebuilt xcframeworks of the package's GliaWidgetsXcf product, downloaded from the URLs in
# GLIA_SDK_BINARIES_MANIFEST and checked against its checksums. CocoaPods then links and embeds them whatever the
# app's linkage, with no change to its Podfile.
require 'digest'
require 'fileutils'
require 'json'
require 'open3'

GLIA_SDK_BINARIES_MANIFEST = 'ios/glia_widgets_sdk.json'
GLIA_SDK_FRAMEWORKS_DIR = 'glia-sdk-frameworks'

def glia_sdk_vendored_frameworks(pod_root)
    frameworks_dir = File.join(pod_root, GLIA_SDK_FRAMEWORKS_DIR)
    binary_targets = JSON.parse(File.read(File.join(pod_root, GLIA_SDK_BINARIES_MANIFEST)))['binaryTargets']
    target_dirs = binary_targets.map do |target|
        target_dir = "#{target['name']}-#{target['checksum']}"
        destination = File.join(frameworks_dir, target_dir)
        glia_sdk_extract(glia_sdk_download(target), destination) unless Dir.exist?(destination)
        target_dir
    end
    (Dir.children(frameworks_dir) - target_dirs).each { |stale_dir| FileUtils.rm_rf(File.join(frameworks_dir, stale_dir)) }
    target_dirs.map { |target_dir| "#{GLIA_SDK_FRAMEWORKS_DIR}/#{target_dir}/*.xcframework" }
end

# The cache outlives node_modules, so reinstalling the package does not download the frameworks again.
def glia_sdk_download(target)
    cache_dir = Pod::Config.instance.cache_root + 'GliaWidgetsIonic'
    zip = File.join(cache_dir, "#{target['checksum']}.zip")
    return zip if File.exist?(zip)

    FileUtils.mkdir_p(cache_dir)
    partial_zip = "#{zip}.partial"
    Pod::UI.puts "Downloading #{target['name']} from #{target['url']}"
    curl_output, curl_status = Open3.capture2e('curl', '--fail', '--location', '--silent', '--show-error',
        '--connect-timeout', '30', '--max-time', '600', '--output', partial_zip, target['url'])
    checksum = Digest::SHA256.file(partial_zip).hexdigest if curl_status.success?
    unless checksum == target['checksum']
        FileUtils.rm_f(partial_zip)
        reason = curl_status.success? ? "its checksum is #{checksum}, expected #{target['checksum']}" : curl_output.strip
        raise Pod::Informative, "Could not download #{target['name']} from #{target['url']}: #{reason}"
    end
    File.rename(partial_zip, zip)
    zip
end

def glia_sdk_extract(zip, destination)
    partial_destination = "#{destination}.partial"
    FileUtils.rm_rf(partial_destination)
    Pod::Executable.execute_command('ditto', ['-x', '-k', zip, partial_destination])
    File.rename(partial_destination, destination)
end
