package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_6_STest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Positive cases – simple conversions that the library supports
        assertTrue("String -> Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer -> String should be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue("int (primitive) -> Integer should be supported",
                converter.isSimpleTypeConversionSupported(int.class, Integer.class));
        assertTrue("Boolean -> String should be supported",
                converter.isSimpleTypeConversionSupported(Boolean.class, String.class));
        assertTrue("char -> String should be supported",
                converter.isSimpleTypeConversionSupported(char.class, String.class));
        assertTrue("String -> Boolean should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Boolean.class));

        // Negative cases – conversions that are not considered “simple”
        assertFalse("Object -> String should NOT be supported",
                converter.isSimpleTypeConversionSupported(Object.class, String.class));
        assertFalse("String -> Object should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, Object.class));
        assertFalse("String -> Thread should NOT be supported",
                converter.isSimpleTypeConversionSupported(String.class, Thread.class));
        assertFalse("Thread -> String should NOT be supported",
                converter.isSimpleTypeConversionSupported(Thread.class, String.class));
    }
}
