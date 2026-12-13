package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    // Helper to create a default Converter instance (no special options needed for these tests)
    private Converter newDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testToAtomicIntegerBasic() {
        AtomicInteger source = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, newDefaultConverter());

        // Must be a different object
        assertNotSame("Result should be a new instance", source, result);
        // Numeric value must be identical
        assertEquals("Converted value must match source value", source.intValue(), result.intValue());
    }

    @Test
    public void testToLocalTimeBasic() {
        // Choose a value that is safely convertible to a LocalTime via LongConversions
        // (the exact mapping is library‑specific; we just compare with the direct call)
        AtomicInteger source = new AtomicInteger(12345);
        Converter converter = newDefaultConverter();

        LocalTime expected = LongConversions.toLocalTime((long) source.get(), converter);
        LocalTime actual   = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals("LocalTime conversion should match direct LongConversions call", expected, actual);
    }

    /* -------------------------------------------------
     *  Edge‑case / exception tests for toAtomicInteger
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullFrom() {
        AtomicIntegerConversions.toAtomicInteger(null, newDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicInteger_WrongType() {
        // Pass an Integer instead of AtomicInteger – cast should fail
        AtomicIntegerConversions.toAtomicInteger(Integer.valueOf(10), newDefaultConverter());
    }

    @Test
    public void testToAtomicInteger_ExtremeValues() {
        AtomicInteger min = new AtomicInteger(Integer.MIN_VALUE);
        AtomicInteger max = new AtomicInteger(Integer.MAX_VALUE);
        Converter converter = newDefaultConverter();

        AtomicInteger resultMin = AtomicIntegerConversions.toAtomicInteger(min, converter);
        AtomicInteger resultMax = AtomicIntegerConversions.toAtomicInteger(max, converter);

        assertEquals(Integer.MIN_VALUE, resultMin.intValue());
        assertEquals(Integer.MAX_VALUE, resultMax.intValue());
    }

    /* -------------------------------------------------
     *  Edge‑case / exception tests for toLocalTime
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullFrom() {
        AtomicIntegerConversions.toLocalTime(null, newDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTime_WrongType() {
        AtomicIntegerConversions.toLocalTime("not an atomic integer", newDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullConverter() {
        AtomicInteger source = new AtomicInteger(100);
        // Pass a null converter – LongConversions.toLocalTime is expected to throw NPE
        AtomicIntegerConversions.toLocalTime(source, null);
    }

    @Test
    public void testToLocalTime_NegativeValue() {
        AtomicInteger source = new AtomicInteger(-1);
        Converter converter = newDefaultConverter();

        LocalTime expected = LongConversions.toLocalTime((long) source.get(), converter);
        LocalTime actual   = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals("Negative atomic value should be forwarded unchanged", expected, actual);
    }

    @Test
    public void testToLocalTime_ZeroValue() {
        AtomicInteger source = new AtomicInteger(0);
        Converter converter = newDefaultConverter();

        LocalTime expected = LongConversions.toLocalTime((long) source.get(), converter);
        LocalTime actual   = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals("Zero value conversion must match LongConversions", expected, actual);
    }
}
