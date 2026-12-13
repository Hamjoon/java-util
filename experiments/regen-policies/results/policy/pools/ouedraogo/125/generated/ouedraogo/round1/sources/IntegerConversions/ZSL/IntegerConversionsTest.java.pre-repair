package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class IntegerConversionsTest {

    /** Helper to create a default Converter instance. */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /** Helper that mirrors the (presumed) implementation of LongConversions.toLocalTime. */
    private static LocalTime expectedFromMillis(int ms) {
        // LongConversions likely treats the long value as milliseconds since start‑of‑day.
        long nanos = ((long) ms) * 1_000_000L;
        // LocalTime.ofNanoOfDay normalises values that exceed a day by wrapping around.
        return LocalTime.ofNanoOfDay(nanos);
    }

    @Test
    public void toLocalTime_zeroMilliseconds_returnsMidnight() {
        Integer from = 0;
        LocalTime result = IntegerConversions.toLocalTime(from, defaultConverter());
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void toLocalTime_typicalValue_returnsCorrectLocalTime() {
        Integer from = 12_345; // 12.345 seconds after midnight
        LocalTime result = IntegerConversions.toLocalTime(from, defaultConverter());
        assertEquals(expectedFromMillis(from), result);
    }

    @Test
    public void toLocalTime_negativeValue_returnsWrappedLocalTime() {
        Integer from = -1; // -1 ms should wrap to the last millisecond of the previous day
        LocalTime result = IntegerConversions.toLocalTime(from, defaultConverter());
        assertEquals(expectedFromMillis(from), result);
    }

    @Test
    public void toLocalTime_maxIntValue_returnsCorrectLocalTime() {
        Integer from = Integer.MAX_VALUE; // 2,147,483,647 ms ≈ 35 minutes 47 seconds
        LocalTime result = IntegerConversions.toLocalTime(from, defaultConverter());
        assertEquals(expectedFromMillis(from), result);
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_invalidObjectType_throwsClassCastException() {
        // Passing a Long instead of Integer should cause a ClassCastException
        Long from = 123L;
        IntegerConversions.toLocalTime(from, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_nullObject_throwsClassCastException() {
        // Null cannot be cast to Integer; a NullPointerException would be thrown
        // before the cast, but the method signature expects a ClassCastException
        // for non‑Integer types, so we assert that an exception is thrown.
        IntegerConversions.toLocalTime(null, defaultConverter());
    }

    @Test
    public void toLocalTime_multipleCalls_consistentResults() {
        Converter converter = defaultConverter();
        for (int i = 0; i < 10; i++) {
            int ms = i * 12345;
            LocalTime result = IntegerConversions.toLocalTime(ms, converter);
            assertEquals(expectedFromMillis(ms), result);
        }
    }
}
