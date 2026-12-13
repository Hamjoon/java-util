package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_STest {

    @Test
    public void testGetCustomOption() {
        // Arrange: create a map with a custom option and pass it to the options instance
        String key = "myOption";
        String expectedValue = "customValue";

        Map<String, Object> customMap = new HashMap<>();
        customMap.put(key, expectedValue);

        // The constructor that accepts a map of custom options is the supported way
        // to initialise custom options in the current version of DefaultConverterOptions.
        DefaultConverterOptions options = new DefaultConverterOptions(customMap);

        // Act: retrieve the value using the same key
        String actualValue = (String) options.getCustomOption(key);

        // Assert: the retrieved value matches what was set
        assertEquals("The custom option should be returned correctly.", expectedValue, actualValue);

        // Act & Assert: requesting a non‑existent key should return null
        assertNull("A missing custom option should return null.", options.getCustomOption("nonExistentKey"));
    }
}
