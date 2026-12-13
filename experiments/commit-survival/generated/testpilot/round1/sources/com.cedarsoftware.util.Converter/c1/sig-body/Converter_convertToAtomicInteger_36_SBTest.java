package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_36_SBTest {

    @Test
    public void testConvertToAtomicInteger() {
        // 1. Convert from an Integer
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(7));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer source", 7, fromInt.get());

        // 2. Convert from a numeric String
        AtomicInteger fromString = Converter.convertToAtomicInteger("42");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String source", 42, fromString.get());

        // 3. Convert from an existing AtomicInteger (should return the same value)
        AtomicInteger original = new AtomicInteger(99);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertNotNull("Conversion from AtomicInteger should not be null", fromAtomic);
        assertEquals("AtomicInteger value should be preserved", 99, fromAtomic.get());

        // 4. Convert from null (expected to return null)
        assertNull("Conversion from null should return null", Converter.convertToAtomicInteger(null));

        // 5. Convert from an unsupported type – expect an exception
        try {
            Converter.convertToAtomicInteger(new Object());
            fail("Conversion of an unsupported type should throw an exception");
        } catch (Exception ignored) {
            // Expected path – any exception type is acceptable for this test
        }
    }
}
