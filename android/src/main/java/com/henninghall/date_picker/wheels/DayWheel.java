package com.henninghall.date_picker.wheels;

import android.graphics.Paint;

import com.henninghall.date_picker.DateMath;
import com.henninghall.date_picker.LocaleUtils;
import com.henninghall.date_picker.State;
import com.henninghall.date_picker.Utils;
import com.henninghall.date_picker.models.Mode;
import com.henninghall.date_picker.pickers.Picker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

public final class DayWheel extends Wheel {
    private static final int DEFAULT_DAY_RADIUS = 75;

    private Calendar startDate;
    private long startEpochDay;
    private int dayCount;
    private int todayIndex = -1;
    private SimpleDateFormat displayFormat;

    public DayWheel(Picker picker, State state) {
        super(picker, state);
    }

    @Override
    protected ArrayList<String> getValues() {
        return new ArrayList<>();
    }

    @Override
    protected void configurePicker() {
        Calendar newStartDate = toStartOfDayInPickerTimeZone(getStartCalendar());
        Calendar newEndDate = toStartOfDayInPickerTimeZone(getEndCalendar());
        long newStartEpochDay = DateMath.toEpochDay(newStartDate);
        long endEpochDay = DateMath.toEpochDay(newEndDate);
        long count = endEpochDay - newStartEpochDay + 1L;
        if (count <= 0L || count > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Unsupported date range: " + count + " days.");
        }

        startDate = newStartDate;
        startEpochDay = newStartEpochDay;
        dayCount = (int) count;
        displayFormat =
                new SimpleDateFormat(
                        LocaleUtils.getDay(state.getLocaleLanguageTag()),
                        state.getLocale());
        displayFormat.setTimeZone(state.getTimeZone());

        Calendar today = Calendar.getInstance(state.getTimeZone());
        setToStartOfDay(today);
        long todayOffset = DateMath.toEpochDay(today) - startEpochDay;
        todayIndex = (todayOffset >= 0L && todayOffset < dayCount) ? (int) todayOffset : -1;

        picker.setDisplayedValues(null);
        picker.setFormatter(null);
        picker.setMinValue(0);
        picker.setMaxValue(dayCount - 1);
        picker.setFormatter(this::getDisplayValueAtIndex);
        picker.setWrapSelectorWheel(false);

        picker.setWidthSamples(buildWidthSamples(newStartDate, newEndDate));
    }

    @Override
    protected int getIndexOfDate(Calendar date) {
        if (startDate == null) {
            return -1;
        }
        Calendar normalizedDate = toStartOfDayInPickerTimeZone(date);
        long index = DateMath.toEpochDay(normalizedDate) - startEpochDay;
        if (index < 0L || index >= dayCount) {
            return -1;
        }
        return (int) index;
    }

    @Override
    protected int getValueCount() {
        return dayCount;
    }

    @Override
    public String getValueAtIndex(int index) {
        return format.format(calendarAt(index).getTime());
    }

    @Override
    protected String getDisplayValueAtIndex(int index) {
        Calendar calendar = calendarAt(index);
        if (index == todayIndex) {
            String formattedValue = displayFormat.format(calendar.getTime());
            boolean shouldBeCapitalized =
                    !formattedValue.isEmpty()
                            && Character.isUpperCase(formattedValue.charAt(0));

            return Utils.getTodayLabel(state.getLocale(), shouldBeCapitalized);
        }
        return displayFormat.format(calendar.getTime());
    }

    @Override
    public boolean visible() {
        return state.getMode() == Mode.datetime;
    }

    @Override
    public boolean wrapSelectorWheel() {
        return false;
    }

    @Override
    public String getFormatPattern() {
        return LocaleUtils.getDatePattern(state.getLocale())
                .replace("EEEE", "EEE")
                .replace("MMMM", "MMM");
    }

    @Override
    public Paint.Align getTextAlign() {
        return Paint.Align.RIGHT;
    }

    private Calendar getStartCalendar() {
        Calendar minimumDate = state.getMinimumDate();
        if (minimumDate != null) {
            return (Calendar) minimumDate.clone();
        }

        Calendar maximumDate = state.getMaximumDate();
        if (maximumDate != null) {
            Calendar start = (Calendar) maximumDate.clone();
            start.add(Calendar.DATE, -start.getActualMaximum(Calendar.DAY_OF_YEAR) / 2);
            return start;
        }

        Calendar start = (Calendar) state.getPickerDate().clone();
        start.add(Calendar.DATE, -DEFAULT_DAY_RADIUS);
        return start;
    }

    private Calendar getEndCalendar() {
        Calendar maximumDate = state.getMaximumDate();
        if (maximumDate != null) {
            return (Calendar) maximumDate.clone();
        }

        Calendar minimumDate = state.getMinimumDate();
        if (minimumDate != null) {
            Calendar end = (Calendar) minimumDate.clone();
            end.add(Calendar.DATE, end.getActualMaximum(Calendar.DAY_OF_YEAR) / 2);
            return end;
        }

        Calendar end = (Calendar) state.getPickerDate().clone();
        end.add(Calendar.DATE, DEFAULT_DAY_RADIUS);
        return end;
    }

    private Calendar calendarAt(int index) {
        Calendar calendar = (Calendar) startDate.clone();
        calendar.add(Calendar.DATE, clampIndex(index));
        return calendar;
    }

    private Calendar toStartOfDayInPickerTimeZone(Calendar source) {
        Calendar result = (Calendar) source.clone();
        result.setTimeZone(state.getTimeZone());
        setToStartOfDay(result);
        return result;
    }

    private static void setToStartOfDay(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    private String[] buildWidthSamples(Calendar rangeStart, Calendar rangeEnd) {
        java.util.LinkedHashSet<String> samples = new java.util.LinkedHashSet<>();

        Calendar sample = Calendar.getInstance(state.getTimeZone(), state.getLocale());
        sample.clear();
        sample.set(2024, Calendar.JANUARY, 1, 0, 0, 0);

        for (int day = 0; day < 366; day++) {
            samples.add(displayFormat.format(sample.getTime()));
            sample.add(Calendar.DATE, 1);
        }

        samples.add(displayFormat.format(rangeStart.getTime()));
        samples.add(displayFormat.format(rangeEnd.getTime()));

        samples.add(Utils.getTodayLabel(state.getLocale(), false));
        samples.add(Utils.getTodayLabel(state.getLocale(), true));

        return samples.toArray(new String[0]);
    }
}
