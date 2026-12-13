package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getShortName_4_SBTest {

    @Test
    public void testGetShortName() throws Exception {
        // 1. Default simple name
        assertEquals("String", Converter.getShortName(String.class));

        // 2. Special handling for java.sql.Date – should return the fully‑qualified name
        assertEquals(java.sql.Date.class.getName(), Converter.getShortName(java.sql.Date.class));

        // 3. Default array handling – component simple name + "[]"
        assertEquals("int[]", Converter.getShortName(int[].class));
        assertEquals("Date[]", Converter.getShortName(java.util.Date[].class));

        // 4. Custom array name handling – inject a custom name into the private map
        // Access the private static field CUSTOM_ARRAY_NAMES inside Converter
        java.lang.reflect.Field customMapField = Converter.class.getDeclaredField("CUSTOM_ARRAY_NAMES");
        customMapField.setAccessible(true);
        Object customMap = customMapField.get(null); // static field, so instance is null

        // The map is a ClassValueMap<String>; use reflection to call its put method
        java.lang.reflect.Method putMethod = customMap.getClass().getMethod("put", Class.class, Object.class);
        putMethod.invoke(customMap, String[].class, "StrArray");

        // Verify that the custom name is now returned
        assertEquals("StrArray", Converter.getShortName(String[].class));
    }
}
