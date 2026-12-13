package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class Converter_convert_3_STest {

    @Test
    public void testConvert() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // String → Integer
        Integer intResult = converter.convert("456", Integer.class);
        assertEquals(Integer.valueOf(456), intResult);

        // Integer → String
        String strResult = converter.convert(789, String.class);
        assertEquals("789", strResult);

        // List → Set (duplicate elements should be removed)
        List<String> list = Arrays.asList("a", "b", "a");
        @SuppressWarnings("unchecked")
        Set<String> setResult = converter.convert(list, Set.class);
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), setResult);

        // Null source should yield null result (regardless of target type)
        assertNull(converter.convert(null, String.class));

        // Converting an object to its own type should return the same instance
        String original = "test";
        String same = converter.convert(original, String.class);
        assertSame(original, same);
    }
}
