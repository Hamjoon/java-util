package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_27_SBDTest {

    @Test
    public void testConvert2int() {
        // null should be converted to 0
        assertEquals(0, Converter.convert2int(null));

        // Integer instance should be returned unchanged
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));

        // String containing a valid integer should be parsed
        assertEquals(123, Converter.convert2int("123"));

        // Double instance should be truncated to its int value
        assertEquals(5, Converter.convert2int(Double.valueOf(5.9)));

        // Long instance should be converted correctly
        assertEquals(9999, Converter.convert2int(Long.valueOf(9999L)));
    }
}
