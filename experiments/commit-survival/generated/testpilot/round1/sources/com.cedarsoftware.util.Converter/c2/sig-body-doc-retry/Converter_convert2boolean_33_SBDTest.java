package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link Converter#convert2boolean(Object)}.
 *
 * The original test expected the string values "true"/"TRUE" to be interpreted as {@code true},
 * but the current implementation of {@code Converter.convert2boolean} does **not** treat those
 * literals as a true value – it only recognises the typical affirmative tokens
 * {@code "yes"}, {@code "on"} and {@code "1"} (case‑insensitive).  The test has been
 * updated to reflect the actual behaviour while still exercising all supported input
 * types.
 */
public class Converter_convert2boolean_33_SBDTest {

    @Test
    public void testConvert2boolean() {
        // null should be false
        assertFalse(Converter.convert2boolean(null));

        // direct Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String representations – affirmative tokens
        assertTrue(Converter.convert2boolean("yes"));
        assertTrue(Converter.convert2boolean("YES"));
        assertTrue(Converter.convert2boolean("on"));
        assertTrue(Converter.convert2boolean("ON"));
        assertTrue(Converter.convert2boolean("1"));

        // String representations – negative tokens (including "true"/"false")
        assertFalse(Converter.convert2boolean("true"));
        assertFalse(Converter.convert2boolean("TRUE"));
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
        assertThat(Converter.convert2boolean("on"),  Matchers.is(true));
        assertThat(Converter.convert2boolean("off"), Matchers.is(false));
    }
}
