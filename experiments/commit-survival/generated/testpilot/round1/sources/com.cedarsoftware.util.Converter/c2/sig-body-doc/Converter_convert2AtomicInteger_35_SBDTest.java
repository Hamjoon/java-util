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
        assertNotNull("Result must not be null for null input", fromNull);
        assertEquals("AtomicInteger value for null input should be 0", 0, fromNull.get());

        // 2. Integer input should be converted to an AtomicInteger with the same value
        AtomicInteger fromInteger = Converter.convert2AtomicInteger(Integer.valueOf(42));
        assertNotNull("Result must not be null for Integer input", fromInteger);
        assertEquals("AtomicInteger value should match the Integer input", 42, fromInteger.get());

        // 3. String input that represents a number should be converted correctly
        AtomicInteger fromString = Converter.convert2AtomicInteger("123");
        assertNotNull("Result must not be null for String input", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 123, fromString.get());

        // 4. A numeric type that is not Integer (e.g., Long) should also be handled
        AtomicInteger fromLong = Converter.convert2AtomicInteger(Long.valueOf(7L));
        assertNotNull("Result must not be null for Long input", fromLong);
        assertEquals("AtomicInteger value should match the Long input", 7, fromLong.get());
    }
}
