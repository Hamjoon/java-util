package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    /** Helper to obtain a minimal, functional Converter instance. */
    private static Converter createConverter() {
        // Converter requires a ConverterOptions instance; we use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void typicalConversion_returnsNewAtomicIntegerWithSameValue() {
        AtomicInteger original = new AtomicInteger(42);
        Converter converter = createConverter();

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, converter);

        // The result should have the same numeric value
        assertEquals(original.intValue(), result.intValue());

        // The result must be a distinct object (not the same reference)
        assertNotSame(original, result);

        // Changing the original must not affect the result
        original.set(100);
        assertEquals(42, result.intValue());
    }

    @Test
    public void conversionWithExtremeValues_handlesIntegerBoundaries() {
        Converter converter = createConverter();

        AtomicInteger max = new AtomicInteger(Integer.MAX_VALUE);
        AtomicInteger min = new AtomicInteger(Integer.MIN_VALUE);

        AtomicInteger resultMax = AtomicIntegerConversions.toAtomicInteger(max, converter);
        AtomicInteger resultMin = AtomicIntegerConversions.toAtomicInteger(min, converter);

        assertEquals(Integer.MAX_VALUE, resultMax.intValue());
        assertEquals(Integer.MIN_VALUE, resultMin.intValue());

        // Ensure new instances are created
        assertNotSame(max, resultMax);
        assertNotSame(min, resultMin);
    }

    @Test(expected = NullPointerException.class)
    public void nullInput_throwsNullPointerException() {
        Converter converter = createConverter();

        // This should throw NPE because we try to cast null to AtomicInteger
        AtomicIntegerConversions.toAtomicInteger(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void invalidTypeInput_throwsClassCastException() {
        Converter converter = createConverter();

        // Pass an object that is not an AtomicInteger (e.g., a plain Integer)
        Integer notAtomic = Integer.valueOf(10);
        AtomicIntegerConversions.toAtomicInteger(notAtomic, converter);
    }

    @Test
    public void converterParameter_isIgnoredButMustBeNonNull() {
        AtomicInteger original = new AtomicInteger(7);
        // Pass a real converter; method does not use it, but we verify that no exception occurs
        Converter converter = createConverter();

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, converter);
        assertEquals(7, result.intValue());
    }

    @Test
    public void converterParameterCanBeNull_withoutAffectingResult() {
        // The method does not dereference the converter, so a null is acceptable.
        AtomicInteger original = new AtomicInteger(13);

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, null);
        assertEquals(13, result.intValue());
    }
}
