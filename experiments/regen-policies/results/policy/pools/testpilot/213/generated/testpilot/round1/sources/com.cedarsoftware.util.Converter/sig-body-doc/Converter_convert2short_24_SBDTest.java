package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_24_SBDTest {

    @Test
    public void testConvert2short() {
        // null should return 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Integer conversion
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));

        // Long conversion (negative value)
        assertEquals((short) -123, Converter.convert2short(Long.valueOf(-123L)));

        // Double conversion (fractional part is truncated)
        assertEquals((short) 123, Converter.convert2short(Double.valueOf(123.99)));

        // String conversion (numeric string)
        assertEquals((short) 456, Converter.convert2short("456"));

        // Boolean conversion: true -> 1, false -> 0
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // Overflow handling: values outside short range are truncated to lower 16 bits
        // 40000 = 0x9C40 -> lower 16 bits = 0x9C40 = -25536 as a signed short
        assertEquals((short) -25536, Converter.convert2short(Integer.valueOf(40000)));
    }
}
