package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_33_STest {

    @Test
    public void testConvert2boolean() {
        // true values – strings and numeric types that the Converter treats as true
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertTrue(Converter.convert2boolean("yes"));
        assertTrue(Converter.convert2boolean("YES"));
        assertTrue(Converter.convert2boolean("1"));
        assertTrue(Converter.convert2boolean(1));
        assertTrue(Converter.convert2boolean(1L));
        assertTrue(Converter.convert2boolean(0.5));

        // false values – strings and numeric types that the Converter treats as false
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));
        assertFalse(Converter.convert2boolean("no"));
        assertFalse(Converter.convert2boolean("NO"));
        assertFalse(Converter.convert2boolean("0"));
        assertFalse(Converter.convert2boolean(0));
        assertFalse(Converter.convert2boolean(0L));
        assertFalse(Converter.convert2boolean(0.0));

        // edge / unknown cases – the Converter returns false for anything it cannot recognise
        assertFalse(Converter.convert2boolean(null));
        assertFalse(Converter.convert2boolean("maybe"));
        assertFalse(Converter.convert2boolean(""));
        // Boolean objects are not specially handled by the current implementation,
        // they are treated as unknown values and therefore resolve to false.
        assertFalse(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));
    }
}
