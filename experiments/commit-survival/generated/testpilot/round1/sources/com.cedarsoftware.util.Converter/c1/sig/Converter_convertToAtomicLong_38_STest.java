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

        // already an AtomicLong should be returned unchanged
        AtomicLong original = new AtomicLong(10L);
        assertSame(original, Converter.convertToAtomicLong(original));

        // conversion from a Long
        AtomicLong fromLong = Converter.convertToAtomicLong(123L);
        assertNotNull(fromLong);
        assertEquals(123L, fromLong.get());

        // conversion from an Integer
        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(45));
        assertNotNull(fromInt);
        assertEquals(45L, fromInt.get());

        // conversion from a numeric String
        AtomicLong fromString = Converter.convertToAtomicLong("678");
        assertNotNull(fromString);
        assertEquals(678L, fromString.get());

        // conversion from a non‑numeric String should throw NumberFormatException
        try {
            Converter.convertToAtomicLong("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
