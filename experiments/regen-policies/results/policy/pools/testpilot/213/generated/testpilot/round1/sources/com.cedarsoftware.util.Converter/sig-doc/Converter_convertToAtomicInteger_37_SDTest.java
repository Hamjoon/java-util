package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_37_SDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // Null input should return null
        assertNull("Null input should return null", Converter.convertToAtomicInteger(null));

        // Integer input
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(42));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 42, fromInt.get());

        // Long input
        AtomicInteger fromLong = Converter.convertToAtomicInteger(Long.valueOf(123L));
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicInteger value should match Long input", 123, fromLong.get());

        // String numeric input
        AtomicInteger fromString = Converter.convertToAtomicInteger("256");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match numeric String input", 256, fromString.get());

        // Double input (should be truncated to int)
        AtomicInteger fromDouble = Converter.convertToAtomicInteger(Double.valueOf(7.9));
        assertNotNull("Conversion from Double should not be null", fromDouble);
        assertEquals("AtomicInteger value should be truncated from Double input", 7, fromDouble.get());

        // Boolean true should become 1, false should become 0 (if supported)
        AtomicInteger fromTrue = Converter.convertToAtomicInteger(Boolean.TRUE);
        assertNotNull("Conversion from Boolean TRUE should not be null", fromTrue);
        assertEquals("AtomicInteger value for Boolean TRUE should be 1", 1, fromTrue.get());

        AtomicInteger fromFalse = Converter.convertToAtomicInteger(Boolean.FALSE);
        assertNotNull("Conversion from Boolean FALSE should not be null", fromFalse);
        assertEquals("AtomicInteger value for Boolean FALSE should be 0", 0, fromFalse.get());

        // Invalid String should throw an exception
        try {
            Converter.convertToAtomicInteger("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric String");
        } catch (IllegalArgumentException | NumberFormatException e) {
            // Expected path
        }
    }
}
