import {
  codegenNativeComponent,
  type CodegenTypes,
  type ColorValue,
  type HostComponent,
  type ViewProps,
} from 'react-native';

export type NativeDateChangeEvent = Readonly<{
  timestamp: CodegenTypes.Double;
}>;

export type NativeStateChangeEvent = Readonly<{
  state: string;
}>;

export interface NativeProps extends ViewProps {
  date: CodegenTypes.Double;
  dividerColor?: ColorValue | undefined;
  hasMaximumDate?: CodegenTypes.WithDefault<boolean, false>;
  hasMinimumDate?: CodegenTypes.WithDefault<boolean, false>;
  is24hourSource?: CodegenTypes.WithDefault<'locale' | 'device', 'device'>;
  locale?: string | undefined;
  maximumDate?: CodegenTypes.Double | undefined;
  minimumDate?: CodegenTypes.Double | undefined;
  minuteInterval?: CodegenTypes.WithDefault<CodegenTypes.Int32, 1>;
  mode?: CodegenTypes.WithDefault<'date' | 'time' | 'datetime', 'datetime'>;
  onChange: CodegenTypes.DirectEventHandler<NativeDateChangeEvent>;
  onStateChange?: CodegenTypes.DirectEventHandler<NativeStateChangeEvent> | undefined;
  theme?: CodegenTypes.WithDefault<'light' | 'dark' | 'auto', 'auto'>;
  timeZoneName?: string | undefined;
}

export default codegenNativeComponent<NativeProps>('RNDatePicker') as HostComponent<NativeProps>;
