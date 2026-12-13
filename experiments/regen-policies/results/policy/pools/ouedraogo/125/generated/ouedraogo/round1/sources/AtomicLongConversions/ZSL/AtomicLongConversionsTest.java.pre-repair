package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    private final Converter converter = new Converter(new ConverterOptions());

    /**
     * Verify that {@code toAtomicLong} creates a new AtomicLong instance
     * that contains the same numeric value as the source but is a distinct object.
     */
    @Test
    public void testToAtomicLongCopiesValue() {
        long originalValue = 9_876_543_210L;
        AtomicLong source = new AtomicLong(originalValue);

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // Same numeric value
        assertEquals(originalValue, result.get());

        // Different instance (copy, not the original)
        assertNotSame("Returned AtomicLong should be a new instance", source, result);

        // Mutating the source after conversion must NOT affect the result
        source.set(0L);
        assertEquals("Result should remain unchanged after source mutation", originalValue, result.get());
    }

    /**
     * Passing {@code null} as the source must result in a NullPointerException
     * because the method casts the argument directly to {@code AtomicLong}.
     */
    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullInputThrowsNPE() {
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    /**
     * Passing an object that is not an {@code AtomicLong} must cause a ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWrongTypeThrowsClassCastException() {
        Long notAtomic = 123L;
        AtomicLongConversions.toAtomicLong(notAtomic, converter);
    }

    /**
     * Verify that {@code toLocalTime} forwards the underlying long value to
     * {@link LongConversions#toLocalTime(long, Converter)} and returns the same result.
     */
    @Test
    public void testToLocalTimeForTypicalValues() {
        long[] sampleValues = {
                0L,                     // start of day
                1L,                     // one second after midnight
                60L,                    // one minute after midnight
                3_600L,                 // one hour after midnight
                43_200L,                // noon (12 * 3600)
                86_399L                 // one second before the next day
        };

        for (long value : sampleValues) {
            AtomicLong source = new AtomicLong(value);
            LocalTime expected = LongConversions.toLocalTime(value, converter);
            LocalTime actual = AtomicLongConversions.toLocalTime(source, converter);
            assertEquals("Conversion mismatch for atomic value " + value, expected, actual);
        }
    }

    /**
     * Verify that {@code toLocalTime} propagates a NullPointerException when the source is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullInputThrowsNPE() {
        AtomicLongConversions.toLocalTime(null, converter);
    }

    /**
     * Verify that {@code toLocalTime} throws a ClassCastException when the source is not an {@code AtomicLong}.
     */
    @Test(expected = ClassCastException.class)
    public void testToLocalTimeWrongTypeThrowsClassCastException() {
        String notAtomic = "not an atomic long";
        AtomicLongConversions.toLocalTime(notAtomic, converter);
    }

    /**
     * Ensure that the converter argument is simply passed through.
     * The test uses a real {@code Converter} instance; if the method tried to
     * invoke any method on the converter that would affect conversion, the result
     * would differ from a direct call to {@code LongConversions}.
     */
    @Test
    public void testToLocalTimeUsesProvidedConverter() {
        long value = 12_345L;
        AtomicLong source = new AtomicLong(value);

        // Direct conversion using the same converter
        LocalTime expected = LongConversions.toLocalTime(value, converter);
        LocalTime actual = AtomicLongConversions.toLocalTime(source, converter);

        assertEquals("Converter should be forwarded unchanged", expected, actual);
    }
}
