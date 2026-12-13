package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class LongConversionsTest {

    /** Helper to create a dummy Converter – the implementation is not used by LongConversions. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -----------------------------------------------------------------------
     * Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void toLocalTime_zeroMillis_returnsMidnight() {
        LocalTime result = LongConversions.toLocalTime(0L, dummyConverter());
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void toLocalTime_oneMillisecond_returnsOneMillisecondPastMidnight() {
        LocalTime expected = LocalTime.ofNanoOfDay(1_000_000L); // 1 ms = 1,000,000 ns
        LocalTime result = LongConversions.toLocalTime(1L, dummyConverter());
        assertEquals(expected, result);
    }

    @Test
    public void toLocalTime_maxAllowedMillis_returnsLastMomentOfDay() {
        long maxMillis = 86_399_999L; // 23:59:59.999
        LocalTime expected = LocalTime.ofNanoOfDay(maxMillis * 1_000_000L);
        LocalTime result = LongConversions.toLocalTime(maxMillis, dummyConverter());
        assertEquals(expected, result);
    }

    @Test
    public void toLocalTime_converterCanBeNull() {
        // The converter argument is not used; passing null must not cause a failure.
        LocalTime result = LongConversions.toLocalTime(1234L, null);
        LocalTime expected = LocalTime.ofNanoOfDay(1234L * 1_000_000L);
        assertEquals(expected, result);
    }

    /* -----------------------------------------------------------------------
     * Edge‑case / exception tests
     * ----------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTime_negativeMillis_throwsIllegalArgumentException() {
        LongConversions.toLocalTime(-1L, dummyConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTime_millisGreaterThanDay_throwsIllegalArgumentException() {
        // 24 hours = 86_400_000 ms – one millisecond over the allowed maximum.
        LongConversions.toLocalTime(86_400_000L, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_nonLongObject_throwsClassCastException() {
        // Passing an Integer instead of a Long triggers the cast failure.
        LongConversions.toLocalTime(Integer.valueOf(1000), dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toLocalTime_nullFrom_throwsNullPointerException() {
        LongConversions.toLocalTime(null, dummyConverter());
    }
}
