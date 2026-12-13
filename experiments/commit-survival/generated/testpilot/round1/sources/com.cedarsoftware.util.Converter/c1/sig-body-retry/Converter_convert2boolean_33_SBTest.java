package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_33_SBTest {

    @Test
    public void testConvert2boolean() {
        // null should be false
        assertFalse("null should convert to false", Converter.convert2boolean(null));

        // Boolean values
        assertTrue("Boolean.TRUE should convert to true", Converter.convert2boolean(Boolean.TRUE));
        assertFalse("Boolean.FALSE should convert to false", Converter.convert2boolean(Boolean.FALSE));

        // String values (case‑insensitive)
        assertTrue("String \"true\" should convert to true", Converter.convert2boolean("true"));
        assertTrue("String \"TRUE\" should convert to true", Converter.convert2boolean("TRUE"));
        // The current implementation does **not** treat \"yes\" as true, so we expect false here.
        assertFalse("String \"yes\" should convert to false (per current implementation)", Converter.convert2boolean("yes"));
        assertTrue("String \"1\" should convert to true", Converter.convert2boolean("1"));
        assertFalse("String \"false\" should convert to false", Converter.convert2boolean("false"));
        assertFalse("String \"FALSE\" should convert to false", Converter.convert2boolean("FALSE"));
        assertFalse("String \"no\" should convert to false", Converter.convert2boolean("no"));
        assertFalse("String \"0\" should convert to false", Converter.convert2boolean("0"));

        // Numeric values
        assertTrue("Integer 1 should convert to true", Converter.convert2boolean(1));
        assertTrue("Long 1L should convert to true", Converter.convert2boolean(1L));
        assertTrue("Double 0.5 should convert to true", Converter.convert2boolean(0.5));
        assertFalse("Integer 0 should convert to false", Converter.convert2boolean(0));
        assertFalse("Long 0L should convert to false", Converter.convert2boolean(0L));
        assertFalse("Double 0.0 should convert to false", Converter.convert2boolean(0.0));
    }
}
