package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_5_STest {

    // Simple enum used for conversion tests
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class does not have a no‑arg constructor; it requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();          // default options are sufficient for this test
        Converter converter = new Converter(options);

        // Positive cases – conversions that the Cedar Converter supports out‑of‑the‑box
        assertTrue("Integer → String should be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));

        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        assertTrue("int → long (primitive widening) should be supported",
                converter.isSimpleTypeConversionSupported(int.class, long.class));

        assertTrue("Boolean → String should be supported",
                converter.isSimpleTypeConversionSupported(Boolean.class, String.class));

        assertTrue("String → Boolean should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Boolean.class));

        assertTrue("Enum → String should be supported",
                converter.isSimpleTypeConversionSupported(SampleEnum.class, String.class));

        assertTrue("String → Enum should be supported",
                converter.isSimpleTypeConversionSupported(String.class, SampleEnum.class));

        // Negative case – a conversion that is not considered a simple type conversion
        assertFalse("HashMap → String should NOT be supported as a simple conversion",
                converter.isSimpleTypeConversionSupported(HashMap.class, String.class));
    }
}
