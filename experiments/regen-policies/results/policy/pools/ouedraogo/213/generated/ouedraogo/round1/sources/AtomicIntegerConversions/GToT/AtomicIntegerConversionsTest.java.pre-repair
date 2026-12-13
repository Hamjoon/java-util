package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    /**
     * Extracted public (actually package‑private static) method signatures from AtomicIntegerConversions:
     *
     *   static AtomicInteger toAtomicInteger(Object from, Converter converter)
     *
     * The method copies the int value from the supplied AtomicInteger (cast from {@code from})
     * into a brand‑new AtomicInteger instance.
     *
     * -------------------------------------------------------------------------
     * Basic functional tests – one per “typical” usage scenario
     * -------------------------------------------------------------------------
     */

    @Test
    public void testToAtomicIntegerCopiesValue() {
        AtomicInteger source = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        // The result must have the same int value…
        assertEquals(source.intValue(), result.intValue());
        // …but must be a different object (a copy, not the original reference)
        assertNotSame(source, result);
    }

    @Test
    public void testToAtomicIntegerZero() {
        AtomicInteger source = new AtomicInteger(0);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        assertEquals(0, result.intValue());
    }

    @Test
    public void testToAtomicIntegerNegative() {
        AtomicInteger source = new AtomicInteger(-123);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        assertEquals(-123, result.intValue());
    }

    @Test
    public void testToAtomicIntegerMaxValue() {
        AtomicInteger source = new AtomicInteger(Integer.MAX_VALUE);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        assertEquals(Integer.MAX_VALUE, result.intValue());
    }

    @Test
    public void testToAtomicIntegerMinValue() {
        AtomicInteger source = new AtomicInteger(Integer.MIN_VALUE);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        assertEquals(Integer.MIN_VALUE, result.intValue());
    }

    /**
     * -------------------------------------------------------------------------
     * Edge‑case & exception handling tests
     * -------------------------------------------------------------------------
     *
     * The implementation performs an unchecked cast:
     *
     *   AtomicInteger atomicInt = (AtomicInteger) from;
     *
     * Therefore the following situations must be verified:
     *
     * 1. {@code from} is {@code null} → a NullPointerException when {@code intValue()}
     *    is invoked on the null reference.
     * 2. {@code from} is not an AtomicInteger → a ClassCastException at the cast line.
     * 3. The supplied {@code Converter} argument is irrelevant to the logic, but we still
     *    confirm that passing {@code null} does not affect the outcome.
     */

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullFromThrowsNPE() {
        AtomicIntegerConversions.toAtomicInteger(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerInvalidTypeThrowsClassCastException() {
        AtomicIntegerConversions.toAtomicInteger("not an AtomicInteger", null);
    }

    @Test
    public void testToAtomicIntegerWithNullConverterDoesNotAffectResult() {
        AtomicInteger source = new AtomicInteger(7);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        assertEquals(7, result.intValue());
    }

    /**
     * -------------------------------------------------------------------------
     * Additional sanity check – mutability independence
     * -------------------------------------------------------------------------
     *
     * Verify that changes to the original AtomicInteger after conversion do **not**
     * affect the newly created instance.
     */
    @Test
    public void testResultIndependenceFromSourceAfterConversion() {
        AtomicInteger source = new AtomicInteger(10);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        // Change the source after conversion
        source.set(99);
        // Result must retain the original copied value
        assertEquals(10, result.intValue());
        assertEquals(99, source.intValue());
    }
}
