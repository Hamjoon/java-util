package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    // ----------------------------------------------------------------------
    // Helper to create a minimal Converter instance (the Converter class is
    // final and only requires a ConverterOptions object)
    // ----------------------------------------------------------------------
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    // toAtomicInteger tests
    // ----------------------------------------------------------------------
    @Test
    public void testToAtomicIntegerCreatesNewInstanceWithSameValue() {
        Converter converter = newConverter();

        AtomicInteger original = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, converter);

        // The returned object must contain the same int value
        assertEquals(original.intValue(), result.intValue());

        // It must be a different instance (i.e., a copy, not the original)
        assertNotSame("Result should be a new AtomicInteger, not the original instance",
                original, result);

        // Changing the original must NOT affect the result
        original.set(99);
        assertEquals(42, result.intValue());
    }

    @Test
    public void testToAtomicIntegerHandlesZeroAndNegativeValues() {
        Converter converter = newConverter();

        AtomicInteger zero = new AtomicInteger(0);
        AtomicInteger neg = new AtomicInteger(-12345);
        AtomicInteger max = new AtomicInteger(Integer.MAX_VALUE);

        assertEquals(0, AtomicIntegerConversions.toAtomicInteger(zero, converter).intValue());
        assertEquals(-12345, AtomicIntegerConversions.toAtomicInteger(neg, converter).intValue());
        assertEquals(Integer.MAX_VALUE, AtomicIntegerConversions.toAtomicInteger(max, converter).intValue());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullFromThrowsNPE() {
        Converter converter = newConverter();
        AtomicIntegerConversions.toAtomicInteger(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerInvalidTypeThrowsClassCastException() {
        Converter converter = newConverter();
        // Pass a plain String – the method casts to AtomicInteger and should fail
        AtomicIntegerConversions.toAtomicInteger("not an atomic integer", converter);
    }

    // ----------------------------------------------------------------------
    // toLocalTime tests
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTimeMatchesLongConversions() {
        Converter converter = newConverter();

        // Choose a value that maps cleanly to a LocalTime (e.g., 10:15:30 = 10*3600 + 15*60 + 30 = 36930 seconds)
        int secondsSinceMidnight = 10 * 3600 + 15 * 60 + 30;
        AtomicInteger atomic = new AtomicInteger(secondsSinceMidnight);

        LocalTime expected = LongConversions.toLocalTime((long) atomic.get(), converter);
        LocalTime actual   = AtomicIntegerConversions.toLocalTime(atomic, converter);

        assertEquals("LocalTime conversion should delegate to LongConversions", expected, actual);
    }

    @Test
    public void testToLocalTimeVariousBoundaryValues() {
        Converter converter = newConverter();

        // Midnight (0 seconds)
        assertEquals(LocalTime.MIDNIGHT,
                AtomicIntegerConversions.toLocalTime(new AtomicInteger(0), converter));

        // One second before midnight next day (23:59:59)
        int almostMidnight = 23 * 3600 + 59 * 60 + 59;
        LocalTime expected = LocalTime.of(23, 59, 59);
        assertEquals(expected,
                AtomicIntegerConversions.toLocalTime(new AtomicInteger(almostMidnight), converter));

        // Value larger than a day – LongConversions is expected to handle overflow
        // (e.g., 86400 seconds = 24:00:00 which rolls over to 00:00:00)
        int nextDay = 24 * 3600; // 86400
        LocalTime expectedNextDay = LongConversions.toLocalTime((long) nextDay, converter);
        assertEquals(expectedNextDay,
                AtomicIntegerConversions.toLocalTime(new AtomicInteger(nextDay), converter));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullFromThrowsNPE() {
        Converter converter = newConverter();
        AtomicIntegerConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeInvalidTypeThrowsClassCastException() {
        Converter converter = newConverter();
        // Pass an object that is not an AtomicInteger
        AtomicIntegerConversions.toLocalTime("string", converter);
    }

    // ----------------------------------------------------------------------
    // Additional sanity check: ensure the converter argument is truly ignored
    // ----------------------------------------------------------------------
    @Test
    public void testToAtomicIntegerIgnoresConverterParameter() {
        Converter converter1 = new Converter(new ConverterOptions());
        Converter converter2 = new Converter(new ConverterOptions());

        AtomicInteger source = new AtomicInteger(7);
        AtomicInteger result1 = AtomicIntegerConversions.toAtomicInteger(source, converter1);
        AtomicInteger result2 = AtomicIntegerConversions.toAtomicInteger(source, converter2);

        // Both results must be equal regardless of the Converter instance passed
        assertEquals(result1.intValue(), result2.intValue());
    }

    @Test
    public void testToLocalTimeIgnoresConverterParameter() {
        Converter converter1 = new Converter(new ConverterOptions());
        Converter converter2 = new Converter(new ConverterOptions());

        AtomicInteger source = new AtomicInteger(12345);
        LocalTime t1 = AtomicIntegerConversions.toLocalTime(source, converter1);
        LocalTime t2 = AtomicIntegerConversions.toLocalTime(source, converter2);

        assertEquals(t1, t2);
    }
}
