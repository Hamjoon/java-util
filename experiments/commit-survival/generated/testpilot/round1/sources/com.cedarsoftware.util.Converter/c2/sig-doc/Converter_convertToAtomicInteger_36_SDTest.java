package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_36_SDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicInteger(null));

        // 2. Direct Integer input
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(42));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 42, fromInt.get());

        // 3. Long input (should be narrowed to int)
        AtomicInteger fromLong = Converter.convertToAtomicInteger(Long.valueOf(123L));
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicInteger value should match Long input", 123, fromLong.get());

        // 4. String numeric input
        AtomicInteger fromString = Converter.convertToAtomicInteger("256");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match numeric String input", 256, fromString.get());

        // 5. Boolean true should be converted to 1, false to 0 (as per typical conversion rules)
        AtomicInteger fromTrue = Converter.convertToAtomicInteger(Boolean.TRUE);
        assertNotNull("Conversion from Boolean.TRUE should not be null", fromTrue);
        assertEquals("AtomicInteger value for Boolean.TRUE should be 1", 1, fromTrue.get());

        AtomicInteger fromFalse = Converter.convertToAtomicInteger(Boolean.FALSE);
        assertNotNull("Conversion from Boolean.FALSE should not be null", fromFalse);
        assertEquals("AtomicInteger value for Boolean.FALSE should be 0", 0, fromFalse.get());

        // 6. Non‑numeric String should throw an IllegalArgumentException
        try {
            Converter.convertToAtomicInteger("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric String");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
