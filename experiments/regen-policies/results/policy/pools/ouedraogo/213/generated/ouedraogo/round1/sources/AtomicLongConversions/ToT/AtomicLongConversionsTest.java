package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    /**
     * Typical usage: convert a non‑null {@link AtomicLong} into a new {@link AtomicLong}
     * that holds the same numeric value but is a different object.
     */
    @Test
    public void testToAtomicLongTypical() {
        AtomicLong source = new AtomicLong(12345L);
        Converter converter = new Converter(new ConverterOptions()); // converter is not used

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // The value must be preserved
        assertEquals("The converted AtomicLong should contain the same value as the source",
                source.get(), result.get());

        // It must be a new instance (different reference)
        assertNotSame("The returned AtomicLong must be a new instance, not the original",
                source, result);

        // Mutating the original must not affect the result
        source.set(999L);
        assertEquals("Changing the original must not change the converted value",
                12345L, result.get());
    }

    /**
     * Passing {@code null} as the source object should result in a {@link NullPointerException}
     * because the implementation dereferences the cast value.
     */
    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullSource() {
        Converter converter = new Converter(new ConverterOptions());
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    /**
     * Passing an object that is not an {@link AtomicLong} should cause a {@link ClassCastException}
     * due to the unchecked cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidType() {
        Converter converter = new Converter(new ConverterOptions());
        String notAtomicLong = "I am not an AtomicLong";
        AtomicLongConversions.toAtomicLong(notAtomicLong, converter);
    }

    /**
     * The {@code Converter} argument is not used by the conversion method.
     * Supplying {@code null} for the converter must therefore not affect the outcome
     * as long as the source object is a valid {@link AtomicLong}.
     */
    @Test
    public void testToAtomicLongNullConverter() {
        AtomicLong source = new AtomicLong(Long.MAX_VALUE);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, null);

        assertEquals("Result must contain the same value even when converter is null",
                source.get(), result.get());
        assertNotSame("Result must be a distinct instance even when converter is null",
                source, result);
    }
}
