package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_2_SBDTest {

    @Test
    public void testGetOptions() {
        // Create a new Converter instance using the default constructor.
        Converter converter = new Converter();

        // Retrieve the options object.
        ConverterOptions options = converter.getOptions();

        // The options object should never be null.
        assertNotNull("Converter#getOptions() returned null", options);

        // The returned object must be an instance of ConverterOptions.
        assertTrue("Returned object is not a ConverterOptions", options instanceof ConverterOptions);

        // Subsequent calls should return the same instance (no new object each time).
        ConverterOptions secondCall = converter.getOptions();
        assertSame("Converter#getOptions() should return the same instance on repeated calls", options, secondCall);
    }
}
