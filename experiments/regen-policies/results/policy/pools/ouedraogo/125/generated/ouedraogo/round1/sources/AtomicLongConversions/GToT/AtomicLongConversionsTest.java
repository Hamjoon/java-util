package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    /** Helper to obtain a minimal, functional Converter instance. */
    private Converter getDefaultConverter() {
        // Converter has a public constructor that takes a ConverterOptions instance.
        // An empty options object is sufficient for the tests – the conversion logic
        // inside LongConversions does not depend on any specific option.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * Tests for toAtomicLong(Object, Converter)
     * ---------------------------------------------------------------------- */

    @Test
    public void testToAtomicLongCreatesNewInstance() {
        AtomicLong original = new AtomicLong(123L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(original, getDefaultConverter());

        // Must be a different object (new instance)
        assertNotSame("Result should be a new AtomicLong instance", original, result);
        // The value must be identical
        assertEquals("Value must be copied correctly", original.get(), result.get());
    }

    @Test
    public void testToAtomicLongCopiesExtremeValues() {
        // Long.MAX_VALUE
        AtomicLong max = new AtomicLong(Long.MAX_VALUE);
        AtomicLong maxResult = AtomicLongConversions.toAtomicLong(max, getDefaultConverter());
        assertEquals(Long.MAX_VALUE, maxResult.get());

        // Long.MIN_VALUE
        AtomicLong min = new AtomicLong(Long.MIN_VALUE);
        AtomicLong minResult = AtomicLongConversions.toAtomicLong(min, getDefaultConverter());
        assertEquals(Long.MIN_VALUE, minResult.get());

        // Zero
        AtomicLong zero = new AtomicLong(0L);
        AtomicLong zeroResult = AtomicLongConversions.toAtomicLong(zero, getDefaultConverter());
        assertEquals(0L, zeroResult.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidInputThrowsClassCastException() {
        // Passing a non‑AtomicLong object should cause a ClassCastException
        String notAnAtomicLong = "I am not an AtomicLong";
        AtomicLongConversions.toAtomicLong(notAnAtomicLong, getDefaultConverter());
    }

    /* ----------------------------------------------------------------------
     * Tests for toLocalTime(Object, Converter)
     * ---------------------------------------------------------------------- */

    @Test
    public void testToLocalTimeZeroReturnsMidnight() {
        AtomicLong zero = new AtomicLong(0L); // 0 seconds since start of day
        LocalTime time = AtomicLongConversions.toLocalTime(zero, getDefaultConverter());
        assertEquals("0 seconds should map to MIDNIGHT", LocalTime.MIDNIGHT, time);
    }

    @Test
    public void testToLocalTimePositiveValue() {
        // 3600 seconds = 01:00:00
        AtomicLong oneHour = new AtomicLong(3600L);
        LocalTime time = AtomicLongConversions.toLocalTime(oneHour, getDefaultConverter());
        assertEquals("3600 seconds should map to 01:00", LocalTime.of(1, 0), time);
    }

    @Test
    public void testToLocalTimeNegativeValueThrowsException() {
        // Negative seconds are not representable as a LocalTime and should cause an exception
        AtomicLong negative = new AtomicLong(-1L);
        try {
            AtomicLongConversions.toLocalTime(negative, getDefaultConverter());
            fail("Expected a DateTimeException (or subclass) for negative epoch value");
        } catch (DateTimeException | IllegalArgumentException e) {
            // Expected path – the exact exception type depends on LongConversions implementation
        }
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeInvalidInputThrowsClassCastException() {
        // Passing a non‑AtomicLong should result in a ClassCastException before LongConversions is called
        Integer notAtomicLong = 42;
        AtomicLongConversions.toLocalTime(notAtomicLong, getDefaultConverter());
    }
}
