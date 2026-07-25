# React Native Date Picker 6

> Last updated: 2026-07-23.

An inline-only date and time picker for React Native's New Architecture.
Version 6 is the modern baseline of the
[JaMinsane fork](https://github.com/JaMinsane/react-native-date-picker) and is
intended for direct GitHub consumption while its npm publication process is
redesigned.

## Support

| Platform     | Baseline                            |
| ------------ | ----------------------------------- |
| React Native | `>=0.86.0`, New Architecture only   |
| React        | `>=19.2.3`                          |
| Android      | API 24+, compile/target 36, Java 17 |
| iOS          | 15.1+, Xcode 16.1+                  |
| Node         | 24                                  |

Paper, native modal presentation and historical compatibility shims are not
part of this line.

## Installation

Pin a reviewed commit of this fork:

```json
{
  "dependencies": {
    "react-native-date-picker": "github:JaMinsane/react-native-date-picker#<reviewed-commit>"
  }
}
```

Then install pods on iOS and rebuild the native application. The library
autolinks on both platforms.

## Usage

```tsx
import { useState } from 'react';
import DatePicker from 'react-native-date-picker';

export function DrawDatePicker() {
  const [date, setDate] = useState(new Date());

  return (
    <DatePicker
      date={date}
      minimumDate={new Date()}
      minuteInterval={5}
      mode="datetime"
      onDateChange={setDate}
      theme="auto"
      timeZoneName="America/Lima"
    />
  );
}
```

The picker is always inline. Applications that need a dialog or sheet should
compose this component inside their own accessible presentation.

## Public API

| Prop             | Type                                                       | Default          | Notes                                                  |
| ---------------- | ---------------------------------------------------------- | ---------------- | ------------------------------------------------------ |
| `date`           | `Date`                                                     | required         | Controlled selected date.                              |
| `onDateChange`   | `(date: Date) => void`                                     | required         | Called with the selected instant.                      |
| `mode`           | `'date' \| 'time' \| 'datetime'`                           | `'datetime'`     | Native wheel mode.                                     |
| `locale`         | `string`                                                   | device locale    | BCP 47 locale identifier.                              |
| `minimumDate`    | `Date`                                                     | none             | Inclusive lower bound.                                 |
| `maximumDate`    | `Date`                                                     | none             | Inclusive upper bound.                                 |
| `minuteInterval` | `1 \| 2 \| 3 \| 4 \| 5 \| 6 \| 10 \| 12 \| 15 \| 20 \| 30` | `1`              | Valid native intervals only.                           |
| `theme`          | `'light' \| 'dark' \| 'auto'`                              | `'auto'`         | `auto` follows runtime system changes.                 |
| `timeZoneName`   | `string`                                                   | device zone      | A valid canonical IANA identifier.                     |
| `is24hourSource` | `'locale' \| 'device'`                                     | `'device'`       | Android only.                                          |
| `dividerColor`   | color                                                      | platform default | Android only; iOS keeps public `UIDatePicker` styling. |
| `onStateChange`  | `(state: 'spinning' \| 'idle') => void`                    | none             | Android only.                                          |
| View props       | `ViewProps`                                                | —                | Includes `style`, `testID` and accessibility props.    |

Invalid dates, inverted bounds, unsupported minute intervals and unknown time
zones throw before native code is invoked. Values are never trimmed, coerced
or repaired.

## Accessibility and automation

iOS preserves the native `UIDatePicker` accessibility tree and the root
`testID`. Android exposes every visible wheel with range information,
increment/decrement actions, a localized current-value description and stable
resource IDs:

- `rn_date_picker_year`
- `rn_date_picker_month`
- `rn_date_picker_date`
- `rn_date_picker_day`
- `rn_date_picker_hour`
- `rn_date_picker_minute`
- `rn_date_picker_am_pm`

These are production accessibility semantics, not test-only hooks. The local
Maestro 2.7 flows use the same tree as assistive technology.

## Development

```text
npm ci
npm run check
npm run codegen
npm run number-picker:generate
```

The single RN 0.86 example lives in `examples/DatePickerExample`.

```text
cd examples/DatePickerExample
npm ci
npm run android
```

Use `npm run maestro:android` or `npm run maestro:ios` after installing the
example and Maestro CLI 2.7.0 on a local device or simulator. CI details and
native commands are documented in [Testing](docs/TESTING.md).

## Architecture

The TypeScript, Android and iOS boundaries are described in
[Architecture](docs/ARCHITECTURE.md). Android's wheel is generated from a
pinned AOSP source plus the checked-in patch; `npm run number-picker:check`
proves it has not drifted.

See [Migrating to version 6](docs/MIGRATING_TO_6.md) for the intentional
breaking changes.

## Publication status

The package is deliberately marked private and no npm publication workflow is
present. The owner will design, review and authorize a future release process;
GitHub commit pinning is the supported delivery mechanism meanwhile.
