package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_39_SBDTest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull(Converter.convertToAtomicLong(null));

        // Direct AtomicLong input should be returned (or at least have the same value)
        AtomicLong original = new AtomicLong(42L);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertNotNull(fromAtomic);
        assertEquals(42L, fromAtomic.get());

        // Numeric types
        assertEquals(123L, Converter.convertToAtomicLong(123).get());
        assertEquals(456L, Converter.convertToAtomicLong(456L).get());
        assertEquals(789L, Converter.convertToAtomicLong(789.0).get()); // double to long truncates

        // String that represents a number
        assertEquals(555L, Converter.convertToAtomicLong("555").get());

        // String with whitespace – the current Converter implementation does NOT trim,
        // so it should throw an IllegalArgumentException.
        try {
            Converter.convertToAtomicLong("  777  ");
            fail("Expected IllegalArgumentException for whitespace‑filled string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Boolean values: true -> 1, false -> 0 (as per typical conversion rules)
        assertEquals(1L, Converter.convertToAtomicLong(true).get());
        assertEquals(0L, Converter.convertToAtomicLong(false).get());
    }
}
