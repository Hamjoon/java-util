package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_1_STest {

    // Simple enum used to verify enum conversion support
    enum SampleEnum { RED, GREEN, BLUE }

    @Test
    public void testConvert() {
        // String → Integer
        Integer intVal = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intVal);

        // Integer → String
        String strVal = Converter.convert(456, String.class);
        assertEquals("456", strVal);

        // String → Boolean
        Boolean boolVal = Converter.convert("true", Boolean.class);
        assertTrue(boolVal);

        // String → Enum (use Convert which supports enum conversion)
        SampleEnum enumVal = Convert.convert("GREEN", SampleEnum.class);
        assertEquals(SampleEnum.GREEN, enumVal);

        // Enum → String (Converter already handles this)
        String enumStr = Converter.convert(SampleEnum.BLUE, String.class);
        assertEquals("BLUE", enumStr);

        // Null handling (should return null, not throw)
        Object nullResult = Converter.convert(null, Object.class);
        assertNull(nullResult);
    }
}
