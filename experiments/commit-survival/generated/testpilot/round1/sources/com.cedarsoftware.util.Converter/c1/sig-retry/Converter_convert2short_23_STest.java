package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert2short(Object)}.
 */
public class Converter_convert2short_23_STest {

    @Test
    public void testConvert2short() {
        // null should be converted to the default short value (0)
        assertThat(Converter.convert2short(null), is((short) 0));

        // Numbers are cast/truncated to short
        assertThat(Converter.convert2short(12345), is((short) 12345));
        assertThat(Converter.convert2short(12345L), is((short) 12345));
        assertThat(Converter.convert2short(12.34f), is((short) 12));
        assertThat(Converter.convert2short(12.99d), is((short) 12));

        // Boolean values: true → 1, false → 0
        assertThat(Converter.convert2short(Boolean.TRUE), is((short) 1));
        assertThat(Converter.convert2short(Boolean.FALSE), is((short) 0));

        // Strings that represent numbers are parsed
        assertThat(Converter.convert2short("7"), is((short) 7));
        assertThat(Converter.convert2short("-15"), is((short) -15));

        // Strings with surrounding whitespace are *not* trimmed by the current implementation
        // and therefore throw an IllegalArgumentException.
        try {
            Converter.convert2short("  42  ");
            fail("Expected IllegalArgumentException for whitespace‑surrounded string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Strings that cannot be parsed also throw IllegalArgumentException
        try {
            Converter.convert2short("abc");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        try {
            Converter.convert2short("12.34");
            fail("Expected IllegalArgumentException for decimal string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Objects that are not directly convertible return the default short value (0)
        Object nonConvertible = new Object();
        assertThat(Converter.convert2short(nonConvertible), is((short) 0));
    }
}
