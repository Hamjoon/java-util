package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    /** Helper method to create a minimal Converter instance required by the conversion methods. */
    private static Converter createConverter() {
        // Converter only needs a ConverterOptions instance; the actual options are irrelevant for these tests.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
     *  Tests for toAtomicInteger(...)
     * ------------------------------------------------------------- */

    @Test
    public void testToAtomicIntegerCreatesNewInstanceWithSameValue() {
        AtomicInteger original = new AtomicInteger(42);
        Converter converter = createConverter();

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, converter);

        // Verify that the value is copied correctly.
        assertEquals(42, result.intValue());

        // Verify that a new instance is created (i.e., not the same reference).
        assertNotSame("Result should be a new AtomicInteger, not the original", original, result);
    }

    @Test
    public void testToAtomicIntegerCopiesCurrentValueEvenIfOriginalChangesLater() {
        AtomicInteger original = new AtomicInteger(100);
        Converter converter = createConverter();

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, converter);

        // Change the original after conversion.
        original.set(200);

        // The result must retain the original value at conversion time.
        assertEquals(100, result.intValue());
        assertEquals(200, original.intValue());
    }

    @Test
    public void testToAtomicIntegerHandlesNegativeAndZeroValues() {
        Converter converter = createConverter();

        AtomicInteger zero = new AtomicInteger(0);
        AtomicInteger negative = new AtomicInteger(-12345);

        AtomicInteger resultZero = AtomicIntegerConversions.toAtomicInteger(zero, converter);
        AtomicInteger resultNegative = AtomicIntegerConversions.toAtomicInteger(negative, converter);

        assertEquals(0, resultZero.intValue());
        assertEquals(-12345, resultNegative.intValue());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullInputThrowsException() {
        Converter converter = createConverter();
        // Passing null should cause a NullPointerException when the method tries to call intValue().
        AtomicIntegerConversions.toAtomicInteger(null, converter);
    }

    /* -------------------------------------------------------------
     *  Tests for toLocalTime(...)
     * ------------------------------------------------------------- */

    @Test
    public void testToLocalTimeDelegatesToLongConversionsCorrectly() {
        // The AtomicInteger value is interpreted as a long epoch-millis (or epoch-seconds depending on LongConversions).
        // We compare the result of the method under test with a direct call to LongConversions.toLocalTime.
        AtomicInteger atomic = new AtomicInteger(0); // epoch start
        Converter converter = createConverter();

        LocalTime expected = LongConversions.toLocalTime((long) atomic.get(), converter);
        LocalTime actual = AtomicIntegerConversions.toLocalTime(atomic, converter);

        assertEquals("LocalTime should match the result from LongConversions", expected, actual);
    }

    @Test
    public void testToLocalTimeWithVariousIntValues() {
        Converter converter = createConverter();

        int[] testValues = {0, 1, 12345, 86400, Integer.MAX_VALUE, Integer.MIN_VALUE};

        for (int intVal : testValues) {
            AtomicInteger atomic = new AtomicInteger(intVal);
            LocalTime expected = LongConversions.toLocalTime((long) intVal, converter);
            LocalTime actual = AtomicIntegerConversions.toLocalTime(atomic, converter);
            assertEquals("Mismatch for int value: " + intVal, expected, actual);
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullInputThrowsException() {
        Converter converter = createConverter();
        // Null input should cause a NullPointerException when the method attempts to cast and call get().
        AtomicIntegerConversions.toLocalTime(null, converter);
    }

    @Test
    public void testToLocalTimeResultIsIndependentOfOriginalAtomicIntegerChanges() {
        AtomicInteger atomic = new AtomicInteger(5000);
        Converter converter = createConverter();

        LocalTime first = AtomicIntegerConversions.toLocalTime(atomic, converter);

        // Change the atomic integer after conversion.
        atomic.set(10000);

        LocalTime second = AtomicIntegerConversions.toLocalTime(atomic, converter);

        // The two results must differ because the underlying long value changed.
        assertNotEquals("LocalTime values should differ after atomic integer mutation", first, second);
    }
}
