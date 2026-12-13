package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_5_SDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Arrange – create a Converter instance with default options
        ConverterOptions options = new ConverterOptions();   // uses the default configuration
        Converter converter = new Converter(options);

        // Simple, supported conversions (non‑collection, non‑array)
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue("String → Double should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Double.class));

        // Simple, unsupported conversion (no built‑in conversion)
        assertFalse("String → java.util.Date should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, java.util.Date.class));

        // Array types – always unsupported for this method
        assertFalse("String[] → Integer[] should NOT be supported",
                converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Collection types – always unsupported for this method
        assertFalse("List → Set should NOT be supported",
                converter.isSimpleTypeConversionSupported(java.util.List.class, java.util.Set.class));

        // Mixed: one side array, other simple – also unsupported
        assertFalse("String[] → Integer should NOT be supported",
                converter.isSimpleTypeConversionSupported(String[].class, Integer.class));
        assertFalse("String → Integer[] should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer[].class));
    }
}
