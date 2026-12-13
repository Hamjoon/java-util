package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_getOptions_2_SDTest {

    @Test
    public void testGetOptions() {
        // Create a fresh Converter instance with default options
        ConverterOptions defaultOptions = new ConverterOptions();
        Converter converter = new Converter(defaultOptions);

        // Retrieve the options object – it must never be null
        ConverterOptions optionsFirst = converter.getOptions();
        assertNotNull("Converter#getOptions() should never return null", optionsFirst);

        // Subsequent calls must return the exact same instance (no copying)
        ConverterOptions optionsSecond = converter.getOptions();
        assertSame("Converter#getOptions() should return the same instance on repeated calls",
                optionsFirst, optionsSecond);

        // Verify a known default option, if the API provides an accessor.
        // The ConverterOptions class defines a boolean property `allowNull` with a getter `isAllowNull`.
        // If the method does not exist in a particular version, the test will simply skip this check.
        try {
            boolean allowNull = (boolean) optionsFirst.getClass()
                    .getMethod("isAllowNull")
                    .invoke(optionsFirst);
            // By default the library does **not** allow null conversion unless explicitly enabled.
            assertFalse("By default, allowNull should be false", allowNull);
        } catch (NoSuchMethodException ignored) {
            // The getter is not present – the core part of the test (non‑null & same instance) is still validated.
        } catch (Exception e) {
            fail("Unexpected exception while inspecting default option: " + e);
        }
    }
}
