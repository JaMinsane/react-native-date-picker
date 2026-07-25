package com.henninghall.date_picker.pickers;

import android.content.Context;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.henninghall.date_picker.Utils;
import com.henninghall.date_picker.generated.NumberPicker;

import static android.widget.NumberPicker.OnScrollListener.SCROLL_STATE_IDLE;

public final class AndroidNative extends NumberPicker implements Picker {
    private static final int MAX_ANIMATED_STEPS = 12;
    private static final long STEP_DELAY_MILLISECONDS = 32L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable settleRunnable = this::settle;

    @Nullable private Picker.OnValueChangeListener onValueChangedListener;
    @Nullable private OnValueChangeListenerInScrolling listenerInScrolling;
    private int internalSpinState = SCROLL_STATE_IDLE;
    private int animationGeneration;
    private boolean isAnimating;
    private boolean spinning;
    private boolean respondToAnimation;

    public AndroidNative(Context context) {
        super(context);
    }

    public AndroidNative(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public AndroidNative(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public void setTextAlign(Paint.Align align) {
        // The AOSP wheel always centers its editable child. Alignment is handled by wheel width.
    }

    @Override
    public void smoothScrollToValue(int value) {
        smoothScrollToValue(value, true);
    }

    @Override
    public void smoothScrollToValue(int value, boolean needRespond) {
        int target = clamp(value, 0, getMaxValue());
        int current = getValue();
        if (target == current) {
            return;
        }

        int delta =
                Utils.getShortestScrollOption(
                        current,
                        target,
                        getMaxValue(),
                        getWrapSelectorWheel());
        int moves = Math.abs(delta);
        if (moves == 0) {
            return;
        }

        cancelPendingCallbacks();
        respondToAnimation = needRespond;

        if (moves > MAX_ANIMATED_STEPS) {
            setValue(target);
            if (needRespond) {
                postSettle();
            }
            return;
        }

        isAnimating = true;
        notifySpinnerStateChanged();
        int generation = animationGeneration;
        boolean increment = delta > 0;
        for (int index = 0; index < moves; index++) {
            boolean last = index == moves - 1;
            handler.postDelayed(
                    () -> {
                        if (generation != animationGeneration) {
                            return;
                        }
                        stepByOne(increment);
                        if (last) {
                            isAnimating = false;
                            if (respondToAnimation) {
                                postSettle();
                            } else {
                                notifySpinnerStateChanged();
                            }
                        }
                    },
                    index * STEP_DELAY_MILLISECONDS);
        }
    }

    @Override
    public void setTextColor(int color) {
        super.setTextColor(color);
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public void setDividerColor(int color) {
        super.setDividerTint(color);
    }

    @Override
    public boolean isSpinning() {
        return spinning || isAnimating;
    }

    @Override
    public void setFormatter(@Nullable Picker.Formatter formatter) {
        super.setFormatter(formatter == null ? null : formatter::format);
    }

    @Override
    public void setWidthSamples(@Nullable String[] samples) {
        super.setWidthSamples(samples);
    }

    @Override
    public void setOnValueChangeListenerInScrolling(
            OnValueChangeListenerInScrolling listener) {
        listenerInScrolling = listener;
    }

    @Override
    public void setOnValueChangedListener(Picker.OnValueChangeListener listener) {
        onValueChangedListener = listener;
        Picker self = this;

        super.setOnValueChangedListener(
                (numberPicker, oldValue, newValue) -> {
                    if (listenerInScrolling != null) {
                        listenerInScrolling.onValueChangeInScrolling(
                                self,
                                oldValue,
                                newValue);
                    }
                    if (internalSpinState == SCROLL_STATE_IDLE && !isAnimating) {
                        postSettle();
                    }
                });

        super.setOnScrollListener(
                (numberPicker, nextState) -> {
                    internalSpinState = nextState;
                    if (nextState == SCROLL_STATE_IDLE) {
                        postSettle();
                    } else {
                        handler.removeCallbacks(settleRunnable);
                        spinning = true;
                        notifySpinnerStateChanged();
                    }
                });
    }

    @Override
    public void dispose() {
        cancelPendingCallbacks();
        onValueChangedListener = null;
        listenerInScrolling = null;
        super.setOnValueChangedListener(null);
        super.setOnScrollListener(null);
    }

    @Override
    protected void onDetachedFromWindow() {
        dispose();
        super.onDetachedFromWindow();
    }

    private void postSettle() {
        handler.removeCallbacks(settleRunnable);
        removeCallbacks(settleRunnable);
        postOnAnimation(settleRunnable);
    }

    private void settle() {
        spinning = false;
        Picker.OnValueChangeListener listener = onValueChangedListener;
        if (listener != null) {
            listener.onValueChange();
            listener.onSpinnerStateChange();
        }
    }

    private void notifySpinnerStateChanged() {
        Picker.OnValueChangeListener listener = onValueChangedListener;
        if (listener != null) {
            listener.onSpinnerStateChange();
        }
    }

    private void cancelPendingCallbacks() {
        animationGeneration++;
        handler.removeCallbacksAndMessages(null);
        removeCallbacks(settleRunnable);
        isAnimating = false;
        spinning = false;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(value, maximum));
    }
}
