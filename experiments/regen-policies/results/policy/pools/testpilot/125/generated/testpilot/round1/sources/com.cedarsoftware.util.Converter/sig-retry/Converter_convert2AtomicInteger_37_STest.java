package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_37_STest {

    @Test
    public void testConvert2AtomicInteger() {
        // Integer input
        AtomicInteger fromInt = Converter.convert2AtomicInteger(123);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 123, fromInt.get());

        // String input (numeric)
        AtomicInteger fromString = Converter.convert2AtomicInteger("456");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match parsed String input", 456, fromString.get());

        // Long input (should be narrowed to int)
        AtomicInteger fromLong = Converter.convert2AtomicInteger(789L);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicInteger value should match Long input narrowed to int", 789, fromLong.get());

        // Null input should return an AtomicInteger with value 0 (as per current implementation)
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Conversion from null should not be null", fromNull);
        assertEquals("AtomicInteger value for null input should be 0", 0, fromNull.get());
    }
}
