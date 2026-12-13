package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    /**
     * Verify that a new {@link AtomicLong} instance is created with the same numeric value as the source.
     * The returned instance must not be the same reference as the input.
     */
    @Test
    public void testToAtomicLongCreatesNewInstanceWithSameValue() {
        AtomicLong source = new AtomicLong(12345L);
        Converter converter = new Converter(new ConverterOptions()); // converter is unused by the method

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // Same numeric value
        assertEquals(source.get(), result.get());

        // Different object reference
        assertNotSame("Result should be a new AtomicLong, not the original instance", source, result);
    }

    /**
     * Verify that modifications to the returned {@link AtomicLong} do not affect the original instance.
     */
    @Test
    public void testToAtomicLongIndependenceAfterModification() {
        AtomicLong source = new AtomicLong(99L);
        Converter converter = new Converter(new ConverterOptions());

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // Change the result
        result.set(100L);

        // Original must stay unchanged
        assertEquals("Original AtomicLong value must remain unchanged", 99L, source.get());
        assertEquals("Resulting AtomicLong should reflect the new value", 100L, result.get());
    }

    /**
     * Passing {@code null} as the {@code from} argument should result in a {@link NullPointerException}
     * because the implementation casts the argument to {@link AtomicLong} and dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullInputThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    /**
     * Passing an object that is not an {@link AtomicLong} must cause a {@link ClassCastException}
     * during the cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidTypeThrowsClassCastException() {
        Converter converter = new Converter(new ConverterOptions());
        String notAnAtomicLong = "I am not an AtomicLong";

        // The method attempts to cast the String to AtomicLong, which should fail.
        AtomicLongConversions.toAtomicLong(notAnAtomicLong, converter);
    }

    /**
     * The {@code converter} argument is not used by the implementation, but we still verify that
     * providing a fully‑initialised {@link Converter} instance does not interfere with the conversion.
     */
    @Test
    public void testToAtomicLongWithRealConverterParameter() {
        AtomicLong source = new AtomicLong(Long.MAX_VALUE);
        Converter converter = new Converter(new ConverterOptions());

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        assertEquals(Long.MAX_VALUE, result.get());
        assertNotSame(source, result);
    }
}
