package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    /**
     * Helper method to obtain a simple, real Converter instance.
     */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToAtomicLongCreatesCopyWithSameValue() {
        AtomicLong original = new AtomicLong(123L);
        Converter converter = createConverter();

        AtomicLong copy = AtomicLongConversions.toAtomicLong(original, converter);

        // Verify the value is the same
        assertEquals("The copied AtomicLong should contain the same value as the original",
                original.get(), copy.get());

        // Verify a new instance was created (different reference)
        assertNotSame("The method should return a new AtomicLong instance, not the original",
                original, copy);
    }

    @Test
    public void testCopyIsIndependentFromOriginalAfterModification() {
        AtomicLong original = new AtomicLong(42L);
        Converter converter = createConverter();

        AtomicLong copy = AtomicLongConversions.toAtomicLong(original, converter);

        // Change the original after copying
        original.set(999L);

        // The copy must retain the original value at the time of conversion
        assertEquals("Changing the original should not affect the copied AtomicLong",
                42L, copy.get());
        assertEquals("Original should now have the new value", 999L, original.get());
    }

    @Test
    public void testToAtomicLongHandlesExtremeValues() {
        long[] testValues = {Long.MAX_VALUE, Long.MIN_VALUE, 0L, -1L, 1L};

        Converter converter = createConverter();

        for (long val : testValues) {
            AtomicLong original = new AtomicLong(val);
            AtomicLong copy = AtomicLongConversions.toAtomicLong(original, converter);
            assertEquals("Copy should preserve extreme value: " + val, val, copy.get());
            assertNotSame("Copy should be a distinct object for value: " + val, original, copy);
        }
    }

    @Test(expected = NullPointerException.class)
    public void testNullFromThrowsNullPointerException() {
        Converter converter = createConverter();
        // Passing null should cause a NPE when the method tries to call get() on the casted null.
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidTypeThrowsClassCastException() {
        Converter converter = createConverter();
        // Pass an object that is not an AtomicLong; the cast should fail.
        AtomicLongConversions.toAtomicLong("not an atomic long", converter);
    }

    @Test
    public void testConverterParameterIsIgnored() {
        // Create two different Converter instances (different internal options)
        Converter converterA = new Converter(new ConverterOptions());
        Converter converterB = new Converter(new ConverterOptions());

        AtomicLong original = new AtomicLong(555L);

        AtomicLong copyA = AtomicLongConversions.toAtomicLong(original, converterA);
        AtomicLong copyB = AtomicLongConversions.toAtomicLong(original, converterB);

        // Both copies should be equal regardless of which Converter was supplied.
        assertEquals(copyA.get(), copyB.get());
        assertNotSame(copyA, copyB);
    }
}
