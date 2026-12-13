package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Converter#convert2short(Object)}.
 */
public class Converter_convert2short_23_SBDTest {

    @Test
    public void testConvert2short() {
        // null should return 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Number types
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) -200, Converter.convert2short(Short.valueOf((short) -200)));
        assertEquals((short) 12, Converter.convert2short(Double.valueOf(12.9)));
        assertEquals((short) 99, Converter.convert2short(new BigDecimal("99.99")));

        // String values (no surrounding whitespace – Converter does not trim)
        assertEquals((short) 456, Converter.convert2short("456"));
        assertEquals((short) 78, Converter.convert2short("78"));

        // Boolean values
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));
    }
}
