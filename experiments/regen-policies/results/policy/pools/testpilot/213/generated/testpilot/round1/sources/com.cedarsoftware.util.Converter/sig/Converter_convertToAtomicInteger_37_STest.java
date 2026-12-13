package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_37_STest {

    @Test
    public void testConvertToAtomicInteger() {
        // null should become an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convertToAtomicInteger(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicInteger value for null input should be 0", 0, fromNull.get());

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

        // Non‑convertible objects should cause an IllegalArgumentException
        try {
            Converter.convertToAtomicInteger(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
