package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_38_SBDTest {

    @Test
    public void testConvert2AtomicLong() {
        // 1. Null input should yield an AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should never be null", fromNull);
        assertEquals("Null input must produce AtomicLong(0)", 0L, fromNull.get());

        // 2. Long input should be converted unchanged
        AtomicLong fromLong = Converter.convert2AtomicLong(Long.valueOf(123L));
        assertEquals("Long input not converted correctly", 123L, fromLong.get());

        // 3. Integer input should be converted to the same numeric value
        AtomicLong fromInt = Converter.convert2AtomicLong(Integer.valueOf(456));
        assertEquals("Integer input not converted correctly", 456L, fromInt.get());

        // 4. String containing a number should be parsed to the corresponding long value
        AtomicLong fromString = Converter.convert2AtomicLong("789");
        assertEquals("String numeric input not converted correctly", 789L, fromString.get());

        // 5. Verify that a non‑numeric string throws a conversion exception
        try {
            Converter.convert2AtomicLong("not-a-number");
            fail("Expected a conversion exception for non‑numeric string");
        } catch (Exception e) {
            // The exact exception type may vary (e.g., ConvertException), but any exception is acceptable
            assertTrue("Exception should be related to conversion", e.getMessage().toLowerCase().contains("cannot"));
        }
    }
}
