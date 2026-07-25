package com.henninghall.date_picker;

import java.util.Calendar;

public final class DateMath {
    private static final long DAYS_FROM_CIVIL_EPOCH_TO_UNIX_EPOCH = 719468L;

    private DateMath() {}

    public static long toEpochDay(Calendar calendar) {
        long year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        year -= month <= 2 ? 1 : 0;
        long era = Math.floorDiv(year, 400L);
        long yearOfEra = year - era * 400L;
        int shiftedMonth = month + (month > 2 ? -3 : 9);
        long dayOfYear = (153L * shiftedMonth + 2L) / 5L + day - 1L;
        long dayOfEra =
                yearOfEra * 365L
                        + yearOfEra / 4L
                        - yearOfEra / 100L
                        + dayOfYear;
        return era * 146097L + dayOfEra - DAYS_FROM_CIVIL_EPOCH_TO_UNIX_EPOCH;
    }
}
