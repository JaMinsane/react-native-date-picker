package com.henninghall.date_picker;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public final class DateMathTest {
    @Test
    public void matchesJavaEpochDayAcrossSupportedRange() {
        ZoneId zone = ZoneId.of("America/New_York");
        LocalDate[] dates = {
            LocalDate.of(1900, 1, 1),
            LocalDate.of(1969, 12, 31),
            LocalDate.of(1970, 1, 1),
            LocalDate.of(2000, 2, 29),
            LocalDate.of(2026, 3, 8),
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2100, 12, 31)
        };

        for (LocalDate date : dates) {
            Calendar calendar =
                    GregorianCalendar.from(date.atStartOfDay(zone));
            assertEquals(date.toEpochDay(), DateMath.toEpochDay(calendar));
        }
    }

    @Test
    public void wideRangeUsesConstantTimeDayArithmetic() {
        Calendar minimum = calendar(1900, Calendar.JANUARY, 1);
        Calendar maximum = calendar(2100, Calendar.DECEMBER, 31);

        long dayCount =
                DateMath.toEpochDay(maximum) - DateMath.toEpochDay(minimum) + 1L;

        assertEquals(73414L, dayCount);
    }

    private static Calendar calendar(int year, int month, int day) {
        Calendar calendar =
                new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.clear();
        calendar.set(year, month, day);
        return calendar;
    }
}
