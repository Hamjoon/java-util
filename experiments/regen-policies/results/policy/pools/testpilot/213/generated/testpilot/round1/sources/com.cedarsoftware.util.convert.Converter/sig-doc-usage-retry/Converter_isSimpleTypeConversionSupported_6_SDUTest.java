package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_6_SDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Arrange – the Converter requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Simple type conversions that are known to be supported by the default Converter
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("String → Long should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Long.class));
        assertTrue("String → BigDecimal should be supported",
                converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));

        // Conversions that are NOT simple type conversions
        // 1. Target type is not a simple built‑in conversion
        assertFalse("String → Object should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(String.class, Object.class));

        // 2. Source or target is an array (arrays are excluded from simple type conversion)
        assertFalse("String[] → Integer should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(String[].class, Integer.class));

        // 3. Source or target is a collection (collections are excluded from simple type conversion)
        assertFalse("List → Set should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }
}
