package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Date;

public class Converter_getShortName_3_SBTest {

    @Test
    public void testGetShortName() throws Exception {
        // 1. Default simple name
        assertEquals("String", Converter.getShortName(String.class));

        // 2. Special handling for java.sql.Date (full class name)
        assertEquals(java.sql.Date.class.getName(), Converter.getShortName(java.sql.Date.class));

        // 3. Regular array handling – component simple name + "[]"
        assertEquals("int[]", Converter.getShortName(int[].class));
        assertEquals("String[]", Converter.getShortName(String[].class));

        // 4. Custom array name handling
        // Access the private static CUSTOM_ARRAY_NAMES map via reflection
        Field customMapField = Converter.class.getDeclaredField("CUSTOM_ARRAY_NAMES");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LRUCache<Class<?>, String> customMap = (LRUCache<Class<?>, String>) customMapField.get(null);

        // Ensure the map is clean before we start
        customMap.remove(Date[].class);
        try {
            // Put a custom name for Date[]
            customMap.put(Date[].class, "MyDateArray");

            // Verify that the custom name is returned
            assertEquals("MyDateArray", Converter.getShortName(Date[].class));
        } finally {
            // Clean up – remove the custom entry so other tests are not affected
            customMap.remove(Date[].class);
        }
    }
}
