package com.cedarsoftware.util.convert;

import java.time.LocalTime;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LongConversionsTest {

    // Helper to obtain a dummy Converter – the method under test does not use it.
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* -------------------------------------------------------------
     *  Basic successful conversions
     * ------------------------------------------------------------- */

    @Test
    public void toLocalTime_zeroMillis_returnsMidnight() {
        Object input = Long.valueOf(0L);
        LocalTime result = LongConversions.toLocalTime(input, DUMMY_CONVERTER);
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void toLocalTime_regularValue_returnsCorrectTime() {
        // 1,200,000 ms = 20 minutes
        Object input = Long.valueOf(1_200_000L);
        LocalTime result = LongConversions.toLocalTime(input, DUMMY_CONVERTER);
        assertEquals(LocalTime.of(0, 20, 0, 0), result);
    }

    @Test
    public void toLocalTime_maxValidMillis_returnsLastMillisecondOfDay() {
        // 86,399,999 ms = 23:59:59.999
        Object input = Long.valueOf(86_399_999L);
        LocalTime result = LongConversions.toLocalTime(input, DUMMY_CONVERTER);
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Edge‑case / error handling
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTime_negativeMillis_throwsIllegalArgumentException() {
        Object input = Long.valueOf(-1L);
        try {
            LongConversions.toLocalTime(input, DUMMY_CONVERTER);
        } catch (IllegalArgumentException e) {
            // Verify that the offending value appears in the message
            assertThat(e.getMessage(), containsString("-1"));
            throw e;
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTime_millisBeyondDay_throwsIllegalArgumentException() {
        // 86,400,000 ms = exactly 24 hours, which is out of range for LocalTime
        Object input = Long.valueOf(86_400_000L);
        try {
            LongConversions.toLocalTime(input, DUMMY_CONVERTER);
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("86400000"));
            throw e;
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTime_nullInput_throwsIllegalArgumentException() {
        Object input = null;
        try {
            LongConversions.toLocalTime(input, DUMMY_CONVERTER);
        } catch (IllegalArgumentException e) {
            // Null leads to a NullPointerException inside the cast, which is wrapped
            assertThat(e.getMessage(), containsString("null"));
            throw e;
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTime_nonLongObject_throwsIllegalArgumentException() {
        // Passing a non‑Long object will cause a ClassCastException that is wrapped.
        Object input = "12345";
        try {
            LongConversions.toLocalTime(input, DUMMY_CONVERTER);
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("12345"));
            throw e;
        }
    }
}
