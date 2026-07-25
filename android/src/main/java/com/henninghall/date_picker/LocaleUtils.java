package com.henninghall.date_picker;

import android.content.Context;
import android.content.res.Configuration;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

public final class LocaleUtils {
    private LocaleUtils() {}

    public static String getDay(String locale) {
        return getFormat(locale, Formats.Format.MMMEd);
    }

    public static String getYear(String locale) {
        return getFormat(locale, Formats.Format.y);
    }

    public static String getDate(String locale) {
        return getFormat(locale, Formats.Format.d);
    }

    private static String getFormat(String languageTag, Formats.Format format) {
        String legacyLanguageTag = languageTag.replace('-', '_');
        try {
            return Formats.get(legacyLanguageTag, format);
        } catch (Formats.FormatNotFoundException error) {
            int separator = legacyLanguageTag.indexOf('_');
            if (separator > 0) {
                try {
                    return Formats.get(legacyLanguageTag.substring(0, separator), format);
                } catch (Formats.FormatNotFoundException ignored) {
                    // Use the stable fallback below.
                }
            }
            return Formats.defaultFormat.get(format);
        }
    }

    public static String getDatePattern(Locale locale) {
        DateFormat dateFormat = DateFormat.getDateInstance(DateFormat.FULL, locale);
        if (!(dateFormat instanceof SimpleDateFormat)) {
            return Formats.defaultFormat.get(Formats.Format.MMMEd);
        }
        return ((SimpleDateFormat) dateFormat)
                .toLocalizedPattern()
                .replaceAll(",", "")
                .replaceAll("([a-zA-Z]+)", " $1")
                .trim();
    }

    static String getDateTimePattern(Locale locale) {
        DateFormat dateFormat =
                DateFormat.getDateTimeInstance(DateFormat.FULL, DateFormat.FULL, locale);
        if (!(dateFormat instanceof SimpleDateFormat)) {
            return "MMM d y HH mm";
        }
        return ((SimpleDateFormat) dateFormat).toLocalizedPattern().replace(",", "");
    }

    public static boolean localeUsesAmPm(Locale locale) {
        DateFormat dateFormat = DateFormat.getTimeInstance(DateFormat.FULL, locale);
        return dateFormat instanceof SimpleDateFormat
                && ((SimpleDateFormat) dateFormat).toPattern().contains("a");
    }

    public static String getLocaleStringResource(
            Locale requestedLocale,
            int resourceId,
            Context context) {
        Configuration configuration =
                new Configuration(context.getResources().getConfiguration());
        configuration.setLocale(requestedLocale);
        return context.createConfigurationContext(configuration)
                .getText(resourceId)
                .toString();
    }
}
