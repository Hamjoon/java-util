package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_37_SBTest {

    @Test
    public void testConvert2AtomicInteger() {
        // 1. Null input should yield an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicInteger value should be 0 for null input", 0, fromNull.get());

        // 2. Integer input should be converted to an AtomicInteger with the same value
        Integer intValue = 42;
        AtomicInteger fromInteger = Converter.convert2AtomicInteger(intValue);
        assertNotNull("Result should not be null for Integer input", fromInteger);
        assertEquals("AtomicInteger value should match Integer input", intValue.intValue(), fromInteger.get());

        // 3. String numeric input should be converted to an AtomicInteger with the parsed value
        String numericString = "123";
        AtomicInteger fromString = Converter.convert2AtomicInteger(numericString);
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicInteger value should match parsed String input", Integer.parseInt(numericString), fromString.get());

        // 4. Ensure each call returns a distinct AtomicInteger instance
        AtomicInteger anotherNull = Converter.convert2AtomicInteger(null);
        assertNotSame("Each call should return a new AtomicInteger instance", fromNull, anotherNull);
    }
}
