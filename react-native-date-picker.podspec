require 'json'

Pod::Spec.new do |s|
  package = JSON.parse(File.read(File.join(__dir__, 'package.json')))

  s.name         = "react-native-date-picker"
  s.version      = package['version']
  s.summary      = "Inline date and time picker for modern React Native"

  s.authors      = { "henninghall" => "henning.hall@hotmail.com" }
  s.homepage     = "https://github.com/JaMinsane/react-native-date-picker"
  s.license      = package['license']
  s.platform     = :ios, "15.1"

  s.source       = { :git => "https://github.com/JaMinsane/react-native-date-picker.git", :tag => "v#{s.version}" }
  s.source_files = "ios/**/*.{h,m,mm}"

  install_modules_dependencies(s)
end
