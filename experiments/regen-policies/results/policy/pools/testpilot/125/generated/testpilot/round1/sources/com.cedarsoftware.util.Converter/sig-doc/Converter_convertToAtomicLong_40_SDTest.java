package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link Converter#convertToAtomicLong(Object)}.
 */
public class Converter_convertToAtomicLong_40_SDTest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicLong(null));

        // Long input
        AtomicLong fromLong = Converter.convertToAtomicLong(123L);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match Long input", 123L, fromLong.get());

        // Integer input
        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(45));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicLong value should match Integer input", 45L, fromInt.get());

        // String numeric input
        AtomicLong fromString = Converter.convertToAtomicLong("67");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicLong value should match numeric String input", 67L, fromString.get());

        // AtomicLong input (should return the same instance or an equal value)
        AtomicLong original = new AtomicLong(89L);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertNotNull("Conversion from AtomicLong should not be null", fromAtomic);
        // The contract of the method is to return an AtomicLong representing the same value.
        // It may return the same instance or a new one; we only assert the value equality.
        assertEquals("AtomicLong value should be preserved", original.get(), fromAtomic.get());

        // Invalid (non‑numeric) String should cause an IllegalArgumentException
        try {
            Converter.convertToAtomicLong("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric String");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
