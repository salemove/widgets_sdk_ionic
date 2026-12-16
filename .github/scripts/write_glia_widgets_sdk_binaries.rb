# Writes the binary targets of an ios-sdk-widgets release, which the podspec vendors, to GLIA_SDK_BINARIES_MANIFEST.
require_relative '../../scripts/glia_sdk_binaries'

abort 'Usage: ruby write_glia_widgets_sdk_binaries.rb <path to Package.swift> <version>' unless ARGV.length == 2
package_swift, version = ARGV

manifest = File.readlines(package_swift).reject { |line| line.strip.start_with?('//') }.join
binary_targets = manifest.scan(/\.binaryTarget\(\s*name:\s*"([^"]+)",\s*url:\s*"([^"]+)",\s*checksum:\s*"([^"]+)"/)
    .map { |name, url, checksum| { 'name' => name, 'url' => url, 'checksum' => checksum } }
declared_count = manifest.scan(/\.binaryTarget\(/).length
if binary_targets.empty? || binary_targets.length != declared_count
    abort "Parsed #{binary_targets.length} of #{declared_count} binary targets in #{package_swift}"
end

File.write(File.expand_path("../../#{GLIA_SDK_BINARIES_MANIFEST}", __dir__),
    JSON.pretty_generate({ 'version' => version, 'binaryTargets' => binary_targets }) + "\n")
