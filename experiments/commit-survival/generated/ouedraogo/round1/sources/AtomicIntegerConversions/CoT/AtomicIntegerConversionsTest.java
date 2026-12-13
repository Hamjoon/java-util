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

    // ------------------------------------------------------------------------
    // Helper – a basic Converter instance (uses default options)
    // ------------------------------------------------------------------------
    private Converter createDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    // List of public (package‑private) static methods in AtomicIntegerConversions
    // ------------------------------------------------------------------------
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static LocalTime   toLocalTime(Object from, Converter converter)

    // ------------------------------------------------------------------------
    // Basic functionality tests for toAtomicInteger
    // ------------------------------------------------------------------------
    @Test
    public void testToAtomicIntegerCreatesCopy() {
        AtomicInteger source = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, createDefaultConverter());

        assertNotNull(result);
        assertEquals(42, result.intValue());
        // Must be a different instance – the method should copy the value, not return the same object
        assertNotSame(source, result);
    }

    @Test
    public void testToAtomicIntegerWithNegativeValue() {
        AtomicInteger source = new AtomicInteger(-15);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, createDefaultConverter());

        assertEquals(-15, result.intValue());
    }

    @Test
    public void testToAtomicIntegerWithZero() {
        AtomicInteger source = new AtomicInteger(0);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, createDefaultConverter());

        assertEquals(0, result.intValue());
    }

    // ------------------------------------------------------------------------
    // Edge‑case / exception tests for toAtomicInteger
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullFromThrowsNPE() {
        AtomicIntegerConversions.toAtomicInteger(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerInvalidTypeThrowsClassCastException() {
        // Pass a String instead of AtomicInteger – the method casts without checking.
        AtomicIntegerConversions.toAtomicInteger("not an atomic integer", createDefaultConverter());
    }

    // ------------------------------------------------------------------------
    // Basic functionality tests for toLocalTime
    // ------------------------------------------------------------------------
    @Test
    public void testToLocalTimeZeroReturnsMidnight() {
        AtomicInteger source = new AtomicInteger(0);
        LocalTime result = AtomicIntegerConversions.toLocalTime(source, createDefaultConverter());

        // LongConversions.toLocalTime interprets the long as a number of nanos/millis since start of day.
        // For a value of 0 we expect midnight (00:00).
        assertNotNull(result);
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void testToLocalTimeTypicalValue() {
        // 12 hours = 12 * 60 * 60 seconds = 43_200 seconds.
        // LongConversions likely treats the long as seconds‑of‑day; we verify the conversion matches.
        AtomicInteger source = new AtomicInteger(43_200);
        LocalTime result = AtomicIntegerConversions.toLocalTime(source, createDefaultConverter());

        assertNotNull(result);
        assertEquals(LocalTime.NOON, result);
    }

    @Test
    public void testToLocalTimeMaximumIntValue() {
        // Integer.MAX_VALUE seconds is far beyond a single day; LongConversions should wrap or clamp.
        // The exact behaviour depends on LongConversions – we only assert that a LocalTime is returned
        // and that no exception is thrown.
        AtomicInteger source = new AtomicInteger(Integer.MAX_VALUE);
        LocalTime result = AtomicIntegerConversions.toLocalTime(source, createDefaultConverter());

        assertNotNull(result);
    }

    // ------------------------------------------------------------------------
    // Edge‑case / exception tests for toLocalTime
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullFromThrowsNPE() {
        AtomicIntegerConversions.toLocalTime(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeInvalidTypeThrowsClassCastException() {
        // Pass a wrong type (e.g., Long) – the cast to AtomicInteger will fail.
        AtomicIntegerConversions.toLocalTime(Long.valueOf(123L), createDefaultConverter());
    }
}
