package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_6_SBTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Known supported conversion: String -> Integer
        assertTrue("String should be convertible to Integer",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // Primitive to wrapper conversion should be supported (int -> Integer)
        assertTrue("int primitive should be convertible to Integer wrapper",
                converter.isConversionSupportedFor(int.class, Integer.class));

        // An obviously unsupported conversion: String -> Thread
        assertFalse("String should NOT be convertible to Thread",
                converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
