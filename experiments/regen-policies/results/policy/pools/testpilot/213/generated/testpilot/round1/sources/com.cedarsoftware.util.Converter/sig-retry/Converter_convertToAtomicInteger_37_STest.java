package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_37_STest {

    @Test
    public void testConvertToAtomicInteger() {
        // null should become null (as per current implementation)
        AtomicInteger fromNull = Converter.convertToAtomicInteger(null);
        assertNull("Result should be null for null input", fromNull);

        // Integer should be converted to an AtomicInteger with the same int value
        AtomicInteger fromInteger = Converter.convertToAtomicInteger(Integer.valueOf(5));
        assertNotNull("Result should not be null for Integer input", fromInteger);
        assertEquals("AtomicInteger value should match Integer input", 5, fromInteger.get());

        // String containing a number should be parsed correctly
        AtomicInteger fromString = Converter.convertToAtomicInteger("12");
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicInteger value should match parsed String input", 12, fromString.get());

        // An existing AtomicInteger should be returned unchanged (same instance)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertSame("Converter should return the original AtomicInteger instance when given one", original, fromAtomic);

        // Non‑convertible objects should result in null or throw IllegalArgumentException
        try {
            AtomicInteger result = Converter.convertToAtomicInteger(new Object());
            assertNull("Result should be null for non‑convertible object", result);
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
