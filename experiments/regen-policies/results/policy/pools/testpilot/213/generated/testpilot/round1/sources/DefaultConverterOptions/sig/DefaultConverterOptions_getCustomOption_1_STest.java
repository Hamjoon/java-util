package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_STest {

    @Test
    public void testGetCustomOption() {
        // Arrange: create a fresh options instance and set a custom option
        DefaultConverterOptions options = new DefaultConverterOptions();
        String key = "myOption";
        String expectedValue = "customValue";
        options.setCustomOption(key, expectedValue);

        // Act: retrieve the value using the same key
        String actualValue = options.getCustomOption(key);

        // Assert: the retrieved value matches what was set
        assertEquals("The custom option should be returned correctly.", expectedValue, actualValue);

        // Act & Assert: requesting a non‑existent key should return null
        assertNull("A missing custom option should return null.", options.getCustomOption("nonExistentKey"));
    }
}
