# Migrating to version 6

> Last updated: 2026-07-23.

Version 6 intentionally has no compatibility layer.

## Requirements

- Upgrade to React Native 0.86 or later with the New Architecture.
- Use React 19.2.3 or later.
- Raise Android `minSdkVersion` to at least 24 and use Java 17.
- Raise the iOS deployment target to at least 15.1.

## Removed API

Remove `modal`, `open`, `onConfirm`, `onCancel`, modal titles and button
labels, `buttonColor`, `timeZoneOffsetInMinutes` and `textColor`.

Compose the inline picker inside an application-owned dialog or sheet. Replace
fixed offsets with an IANA `timeZoneName`, for example:

```tsx
<DatePicker date={date} onDateChange={setDate} timeZoneName="America/Lima" />
```

No aliases or automatic conversions are provided. Invalid input now fails
before crossing the native boundary.

## Testing selectors

Android wheel resource IDs now use the `rn_date_picker_` prefix. In
particular, replace historical minute selectors with
`rn_date_picker_minute`. On iOS, continue selecting the root `testID` supplied
by the application.
