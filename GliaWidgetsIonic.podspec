require 'json'
require File.join(__dir__, 'scripts', 'glia_sdk_binaries')

package = JSON.parse(File.read(File.join(__dir__, 'package.json')))

Pod::Spec.new do |s|
  # SalemoveWidgetsSdkIonic.podspec evaluates this file under its own name, see there.
  s.name = File.basename(__FILE__, '.podspec')
  s.module_name = 'GliaWidgetsIonic'
  s.version = package['version']
  s.summary = package['description']
  s.license = package['license']
  s.homepage = package['repository']['url']
  s.author = package['author']
  s.source = { :git => package['repository']['url'], :tag => s.version.to_s }
  s.source_files = 'ios/Sources/**/*.{swift,h,m,c,cc,mm,cpp}'
  s.ios.deployment_target  = '15.1'
  s.dependency 'Capacitor'
  s.vendored_frameworks = glia_sdk_vendored_frameworks(__dir__)
  s.swift_version = '5.1'
end
