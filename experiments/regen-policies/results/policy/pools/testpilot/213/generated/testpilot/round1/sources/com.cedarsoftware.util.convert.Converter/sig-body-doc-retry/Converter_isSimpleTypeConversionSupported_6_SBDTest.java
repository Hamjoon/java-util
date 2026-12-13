package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.ArrayList;

public class Converter_isSimpleTypeConversionSupported_6_SBDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Arrange – create a fresh Converter instance using default options
        Converter converter = new Converter(new ConverterOptions());

        // 1. Simple, supported conversion: String → Integer
        assertTrue("String should be convertible to Integer",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // 2. Simple, unsupported conversion: String → java.util.Date (no built‑in converter)
        assertFalse("String should NOT be convertible to java.util.Date",
                converter.isSimpleTypeConversionSupported(String.class, java.util.Date.class));

        // 3. Array types are explicitly excluded
        assertFalse("Array conversion should be rejected",
                converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // 4. Collection types are explicitly excluded
        assertFalse("Collection conversion should be rejected",
                converter.isSimpleTypeConversionSupported(List.class, ArrayList.class));

        // 5. Number → Long (special case handling for Number source)
        assertTrue("Number should be convertible to Long via the special case",
                converter.isSimpleTypeConversionSupported(Number.class, Long.class));
    }
}
