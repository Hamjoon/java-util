package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.Future;

public class Converter_isConversionSupportedFor_7_STest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Same type conversion should be supported
        assertTrue("Conversion from String to String should be supported",
                converter.isConversionSupportedFor(String.class, String.class));

        // Simple built‑in conversions
        assertTrue("Conversion from String to Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Conversion from Integer to String should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("Conversion from Integer to Long should be supported",
                converter.isConversionSupportedFor(Integer.class, Long.class));
        assertTrue("Conversion from Boolean to String should be supported",
                converter.isConversionSupportedFor(Boolean.class, String.class));

        // A conversion that is not supported by the default Converter
        assertFalse("Conversion from Object to Future should NOT be supported",
                converter.isConversionSupportedFor(Object.class, Future.class));
    }
}
