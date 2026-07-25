import { useState } from 'react';
import {
  Pressable,
  ScrollView,
  StatusBar,
  StyleSheet,
  Text,
  useColorScheme,
  View,
} from 'react-native';
import DatePicker, {
  type DatePickerMode,
  type DatePickerTheme,
} from 'react-native-date-picker';
import {
  SafeAreaProvider,
  useSafeAreaInsets,
} from 'react-native-safe-area-context';

function App() {
  const isDark = useColorScheme() === 'dark';

  return (
    <SafeAreaProvider>
      <StatusBar barStyle={isDark ? 'light-content' : 'dark-content'} />
      <AppContent />
    </SafeAreaProvider>
  );
}

function AppContent() {
  const safeAreaInsets = useSafeAreaInsets();
  const isDark = useColorScheme() === 'dark';
  const [date, setDate] = useState(new Date('2026-07-23T15:30:00.000Z'));
  const [secondaryDate, setSecondaryDate] = useState(
    new Date('2026-11-01T06:30:00.000Z'),
  );
  const [mode, setMode] = useState<DatePickerMode>('datetime');
  const [theme, setTheme] = useState<DatePickerTheme>('auto');

  return (
    <ScrollView
      contentContainerStyle={[
        styles.container,
        {
          backgroundColor: isDark ? '#101214' : '#f7f7f8',
          paddingTop: safeAreaInsets.top + 24,
          paddingBottom: safeAreaInsets.bottom + 24,
        },
      ]}
    >
      <Text style={[styles.title, isDark && styles.lightText]}>
        Date Picker 6
      </Text>
      <Text
        testID="primary-date-value"
        style={[styles.value, isDark && styles.lightText]}
      >
        {date.toISOString()}
      </Text>

      <View style={styles.controls}>
        {(['date', 'time', 'datetime'] as const).map(value => (
          <Choice
            key={value}
            active={mode === value}
            label={value}
            onPress={() => setMode(value)}
          />
        ))}
      </View>
      <View style={styles.controls}>
        {(['auto', 'light', 'dark'] as const).map(value => (
          <Choice
            key={value}
            active={theme === value}
            label={value}
            onPress={() => setTheme(value)}
          />
        ))}
      </View>

      <DatePicker
        testID="primary-date-picker"
        date={date}
        locale="en-US"
        maximumDate={new Date('2100-12-31T23:59:59.999Z')}
        minimumDate={new Date('1900-01-01T00:00:00.000Z')}
        minuteInterval={5}
        mode={mode}
        onDateChange={setDate}
        theme={theme}
        timeZoneName="America/New_York"
      />

      <Text style={[styles.subtitle, isDark && styles.lightText]}>
        Independent instance across a DST transition
      </Text>
      <DatePicker
        testID="secondary-date-picker"
        date={secondaryDate}
        locale="en-US"
        minuteInterval={15}
        mode="time"
        onDateChange={setSecondaryDate}
        theme={theme}
        timeZoneName="America/New_York"
      />
    </ScrollView>
  );
}

interface ChoiceProps {
  active: boolean;
  label: string;
  onPress: () => void;
}

function Choice({ active, label, onPress }: ChoiceProps) {
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityState={{ selected: active }}
      onPress={onPress}
      style={[styles.choice, active && styles.choiceActive]}
    >
      <Text style={active ? styles.choiceTextActive : styles.choiceText}>
        {label}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  choice: {
    borderColor: '#59636e',
    borderRadius: 8,
    borderWidth: 1,
    paddingHorizontal: 14,
    paddingVertical: 8,
  },
  choiceActive: {
    backgroundColor: '#1668dc',
    borderColor: '#1668dc',
  },
  choiceText: {
    color: '#343a40',
    fontWeight: '600',
  },
  choiceTextActive: {
    color: '#ffffff',
    fontWeight: '700',
  },
  container: {
    alignItems: 'center',
    flexGrow: 1,
    gap: 16,
    paddingHorizontal: 16,
  },
  controls: {
    flexDirection: 'row',
    gap: 8,
  },
  lightText: {
    color: '#ffffff',
  },
  subtitle: {
    color: '#222222',
    fontSize: 16,
    fontWeight: '700',
    marginTop: 16,
    textAlign: 'center',
  },
  title: {
    color: '#111111',
    fontSize: 28,
    fontWeight: '800',
  },
  value: {
    color: '#333333',
    fontVariant: ['tabular-nums'],
  },
});

export default App;
