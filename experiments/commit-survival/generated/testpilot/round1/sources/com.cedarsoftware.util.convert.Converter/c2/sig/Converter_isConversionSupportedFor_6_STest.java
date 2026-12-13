package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_6_STest {

    @Test
    public void testIsConversionSupportedFor() {
        Converter converter = new Converter();

        // Positive cases – conversions that the default Converter knows how to perform
        assertTrue("Integer → String should be supported", converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("String → Integer should be supported", converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("int (primitive) → Integer should be supported", converter.isConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer → int (primitive) should be supported", converter.isConversionSupportedFor(Integer.class, int.class));

        // Negative case – a type that has no registered converter
        class Dummy {}
        assertFalse("Dummy → Integer should NOT be supported", converter.isConversionSupportedFor(Dummy.class, Integer.class));
    }
}
