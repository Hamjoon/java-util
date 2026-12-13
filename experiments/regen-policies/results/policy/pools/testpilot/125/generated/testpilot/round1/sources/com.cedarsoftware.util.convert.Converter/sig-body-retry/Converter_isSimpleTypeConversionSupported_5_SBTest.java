package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class Converter_isSimpleTypeConversionSupported_5_SBTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Direct simple conversion: String -> Integer is supported
        assertTrue("String to Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Special case: Number source is treated as Long target conversion
        assertTrue("Number to Long (special case) should be supported",
                converter.isSimpleTypeConversionSupported(Number.class, Long.class));

        // Array types are not considered simple type conversions
        assertFalse("int[] to String should NOT be supported",
                converter.isSimpleTypeConversionSupported(int[].class, String.class));

        // Collection types are not considered simple type conversions
        assertFalse("ArrayList to String should NOT be supported (source is a collection)",
                converter.isSimpleTypeConversionSupported(ArrayList.class, String.class));
    }
}
