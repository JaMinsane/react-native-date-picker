package com.henninghall.date_picker;

import android.content.Context;
import android.icu.text.DisplayContext;
import android.icu.text.RelativeDateTimeFormatter;
import android.icu.util.ULocale;
import android.text.format.DateFormat;

import androidx.annotation.Nullable;

import com.henninghall.date_picker.models.WheelType;

import java.util.Locale;

public final class Utils {
    private Utils() {}

    public static String getTodayLabel(
        Locale locale,
        boolean capitalize
    ) {
        DisplayContext capitalizationContext =
                capitalize
                        ? DisplayContext.CAPITALIZATION_FOR_UI_LIST_OR_MENU
                        : DisplayContext.CAPITALIZATION_NONE;

        RelativeDateTimeFormatter formatter =
                RelativeDateTimeFormatter.getInstance(
                        ULocale.forLocale(locale),
                        null,
                        RelativeDateTimeFormatter.Style.LONG,
                        capitalizationContext);

        return formatter.format(
                RelativeDateTimeFormatter.Direction.THIS,
                RelativeDateTimeFormatter.AbsoluteUnit.DAY);
    }

    public static boolean deviceUsesAmPm(Context context) {
        return !DateFormat.is24HourFormat(context);
    }

    @Nullable
    public static WheelType patternCharToWheelType(char patternChar) {
        switch (patternChar) {
            case 'y':
                return WheelType.YEAR;
            case 'M':
            case 'L':
                return WheelType.MONTH;
            case 'd':
                return WheelType.DATE;
            case 'h':
            case 'H':
            case 'k':
            case 'K':
                return WheelType.HOUR;
            case 'm':
                return WheelType.MINUTE;
            case 'a':
                return WheelType.AM_PM;
            default:
                return null;
        }
    }

    public static int getShortestScrollOption(
            int from,
            int to,
            int maxValue,
            boolean isWrapping) {
        if (maxValue < 0) {
            return 0;
        }

        int clampedFrom = Math.max(0, Math.min(from, maxValue));
        int clampedTo = Math.max(0, Math.min(to, maxValue));
        int direct = clampedTo - clampedFrom;
        if (!isWrapping) {
            return direct;
        }

        int size = maxValue + 1;
        int wrapped = direct > 0 ? direct - size : direct + size;
        return Math.abs(direct) <= Math.abs(wrapped) ? direct : wrapped;
    }
}
