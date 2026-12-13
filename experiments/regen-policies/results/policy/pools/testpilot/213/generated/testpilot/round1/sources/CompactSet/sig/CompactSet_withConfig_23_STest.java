package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code CompactSet#withConfig(Map<String,Object>)} method.
 * The test verifies that the configuration map is stored inside the
 * {@code CompactSet} instance, that the method returns the expected
 * instance, and that the implementation makes a defensive copy of the
 * supplied map (i.e., later modifications to the original map do not
 * affect the internal configuration).
 */
public class CompactSet_withConfig_23_STest {

    @Test
    public void testWithConfig() throws Exception {
        // Create an empty CompactSet instance.
        CompactSet<Integer> set = new CompactSet<>();

        // Prepare a configuration map with a couple of dummy entries.
        Map<String, Object> config = new HashMap<>();
        config.put("initialCapacity", 32);
        config.put("loadFactor", 0.75);

        // Apply the configuration.
        CompactSet<Integer> returned = set.withConfig(config);

        // The method must not return null.
        assertNotNull("withConfig should return a non‑null CompactSet", returned);

        // In the current implementation the method returns the same instance.
        // If the implementation changes to return a new instance, the assertion
        // will still be valid because the returned object must be a CompactSet.
        assertSame("withConfig should return the same CompactSet instance", set, returned);

        // Use reflection to obtain the private 'config' field inside CompactSet.
        Field configField = CompactSet.class.getDeclaredField("config");
        configField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> internalConfig = (Map<String, Object>) configField.get(returned);

        // The internal configuration must match the supplied map.
        assertEquals("Internal config should match the supplied map", config, internalConfig);

        // Verify that CompactSet makes a defensive copy of the map.
        config.put("newKey", "newValue");
        assertFalse("Internal config must not reflect changes made to the original map after withConfig",
                internalConfig.containsKey("newKey"));
    }
}
