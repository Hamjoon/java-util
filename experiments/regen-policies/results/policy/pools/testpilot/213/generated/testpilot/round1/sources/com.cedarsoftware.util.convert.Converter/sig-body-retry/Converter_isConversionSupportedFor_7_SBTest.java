package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the array‑to‑array conversion logic of {@link Converter#isConversionSupportedFor(Class, Class)}.
 *
 * <ul>
 *   <li>Integer[] → Number[] should be supported because Integer → Number is supported via inheritance.</li>
 *   <li>Dummy[]   → Integer[] should be unsupported because there is no conversion from {@code Dummy} to {@code Integer}.</li>
 * </ul>
 */
public class Converter_isConversionSupportedFor_7_SBTest {

    /** Simple class with no registered converters – used to verify a negative case. */
    private static final class Dummy {
        // intentionally empty
    }

    @Test
    public void testIsConversionSupportedFor() {
        // The library’s Converter can be instantiated directly (it has a public no‑arg constructor).
        Converter converter = new Converter();

        // Positive case – component conversion (Integer → Number) is supported, therefore the array conversion is supported.
        boolean supported = converter.isConversionSupportedFor(Integer[].class, Number[].class);
        assertTrue("Array conversion should be supported when component conversion is supported", supported);

        // Negative case – there is no conversion path from Dummy to Integer, so the array conversion must be reported as unsupported.
        boolean unsupported = converter.isConversionSupportedFor(Dummy[].class, Integer[].class);
        assertFalse("Array conversion should be unsupported when component conversion is not supported", unsupported);
    }
}
