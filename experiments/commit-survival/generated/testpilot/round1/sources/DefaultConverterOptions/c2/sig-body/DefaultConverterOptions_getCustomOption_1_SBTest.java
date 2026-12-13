package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class DefaultConverterOptions_getCustomOption_1_SBTest {

    @Test
    public void testGetCustomOption() throws Exception {
        // Arrange: create an instance and inject a custom options map via reflection
        DefaultConverterOptions options = new DefaultConverterOptions();

        Field customOptionsField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        Map<String, Object> customMap = new HashMap<>();
        customMap.put("stringKey", "testValue");
        customMap.put("intKey", 123);
        customOptionsField.set(options, customMap);

        // Act & Assert: correct type retrieval
        String retrievedString = options.getCustomOption("stringKey");
        assertEquals("testValue", retrievedString);

        Integer retrievedInt = options.getCustomOption("intKey");
        assertEquals(Integer.valueOf(123), retrievedInt);

        // Act & Assert: missing key returns null
        Object missing = options.getCustomOption("missingKey");
        assertNull(missing);

        // Act & Assert: wrong generic type causes ClassCastException
        try {
            // This should attempt to cast a String to Integer and fail
            Integer wrongType = options.getCustomOption("stringKey");
            fail("Expected ClassCastException when casting a String to Integer");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
