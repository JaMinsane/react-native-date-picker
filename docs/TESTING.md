# Testing

> Last updated: 2026-07-23.

## Local gates

From the repository root:

```text
npm ci
npm run check
```

`check` covers formatting, ESLint, strict TypeScript, Jest, reproducible React
Native Codegen and reproducible AOSP wheel generation.

The RN 0.86 example has independent JavaScript gates:

```text
cd examples/DatePickerExample
npm ci
npm run lint
npx tsc --noEmit
npm run test:ci
```

Android unit tests and the New Architecture app build run through the example:

```text
cd examples/DatePickerExample/android
./gradlew :react-native-date-picker:testDebugUnitTest :app:assembleDebug --no-daemon
```

iOS requires macOS:

```text
cd examples/DatePickerExample/ios
bundle install
bundle exec pod install
xcodebuild \
  -workspace DatePickerExample.xcworkspace \
  -scheme DatePickerExample \
  -configuration Debug \
  -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' \
  CODE_SIGNING_ALLOWED=NO
```

## Maestro

Install Maestro CLI 2.7.0 and install the example app on the selected local
device or simulator. Then run one platform flow from the repository root:

```text
npm run maestro:android
npm run maestro:ios
```

The flows exercise a release event, runtime theme changes, two independent
instances and the accessible Android minute wheel. They do not use Maestro
Cloud or credentials.

## CI

`.github/workflows/ci.yml` runs on pull requests and checks JavaScript,
Android and iOS New Architecture builds. `.github/workflows/nightly.yml`
runs the local Maestro CLI against Android API 24 and 36 plus the current iOS
simulator. It also overlays `react-native@nightly` without modifying the
stable lockfile inside a scratch app generated from the current React Native
template, then builds that app to detect future contract breakage without
mixing nightly tooling into the RN 0.86 example. Every action is pinned to an
immutable SHA.

The nightly downloads the official Maestro 2.7.0 archive and verifies
SHA-256
`a4ccab6b604617e7aef6db4f885666056eabe5cfa32befaa3bc994041b8fcbb5`
before execution.
