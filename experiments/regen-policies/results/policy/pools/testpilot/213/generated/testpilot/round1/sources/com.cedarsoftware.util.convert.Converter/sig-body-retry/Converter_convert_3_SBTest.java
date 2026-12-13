package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class Converter_convert_3_SBTest {

    @Test
    public void testConvert() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Simple scalar conversion: String -> Integer
        Integer intObj = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intObj);

        // Primitive conversion: String -> int (wrapper is used internally)
        int primitiveInt = converter.convert("456", int.class);
        assertEquals(456, primitiveInt);

        // Null to primitive conversion should yield the default value (0 for int)
        int defaultInt = converter.convert(null, int.class);
        assertEquals(0, defaultInt);

        // Collection conversion: List -> Set (duplicates removed)
        List<String> sourceList = Arrays.asList("a", "b", "a");
        Set<String> resultSet = converter.convert(sourceList, Set.class);
        assertNotNull(resultSet);
        assertEquals(2, resultSet.size());
        assertTrue(resultSet.containsAll(Arrays.asList("a", "b")));

        // Unsupported conversion should throw IllegalArgumentException
        try {
            converter.convert(new Object(), java.time.LocalDate.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
