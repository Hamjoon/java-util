package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_39_SDTest {

    @Test
    public void testConvert2AtomicLong() {
        // null should give an AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicLong value for null input should be 0", 0L, fromNull.get());

        // Long instance
        AtomicLong fromLong = Converter.convert2AtomicLong(Long.valueOf(123L));
        assertEquals("AtomicLong value for Long input should be 123", 123L, fromLong.get());

        // Integer instance
        AtomicLong fromInt = Converter.convert2AtomicLong(Integer.valueOf(45));
        assertEquals("AtomicLong value for Integer input should be 45", 45L, fromInt.get());

        // String containing a valid number
        AtomicLong fromString = Converter.convert2AtomicLong("6789");
        assertEquals("AtomicLong value for numeric String input should be 6789", 6789L, fromString.get());

        // String that cannot be parsed should throw NumberFormatException
        try {
            Converter.convert2AtomicLong("not-a-number");
            fail("Expected NumberFormatException for non‑numeric String");
        } catch (NumberFormatException ignored) {
            // expected outcome
        }
    }
}
