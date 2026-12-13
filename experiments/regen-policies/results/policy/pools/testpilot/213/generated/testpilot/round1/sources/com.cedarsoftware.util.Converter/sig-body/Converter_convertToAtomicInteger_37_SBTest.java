package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_37_SBTest {

    @Test
    public void testConvertToAtomicInteger() {
        // Convert from Integer
        AtomicInteger fromInt = Converter.convertToAtomicInteger(5);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 5, fromInt.get());

        // Convert from String
        AtomicInteger fromString = Converter.convertToAtomicInteger("10");
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicInteger value should match numeric String input", 10, fromString.get());

        // Convert from an existing AtomicInteger (should preserve the value)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertNotNull("Conversion from AtomicInteger should not be null", fromAtomic);
        assertEquals("AtomicInteger value should be preserved", 7, fromAtomic.get());

        // Convert from null (expected to return null)
        AtomicInteger fromNull = Converter.convertToAtomicInteger(null);
        assertNull("Conversion from null should return null", fromNull);

        // Convert from a non‑convertible type should throw IllegalArgumentException
        try {
            Converter.convertToAtomicInteger(new Object());
            fail("Expected IllegalArgumentException when converting a non‑convertible type");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
