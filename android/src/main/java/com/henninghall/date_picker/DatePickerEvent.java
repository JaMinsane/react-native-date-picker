package com.henninghall.date_picker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.react.bridge.WritableMap;
import com.facebook.react.uimanager.events.Event;

final class DatePickerEvent extends Event<DatePickerEvent> {
    private final String eventName;
    private final WritableMap eventData;

    DatePickerEvent(
            int surfaceId,
            int viewTag,
            String eventName,
            WritableMap eventData) {
        super(surfaceId, viewTag);
        this.eventName = eventName;
        this.eventData = eventData;
    }

    @NonNull
    @Override
    public String getEventName() {
        return eventName;
    }

    @Override
    public boolean canCoalesce() {
        return false;
    }

    @Nullable
    @Override
    protected WritableMap getEventData() {
        return eventData;
    }
}
