package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_37_SDTest {

    @Test
    public void testConvert2AtomicLong() {
        // null input should give an AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should not be null", fromNull);
        assertEquals("Null conversion should yield 0", 0L, fromNull.get());

        // Long input
        AtomicLong fromLong = Converter.convert2AtomicLong(Long.valueOf(123L));
        assertEquals("Long conversion failed", 123L, fromLong.get());

        // Integer input
        AtomicLong fromInt = Converter.convert2AtomicLong(Integer.valueOf(45));
        assertEquals("Integer conversion failed", 45L, fromInt.get());

        // String numeric input
        AtomicLong fromString = Converter.convert2AtomicLong("67");
        assertEquals("String numeric conversion failed", 67L, fromString.get());

        // Invalid String should throw IllegalArgumentException (as per current Converter implementation)
        try {
            Converter.convert2AtomicLong("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }

        // AtomicLong input should produce a new instance with the same value
        AtomicLong original = new AtomicLong(99L);
        AtomicLong fromAtomic = Converter.convert2AtomicLong(original);
        assertEquals("AtomicLong conversion value mismatch", 99L, fromAtomic.get());
        assertNotSame("Conversion should not return the same instance", original, fromAtomic);
    }
}
