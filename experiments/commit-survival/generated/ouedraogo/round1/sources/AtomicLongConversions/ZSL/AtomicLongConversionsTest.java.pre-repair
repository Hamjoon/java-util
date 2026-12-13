package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    /**
     * Helper method to create a default {@link Converter} instance.
     * The real {@code Converter} implementation does not require any special
     * configuration for the simple conversions exercised in this test suite.
     */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toAtomicLong_returnsNewInstanceWithSameValue() {
        AtomicLong original = new AtomicLong(42L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(original, defaultConverter());

        // Verify that a *new* AtomicLong instance is returned (different reference)
        assertNotSame("Result should be a different instance from the source", original, result);

        // Verify that the numeric value is preserved
        assertEquals("Result should contain the same long value as the source", original.get(), result.get());
    }

    @Test
    public void toAtomicLong_preservesZeroAndNegativeValues() {
        // Zero
        AtomicLong zero = new AtomicLong(0L);
        AtomicLong zeroResult = AtomicLongConversions.toAtomicLong(zero, defaultConverter());
        assertEquals(0L, zeroResult.get());

        // Negative value (AtomicLong supports signed long)
        AtomicLong negative = new AtomicLong(-12345L);
        AtomicLong negativeResult = AtomicLongConversions.toAtomicLong(negative, defaultConverter());
        assertEquals(-12345L, negativeResult.get());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLong_throwsClassCastExceptionWhenSourceIsNotAtomicLong() {
        // Pass an object that is not an AtomicLong – the method casts without checking.
        String notAnAtomicLong = "I am not an AtomicLong";
        AtomicLongConversions.toAtomicLong(notAnAtomicLong, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicLong_throwsNullPointerExceptionWhenSourceIsNull() {
        // A null reference is cast to AtomicLong (produces null) and then dereferenced.
        AtomicLongConversions.toAtomicLong(null, defaultConverter());
    }

    @Test
    public void toLocalTime_convertsAtomicLongValueToLocalTime() {
        // According to the typical implementation of LongConversions.toLocalTime,
        // the long value represents seconds-of-day. We'll use a value that maps to
        // a well‑known time: 10:15:30 (10 hours, 15 minutes, 30 seconds)
        long secondsOfDay = 10 * 3600 + 15 * 60 + 30; // 36930 seconds
        AtomicLong atomicLong = new AtomicLong(secondsOfDay);

        LocalTime expected = LocalTime.ofSecondOfDay(secondsOfDay);
        LocalTime actual = AtomicLongConversions.toLocalTime(atomicLong, defaultConverter());

        assertEquals("LocalTime should be derived from the AtomicLong's long value", expected, actual);
    }

    @Test
    public void toLocalTime_handlesMidnightAndEndOfDay() {
        // Midnight (0 seconds)
        AtomicLong midnight = new AtomicLong(0L);
        assertEquals(LocalTime.MIDNIGHT, AtomicLongConversions.toLocalTime(midnight, defaultConverter()));

        // End of day (23:59:59 -> 86399 seconds)
        AtomicLong endOfDay = new AtomicLong(23 * 3600 + 59 * 60 + 59);
        LocalTime expected = LocalTime.of(23, 59, 59);
        assertEquals(expected, AtomicLongConversions.toLocalTime(endOfDay, defaultConverter()));
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_throwsClassCastExceptionWhenSourceIsNotAtomicLong() {
        // Pass an incompatible type; the method will cast and fail.
        Integer notAtomic = 123;
        AtomicLongConversions.toLocalTime(notAtomic, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toLocalTime_throwsNullPointerExceptionWhenSourceIsNull() {
        // Null source leads to a NPE when the method attempts to dereference.
        AtomicLongConversions.toLocalTime(null, defaultConverter());
    }
}
