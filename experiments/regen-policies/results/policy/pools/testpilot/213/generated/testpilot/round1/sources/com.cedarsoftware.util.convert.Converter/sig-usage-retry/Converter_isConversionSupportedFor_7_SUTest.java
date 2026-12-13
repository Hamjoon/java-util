package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // direct, well‑known conversion
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // inheritance chain: String → Integer (supported) and Integer extends Number
        assertTrue("String → Number should be supported via inheritance chain",
                converter.isConversionSupportedFor(String.class, Number.class));

        // reverse conversion (Integer → String) is also supported
        assertTrue("Integer → String should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class));

        // simple JDK type conversion (String → Date) is built‑in
        assertTrue("String → Date should be supported as a simple type conversion",
                converter.isConversionSupportedFor(String.class, Date.class));

        // a conversion that is not defined should return false
        assertFalse("String → Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
