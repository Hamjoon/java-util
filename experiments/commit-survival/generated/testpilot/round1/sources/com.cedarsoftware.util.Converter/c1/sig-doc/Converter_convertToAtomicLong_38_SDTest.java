package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_38_SDTest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicLong(null));

        // AtomicLong input should be returned unchanged (same instance)
        AtomicLong original = new AtomicLong(42L);
        AtomicLong same = Converter.convertToAtomicLong(original);
        assertSame("AtomicLong input should be returned as the same instance", original, same);

        // Integer input should be converted to AtomicLong with the same numeric value
        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(7));
        assertNotNull("Conversion from Integer must not be null", fromInt);
        assertEquals("AtomicLong value from Integer is incorrect", 7L, fromInt.get());

        // Double input should be converted using longValue (truncates fractional part)
        AtomicLong fromDouble = Converter.convertToAtomicLong(Double.valueOf(9.99));
        assertNotNull("Conversion from Double must not be null", fromDouble);
        assertEquals("AtomicLong value from Double is incorrect (should truncate)", 9L, fromDouble.get());

        // String containing a valid number should be parsed correctly
        AtomicLong fromString = Converter.convertToAtomicLong("123");
        assertNotNull("Conversion from numeric String must not be null", fromString);
        assertEquals("AtomicLong value from numeric String is incorrect", 123L, fromString.get());

        // Invalid numeric String should result in a NumberFormatException (or IllegalArgumentException)
        try {
            Converter.convertToAtomicLong("abc");
            fail("Expected NumberFormatException or IllegalArgumentException for non‑numeric String");
        } catch (NumberFormatException | IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
