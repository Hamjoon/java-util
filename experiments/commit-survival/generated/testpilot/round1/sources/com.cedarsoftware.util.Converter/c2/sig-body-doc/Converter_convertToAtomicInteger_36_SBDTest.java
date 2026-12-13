package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_36_SBDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicInteger(null));

        // Integer input should be converted directly
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(42));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 42, fromInt.get());

        // String numeric input should be parsed and converted
        AtomicInteger fromString = Converter.convertToAtomicInteger("123");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match parsed String input", 123, fromString.get());

        // Long input should be converted (truncated to int)
        AtomicInteger fromLong = Converter.convertToAtomicInteger(Long.valueOf(999L));
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicInteger value should match Long input", 999, fromLong.get());

        // Float input should be converted (truncated toward zero)
        AtomicInteger fromFloat = Converter.convertToAtomicInteger(Float.valueOf(7.9f));
        assertNotNull("Conversion from Float should not be null", fromFloat);
        assertEquals("AtomicInteger value should be truncated from Float input", 7, fromFloat.get());
    }
}
