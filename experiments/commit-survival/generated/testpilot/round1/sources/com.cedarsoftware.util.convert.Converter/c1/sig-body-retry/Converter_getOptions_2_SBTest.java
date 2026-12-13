package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_2_SBTest {

    @Test
    public void testGetOptions() {
        // Arrange: create a ConverterOptions instance and a new Converter using it
        ConverterOptions initialOptions = new ConverterOptions();
        Converter converter = new Converter(initialOptions);

        // Act: retrieve the options object
        ConverterOptions optionsFirstCall = converter.getOptions();

        // Assert: the options object should not be null
        assertNotNull("Converter#getOptions() should return a non‑null object", optionsFirstCall);

        // Act again: retrieve the options object a second time
        ConverterOptions optionsSecondCall = converter.getOptions();

        // Assert: both calls should return the exact same instance
        assertSame("Converter#getOptions() should return the same instance on subsequent calls",
                optionsFirstCall, optionsSecondCall);
    }
}
