package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_33_SBTest {

    @Test
    public void testConvert2boolean() {
        // null should be treated as false
        assertFalse("null should convert to false", Converter.convert2boolean(null));

        // Direct Boolean values
        assertTrue("Boolean.TRUE should convert to true", Converter.convert2boolean(Boolean.TRUE));
        assertFalse("Boolean.FALSE should convert to false", Converter.convert2boolean(Boolean.FALSE));

        // String representations (case‑insensitive)
        assertTrue("String \"true\" should convert to true", Converter.convert2boolean("true"));
        assertTrue("String \"TRUE\" should convert to true", Converter.convert2boolean("TRUE"));
        assertFalse("String \"false\" should convert to false", Converter.convert2boolean("false"));
        assertFalse("String \"FALSE\" should convert to false", Converter.convert2boolean("FALSE"));

        // Numeric values – non‑zero is true, zero is false
        assertTrue("Integer 1 should convert to true", Converter.convert2boolean(1));
        assertTrue("Long 123L should convert to true", Converter.convert2boolean(123L));
        assertFalse("Integer 0 should convert to false", Converter.convert2boolean(0));
        assertFalse("Long 0L should convert to false", Converter.convert2boolean(0L));
    }
}
