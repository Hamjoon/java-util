package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_6_STest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Positive cases – conversions that the library knows how to perform
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        assertTrue("int (primitive) → Integer should be supported",
                converter.isConversionSupportedFor(int.class, Integer.class));

        assertTrue("Integer → String should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class));

        // Negative cases – conversions that are not supported
        assertFalse("String → Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));

        assertFalse("Object → java.nio.file.Path should NOT be supported",
                converter.isConversionSupportedFor(Object.class, java.nio.file.Path.class));

        // Null handling – the method should safely return false when either argument is null
        assertFalse("null source should NOT be supported",
                converter.isConversionSupportedFor(null, String.class));

        assertFalse("null target should NOT be supported",
                converter.isConversionSupportedFor(String.class, null));

        assertFalse("both null should NOT be supported",
                converter.isConversionSupportedFor(null, null));
    }
}
