package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convert_3_SBDTest {

    @Test
    public void testConvert() {
        // The Converter now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Simple conversion: String -> Long
        Long longResult = converter.convert("123", Long.class);
        assertEquals(Long.valueOf(123L), longResult);

        // Primitive target conversion: Double -> int (primitive)
        int intResult = converter.convert(45.6, int.class);
        assertEquals(45, intResult);

        // Unsupported conversion should throw IllegalArgumentException
        try {
            converter.convert(new Object(), String.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unsupported conversion"));
        }

        // Null toType should throw IllegalArgumentException with specific message
        try {
            converter.convert("test", null);
            fail("Expected IllegalArgumentException for null toType");
        } catch (IllegalArgumentException e) {
            assertEquals("toType cannot be null", e.getMessage());
        }
    }
}
