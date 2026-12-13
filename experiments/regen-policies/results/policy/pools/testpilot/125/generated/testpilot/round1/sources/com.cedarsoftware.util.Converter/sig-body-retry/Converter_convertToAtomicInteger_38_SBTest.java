package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_38_SBTest {

    @Test
    public void testConvertToAtomicInteger() {
        // Integer input
        Integer intVal = 42;
        AtomicInteger fromInt = Converter.convertToAtomicInteger(intVal);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 42, fromInt.get());

        // String input (numeric)
        String strVal = "123";
        AtomicInteger fromString = Converter.convertToAtomicInteger(strVal);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match numeric String input", 123, fromString.get());

        // AtomicInteger input (should return an equal value, not necessarily the same instance)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertNotNull("Conversion from AtomicInteger should not be null", fromAtomic);
        assertEquals("AtomicInteger value should match original value", original.get(), fromAtomic.get());

        // Null input (should return null)
        AtomicInteger fromNull = Converter.convertToAtomicInteger(null);
        assertNull("Conversion from null should return null", fromNull);
    }
}
