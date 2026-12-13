package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.atomic.AtomicLong;

public class Converter_convertToAtomicLong_38_SBTest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicLong(null));

        // Input already an AtomicLong – should return the same instance (or at least an equal value)
        AtomicLong original = new AtomicLong(42L);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertNotNull("Conversion of AtomicLong must not be null", fromAtomic);
        // Prefer same instance if implementation does that, otherwise verify value equality
        if (original == fromAtomic) {
            assertSame("Should return the same AtomicLong instance", original, fromAtomic);
        } else {
            assertEquals("Returned AtomicLong must have same value as original", original.get(), fromAtomic.get());
        }

        // Numeric types
        Long longVal = 123L;
        AtomicLong fromLong = Converter.convertToAtomicLong(longVal);
        assertNotNull(fromLong);
        assertEquals("Long should be converted to AtomicLong with same value", 123L, fromLong.get());

        Integer intVal = 7;
        AtomicLong fromInt = Converter.convertToAtomicLong(intVal);
        assertNotNull(fromInt);
        assertEquals("Integer should be converted to AtomicLong with same value", 7L, fromInt.get());

        // String that represents a number
        AtomicLong fromString = Converter.convertToAtomicLong("99");
        assertNotNull(fromString);
        assertEquals("String numeric value should be converted correctly", 99L, fromString.get());

        // Invalid String – expect a runtime conversion exception (NumberFormatException or similar)
        try {
            Converter.convertToAtomicLong("not-a-number");
            fail("Conversion of a non‑numeric String should throw an exception");
        } catch (Exception e) {
            // The exact exception type may vary; ensure it is a RuntimeException (or subclass)
            assertThat("Exception type should be a RuntimeException", e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}
