package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    /** Helper to create a dummy Converter – the method under test does not use it. */
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testConversionCopiesValue() {
        AtomicInteger original = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, dummyConverter());

        assertNotNull("Result should not be null", result);
        assertEquals("Result should have the same int value as the original", original.intValue(), result.intValue());
        assertNotSame("Result should be a new instance, not the same reference", original, result);
    }

    @Test
    public void testConversionWithZero() {
        AtomicInteger original = new AtomicInteger(0);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, dummyConverter());

        assertEquals("Zero value must be preserved", 0, result.intValue());
        assertNotSame("Result must be a new instance", original, result);
    }

    @Test
    public void testConversionWithMaxAndMinInt() {
        AtomicInteger max = new AtomicInteger(Integer.MAX_VALUE);
        AtomicInteger min = new AtomicInteger(Integer.MIN_VALUE);

        AtomicInteger maxResult = AtomicIntegerConversions.toAtomicInteger(max, dummyConverter());
        AtomicInteger minResult = AtomicIntegerConversions.toAtomicInteger(min, dummyConverter());

        assertEquals("Max int value must be preserved", Integer.MAX_VALUE, maxResult.intValue());
        assertEquals("Min int value must be preserved", Integer.MIN_VALUE, minResult.intValue());
        assertNotSame("Result objects must be new instances", max, maxResult);
        assertNotSame("Result objects must be new instances", min, minResult);
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNullPointerException() {
        // Passing null should cause a NPE when the method tries to call intValue()
        AtomicIntegerConversions.toAtomicInteger(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidTypeThrowsClassCastException() {
        // Pass an object that is not an AtomicInteger – the cast should fail
        String notAnAtomic = "not an atomic integer";
        AtomicIntegerConversions.toAtomicInteger(notAnAtomic, dummyConverter());
    }

    @Test
    public void testConverterParameterIsIgnored() {
        // Provide a real Converter instance and a null Converter – both should behave identically
        AtomicInteger original = new AtomicInteger(123);

        AtomicInteger resultWithConverter = AtomicIntegerConversions.toAtomicInteger(original, dummyConverter());
        AtomicInteger resultWithNullConverter = AtomicIntegerConversions.toAtomicInteger(original, null);

        assertEquals("Result with real Converter must match original value",
                original.intValue(), resultWithConverter.intValue());
        assertEquals("Result with null Converter must match original value",
                original.intValue(), resultWithNullConverter.intValue());

        // Ensure both results are distinct objects
        assertNotSame("Result with real Converter should be a new instance", original, resultWithConverter);
        assertNotSame("Result with null Converter should be a new instance", original, resultWithNullConverter);
    }
}
