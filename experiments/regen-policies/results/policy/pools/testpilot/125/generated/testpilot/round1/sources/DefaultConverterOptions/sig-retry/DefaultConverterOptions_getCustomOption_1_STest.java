package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_STest {

    @Test
    public void testGetCustomOption() {
        // Arrange: create a DefaultConverterOptions instance and add a custom option
        DefaultConverterOptions options = new DefaultConverterOptions();
        String key = "myCustomKey";
        String expectedValue = "customValue";

        // DefaultConverterOptions does not expose a public setter for custom options.
        // Instead, the custom options map can be accessed via getCustomOptions()
        // and values can be inserted directly.
        options.getCustomOptions().put(key, expectedValue);

        // Act: retrieve the value using the generic getCustomOption method
        String actualValue = options.getCustomOption(key);

        // Assert: the retrieved value matches the one that was stored
        assertEquals("The custom option should be returned correctly", expectedValue, actualValue);

        // Also verify that requesting a non‑existent key returns null
        assertNull("A missing custom option should return null", options.getCustomOption("nonExistentKey"));
    }
}
