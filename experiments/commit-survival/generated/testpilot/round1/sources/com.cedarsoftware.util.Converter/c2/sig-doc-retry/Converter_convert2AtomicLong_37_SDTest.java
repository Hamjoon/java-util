package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_37_SDTest {

    @Test
    public void testConvert2AtomicLong() {
        // null should produce a new AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should not be null", fromNull);
        assertEquals("Null conversion should yield 0", 0L, fromNull.get());

        // Passing an AtomicLong should return an AtomicLong with the same value
        // (the implementation creates a new instance, so we check value equality)
        AtomicLong original = new AtomicLong(5L);
        AtomicLong fromAtomic = Converter.convert2AtomicLong(original);
        assertNotNull("Result should not be null", fromAtomic);
        assertEquals("AtomicLong value should be preserved", original.get(), fromAtomic.get());
        // also verify that a new instance is created (the current implementation does this)
        assertNotSame("Implementation returns a new instance, not the original", original, fromAtomic);

        // Convert from a Long
        AtomicLong fromLong = Converter.convert2AtomicLong(Long.valueOf(10L));
        assertEquals("Long conversion failed", 10L, fromLong.get());

        // Convert from an Integer
        AtomicLong fromInt = Converter.convert2AtomicLong(Integer.valueOf(20));
        assertEquals("Integer conversion failed", 20L, fromInt.get());

        // Convert from a numeric String
        AtomicLong fromString = Converter.convert2AtomicLong("30");
        assertEquals("String conversion failed", 30L, fromString.get());

        // Invalid String should cause NumberFormatException
        try {
            Converter.convert2AtomicLong("not a number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
