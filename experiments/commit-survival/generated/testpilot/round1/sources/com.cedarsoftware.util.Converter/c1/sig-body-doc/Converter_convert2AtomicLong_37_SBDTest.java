package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_37_SBDTest {

    @Test
    public void testConvert2AtomicLong() {
        // ----- null input should yield an AtomicLong with value 0 -----
        AtomicLong nullResult = Converter.convert2AtomicLong(null);
        assertNotNull("Result must not be null for null input", nullResult);
        assertEquals("AtomicLong value for null input should be 0", 0L, nullResult.get());

        // ----- non‑null input (Long) should be converted correctly -----
        Long source = 123L;
        AtomicLong converted = Converter.convert2AtomicLong(source);
        assertNotNull("Result must not be null for non‑null input", converted);
        assertEquals("AtomicLong value should match the source Long value", source.longValue(), converted.get());
    }
}
