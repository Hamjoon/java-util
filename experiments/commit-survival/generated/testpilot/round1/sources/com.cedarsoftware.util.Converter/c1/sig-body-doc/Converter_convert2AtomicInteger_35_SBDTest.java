package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_35_SBDTest {

    @Test
    public void testConvert2AtomicInteger() {
        // 1. Null input should yield an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicInteger value should be 0 for null input", 0, fromNull.get());

        // 2. Integer input should be converted to an AtomicInteger with the same value
        AtomicInteger fromInt = Converter.convert2AtomicInteger(Integer.valueOf(42));
        assertNotNull("Result should not be null for Integer input", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 42, fromInt.get());

        // 3. String numeric input should be parsed and converted correctly
        AtomicInteger fromString = Converter.convert2AtomicInteger("123");
        assertNotNull("Result should not be null for numeric String input", fromString);
        assertEquals("AtomicInteger value should match numeric String input", 123, fromString.get());

        // 4. Non‑numeric String input should cause a conversion failure (runtime exception)
        try {
            Converter.convert2AtomicInteger("not-a-number");
            fail("Expected an exception when converting a non‑numeric String to AtomicInteger");
        } catch (Exception ignored) {
            // Expected path – any exception indicates the conversion failed as intended
        }
    }
}
