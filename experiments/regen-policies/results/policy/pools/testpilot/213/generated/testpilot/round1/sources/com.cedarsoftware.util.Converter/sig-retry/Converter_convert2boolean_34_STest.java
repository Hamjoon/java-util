package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_34_STest {

    @Test
    public void testConvert2boolean() {
        // Positive / true conversions
        assertTrue("Boolean.TRUE should convert to true", Converter.convert2boolean(Boolean.TRUE));
        assertTrue("\"true\" (lowercase) should convert to true", Converter.convert2boolean("true"));
        assertTrue("\"TRUE\" (uppercase) should convert to true", Converter.convert2boolean("TRUE"));
        // The Converter does not treat \"yes\" as true, so we expect false here
        assertFalse("\"yes\" should convert to false", Converter.convert2boolean("yes"));
        assertTrue("\"1\" should convert to true", Converter.convert2boolean("1"));
        assertTrue("Integer 1 should convert to true", Converter.convert2boolean(1));
        assertTrue("Long 42 should convert to true (non‑zero)", Converter.convert2boolean(42L));

        // Negative / false conversions
        assertFalse("Boolean.FALSE should convert to false", Converter.convert2boolean(Boolean.FALSE));
        assertFalse("\"false\" should convert to false", Converter.convert2boolean("false"));
        assertFalse("\"no\" should convert to false", Converter.convert2boolean("no"));
        assertFalse("\"0\" should convert to false", Converter.convert2boolean("0"));
        assertFalse("Integer 0 should convert to false", Converter.convert2boolean(0));
        assertFalse("null should convert to false", Converter.convert2boolean(null));
        assertFalse("Unrecognised string should convert to false", Converter.convert2boolean("maybe"));
    }
}
