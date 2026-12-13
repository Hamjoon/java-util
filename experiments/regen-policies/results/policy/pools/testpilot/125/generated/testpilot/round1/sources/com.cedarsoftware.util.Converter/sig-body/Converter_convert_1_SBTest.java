package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // String → Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // Integer → String
        String strResult = Converter.convert(456, String.class);
        assertEquals("456", strResult);

        // String → Boolean (case‑insensitive)
        Boolean boolResultTrue = Converter.convert("TrUe", Boolean.class);
        assertEquals(Boolean.TRUE, boolResultTrue);
        Boolean boolResultFalse = Converter.convert("false", Boolean.class);
        assertEquals(Boolean.FALSE, boolResultFalse);

        // Boolean → String
        String boolToStr = Converter.convert(Boolean.FALSE, String.class);
        assertEquals("false", boolToStr);

        // Null handling – converting null should yield null for reference types
        assertNull(Converter.convert(null, String.class));
        assertNull(Converter.convert(null, Integer.class));

        // Verify that converting an already‑compatible type returns the same instance
        String original = "already a string";
        String same = Converter.convert(original, String.class);
        assertSame(original, same);
    }
}
