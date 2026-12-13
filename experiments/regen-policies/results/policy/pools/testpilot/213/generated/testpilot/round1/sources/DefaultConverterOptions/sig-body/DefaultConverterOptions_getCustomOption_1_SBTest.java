package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;

public class DefaultConverterOptions_getCustomOption_1_SBTest {

    @Test
    public void testGetCustomOption() throws Exception {
        // Arrange: create the options instance and inject a custom map via reflection
        DefaultConverterOptions options = new DefaultConverterOptions();

        // The field name in DefaultConverterOptions that holds the custom options map is "customOptions"
        Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) field.get(options);
        if (customMap == null) {
            customMap = new HashMap<>();
            field.set(options, customMap);
        }

        // Populate the map with known values
        customMap.put("stringKey", "stringValue");
        customMap.put("intKey", 42);

        // Act & Assert: correct type retrieval
        String retrievedString = options.getCustomOption("stringKey");
        assertEquals("stringValue", retrievedString);

        Integer retrievedInt = options.getCustomOption("intKey");
        assertEquals(Integer.valueOf(42), retrievedInt);

        // Act & Assert: missing key returns null
        Object missing = options.getCustomOption("missingKey");
        assertNull(missing);

        // Act & Assert: requesting a value with an incompatible type should throw ClassCastException
        try {
            // The stored value is an Integer, but we ask for a String
            @SuppressWarnings("unused")
            String wrongType = options.getCustomOption("intKey");
            fail("Expected ClassCastException when casting Integer to String");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
