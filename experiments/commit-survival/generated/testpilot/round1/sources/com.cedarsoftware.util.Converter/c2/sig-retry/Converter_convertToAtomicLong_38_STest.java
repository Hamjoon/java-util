package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_38_STest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull(Converter.convertToAtomicLong(null));

        // AtomicLong input should be returned unchanged in value (may be a new instance)
        AtomicLong original = new AtomicLong(123L);
        AtomicLong same = Converter.convertToAtomicLong(original);
        assertNotNull("Result should not be null", same);
        assertEquals("AtomicLong value should be unchanged", original.get(), same.get());

        // Number inputs should be converted to an AtomicLong with the same long value
        AtomicLong fromLong = Converter.convertToAtomicLong(Long.valueOf(456L));
        assertNotNull(fromLong);
        assertEquals(456L, fromLong.get());

        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(78));
        assertNotNull(fromInt);
        assertEquals(78L, fromInt.get());

        // String containing a valid number should be parsed
        AtomicLong fromString = Converter.convertToAtomicLong("99");
        assertNotNull(fromString);
        assertEquals(99L, fromString.get());

        // Invalid numeric string should cause a NumberFormatException
        try {
            Converter.convertToAtomicLong("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
