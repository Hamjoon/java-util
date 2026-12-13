package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_2_SBDTest {

    @Test
    public void testGetOptions() {
        // Create a ConverterOptions instance to pass to the Converter constructor.
        ConverterOptions expectedOptions = new ConverterOptions();

        // Construct the Converter with the required options argument.
        Converter converter = new Converter(expectedOptions);

        // Retrieve the options object from the converter.
        ConverterOptions actualOptions = converter.getOptions();

        // The options object should never be null.
        assertNotNull("Converter#getOptions() returned null", actualOptions);

        // The returned object must be an instance of ConverterOptions.
        assertTrue("Returned object is not a ConverterOptions", actualOptions instanceof ConverterOptions);

        // Subsequent calls should return the same instance (no new object each time).
        ConverterOptions secondCall = converter.getOptions();
        assertSame("Converter#getOptions() should return the same instance on repeated calls",
                actualOptions, secondCall);

        // Additionally, the instance returned should be the same one that was supplied to the constructor.
        assertSame("Converter#getOptions() should return the instance supplied to the constructor",
                expectedOptions, actualOptions);
    }
}
