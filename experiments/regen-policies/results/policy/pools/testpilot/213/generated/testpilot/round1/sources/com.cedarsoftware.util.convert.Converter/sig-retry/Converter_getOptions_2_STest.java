package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_2_STest {

    @Test
    public void testGetOptions() {
        // Create a fresh Converter instance with default options
        ConverterOptions initOptions = new ConverterOptions();
        Converter converter = new Converter(initOptions);

        // Retrieve the options object twice
        ConverterOptions optionsFirst = converter.getOptions();
        ConverterOptions optionsSecond = converter.getOptions();

        // The options object must never be null
        assertNotNull("getOptions() should never return null", optionsFirst);

        // The same instance should be returned on subsequent calls
        assertSame("Subsequent calls to getOptions() must return the same instance",
                optionsFirst, optionsSecond);

        // Changing a known option on the first reference must be reflected on the second
        // (the field 'allowStringToNumber' is a public boolean in the real library)
        boolean original = optionsFirst.allowStringToNumber;
        optionsFirst.allowStringToNumber = !original;
        assertEquals("Modifying the options via one reference must affect the other",
                optionsFirst.allowStringToNumber, optionsSecond.allowStringToNumber);
    }
}
