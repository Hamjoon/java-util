package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_38_SDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicInteger(null));

        // Integer conversion
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(7));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value from Integer", 7, fromInt.get());

        // Long conversion
        AtomicInteger fromLong = Converter.convertToAtomicInteger(Long.valueOf(12L));
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicInteger value from Long", 12, fromLong.get());

        // String numeric conversion
        AtomicInteger fromString = Converter.convertToAtomicInteger("34");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value from String", 34, fromString.get());

        // Existing AtomicInteger should be returned unchanged (same instance)
        AtomicInteger original = new AtomicInteger(56);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertSame("Passing an AtomicInteger should return the same instance", original, fromAtomic);
        assertEquals("AtomicInteger value from AtomicInteger", 56, fromAtomic.get());

        // Invalid String should result in NumberFormatException (as per Converter contract)
        try {
            Converter.convertToAtomicInteger("notANumber");
            fail("Expected NumberFormatException for non‑numeric String");
        } catch (NumberFormatException ignored) {
            // Expected path
        }
    }
}
