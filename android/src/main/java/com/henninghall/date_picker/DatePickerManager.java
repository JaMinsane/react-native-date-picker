package com.henninghall.date_picker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.react.common.MapBuilder;
import com.facebook.react.module.annotations.ReactModule;
import com.facebook.react.uimanager.SimpleViewManager;
import com.facebook.react.uimanager.ThemedReactContext;
import com.facebook.react.uimanager.ViewManagerDelegate;
import com.facebook.react.uimanager.annotations.ReactProp;
import com.facebook.react.viewmanagers.RNDatePickerManagerDelegate;
import com.facebook.react.viewmanagers.RNDatePickerManagerInterface;

import java.util.Map;

@ReactModule(name = DatePickerManager.NAME)
public final class DatePickerManager extends SimpleViewManager<PickerView>
        implements RNDatePickerManagerInterface<PickerView> {
    public static final String NAME = "RNDatePicker";

    private final ViewManagerDelegate<PickerView> delegate =
            new RNDatePickerManagerDelegate<>(this);

    @Nullable
    @Override
    protected ViewManagerDelegate<PickerView> getDelegate() {
        return delegate;
    }

    @NonNull
    @Override
    public String getName() {
        return NAME;
    }

    @NonNull
    @Override
    protected PickerView createViewInstance(@NonNull ThemedReactContext context) {
        return new PickerView(context);
    }

    @Override
    @ReactProp(name = "date")
    public void setDate(PickerView view, double value) {
        view.setDate(value);
    }

    @Override
    @ReactProp(name = "dividerColor", customType = "Color")
    public void setDividerColor(PickerView view, @Nullable Integer value) {
        view.setDividerColor(value);
    }

    @Override
    @ReactProp(name = "hasMaximumDate")
    public void setHasMaximumDate(PickerView view, boolean value) {
        view.setHasMaximumDate(value);
    }

    @Override
    @ReactProp(name = "hasMinimumDate")
    public void setHasMinimumDate(PickerView view, boolean value) {
        view.setHasMinimumDate(value);
    }

    @Override
    @ReactProp(name = "is24hourSource")
    public void setIs24hourSource(PickerView view, @Nullable String value) {
        view.setIs24HourSource(value);
    }

    @Override
    @ReactProp(name = "locale")
    public void setLocale(PickerView view, @Nullable String value) {
        view.setLocale(value);
    }

    @Override
    @ReactProp(name = "maximumDate")
    public void setMaximumDate(PickerView view, double value) {
        view.setMaximumDate(value);
    }

    @Override
    @ReactProp(name = "minimumDate")
    public void setMinimumDate(PickerView view, double value) {
        view.setMinimumDate(value);
    }

    @Override
    @ReactProp(name = "minuteInterval")
    public void setMinuteInterval(PickerView view, int value) {
        view.setMinuteInterval(value);
    }

    @Override
    @ReactProp(name = "mode")
    public void setMode(PickerView view, @Nullable String value) {
        view.setMode(value);
    }

    @Override
    @ReactProp(name = "theme")
    public void setTheme(PickerView view, @Nullable String value) {
        view.setTheme(value);
    }

    @Override
    @ReactProp(name = "timeZoneName")
    public void setTimeZoneName(PickerView view, @Nullable String value) {
        view.setTimeZoneName(value);
    }

    @Override
    protected void onAfterUpdateTransaction(@NonNull PickerView view) {
        super.onAfterUpdateTransaction(view);
        view.update();
    }

    @Override
    public void onDropViewInstance(@NonNull PickerView view) {
        view.dispose();
        super.onDropViewInstance(view);
    }

    @Nullable
    @Override
    public Map<String, Object> getExportedCustomDirectEventTypeConstants() {
        return MapBuilder.of(
                "topChange", MapBuilder.of("registrationName", "onChange"),
                "topStateChange", MapBuilder.of("registrationName", "onStateChange"));
    }
}
