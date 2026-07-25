package com.henninghall.date_picker;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.henninghall.date_picker.models.Is24HourSource;
import com.henninghall.date_picker.models.Mode;
import com.henninghall.date_picker.models.Theme;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

public final class State {
    private final Context context;

    private long dateEpochMilliseconds;
    private long maximumDateEpochMilliseconds;
    private long minimumDateEpochMilliseconds;
    private boolean hasMaximumDate;
    private boolean hasMinimumDate;
    private int minuteInterval = 1;
    private Mode mode = Mode.datetime;
    private Is24HourSource is24HourSource = Is24HourSource.device;
    private Theme theme = Theme.auto;
    @Nullable private Integer dividerColor;
    @Nullable private String localeTag;
    @Nullable private String timeZoneName;
    @Nullable private Calendar lastSelectedDate;

    public final DerivedData derived;

    State(Context context) {
        this.context = context;
        this.dateEpochMilliseconds = System.currentTimeMillis();
        this.derived = new DerivedData(this);
    }

    Context getContext() {
        return context;
    }

    void setDate(double value) {
        dateEpochMilliseconds = requireEpochMilliseconds("date", value);
    }

    void setMaximumDate(double value) {
        maximumDateEpochMilliseconds = requireEpochMilliseconds("maximumDate", value);
    }

    void setMinimumDate(double value) {
        minimumDateEpochMilliseconds = requireEpochMilliseconds("minimumDate", value);
    }

    void setHasMaximumDate(boolean value) {
        hasMaximumDate = value;
    }

    void setHasMinimumDate(boolean value) {
        hasMinimumDate = value;
    }

    void setMinuteInterval(int value) {
        switch (value) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 10:
            case 12:
            case 15:
            case 20:
            case 30:
                minuteInterval = value;
                return;
            default:
                throw new IllegalArgumentException("Unsupported minuteInterval: " + value);
        }
    }

    void setMode(@Nullable String value) {
        mode = value == null ? Mode.datetime : Mode.valueOf(value);
    }

    void setIs24HourSource(@Nullable String value) {
        is24HourSource =
                value == null ? Is24HourSource.device : Is24HourSource.valueOf(value);
    }

    void setTheme(@Nullable String value) {
        theme = value == null ? Theme.auto : Theme.valueOf(value);
    }

    void setDividerColor(@Nullable Integer value) {
        dividerColor = value;
    }

    void setLocale(@Nullable String value) {
        localeTag = value;
    }

    void setTimeZoneName(@Nullable String value) {
        timeZoneName = value;
    }

    public Mode getMode() {
        return mode;
    }

    public int getMinuteInterval() {
        return minuteInterval;
    }

    public Locale getLocale() {
        return localeTag == null ? Locale.getDefault() : Locale.forLanguageTag(localeTag);
    }

    public String getLocaleLanguageTag() {
        return getLocale().toLanguageTag();
    }

    public TimeZone getTimeZone() {
        return timeZoneName == null
                ? TimeZone.getDefault()
                : TimeZone.getTimeZone(timeZoneName);
    }

    @Nullable
    public Calendar getMinimumDate() {
        return hasMinimumDate
                ? truncatedCalendar(minimumDateEpochMilliseconds)
                : null;
    }

    @Nullable
    public Calendar getMaximumDate() {
        return hasMaximumDate
                ? truncatedCalendar(maximumDateEpochMilliseconds)
                : null;
    }

    @NonNull
    public Calendar getPickerDate() {
        Calendar calendar = truncatedCalendar(dateEpochMilliseconds);
        int remainder = calendar.get(Calendar.MINUTE) % minuteInterval;
        calendar.add(Calendar.MINUTE, -remainder);

        Calendar minimumDate = getMinimumDate();
        if (minimumDate != null && calendar.before(minimumDate)) {
            return (Calendar) minimumDate.clone();
        }

        Calendar maximumDate = getMaximumDate();
        if (maximumDate != null && calendar.after(maximumDate)) {
            return (Calendar) maximumDate.clone();
        }

        return calendar;
    }

    public Is24HourSource getIs24HourSource() {
        return is24HourSource;
    }

    @Nullable
    public Calendar getLastSelectedDate() {
        return lastSelectedDate == null ? null : (Calendar) lastSelectedDate.clone();
    }

    public void setLastSelectedDate(Calendar value) {
        lastSelectedDate = (Calendar) value.clone();
    }

    @ColorInt
    public int getTextColor() {
        return isDarkTheme() ? Color.WHITE : Color.BLACK;
    }

    @ColorInt
    public int getDividerColor() {
        return dividerColor == null ? getTextColor() : dividerColor;
    }

    boolean usesDeviceLocale() {
        return localeTag == null;
    }

    boolean usesAutomaticTheme() {
        return theme == Theme.auto;
    }

    private boolean isDarkTheme() {
        if (theme == Theme.dark) {
            return true;
        }
        if (theme == Theme.light) {
            return false;
        }
        int nightMode =
                context.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private Calendar truncatedCalendar(long epochMilliseconds) {
        Calendar calendar = new GregorianCalendar(getTimeZone(), getLocale());
        calendar.setTimeInMillis(epochMilliseconds);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }

    private static long requireEpochMilliseconds(String name, double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite.");
        }
        return (long) value;
    }
}
