package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_1_SBDTest {

    @Test
    public void testGetOptions() {
        // 1. Verify that a Converter created with a ConverterOptions instance returns a non‑null options object.
        ConverterOptions defaultOptions = new ConverterOptions() {}; // anonymous concrete subclass
        Converter defaultConverter = new Converter(defaultOptions);
        assertNotNull("Default Converter should have a non‑null options instance",
                defaultConverter.getOptions());

        // 2. Verify that a Converter created with an explicit ConverterOptions instance returns that exact instance.
        ConverterOptions customOptions = new ConverterOptions() {}; // another anonymous concrete subclass
        Converter customConverter = new Converter(customOptions);
        assertSame("Converter#getOptions() must return the same instance supplied to the constructor",
                customOptions, customConverter.getOptions());
    }
}
