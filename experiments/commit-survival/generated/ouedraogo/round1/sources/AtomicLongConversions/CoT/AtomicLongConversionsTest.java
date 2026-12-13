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

    /*** Helper to create a default Converter instance ***/
    private Converter createDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     *  List of methods under test (package‑private static)
     * ----------------------------------------------------------------------
     *
     * 1. static AtomicLong toAtomicLong(Object from, Converter converter)
     * 2. static LocalTime toLocalTime(Object from, Converter converter)
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToAtomicLongCreatesNewInstanceWithSameValue() {
        AtomicLong source = new AtomicLong(12345L);
        Converter converter = createDefaultConverter();

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // Verify that a new instance is returned (different reference)
        assertNotSame("Result should be a new AtomicLong instance", source, result);
        // Verify that the numeric value is identical
        assertEquals("Result should contain the same long value as the source", source.get(), result.get());
    }

    @Test
    public void testToLocalTimeDelegatesToLongConversions() {
        AtomicLong source = new AtomicLong(9_000_000_000L); // 9 seconds in nanoseconds
        Converter converter = createDefaultConverter();

        // Expected value computed directly via LongConversions (the same code the method uses)
        LocalTime expected = LongConversions.toLocalTime(source.get(), converter);

        LocalTime actual = AtomicLongConversions.toLocalTime(source, converter);

        assertEquals("LocalTime result should match LongConversions conversion", expected, actual);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullSourceThrowsNPE() {
        Converter converter = createDefaultConverter();
        // 'from' is null – the method will attempt to call get() on a null reference
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLong_WrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        // Passing an object that is not an AtomicLong should trigger a ClassCastException
        AtomicLongConversions.toAtomicLong("not an AtomicLong", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullSourceThrowsNPE() {
        Converter converter = createDefaultConverter();
        AtomicLongConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTime_WrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        AtomicLongConversions.toLocalTime(42, converter);
    }

    @Test
    public void testToAtomicLong_WithExtremeLongValues() {
        Converter converter = createDefaultConverter();

        AtomicLong max = new AtomicLong(Long.MAX_VALUE);
        AtomicLong min = new AtomicLong(Long.MIN_VALUE);

        AtomicLong resultMax = AtomicLongConversions.toAtomicLong(max, converter);
        AtomicLong resultMin = AtomicLongConversions.toAtomicLong(min, converter);

        assertEquals(Long.MAX_VALUE, resultMax.get());
        assertEquals(Long.MIN_VALUE, resultMin.get());
    }

    @Test
    public void testToLocalTime_WithZeroAndNegativeValues() {
        Converter converter = createDefaultConverter();

        // Zero nanoseconds should map to 00:00
        AtomicLong zero = new AtomicLong(0L);
        LocalTime zeroTime = AtomicLongConversions.toLocalTime(zero, converter);
        assertEquals(LocalTime.MIDNIGHT, zeroTime);

        // Negative value – behaviour depends on LongConversions; we simply ensure it does not throw
        AtomicLong negative = new AtomicLong(-1L);
        LocalTime negativeTime = AtomicLongConversions.toLocalTime(negative, converter);
        // The exact value is implementation specific; just verify a non‑null result
        assertNotNull("Conversion of negative long should return a LocalTime (may be before midnight)", negativeTime);
    }
}
