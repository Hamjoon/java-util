package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;

/**
 * Tests the {@link CompactMap#getConfig()} method.
 */
public class CompactMap_getConfig_25_SBTest {

    @Test
    public void testGetConfig() {
        // Create a CompactMap with default settings
        CompactMap<String, Object> compactMap = new CompactMap<>();

        // Retrieve the configuration map
        Map<String, Object> config = compactMap.getConfig();

        // The returned map must be non‑null and unmodifiable
        assertNotNull("Config map should not be null", config);
        assertTrue("Config map should be unmodifiable",
                Collections.unmodifiableMap(config) == config);

        // Verify that the expected keys are present
        assertTrue("Config must contain COMPACT_SIZE", config.containsKey(CompactMap.COMPACT_SIZE));
        assertTrue("Config must contain CASE_SENSITIVE", config.containsKey(CompactMap.CASE_SENSITIVE));
        assertTrue("Config must contain ORDERING", config.containsKey(CompactMap.ORDERING));
        assertTrue("Config must contain SINGLE_KEY", config.containsKey(CompactMap.SINGLE_KEY));
        assertTrue("Config must contain MAP_TYPE", config.containsKey(CompactMap.MAP_TYPE));

        // Verify that the values are of the expected type / reasonable values
        Object compactSize = config.get(CompactMap.COMPACT_SIZE);
        assertNotNull("COMPACT_SIZE value should not be null", compactSize);
        assertTrue("COMPACT_SIZE should be an Integer", compactSize instanceof Integer);
        assertTrue("COMPACT_SIZE should be positive", ((Integer) compactSize) > 0);

        Object caseSensitive = config.get(CompactMap.CASE_SENSITIVE);
        assertNotNull("CASE_SENSITIVE value should not be null", caseSensitive);
        assertTrue("CASE_SENSITIVE should be a Boolean", caseSensitive instanceof Boolean);

        Object ordering = config.get(CompactMap.ORDERING);
        assertNotNull("ORDERING value should not be null", ordering);
        // ordering is an enum (CompactMap.Ordering) – just check it is not null
        // No further type check needed because the enum type is package‑private

        Object singleKey = config.get(CompactMap.SINGLE_KEY);
        assertNotNull("SINGLE_KEY value should not be null", singleKey);
        // SINGLE_KEY is a String (the key used for single‑value maps)
        assertTrue("SINGLE_KEY should be a String", singleKey instanceof String);

        Object mapType = config.get(CompactMap.MAP_TYPE);
        assertNotNull("MAP_TYPE value should not be null", mapType);
        assertTrue("MAP_TYPE should be a Class", mapType instanceof Class);
        // The default underlying map for CompactMap is a LinkedHashMap
        assertEquals("Default MAP_TYPE should be LinkedHashMap",
                LinkedHashMap.class, mapType);

        // Verify that the map is indeed unmodifiable by attempting a mutation
        try {
            config.put("newKey", "newValue");
            fail("Config map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
