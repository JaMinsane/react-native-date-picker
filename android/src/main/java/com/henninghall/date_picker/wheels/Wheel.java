package com.henninghall.date_picker.wheels;

import android.graphics.Paint;
import android.view.View;

import com.henninghall.date_picker.LocaleUtils;
import com.henninghall.date_picker.State;
import com.henninghall.date_picker.pickers.Picker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public abstract class Wheel {
    protected final State state;
    public final Picker picker;
    protected SimpleDateFormat format;
    protected ArrayList<String> values = new ArrayList<>();

    private Calendar userSetValue;

    public Wheel(Picker picker, State state) {
        this.state = state;
        this.picker = picker;
        this.format = createFormat(state.getLocale());
        picker.setTextAlign(getTextAlign());
        picker.setWrapSelectorWheel(wrapSelectorWheel());
    }

    public abstract boolean visible();

    public abstract boolean wrapSelectorWheel();

    public abstract Paint.Align getTextAlign();

    public abstract String getFormatPattern();

    protected abstract ArrayList<String> getValues();

    public String toDisplayValue(String value) {
        return value;
    }

    public void animateToDate(Calendar date) {
        int index = getIndexOfDate(date);
        if (index >= 0) {
            picker.smoothScrollToValue(index, true);
        }
    }

    public String getValue() {
        if (!visible()) {
            Calendar value = userSetValue == null ? state.getPickerDate() : userSetValue;
            return format.format(value.getTime());
        }
        return getValueAtIndex(getIndex());
    }

    public String getPastValue(int subtractIndex) {
        if (!visible()) {
            Calendar value = userSetValue == null ? state.getPickerDate() : userSetValue;
            return format.format(value.getTime());
        }
        int size = getValueCount();
        if (size == 0) {
            return "";
        }
        return getValueAtIndex(Math.floorMod(getIndex() - subtractIndex, size));
    }

    public String getValueAtIndex(int index) {
        if (values.isEmpty()) {
            return "";
        }
        return values.get(clampIndex(index));
    }

    public void setValue(Calendar date) {
        format.setTimeZone(state.getTimeZone());
        userSetValue = (Calendar) date.clone();
        int index = getIndexOfDate(date);
        if (index >= 0 && getValueCount() > 0) {
            picker.setValue(clampIndex(index));
            updateAccessibilityDescription();
        }
    }

    public void refresh() {
        format = createFormat(state.getLocale());
        picker.setWrapSelectorWheel(wrapSelectorWheel());
        if (visible()) {
            configurePicker();
        }
    }

    public void updateVisibility() {
        picker.setVisibility(visible() ? View.VISIBLE : View.GONE);
    }

    public void setDividerColor(int color) {
        picker.setDividerColor(color);
    }

    public void updateAccessibilityDescription() {
        if (!visible() || getValueCount() == 0) {
            return;
        }
        View view = picker.getView();
        Object tag = view.getTag();
        String value = getDisplayValueAtIndex(getIndex()).trim();
        if (tag == null) {
            view.setContentDescription(value);
            return;
        }

        int labelId =
                view.getResources()
                        .getIdentifier(
                                tag + "_description",
                                "string",
                                view.getContext().getPackageName());
        if (labelId == 0) {
            view.setContentDescription(value);
            return;
        }

        String label =
                LocaleUtils.getLocaleStringResource(
                        state.getLocale(),
                        labelId,
                        view.getContext());
        view.setContentDescription(label + ", " + value);
    }

    public void dispose() {
        picker.dispose();
    }

    protected void configurePicker() {
        picker.setDisplayedValues(null);
        picker.setFormatter(null);
        picker.setMinValue(0);
        picker.setMaxValue(0);
        values = getValues();
        if (values.isEmpty()) {
            throw new IllegalStateException("A visible date picker wheel has no values.");
        }
        picker.setMaxValue(values.size() - 1);
        picker.setDisplayedValues(getDisplayValues(values));
    }

    protected int getIndexOfDate(Calendar date) {
        format.setTimeZone(state.getTimeZone());
        return values.indexOf(format.format(date.getTime()));
    }

    protected int getValueCount() {
        return values.size();
    }

    protected int getIndex() {
        return clampIndex(picker.getValue());
    }

    protected int clampIndex(int index) {
        int count = getValueCount();
        if (count <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(index, count - 1));
    }

    protected String getDisplayValueAtIndex(int index) {
        return toDisplayValue(getValueAtIndex(index));
    }

    String getLocaleString(Calendar calendar) {
        return getString(calendar, state.getLocale());
    }

    private String[] getDisplayValues(ArrayList<String> sourceValues) {
        String[] displayValues = new String[sourceValues.size()];
        for (int index = 0; index < sourceValues.size(); index++) {
            displayValues[index] = toDisplayValue(sourceValues.get(index));
        }
        return displayValues;
    }

    private SimpleDateFormat createFormat(Locale locale) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(getFormatPattern(), locale);
        dateFormat.setTimeZone(state.getTimeZone());
        return dateFormat;
    }

    private String getString(Calendar calendar, Locale locale) {
        return createFormat(locale).format(calendar.getTime());
    }
}
