import type * as ReactModule from 'react';
import { act, create, type ReactTestInstance, type ReactTestRenderer } from 'react-test-renderer';
import DatePicker from './index';
import NativeDatePicker from './RNDatePickerNativeComponent';

jest.mock('./RNDatePickerNativeComponent', () => {
  const React = jest.requireActual('react') as typeof ReactModule;
  return {
    __esModule: true,
    default: React.forwardRef<unknown, Record<string, unknown>>((props, _ref) =>
      React.createElement('RNDatePicker', props),
    ),
  };
});

interface NativePickerTestProps {
  date: number;
  hasMaximumDate: boolean;
  hasMinimumDate: boolean;
  maximumDate?: number;
  minimumDate?: number;
  mode: string;
  onChange: (event: { nativeEvent: { timestamp: number } }) => void;
  onStateChange?: (event: { nativeEvent: { state: string } }) => void;
  theme: string;
  timeZoneName?: string;
}

const nativeProps = (instance: ReactTestInstance): NativePickerTestProps =>
  instance.props as NativePickerTestProps;

const renderPicker = async (element: ReactModule.ReactElement): Promise<ReactTestRenderer> => {
  let renderer: ReactTestRenderer | undefined;
  await act(() => {
    renderer = create(element);
  });
  if (renderer === undefined) {
    throw new Error('Renderer was not created.');
  }
  return renderer;
};

describe('DatePicker Fabric wrapper', () => {
  it('transports dates and optional boundaries as epoch milliseconds', async () => {
    const date = new Date('2026-07-23T15:30:00.000Z');
    const minimumDate = new Date('1900-01-01T00:00:00.000Z');
    const maximumDate = new Date('2100-12-31T23:59:59.999Z');
    const renderer = await renderPicker(
      <DatePicker
        date={date}
        maximumDate={maximumDate}
        minimumDate={minimumDate}
        onDateChange={jest.fn()}
        timeZoneName="America/New_York"
      />,
    );

    const props = nativeProps(renderer.root.findByType(NativeDatePicker));
    expect(props.date).toBe(date.getTime());
    expect(props.hasMinimumDate).toBe(true);
    expect(props.minimumDate).toBe(minimumDate.getTime());
    expect(props.hasMaximumDate).toBe(true);
    expect(props.maximumDate).toBe(maximumDate.getTime());
    expect(props.timeZoneName).toBe('America/New_York');
  });

  it('keeps absent boundaries distinct from the Unix epoch', async () => {
    const renderer = await renderPicker(<DatePicker date={new Date(0)} onDateChange={jest.fn()} />);

    const props = nativeProps(renderer.root.findByType(NativeDatePicker));
    expect(props.date).toBe(0);
    expect(props.hasMinimumDate).toBe(false);
    expect(props.hasMaximumDate).toBe(false);
    expect(props.minimumDate).toBeUndefined();
    expect(props.maximumDate).toBeUndefined();
  });

  it('delivers the first native date event without shared listeners', async () => {
    const onDateChange = jest.fn();
    const renderer = await renderPicker(
      <DatePicker date={new Date('2026-07-23T15:30:00.000Z')} onDateChange={onDateChange} />,
    );

    const props = nativeProps(renderer.root.findByType(NativeDatePicker));
    act(() => {
      props.onChange({
        nativeEvent: {
          timestamp: 1_783_264_500_000,
        },
      });
    });

    expect(onDateChange).toHaveBeenCalledTimes(1);
    expect(onDateChange).toHaveBeenCalledWith(new Date(1_783_264_500_000));
  });

  it('isolates concurrent picker events', async () => {
    const firstChange = jest.fn();
    const secondChange = jest.fn();
    const renderer = await renderPicker(
      <>
        <DatePicker date={new Date('2026-07-23T15:30:00.000Z')} onDateChange={firstChange} />
        <DatePicker date={new Date('2026-11-01T06:30:00.000Z')} onDateChange={secondChange} />
      </>,
    );

    const [first, second] = renderer.root.findAllByType(NativeDatePicker);
    if (first === undefined || second === undefined) {
      throw new Error('Expected two native picker instances.');
    }

    act(() => {
      nativeProps(first).onChange({
        nativeEvent: {
          timestamp: 1_783_264_800_000,
        },
      });
    });

    expect(firstChange).toHaveBeenCalledTimes(1);
    expect(secondChange).not.toHaveBeenCalled();
    expect(nativeProps(second).date).toBe(new Date('2026-11-01T06:30:00.000Z').getTime());
  });

  it('updates automatic theme at runtime and filters unknown spinner states', async () => {
    const onStateChange = jest.fn();
    const date = new Date('2026-07-23T15:30:00.000Z');
    const renderer = await renderPicker(
      <DatePicker date={date} onDateChange={jest.fn()} onStateChange={onStateChange} />,
    );

    let props = nativeProps(renderer.root.findByType(NativeDatePicker));
    expect(props.theme).toBe('auto');
    act(() => {
      props.onStateChange?.({
        nativeEvent: {
          state: 'unknown',
        },
      });
    });
    expect(onStateChange).not.toHaveBeenCalled();

    await act(() => {
      renderer.update(
        <DatePicker
          date={date}
          onDateChange={jest.fn()}
          onStateChange={onStateChange}
          theme="dark"
        />,
      );
    });
    props = nativeProps(renderer.root.findByType(NativeDatePicker));
    expect(props.theme).toBe('dark');
  });
});
