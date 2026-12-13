package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_40_STest {

    @Test
    public void testConvertToAtomicLong() {
        // Long input
        AtomicLong fromLong = Converter.convertToAtomicLong(123L);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match Long input", 123L, fromLong.get());

        // Integer input
        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(45));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicLong value should match Integer input", 45L, fromInt.get());

        // String numeric input
        AtomicLong fromString = Converter.convertToAtomicLong("678");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicLong value should match String input", 678L, fromString.get());

        // Already an AtomicLong – should return the same instance (or at least an equal value)
        AtomicLong original = new AtomicLong(999L);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertNotNull("Conversion from AtomicLong should not be null", fromAtomic);
        // The implementation returns the same instance; if it ever changes, the value check still validates correctness.
        assertSame("Conversion should return the original AtomicLong instance", original, fromAtomic);
        assertEquals("AtomicLong value should remain unchanged", 999L, fromAtomic.get());

        // Null input – expected to return null
        assertNull("Conversion from null should return null", Converter.convertToAtomicLong(null));

        // Invalid type – should throw IllegalArgumentException
        try {
            Converter.convertToAtomicLong(Boolean.TRUE);
            fail("Expected IllegalArgumentException when converting a Boolean");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
    }
}
