package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_2_STest {

    @Test
    public void testIsConversionSupportedFor() {
        // ----- Positive cases – conversions that the library is known to support -----
        // Primitive ↔ Wrapper
        assertTrue("int → Integer should be supported",
                Converter.isConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer → int should be supported",
                Converter.isConversionSupportedFor(Integer.class, int.class));

        // Number ↔ String
        assertTrue("Integer → String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Boolean ↔ String
        assertTrue("Boolean → String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));
        assertTrue("String → Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));

        // Date ↔ String (common conversion path)
        assertTrue("Date → String should be supported",
                Converter.isConversionSupportedFor(Date.class, String.class));
        assertTrue("String → Date should be supported",
                Converter.isConversionSupportedFor(String.class, Date.class));

        // ----- Negative cases – conversions that the library does NOT support -----
        // Completely unrelated types
        assertFalse("Object → String should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, String.class));
        assertFalse("List → Map should NOT be supported",
                Converter.isConversionSupportedFor(List.class, Map.class));

        // Null arguments – the method is expected to return false rather than throw
        assertFalse("null source class should NOT be supported",
                Converter.isConversionSupportedFor(null, String.class));
        assertFalse("null target class should NOT be supported",
                Converter.isConversionSupportedFor(String.class, null));
        assertFalse("both null arguments should NOT be supported",
                Converter.isConversionSupportedFor(null, null));
    }
}
