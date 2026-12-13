package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_37_SBTest {

    @Test
    public void testConvert2AtomicLong() {
        // Test null input returns an AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should never be null", fromNull);
        assertEquals("Null input should produce AtomicLong(0)", 0L, fromNull.get());

        // Test conversion from a Long instance
        Long longValue = 123L;
        AtomicLong fromLong = Converter.convert2AtomicLong(longValue);
        assertNotNull("Result should never be null", fromLong);
        assertEquals("Long input should be converted to matching AtomicLong", 123L, fromLong.get());

        // Test conversion from a numeric String
        String numericString = "456";
        AtomicLong fromString = Converter.convert2AtomicLong(numericString);
        assertNotNull("Result should never be null", fromString);
        assertEquals("String numeric input should be converted to matching AtomicLong", 456L, fromString.get());
    }
}
