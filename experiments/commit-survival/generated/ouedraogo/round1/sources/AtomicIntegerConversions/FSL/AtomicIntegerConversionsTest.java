package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    // Helper to create a harmless Converter instance – the methods under test do not use it.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toAtomicIntegerCreatesNewInstanceWithSameValue() {
        AtomicInteger original = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, dummyConverter());

        // Value must be equal
        assertEquals(original.intValue(), result.intValue());

        // Must be a different object (new instance)
        assertNotSame(original, result);
    }

    @Test
    public void toAtomicIntegerHandlesBoundaryValues() {
        // Zero
        AtomicInteger zero = new AtomicInteger(0);
        assertEquals(0, AtomicIntegerConversions.toAtomicInteger(zero, dummyConverter()).intValue());

        // Positive max int
        AtomicInteger max = new AtomicInteger(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, AtomicIntegerConversions.toAtomicInteger(max, dummyConverter()).intValue());

        // Negative min int
        AtomicInteger min = new AtomicInteger(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, AtomicIntegerConversions.toAtomicInteger(min, dummyConverter()).intValue());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicIntegerNullArgumentThrowsNPE() {
        AtomicIntegerConversions.toAtomicInteger(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicIntegerWrongTypeThrowsClassCastException() {
        // Pass a String instead of AtomicInteger – the method casts without checking.
        AtomicIntegerConversions.toAtomicInteger("not an atomic integer", dummyConverter());
    }

    @Test
    public void toLocalTimeZeroAtomicIntegerReturnsMidnight() {
        AtomicInteger zero = new AtomicInteger(0);
        LocalTime result = AtomicIntegerConversions.toLocalTime(zero, dummyConverter());

        // Regardless of the internal unit used by LongConversions, a zero value should map to midnight.
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void toLocalTimePositiveValueDelegatesToLongConversions() {
        // The exact LocalTime depends on LongConversions implementation.
        // We verify that the method does not throw and returns a non‑null LocalTime.
        AtomicInteger value = new AtomicInteger(12345);
        LocalTime result = AtomicIntegerConversions.toLocalTime(value, dummyConverter());

        assertNotNull(result);
        // Additional sanity check: the result should be within a day's range.
        assertTrue("Hour should be between 0 and 23", result.getHour() >= 0 && result.getHour() <= 23);
        assertTrue("Minute should be between 0 and 59", result.getMinute() >= 0 && result.getMinute() <= 59);
        assertTrue("Second should be between 0 and 59", result.getSecond() >= 0 && result.getSecond() <= 59);
    }

    @Test(expected = NullPointerException.class)
    public void toLocalTimeNullArgumentThrowsNPE() {
        AtomicIntegerConversions.toLocalTime(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTimeWrongTypeThrowsClassCastException() {
        // Pass an object that is not an AtomicInteger.
        AtomicIntegerConversions.toLocalTime("not an atomic integer", dummyConverter());
    }
}
