import type { ViewProps } from 'react-native';

export const MINUTE_INTERVALS = [1, 2, 3, 4, 5, 6, 10, 12, 15, 20, 30] as const;

export type DatePickerMode = 'date' | 'time' | 'datetime';
export type DatePickerTheme = 'light' | 'dark' | 'auto';
export type Is24HourSource = 'locale' | 'device';
export type MinuteInterval = (typeof MINUTE_INTERVALS)[number];
export type SpinnerState = 'spinning' | 'idle';

export interface DatePickerProps extends ViewProps {
  date: Date;
  dividerColor?: string;
  is24hourSource?: Is24HourSource;
  locale?: string;
  maximumDate?: Date;
  minimumDate?: Date;
  minuteInterval?: MinuteInterval;
  mode?: DatePickerMode;
  onDateChange: (date: Date) => void;
  onStateChange?: (state: SpinnerState) => void;
  theme?: DatePickerTheme;
  timeZoneName?: string;
}
