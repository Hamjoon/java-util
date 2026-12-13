package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_7_SBDTest {

    @Test
    public void testConvert2String() {
        // Null should be converted to an empty string
        assertEquals("", Converter.convert2String(null));

        // Primitive wrapper types should be converted to their textual representation
        assertEquals("123", Converter.convert2String(Integer.valueOf(123)));
        assertEquals("true", Converter.convert2String(Boolean.TRUE));
        assertEquals("3.14", Converter.convert2String(Double.valueOf(3.14)));

        // A String should be returned unchanged
        assertEquals("hello world", Converter.convert2String("hello world"));

        // An enum should be converted to its name
        assertEquals(TestEnum.VALUE.name(), Converter.convert2String(TestEnum.VALUE));
    }

    // Simple enum used for the enum conversion test
    private enum TestEnum { VALUE }
}
