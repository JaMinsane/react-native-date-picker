import type { DatePickerProps } from './types';
import { assertIanaTimeZone, isMinuteInterval, validateDatePickerProps } from './validation';

const validProps = (): DatePickerProps => ({
  date: new Date('2026-07-23T12:00:00.000Z'),
  onDateChange: jest.fn(),
});

describe('date picker validation', () => {
  it.each([1, 2, 3, 4, 5, 6, 10, 12, 15, 20, 30])(
    'accepts supported minute interval %i',
    (minuteInterval) => {
      expect(isMinuteInterval(minuteInterval)).toBe(true);
    },
  );

  it.each([0, 7, 60, Number.NaN])('rejects minute interval %p', (minuteInterval) => {
    expect(isMinuteInterval(minuteInterval)).toBe(false);
  });

  it('rejects invalid dates before native code', () => {
    expect(() =>
      validateDatePickerProps({
        ...validProps(),
        date: new Date(Number.NaN),
      }),
    ).toThrow('date must be a valid Date');
  });

  it('rejects inverted boundaries', () => {
    expect(() =>
      validateDatePickerProps({
        ...validProps(),
        minimumDate: new Date('2026-07-24T00:00:00.000Z'),
        maximumDate: new Date('2026-07-23T00:00:00.000Z'),
      }),
    ).toThrow('minimumDate must not be later than maximumDate');
  });

  it.each(['America/Lima', 'Europe/Stockholm', 'UTC'])(
    'accepts IANA time zone %s',
    (timeZoneName) => {
      expect(() => assertIanaTimeZone(timeZoneName)).not.toThrow();
    },
  );

  it.each(['', ' America/Lima', 'GMT+03:00', 'Not/A_Zone'])(
    'rejects unknown or repaired time zone %p',
    (timeZoneName) => {
      expect(() => assertIanaTimeZone(timeZoneName)).toThrow();
    },
  );

  it('accepts a range spanning 1900 through 2100 without materializing dates', () => {
    expect(() =>
      validateDatePickerProps({
        ...validProps(),
        minimumDate: new Date('1900-01-01T00:00:00.000Z'),
        maximumDate: new Date('2100-12-31T23:59:59.999Z'),
      }),
    ).not.toThrow();
  });

  it.each([
    ['mode', 'countdown'],
    ['theme', 'system'],
    ['is24hourSource', 'picker'],
  ] as const)('rejects an unknown %s literal before native code', (prop, value) => {
    expect(() =>
      validateDatePickerProps({
        ...validProps(),
        [prop]: value,
      } as unknown as DatePickerProps),
    ).toThrow();
  });
});
