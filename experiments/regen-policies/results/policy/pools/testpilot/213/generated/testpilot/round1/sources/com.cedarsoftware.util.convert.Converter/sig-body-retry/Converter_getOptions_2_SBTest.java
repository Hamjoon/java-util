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

        // Act: retrieve the options twice
        ConverterOptions firstCall = converter.getOptions();
        ConverterOptions secondCall = converter.getOptions();

        // Assert: the options object is never null
        assertNotNull("Converter#getOptions() should never return null", firstCall);

        // Assert: both calls return the exact same instance (reference equality)
        assertSame("Converter#getOptions() should return the same instance on subsequent calls",
                firstCall, secondCall);
    }
}
