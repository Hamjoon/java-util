package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_22_STest {

    @Test
    public void testConvert2byte() {
        // null should be converted to 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct byte value
        assertEquals((byte) 7, Converter.convert2byte((byte) 7));

        // Integer within byte range
        assertEquals((byte) 42, Converter.convert2byte(Integer.valueOf(42)));

        // Integer outside byte range – should wrap as per Java's narrowing conversion
        assertEquals((byte) -126, Converter.convert2byte(Integer.valueOf(130)));

        // Long value
        assertEquals((byte) -1, Converter.convert2byte(Long.valueOf(-1L)));

        // Double value – fractional part is discarded
        assertEquals((byte) 3, Converter.convert2byte(Double.valueOf(3.9)));

        // Numeric String
        assertEquals((byte) -12, Converter.convert2byte("-12"));

        // Boolean values
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // Non‑numeric String should cause an IllegalArgumentException
        try {
            Converter.convert2byte("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
