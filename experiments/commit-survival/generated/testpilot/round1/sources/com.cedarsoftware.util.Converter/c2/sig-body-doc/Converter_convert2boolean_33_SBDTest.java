package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convert2boolean_33_SBDTest {

    @Test
    public void testConvert2boolean() {
        // null should be false
        assertFalse(Converter.convert2boolean(null));

        // direct Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String representations (case‑insensitive)
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertTrue(Converter.convert2boolean("yes"));
        assertTrue(Converter.convert2boolean("YES"));
        assertTrue(Converter.convert2boolean("1"));
        assertTrue(Converter.convert2boolean("on"));
        assertTrue(Converter.convert2boolean("ON"));

        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));
        assertFalse(Converter.convert2boolean("no"));
        assertFalse(Converter.convert2boolean("NO"));
        assertFalse(Converter.convert2boolean("0"));
        assertFalse(Converter.convert2boolean("off"));
        assertFalse(Converter.convert2boolean("OFF"));

        // Numeric values – zero is false, any other number is true
        assertFalse(Converter.convert2boolean(0));
        assertTrue(Converter.convert2boolean(1));
        assertTrue(Converter.convert2boolean(42));
        assertTrue(Converter.convert2boolean(-7));

        // Verify using Hamcrest matcher for readability
        assertThat(Converter.convert2boolean("on"), Matchers.is(true));
        assertThat(Converter.convert2boolean("off"), Matchers.is(false));
    }
}
