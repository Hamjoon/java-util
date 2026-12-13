package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupportedFor_5_SBDTest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        // Create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // 1. No conversion registered yet – should be false for any pair
        assertFalse("Conversion should not be supported before registration",
                converter.isDirectConversionSupportedFor(Integer.class, String.class));

        // 2. Register a simple conversion from Integer to String
        Convert<Integer, String> intToString = source -> source == null ? null : source.toString();
        converter.addConversion(Integer.class, String.class, intToString);

        // 3. Now the same pair should be supported
        assertTrue("Conversion should be supported after registration",
                converter.isDirectConversionSupportedFor(Integer.class, String.class));

        // 4. Primitive handling – int.class should be treated as Integer.class
        assertTrue("Primitive int should be recognized via wrapper conversion",
                converter.isDirectConversionSupportedFor(int.class, String.class));

        // 5. A completely unrelated pair should still be unsupported
        assertFalse("Unrelated conversion should remain unsupported",
                converter.isDirectConversionSupportedFor(Double.class, java.util.Date.class));
    }
}
