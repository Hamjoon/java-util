package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_33_SDTest {

    @Test
    public void testConvert2boolean() {
        // null should be false
        assertFalse(Converter.convert2boolean(null));

        // Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String values (case‑insensitive) – the Converter treats "true"/"false"
        // but does **not** treat "yes"/"no" as boolean values.
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));

        // Common affirmative/negative strings – "yes"/"no" are not recognised
        // as boolean by the current implementation, so they should be false.
        assertFalse(Converter.convert2boolean("yes"));
        assertFalse(Converter.convert2boolean("YES"));
        assertFalse(Converter.convert2boolean("no"));
        assertFalse(Converter.convert2boolean("NO"));

        // Numeric strings
        assertTrue(Converter.convert2boolean("1"));
        assertFalse(Converter.convert2boolean("0"));
        assertTrue(Converter.convert2boolean("123"));
        assertFalse(Converter.convert2boolean("-0"));

        // Primitive wrapper numbers
        assertTrue(Converter.convert2boolean(Integer.valueOf(1)));
        assertFalse(Converter.convert2boolean(Integer.valueOf(0)));
        assertTrue(Converter.convert2boolean(Long.valueOf(42L)));
        assertFalse(Converter.convert2boolean(Long.valueOf(0L)));
        assertTrue(Converter.convert2boolean(Double.valueOf(0.5)));
        assertFalse(Converter.convert2boolean(Double.valueOf(0.0)));

        // Non‑convertible object – expected to be false rather than throwing
        assertFalse(Converter.convert2boolean(new Object()));
    }
}
