package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_38_STest {

    @Test
    public void testConvertToAtomicInteger() {
        // 1. Convert from Integer
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(7));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 7, fromInt.get());

        // 2. Convert from String that can be parsed
        AtomicInteger fromString = Converter.convertToAtomicInteger("42");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match parsed String", 42, fromString.get());

        // 3. Convert from null – expected to be an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convertToAtomicInteger(null);
        assertNotNull("Conversion from null should produce a non‑null AtomicInteger", fromNull);
        assertEquals("AtomicInteger created from null should have value 0", 0, fromNull.get());

        // 4. Convert from an existing AtomicInteger – should return the same instance
        AtomicInteger original = new AtomicInteger(123);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertSame("Conversion from an AtomicInteger should return the same instance", original, fromAtomic);

        // 5. Convert from a non‑numeric String – should throw a NumberFormatException
        try {
            Converter.convertToAtomicInteger("not-a-number");
            fail("Expected NumberFormatException when converting a non‑numeric String");
        } catch (NumberFormatException expected) {
            // expected path
        }
    }
}
