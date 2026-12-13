package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_36_SDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // null input should return null
        assertNull(Converter.convertToAtomicInteger(null));

        // Integer input
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(7));
        assertNotNull(fromInt);
        assertEquals(7, fromInt.get());

        // String numeric input
        AtomicInteger fromString = Converter.convertToAtomicInteger("12");
        assertNotNull(fromString);
        assertEquals(12, fromString.get());

        // Double input (should truncate toward zero)
        AtomicInteger fromDouble = Converter.convertToAtomicInteger(4.9);
        assertNotNull(fromDouble);
        assertEquals(4, fromDouble.get());

        // Invalid (non‑numeric) input should throw IllegalArgumentException
        try {
            Converter.convertToAtomicInteger("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
