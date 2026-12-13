package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;

public class Converter_convert2AtomicLong_39_STest {

    @Test
    public void testConvert2AtomicLong() {
        // null input should return null
        assertNull("null input must return null", Converter.convert2AtomicLong(null));

        // already an AtomicLong should be returned unchanged (same instance)
        AtomicLong original = new AtomicLong(123L);
        AtomicLong same = Converter.convert2AtomicLong(original);
        assertSame("AtomicLong input should be returned unchanged", original, same);

        // Number inputs (Long, Integer) should be converted to AtomicLong with same numeric value
        AtomicLong fromLong = Converter.convert2AtomicLong(Long.valueOf(456L));
        assertNotNull("Conversion from Long must not be null", fromLong);
        assertEquals("Long value not converted correctly", 456L, fromLong.get());

        AtomicLong fromInt = Converter.convert2AtomicLong(Integer.valueOf(789));
        assertEquals("Integer value not converted correctly", 789L, fromInt.get());

        // String containing a valid number should be parsed
        AtomicLong fromString = Converter.convert2AtomicLong("321");
        assertEquals("String numeric value not converted correctly", 321L, fromString.get());

        // Invalid numeric string should cause NumberFormatException
        try {
            Converter.convert2AtomicLong("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
