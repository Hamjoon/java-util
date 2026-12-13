package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_34_SDTest {

    @Test
    public void testConvert2boolean() {
        // null should be false
        assertFalse(Converter.convert2boolean(null));

        // Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // Numeric values – zero is false, any other number is true
        assertTrue(Converter.convert2boolean(1));
        assertFalse(Converter.convert2boolean(0));
        assertTrue(Converter.convert2boolean(123L));
        assertFalse(Converter.convert2boolean(0L));
        assertTrue(Converter.convert2boolean(-42));

        // String values – common true/false representations (case‑insensitive)
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertTrue(Converter.convert2boolean("yes"));
        assertTrue(Converter.convert2boolean("YES"));
        assertTrue(Converter.convert2boolean("1"));
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));
        assertFalse(Converter.convert2boolean("no"));
        assertFalse(Converter.convert2boolean("NO"));
        assertFalse(Converter.convert2boolean("0"));

        // Unrecognised strings should be treated as false
        assertFalse(Converter.convert2boolean("maybe"));
        assertFalse(Converter.convert2boolean("random text"));

        // CharSequence implementations (e.g., StringBuilder) should be handled like strings
        assertTrue(Converter.convert2boolean(new StringBuilder("yes")));
        assertFalse(Converter.convert2boolean(new StringBuilder("no")));
    }
}
