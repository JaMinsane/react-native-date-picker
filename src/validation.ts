import { MINUTE_INTERVALS, type DatePickerProps, type MinuteInterval } from './types';

const isFiniteDate = (value: unknown): value is Date =>
  value instanceof Date && Number.isFinite(value.getTime());

const assertDate: (name: string, value: unknown) => asserts value is Date = (name, value) => {
  if (!isFiniteDate(value)) {
    throw new TypeError(`${name} must be a valid Date.`);
  }
};

const assertLocale = (locale: string): void => {
  if (locale.length === 0 || locale.trim() !== locale) {
    throw new RangeError('locale must be a non-empty locale identifier.');
  }

  try {
    new Intl.DateTimeFormat(locale).format(0);
  } catch {
    throw new RangeError(`Unknown locale: ${locale}`);
  }
};

export const isMinuteInterval = (value: number): value is MinuteInterval =>
  (MINUTE_INTERVALS as readonly number[]).includes(value);

export const assertIanaTimeZone = (timeZoneName: string): void => {
  if (timeZoneName.length === 0 || timeZoneName.trim() !== timeZoneName) {
    throw new RangeError('timeZoneName must be a non-empty IANA identifier.');
  }

  try {
    new Intl.DateTimeFormat('en-US', { timeZone: timeZoneName }).format(0);
  } catch {
    throw new RangeError(`Unknown IANA time zone: ${timeZoneName}`);
  }
};

export const validateDatePickerProps = (props: DatePickerProps): void => {
  assertDate('date', props.date);

  if (typeof props.onDateChange !== 'function') {
    throw new TypeError('onDateChange must be a function.');
  }

  if (props.minimumDate !== undefined) {
    assertDate('minimumDate', props.minimumDate);
  }

  if (props.maximumDate !== undefined) {
    assertDate('maximumDate', props.maximumDate);
  }

  if (
    props.minimumDate !== undefined &&
    props.maximumDate !== undefined &&
    props.minimumDate.getTime() > props.maximumDate.getTime()
  ) {
    throw new RangeError('minimumDate must not be later than maximumDate.');
  }

  if (props.minuteInterval !== undefined && !isMinuteInterval(props.minuteInterval)) {
    throw new RangeError(`minuteInterval must be one of: ${MINUTE_INTERVALS.join(', ')}.`);
  }

  if (props.locale !== undefined) {
    assertLocale(props.locale);
  }

  if (props.timeZoneName !== undefined) {
    assertIanaTimeZone(props.timeZoneName);
  }

  if (
    props.mode !== undefined &&
    props.mode !== 'date' &&
    props.mode !== 'time' &&
    props.mode !== 'datetime'
  ) {
    throw new RangeError('mode must be date, time, or datetime.');
  }

  if (
    props.theme !== undefined &&
    props.theme !== 'light' &&
    props.theme !== 'dark' &&
    props.theme !== 'auto'
  ) {
    throw new RangeError('theme must be light, dark, or auto.');
  }

  if (
    props.is24hourSource !== undefined &&
    props.is24hourSource !== 'locale' &&
    props.is24hourSource !== 'device'
  ) {
    throw new RangeError('is24hourSource must be locale or device.');
  }
};
