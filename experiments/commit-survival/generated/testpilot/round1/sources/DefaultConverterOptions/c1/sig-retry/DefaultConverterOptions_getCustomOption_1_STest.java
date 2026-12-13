package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_STest {

    @Test
    public void testGetCustomOption() {
        // Arrange: create options and add a custom entry via the public map accessor
        DefaultConverterOptions options = new DefaultConverterOptions();
        String key = "sampleKey";
        Integer expectedValue = 42;

        // The current API exposes the underlying custom‑options map; use it to insert the value.
        Map<String, Object> customMap = options.getCustomOptions();
        customMap.put(key, expectedValue);

        // Act: retrieve the value using the generic getter
        Integer actualValue = options.getCustomOption(key);

        // Assert: the retrieved value matches what was stored
        assertEquals("The value returned by getCustomOption should match the stored value.",
                     expectedValue, actualValue);

        // Also verify that the raw Object returned is the same instance
        Object raw = options.getCustomOption(key);
        assertSame("The raw object should be the same instance as the stored value.",
                   expectedValue, raw);

        // Verify that a non‑existent key yields null
        assertNull("Requesting a non‑existent custom option should return null.",
                   options.getCustomOption("missingKey"));
    }
}
