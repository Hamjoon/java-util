package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_SBTest {

    @Test
    public void testGetCustomOption() throws Exception {
        // Arrange: create a fresh options instance and populate it with custom values
        DefaultConverterOptions options = new DefaultConverterOptions();

        // The class stores custom options in a private Map<String,Object> field.
        // Use reflection to insert test data directly.
        Field customMapField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customMapField.get(options);

        customMap.put("stringKey", "stringValue");
        customMap.put("intKey", 123);
        customMap.put("listKey", Arrays.asList("a", "b", "c"));

        // Act & Assert: retrieve each option using the generic getCustomOption method
        String retrievedString = options.getCustomOption("stringKey");
        assertEquals("stringValue", retrievedString);

        Integer retrievedInt = options.getCustomOption("intKey");
        assertEquals(Integer.valueOf(123), retrievedInt);

        @SuppressWarnings("unchecked")
        List<String> retrievedList = options.getCustomOption("listKey");
        assertEquals(Arrays.asList("a", "b", "c"), retrievedList);

        // Verify that a non‑existent key yields null rather than throwing an exception
        Object missing = options.getCustomOption("missingKey");
        assertNull(missing);
    }
}
