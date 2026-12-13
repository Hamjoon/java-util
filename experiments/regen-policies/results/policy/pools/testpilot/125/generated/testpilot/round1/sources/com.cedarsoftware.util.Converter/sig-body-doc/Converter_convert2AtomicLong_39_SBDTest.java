package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_39_SBDTest {

    @Test
    public void testConvert2AtomicLong() {
        // 1. Null input should yield an AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should never be null", fromNull);
        assertEquals("Null input must produce AtomicLong(0)", 0L, fromNull.get());

        // 2. Convert from a Long instance
        Long longValue = 123L;
        AtomicLong fromLong = Converter.convert2AtomicLong(longValue);
        assertNotNull("Conversion from Long returned null", fromLong);
        assertEquals("AtomicLong value should match Long input", 123L, fromLong.get());

        // 3. Convert from a String that represents a number
        String stringValue = "456";
        AtomicLong fromString = Converter.convert2AtomicLong(stringValue);
        assertNotNull("Conversion from String returned null", fromString);
        assertEquals("AtomicLong value should match numeric String input", 456L, fromString.get());

        // 4. Convert from an Integer instance
        Integer intValue = 78;
        AtomicLong fromInteger = Converter.convert2AtomicLong(intValue);
        assertNotNull("Conversion from Integer returned null", fromInteger);
        assertEquals("AtomicLong value should match Integer input", 78L, fromInteger.get());
    }
}
