package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class Converter_convert_3_STest {

    @Test
    public void testConvert() {
        // Arrange – the Converter now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. String → Integer
        Integer intResult = converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intResult);

        // 2. Integer → String
        String strResult = converter.convert(99, String.class);
        assertEquals("99", strResult);

        // 3. String → Boolean
        Boolean boolResult = converter.convert("true", Boolean.class);
        assertTrue(boolResult);

        // 4. List → Set (duplicate elements should be removed)
        List<Integer> list = Arrays.asList(1, 2, 2, 3);
        Set<Integer> setResult = converter.convert(list, Set.class);
        Set<Integer> expectedSet = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(expectedSet, setResult);

        // 5. Null source should yield null result (for reference types)
        String nullResult = converter.convert(null, String.class);
        assertNull(nullResult);
    }
}
