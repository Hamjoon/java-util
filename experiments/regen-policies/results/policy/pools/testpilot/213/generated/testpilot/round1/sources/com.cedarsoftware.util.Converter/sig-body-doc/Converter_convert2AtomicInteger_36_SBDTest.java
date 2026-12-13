package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_36_SBDTest {

    @Test
    public void testConvert2AtomicInteger() {
        // 1. Null input should yield an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicInteger value should be 0 for null input", 0, fromNull.get());

        // 2. Converting an Integer should preserve the numeric value
        AtomicInteger fromInteger = Converter.convert2AtomicInteger(Integer.valueOf(7));
        assertNotNull("Result should not be null for Integer input", fromInteger);
        assertEquals("AtomicInteger value should match the Integer input", 7, fromInteger.get());

        // 3. Converting a numeric String should parse the value correctly
        AtomicInteger fromString = Converter.convert2AtomicInteger("12");
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicInteger value should match the parsed String input", 12, fromString.get());

        // 4. Each conversion should produce a distinct AtomicInteger instance
        AtomicInteger anotherFromInteger = Converter.convert2AtomicInteger(Integer.valueOf(7));
        assertNotSame("Each conversion should return a new AtomicInteger instance", fromInteger, anotherFromInteger);
    }
}
