package com.henninghall.date_picker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.henninghall.date_picker.models.WheelType;

import org.junit.Test;

public final class UtilsTest {

    // ── getShortestScrollOption ──────────────────────────────────────────

    @Test
    public void choosesShortestWrappedDirection() {
        // From 0 to 11 on a 0..11 wheel: wrapping backward (-1) is shorter
        // than going forward (+11).
        assertEquals(-1, Utils.getShortestScrollOption(0, 11, 11, true));
        // From 11 to 0: wrapping forward (+1) is shorter than going backward (-11).
        assertEquals(1, Utils.getShortestScrollOption(11, 0, 11, true));
    }

    @Test
    public void prefersDirectPathWhenEqualDistance() {
        // From 0 to 6 on a 0..11 wheel: direct (+6) equals wrapped (-6).
        // Should prefer direct (abs(direct) <= abs(wrapped)).
        assertEquals(6, Utils.getShortestScrollOption(0, 6, 11, true));
    }

    @Test
    public void directScrollWhenNotWrapping() {
        assertEquals(5, Utils.getShortestScrollOption(2, 7, 11, false));
        assertEquals(-3, Utils.getShortestScrollOption(5, 2, 11, false));
    }

    @Test
    public void clampsStaleSelectionIndices() {
        // from=99 exceeds maxValue=11, clamped to 11; to=4 stays 4.
        // Non-wrapping: 4 - 11 = -7.
        assertEquals(-7, Utils.getShortestScrollOption(99, 4, 11, false));
        // from=11 stays 11; to=-5 clamped to 0. Non-wrapping: 0 - 11 = -11.
        assertEquals(-11, Utils.getShortestScrollOption(11, -5, 11, false));
    }

    @Test
    public void returnsNoMovementForEmptyRange() {
        // maxValue < 0 means no valid range — always return 0.
        assertEquals(0, Utils.getShortestScrollOption(2, 3, -1, true));
        assertEquals(0, Utils.getShortestScrollOption(0, 0, -1, false));
    }

    @Test
    public void returnsNoMovementWhenFromEqualsTo() {
        assertEquals(0, Utils.getShortestScrollOption(5, 5, 11, true));
        assertEquals(0, Utils.getShortestScrollOption(5, 5, 11, false));
    }

    @Test
    public void singleElementRange() {
        // maxValue=0 means only one value (index 0).
        assertEquals(0, Utils.getShortestScrollOption(0, 0, 0, true));
        assertEquals(0, Utils.getShortestScrollOption(0, 0, 0, false));
    }


    // ── patternCharToWheelType ──────────────────────────────────────────

    @Test
    public void mapsYearPattern() {
        assertEquals(WheelType.YEAR, Utils.patternCharToWheelType('y'));
    }

    @Test
    public void mapsMonthPatterns() {
        assertEquals(WheelType.MONTH, Utils.patternCharToWheelType('M'));
        assertEquals(WheelType.MONTH, Utils.patternCharToWheelType('L'));
    }

    @Test
    public void mapsDatePattern() {
        assertEquals(WheelType.DATE, Utils.patternCharToWheelType('d'));
    }

    @Test
    public void mapsHourPatterns() {
        assertEquals(WheelType.HOUR, Utils.patternCharToWheelType('h'));
        assertEquals(WheelType.HOUR, Utils.patternCharToWheelType('H'));
        assertEquals(WheelType.HOUR, Utils.patternCharToWheelType('k'));
        assertEquals(WheelType.HOUR, Utils.patternCharToWheelType('K'));
    }

    @Test
    public void mapsMinutePattern() {
        assertEquals(WheelType.MINUTE, Utils.patternCharToWheelType('m'));
    }

    @Test
    public void mapsAmPmPattern() {
        assertEquals(WheelType.AM_PM, Utils.patternCharToWheelType('a'));
    }

    @Test
    public void returnsNullForUnknownPattern() {
        assertNull(Utils.patternCharToWheelType('x'));
        assertNull(Utils.patternCharToWheelType(' '));
        assertNull(Utils.patternCharToWheelType('E'));
    }
}
