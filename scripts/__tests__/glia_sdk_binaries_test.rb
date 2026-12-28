# Run from `example-app`: bundle exec ruby ../scripts/__tests__/glia_sdk_binaries_test.rb
require 'minitest/autorun'
require 'tmpdir'
require 'cocoapods'
require_relative '../glia_sdk_binaries'

class GliaSdkBinariesTest < Minitest::Test
    def setup
        @directory = Dir.mktmpdir
        @pod_root = File.join(@directory, 'pod')
        @frameworks_dir = File.join(@pod_root, GLIA_SDK_FRAMEWORKS_DIR)
        @cache_root = Pod::Config.instance.cache_root
        @silent = Pod::Config.instance.silent
        Pod::Config.instance.cache_root = Pathname.new(File.join(@directory, 'cache'))
        Pod::Config.instance.silent = true
        # Named unlike the target, so an error message can only name the target on purpose.
        @zip = File.join(@directory, 'archive.zip')
        FileUtils.mkdir_p(File.join(@directory, 'GliaCoreSDK.xcframework'))
        system('ditto', '-c', '-k', '--keepParent', File.join(@directory, 'GliaCoreSDK.xcframework'), @zip, exception: true)
    end

    def teardown
        Pod::Config.instance.cache_root = @cache_root
        Pod::Config.instance.silent = @silent
        FileUtils.rm_rf(@directory)
    end

    def test_vendors_the_verified_download_and_reuses_it_once_the_extracted_copy_is_gone
        checksum = Digest::SHA256.file(@zip).hexdigest
        write_manifest(checksum)
        patterns = glia_sdk_vendored_frameworks(@pod_root)
        assert_equal ["#{GLIA_SDK_FRAMEWORKS_DIR}/GliaCoreSDK-#{checksum}/*.xcframework"], patterns

        FileUtils.rm_rf(@frameworks_dir)
        FileUtils.rm(@zip)

        assert_equal patterns, glia_sdk_vendored_frameworks(@pod_root)
        assert_equal 1, Dir.glob(patterns.first, base: @pod_root).length
    end

    def test_uses_the_extracted_copy_without_downloading_and_removes_stale_ones
        checksum = '0' * 64
        write_manifest(checksum, url: "file://#{@directory}/missing.zip")
        FileUtils.mkdir_p(File.join(@frameworks_dir, "GliaCoreSDK-#{checksum}", 'GliaCoreSDK.xcframework'))
        FileUtils.mkdir_p(File.join(@frameworks_dir, 'GliaCoreSDK-stale'))

        assert_equal ["#{GLIA_SDK_FRAMEWORKS_DIR}/GliaCoreSDK-#{checksum}/*.xcframework"], glia_sdk_vendored_frameworks(@pod_root)
        assert_equal ["GliaCoreSDK-#{checksum}"], Dir.children(@frameworks_dir)
    end

    def test_rejects_a_download_with_another_checksum_and_keeps_nothing
        write_manifest('0' * 64)

        assert_download_fails_naming_the_target
    end

    def test_names_the_target_when_the_download_fails_and_keeps_nothing
        write_manifest(Digest::SHA256.file(@zip).hexdigest, url: "file://#{@directory}/missing.zip")

        assert_download_fails_naming_the_target
    end

    private

    def assert_download_fails_naming_the_target
        error = assert_raises(Pod::Informative) { glia_sdk_vendored_frameworks(@pod_root) }

        assert_match 'Could not download GliaCoreSDK', error.message
        assert_empty Dir.children(Pod::Config.instance.cache_root + 'GliaWidgetsIonic')
        refute Dir.exist?(@frameworks_dir)
    end

    def write_manifest(checksum, url: "file://#{@zip}")
        manifest = File.join(@pod_root, GLIA_SDK_BINARIES_MANIFEST)
        FileUtils.mkdir_p(File.dirname(manifest))
        File.write(manifest, JSON.generate({ 'binaryTargets' => [{ 'name' => 'GliaCoreSDK', 'url' => url, 'checksum' => checksum }] }))
    end
end
