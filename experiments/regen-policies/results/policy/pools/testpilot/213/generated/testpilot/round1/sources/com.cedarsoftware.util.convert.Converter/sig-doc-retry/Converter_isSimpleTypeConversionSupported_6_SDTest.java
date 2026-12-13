package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Test that verifies the behaviour of {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 * The original test failed because {@link Converter} no longer has a no‑arg constructor – it now
 * requires a {@link ConverterOptions} instance.  Supplying a default {@code ConverterOptions}
 * instance restores the intended behaviour.
 */
public class Converter_isSimpleTypeConversionSupported_6_SDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter now requires a ConverterOptions object; an empty/default instance is sufficient.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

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
