package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_1_SBTest {

    @Test
    public void testGetOptions() {
        // Arrange: create a fresh Converter instance
        Converter converter = new Converter();

        // Act: retrieve the options twice
        ConverterOptions firstCall = converter.getOptions();
        ConverterOptions secondCall = converter.getOptions();

        // Assert: the options object is never null
        assertNotNull("Converter#getOptions() should never return null", firstCall);

        // Assert: subsequent calls return the exact same instance (no new objects created)
        assertSame("Converter#getOptions() should return the same instance on each call",
                firstCall, secondCall);
    }
}
