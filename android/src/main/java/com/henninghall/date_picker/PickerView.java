package com.henninghall.date_picker;

import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import com.facebook.react.bridge.Arguments;
import com.facebook.react.bridge.WritableMap;
import com.facebook.react.uimanager.ThemedReactContext;
import com.facebook.react.uimanager.UIManagerHelper;
import com.facebook.react.uimanager.events.EventDispatcher;
import com.henninghall.date_picker.ui.SpinnerState;
import com.henninghall.date_picker.ui.UIManager;

import java.util.Calendar;
import java.util.EnumSet;

public final class PickerView extends RelativeLayout {
    private enum UpdatedProp {
        DATE,
        DIVIDER_COLOR,
        IS_24_HOUR_SOURCE,
        LOCALE,
        MAXIMUM_DATE,
        MINIMUM_DATE,
        MINUTE_INTERVAL,
        MODE,
        THEME,
        TIME_ZONE
    }

    private final State state;
    private final UIManager uiManager;
    private final EnumSet<UpdatedProp> updatedProps =
            EnumSet.noneOf(UpdatedProp.class);

    private final Runnable measureAndLayout =
            () -> {
                measure(
                        MeasureSpec.makeMeasureSpec(getWidth(), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(getHeight(), MeasureSpec.EXACTLY));
                layout(getLeft(), getTop(), getRight(), getBottom());
            };

    PickerView(ThemedReactContext context) {
        super(context);
        state = new State(context);

        LinearLayout layout = new LinearLayout(context);
        LayoutInflater.from(context).inflate(state.derived.getRootLayout(), layout);
        addView(
                layout,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
        uiManager = new UIManager(state, this);
        uiManager.updateWheelVisibility();
        uiManager.updateWheelOrder();
        uiManager.updateDisplayValues();
        uiManager.updateTextColor();
        uiManager.updateDividerColor();
        uiManager.setWheelsToDate();
    }

    void setDate(double value) {
        state.setDate(value);
        updatedProps.add(UpdatedProp.DATE);
    }

    void setDividerColor(@Nullable Integer value) {
        state.setDividerColor(value);
        updatedProps.add(UpdatedProp.DIVIDER_COLOR);
    }

    void setHasMaximumDate(boolean value) {
        state.setHasMaximumDate(value);
        updatedProps.add(UpdatedProp.MAXIMUM_DATE);
    }

    void setHasMinimumDate(boolean value) {
        state.setHasMinimumDate(value);
        updatedProps.add(UpdatedProp.MINIMUM_DATE);
    }

    void setIs24HourSource(@Nullable String value) {
        state.setIs24HourSource(value);
        updatedProps.add(UpdatedProp.IS_24_HOUR_SOURCE);
    }

    void setLocale(@Nullable String value) {
        state.setLocale(value);
        updatedProps.add(UpdatedProp.LOCALE);
    }

    void setMaximumDate(double value) {
        state.setMaximumDate(value);
        updatedProps.add(UpdatedProp.MAXIMUM_DATE);
    }

    void setMinimumDate(double value) {
        state.setMinimumDate(value);
        updatedProps.add(UpdatedProp.MINIMUM_DATE);
    }

    void setMinuteInterval(int value) {
        state.setMinuteInterval(value);
        updatedProps.add(UpdatedProp.MINUTE_INTERVAL);
    }

    void setMode(@Nullable String value) {
        state.setMode(value);
        updatedProps.add(UpdatedProp.MODE);
    }

    void setTheme(@Nullable String value) {
        state.setTheme(value);
        updatedProps.add(UpdatedProp.THEME);
    }

    void setTimeZoneName(@Nullable String value) {
        state.setTimeZoneName(value);
        updatedProps.add(UpdatedProp.TIME_ZONE);
    }

    void update() {
        validateBoundaries();

        if (didUpdate(UpdatedProp.MODE, UpdatedProp.IS_24_HOUR_SOURCE)) {
            uiManager.updateWheelVisibility();
        }

        if (didUpdate(
                UpdatedProp.MODE,
                UpdatedProp.LOCALE,
                UpdatedProp.IS_24_HOUR_SOURCE)) {
            uiManager.updateWheelOrder();
        }

        if (didUpdate(
                UpdatedProp.DATE,
                UpdatedProp.LOCALE,
                UpdatedProp.MAXIMUM_DATE,
                UpdatedProp.MINIMUM_DATE,
                UpdatedProp.MINUTE_INTERVAL,
                UpdatedProp.MODE,
                UpdatedProp.IS_24_HOUR_SOURCE,
                UpdatedProp.TIME_ZONE)) {
            uiManager.updateDisplayValues();
        }

        if (didUpdate(UpdatedProp.THEME)) {
            uiManager.updateTextColor();
        }

        if (didUpdate(UpdatedProp.THEME, UpdatedProp.DIVIDER_COLOR)) {
            uiManager.updateDividerColor();
        }

        uiManager.setWheelsToDate();
        updatedProps.clear();
    }

    public void emitDateChange(Calendar date) {
        WritableMap event = Arguments.createMap();
        event.putDouble("timestamp", date.getTimeInMillis());
        dispatchEvent("topChange", event);
    }

    public void emitSpinnerStateChange(SpinnerState state) {
        WritableMap event = Arguments.createMap();
        event.putString("state", state.name());
        dispatchEvent("topStateChange", event);
    }

    void dispose() {
        removeCallbacks(measureAndLayout);
        uiManager.dispose();
    }

    @Override
    public void requestLayout() {
        super.requestLayout();
        removeCallbacks(measureAndLayout);
        post(measureAndLayout);
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (state.usesAutomaticTheme()) {
            uiManager.updateTextColor();
            uiManager.updateDividerColor();
        }
        if (state.usesDeviceLocale()) {
            uiManager.updateWheelOrder();
            uiManager.updateDisplayValues();
            uiManager.setWheelsToDate();
        }
    }

    private void dispatchEvent(String name, WritableMap data) {
        ThemedReactContext context = (ThemedReactContext) getContext();
        EventDispatcher dispatcher = UIManagerHelper.getEventDispatcher(context);
        if (dispatcher != null) {
            dispatcher.dispatchEvent(
                    new DatePickerEvent(
                            UIManagerHelper.getSurfaceId(this),
                            getId(),
                            name,
                            data));
        }
    }

    private boolean didUpdate(UpdatedProp... props) {
        for (UpdatedProp prop : props) {
            if (updatedProps.contains(prop)) {
                return true;
            }
        }
        return false;
    }

    private void validateBoundaries() {
        Calendar minimumDate = state.getMinimumDate();
        Calendar maximumDate = state.getMaximumDate();
        if (minimumDate != null
                && maximumDate != null
                && minimumDate.after(maximumDate)) {
            throw new IllegalArgumentException(
                    "minimumDate must not be later than maximumDate.");
        }
    }
}
