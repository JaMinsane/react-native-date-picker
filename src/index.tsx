import React, { forwardRef, memo, useCallback } from 'react';
import { Platform, StyleSheet } from 'react-native';
import NativeDatePicker, {
  type NativeDateChangeEvent,
  type NativeStateChangeEvent,
} from './RNDatePickerNativeComponent';
import type { DatePickerProps, SpinnerState } from './types';
import { validateDatePickerProps } from './validation';

const isSpinnerState = (value: string): value is SpinnerState =>
  value === 'spinning' || value === 'idle';

const DatePicker = forwardRef<React.ElementRef<typeof NativeDatePicker>, DatePickerProps>(
  (props, ref) => {
    validateDatePickerProps(props);

    const {
      date,
      dividerColor,
      is24hourSource = 'device',
      locale,
      maximumDate,
      minimumDate,
      minuteInterval = 1,
      mode = 'datetime',
      onDateChange,
      onStateChange,
      style,
      theme = 'auto',
      timeZoneName,
      ...viewProps
    } = props;

    const handleChange = useCallback(
      (event: { nativeEvent: NativeDateChangeEvent }) => {
        onDateChange(new Date(event.nativeEvent.timestamp));
      },
      [onDateChange],
    );

    const handleStateChange = useCallback(
      (event: { nativeEvent: NativeStateChangeEvent }) => {
        if (onStateChange !== undefined && isSpinnerState(event.nativeEvent.state)) {
          onStateChange(event.nativeEvent.state);
        }
      },
      [onStateChange],
    );

    return (
      <NativeDatePicker
        {...viewProps}
        ref={ref}
        date={date.getTime()}
        dividerColor={dividerColor}
        hasMaximumDate={maximumDate !== undefined}
        hasMinimumDate={minimumDate !== undefined}
        is24hourSource={is24hourSource}
        locale={locale}
        maximumDate={maximumDate?.getTime()}
        minimumDate={minimumDate?.getTime()}
        minuteInterval={minuteInterval}
        mode={mode}
        onChange={handleChange}
        onStateChange={onStateChange === undefined ? undefined : handleStateChange}
        style={[styles.root, Platform.OS === 'ios' ? styles.iosRoot : styles.androidRoot, style]}
        theme={theme}
        timeZoneName={timeZoneName}
      />
    );
  },
);

DatePicker.displayName = 'DatePicker';

export type {
  DatePickerMode,
  DatePickerProps,
  DatePickerTheme,
  Is24HourSource,
  MinuteInterval,
  SpinnerState,
} from './types';

const styles = StyleSheet.create({
  androidRoot: {
    height: 180,
  },
  iosRoot: {
    height: 216,
  },
  root: {
    width: 310,
  },
});

export default memo(DatePicker);
