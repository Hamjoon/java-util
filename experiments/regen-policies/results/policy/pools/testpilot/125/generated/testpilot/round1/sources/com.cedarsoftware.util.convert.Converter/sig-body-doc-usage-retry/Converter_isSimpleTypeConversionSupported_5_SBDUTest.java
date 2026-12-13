package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_5_SBDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Converter requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Simple, supported conversion (String → Integer)
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // 2. Simple, unsupported conversion (String → Date – not a built‑in simple conversion)
        assertFalse("String → Date should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(String.class, Date.class));

        // 3. Array types are never considered simple type conversions
        assertFalse("Array source should return false",
                converter.isSimpleTypeConversionSupported(String[].class, Integer.class));
        assertFalse("Array target should return false",
                converter.isSimpleTypeConversionSupported(String.class, Integer[].class));

        // 4. Collection types are never considered simple type conversions
        assertFalse("Collection source should return false",
                converter.isSimpleTypeConversionSupported(List.class, Set.class));
        assertFalse("Collection target should return false",
                converter.isSimpleTypeConversionSupported(String.class, Set.class));

        // 5. Special case: Number as source – delegates to Long → target conversion.
        // Long → BigDecimal is a known supported conversion, therefore Number → BigDecimal must be true.
        assertTrue("Number → BigDecimal should be supported via the Number special case",
                converter.isSimpleTypeConversionSupported(Number.class, BigDecimal.class));
    }
}
