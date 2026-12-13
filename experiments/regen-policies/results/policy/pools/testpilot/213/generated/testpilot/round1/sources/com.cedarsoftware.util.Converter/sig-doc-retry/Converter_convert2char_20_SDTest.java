package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert2char(Object)}.
 */
public class Converter_convert2char_20_SDTest {

    @Test
    public void testConvert2char() {
        // null input should return the null character
        assertEquals('\0', Converter.convert2char(null));

        // Character instance should be returned unchanged
        assertEquals('z', Converter.convert2char(Character.valueOf('z')));

        // Single‑character String should be converted to that char
        assertEquals('b', Converter.convert2char("b"));

        // Numeric value should be cast to char (e.g., 65 -> 'A')
        assertEquals('A', Converter.convert2char(Integer.valueOf(65)));

        // Empty String is treated as a null/empty value and should return the null character
        assertEquals('\0', Converter.convert2char(""));
    }
}
