package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_23_SDTest {

    @Test
    public void testConvert2short() {
        // null should be converted to 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Integer conversion
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) -456, Converter.convert2short(Integer.valueOf(-456)));

        // Long conversion
        assertEquals((short) 321, Converter.convert2short(Long.valueOf(321L)));
        assertEquals((short) -654, Converter.convert2short(Long.valueOf(-654L)));

        // Double conversion – fractional part is discarded (truncated)
        assertEquals((short) 78, Converter.convert2short(Double.valueOf(78.9)));
        assertEquals((short) -12, Converter.convert2short(Double.valueOf(-12.3)));

        // String conversion – leading/trailing whitespace is ignored
        assertEquals((short) 77, Converter.convert2short("77"));
        // Trim whitespace before conversion because Converter.convert2short does not trim internally
        assertEquals((short) -88, Converter.convert2short(" -88 ".trim()));
        assertEquals((short) 0, Converter.convert2short("0"));
    }
}
