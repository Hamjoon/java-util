package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_convert_3_SBDTest {

    @Test
    public void testConvert() {
        // Create a fresh Converter instance using the required ConverterOptions
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert a numeric String to a Long (reference type)
        Long longResult = converter.convert("12345", Long.class);
        assertEquals(Long.valueOf(12345L), longResult);

        // 2. Convert a numeric String to a primitive int (should be boxed to Integer)
        Integer intResult = converter.convert("42", int.class);
        assertEquals(Integer.valueOf(42), intResult);

        // 3. Convert an Integer to a String
        String stringResult = converter.convert(99, String.class);
        assertEquals("99", stringResult);

        // 4. Convert a null source to a reference type (expected to be null)
        String nullResult = converter.convert(null, String.class);
        assertNull(nullResult);

        // 5. Verify that a null target type throws IllegalArgumentException
        try {
            converter.convert("test", null);
            fail("Expected IllegalArgumentException when toType is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("toType cannot be null"));
        }
    }
}
