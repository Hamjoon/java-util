package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    /** Helper to obtain a dummy Converter – the method under test does not use it. */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor in the library; use it to create a Converter.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToAtomicIntegerCopiesValue() {
        AtomicInteger source = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, dummyConverter());

        assertNotNull("Result should not be null", result);
        assertEquals("Result should contain the same int value as source", source.intValue(), result.intValue());
    }

    @Test
    public void testToAtomicIntegerReturnsNewInstance() {
        AtomicInteger source = new AtomicInteger(7);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, dummyConverter());

        assertNotSame("Result must be a new instance, not the original", source, result);
        // Mutate source and ensure result stays unchanged
        source.set(99);
        assertEquals("Result must remain unchanged after source is modified", 7, result.intValue());
    }

    @Test
    public void testToAtomicIntegerWithMaxValue() {
        AtomicInteger source = new AtomicInteger(Integer.MAX_VALUE);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, dummyConverter());

        assertEquals(Integer.MAX_VALUE, result.intValue());
    }

    @Test
    public void testToAtomicIntegerWithMinValue() {
        AtomicInteger source = new AtomicInteger(Integer.MIN_VALUE);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, dummyConverter());

        assertEquals(Integer.MIN_VALUE, result.intValue());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullFromThrowsNPE() {
        // Passing null as the source should cause a NullPointerException when intValue() is invoked.
        AtomicIntegerConversions.toAtomicInteger(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerInvalidTypeThrowsClassCastException() {
        // Passing an object that is not an AtomicInteger must trigger a ClassCastException.
        Object notAtomic = "I am not an AtomicInteger";
        AtomicIntegerConversions.toAtomicInteger(notAtomic, dummyConverter());
    }

    @Test
    public void testToAtomicIntegerIgnoresConverterParameter() {
        AtomicInteger source = new AtomicInteger(123);
        // Pass a null converter; method does not use this argument.
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);

        assertNotNull(result);
        assertEquals(123, result.intValue());
    }
}
