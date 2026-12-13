package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_37_SBDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // Test null input returns null
        assertNull("Null input should return null", Converter.convertToAtomicInteger(null));

        // Test conversion from an Integer
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(42));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer input", 42, fromInt.get());

        // Test conversion from a numeric String
        AtomicInteger fromString = Converter.convertToAtomicInteger("123");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 123, fromString.get());
    }
}
