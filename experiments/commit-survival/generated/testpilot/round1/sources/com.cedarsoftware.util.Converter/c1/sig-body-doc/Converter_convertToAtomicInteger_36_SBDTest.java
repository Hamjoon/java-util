package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_36_SBDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // Null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicInteger(null));

        // Integer input
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(42));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 42, fromInt.get());

        // String numeric input
        AtomicInteger fromString = Converter.convertToAtomicInteger("123");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match numeric String input", 123, fromString.get());

        // AtomicInteger input (should be returned unchanged in value)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertNotNull("Conversion from AtomicInteger should not be null", fromAtomic);
        assertEquals("AtomicInteger value should be preserved", 7, fromAtomic.get());
        // Ensure a new instance is returned (Converter may create a new one)
        assertNotSame("Result should not be the same instance as the input", original, fromAtomic);
    }
}
