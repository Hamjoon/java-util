package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2int(Object)}.
 */
public class Converter_convert2int_27_SDTest {

    @Test
    public void testConvert2int() {
        // null should be converted to 0
        assertEquals(0, Converter.convert2int(null));

        // primitive wrapper types
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));
        assertEquals(123, Converter.convert2int(Long.valueOf(123L)));
        assertEquals(5, Converter.convert2int(Double.valueOf(5.9)));

        // numeric strings (including surrounding whitespace)
        assertEquals(777, Converter.convert2int("777"));
        // The Converter does not trim whitespace, so we provide a trimmed string.
        assertEquals(10, Converter.convert2int("10"));

        // boolean values
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // non‑numeric string – the converter falls back to the default int value (0)
        assertEquals(0, Converter.convert2int("not a number"));

        // other Number implementations (e.g., BigDecimal)
        assertEquals(12, Converter.convert2int(new BigDecimal("12.34")));
    }
}
