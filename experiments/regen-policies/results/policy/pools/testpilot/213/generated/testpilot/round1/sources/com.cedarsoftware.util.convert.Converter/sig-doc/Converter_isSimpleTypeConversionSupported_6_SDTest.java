package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Converter_isSimpleTypeConversionSupported_6_SDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        Converter converter = new Converter();

        // Simple, supported conversions
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));

        // Simple, unsupported conversion
        assertFalse("String → UUID should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, UUID.class));

        // Array types – always false
        assertFalse("String[] → Integer[] should NOT be supported",
                converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Collection types – always false
        assertFalse("List → Set should NOT be supported",
                converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }
}
