# Architecture

> Last updated: 2026-07-23.

## Boundary

Version 6 is one inline Fabric component. `src/index.tsx` validates the public
props and converts `Date` values to epoch milliseconds. The single Codegen
specification in `src/RNDatePickerNativeComponent.ts` defines all native props
and direct events. There is no native module, event emitter singleton, random
view ID or modal controller.

Optional date bounds use an explicit presence bit beside their epoch value.
This distinguishes an absent bound from the valid Unix epoch because Codegen
represents an omitted numeric prop as zero in generated native interfaces.

## Android

`DatePickerManager` implements the generated manager interface. Every
`PickerView` owns its state, wheels, callbacks and Fabric event dispatch.
Dropping the view cancels pending work and disposes every wheel.

The wheel source is generated from Android
`android-16.0.0_r4` at commit
`45034f0663f960d9ee5fb0a101a4732b71f6e2f4`. The expected upstream SHA-256
is `624335cca0afa6d58033c407ab23ccf07600ebd4bf0a5459817969cd679b42ed`.
`scripts/NumberPicker.patch` is canonical; the generated Java file must never
be changed without updating the patch through the generator.

Programmatic wheel motion is bounded to twelve animated steps. Larger jumps
are applied directly, stale indexes are clamped, callbacks are generation
guarded and no reflection or fixed settle delay is used.

Datetime day ranges store a start day and count. Labels are formatted lazily,
so a 1900–2100 range does not allocate one string per date.

## iOS

`RNDatePicker` is the only native class. It embeds a public `UIDatePicker`
configured as `UIDatePickerStyleWheels` in a Fabric component view. Props are
applied through generated classes, dates cross the bridge as epoch
milliseconds and `onChange` is a per-instance direct event.

Bounds are cleared before a replacement range is applied, so removing a bound
restores native behavior. Automatic theme uses
`UIUserInterfaceStyleUnspecified`, allowing live system changes. The
implementation does not inspect private subviews, use KVC, global windows or
undocumented selectors.

## Invariants

- JavaScript validates public values before native code.
- Native state never falls back to a different mode, interval, date or zone.
- Each picker can update concurrently without shared mutable state.
- Native events carry an epoch-millisecond timestamp.
- Android child semantics remain available to accessibility services.
- iOS retains the native picker semantics and root `testID`.
