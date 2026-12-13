package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Converter.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_getOptions_1_STest {

    @Test
    public void testGetOptions() {
        // Arrange: create a fresh Converter instance
        Converter converter = new Converter();

        // Act: retrieve the options twice
        ConverterOptions options1 = converter.getOptions();
        ConverterOptions options2 = converter.getOptions();

        // Assert: both calls return a non‑null object
        assertNotNull("First call to getOptions() should not return null", options1);
        assertNotNull("Second call to getOptions() should not return null", options2);

        // Assert: each call returns a distinct instance (options are not shared)
        assertNotSame("Consecutive calls to getOptions() should return different instances",
                options1, options2);
    }
}
