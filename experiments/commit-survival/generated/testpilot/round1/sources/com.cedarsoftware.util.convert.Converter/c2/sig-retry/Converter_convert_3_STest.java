package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;

/**
 * Fixed test for {@link Converter}. The original test failed because {@link Converter}
 * does not have a no‑arg constructor; it requires a {@link ConverterOptions} instance.
 */
public class Converter_convert_3_STest {

    @Test
    public void testConvert() {
        // The Converter now receives a default ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // String → Integer
        Integer intResult = converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intResult);

        // Integer → String
        String strResult = converter.convert(100, String.class);
        assertEquals("100", strResult);

        // List<String> → String[]
        List<String> list = Arrays.asList("a", "b", "c");
        String[] arrayResult = converter.convert(list, String[].class);
        assertArrayEquals(new String[] { "a", "b", "c" }, arrayResult);

        // Null handling – should return null for any target type
        Object nullResult = converter.convert(null, Object.class);
        assertNull(nullResult);
    }
}
