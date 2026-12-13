package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    // -----------------------------------------------------------------------
    // List of public (package‑visible) methods in AtomicLongConversions
    // -----------------------------------------------------------------------
    // static AtomicLong toAtomicLong(Object from, Converter converter)

    /**
     * Helper to create a simple Converter instance required by the API.
     */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------------

    @Test
    public void testToAtomicLongCopiesValue() {
        AtomicLong source = new AtomicLong(12345L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, createConverter());

        // result must be a different instance
        assertNotSame("Returned AtomicLong should be a new instance", source, result);
        // but hold the same numeric value
        assertEquals("Returned AtomicLong should contain the same value as source", source.get(), result.get());
    }

    @Test
    public void testToAtomicLongWithZero() {
        AtomicLong source = new AtomicLong(0L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, createConverter());

        assertEquals(0L, result.get());
    }

    @Test
    public void testToAtomicLongWithNegativeValue() {
        AtomicLong source = new AtomicLong(-9876L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, createConverter());

        assertEquals(-9876L, result.get());
    }

    @Test
    public void testToAtomicLongWithLongMaxValue() {
        AtomicLong source = new AtomicLong(Long.MAX_VALUE);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, createConverter());

        assertEquals(Long.MAX_VALUE, result.get());
    }

    @Test
    public void testToAtomicLongWithLongMinValue() {
        AtomicLong source = new AtomicLong(Long.MIN_VALUE);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, createConverter());

        assertEquals(Long.MIN_VALUE, result.get());
    }

    @Test
    public void testToAtomicLongIgnoresConverterArgument() {
        AtomicLong source = new AtomicLong(42L);
        // Pass null as converter – method does not use it, so it must still work
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, null);

        assertEquals(42L, result.get());
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongWithNullFromThrowsNPE() {
        // 'from' is null – the cast inside the method will trigger NPE
        AtomicLongConversions.toAtomicLong(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWithWrongTypeThrowsClassCastException() {
        // Pass an object that is not an AtomicLong
        String notAnAtomicLong = "I am not an AtomicLong";
        AtomicLongConversions.toAtomicLong(notAnAtomicLong, createConverter());
    }

    @Test
    public void testToAtomicLongWithNullConverterAndValidFrom() {
        // Ensure that a null converter does not cause any side‑effects when 'from' is valid
        AtomicLong source = new AtomicLong(777L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, null);
        assertEquals(777L, result.get());
    }
}
