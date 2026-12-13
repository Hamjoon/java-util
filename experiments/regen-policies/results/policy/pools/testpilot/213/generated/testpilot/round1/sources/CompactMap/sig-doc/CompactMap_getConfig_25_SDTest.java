package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests the {@code getConfig()} method of {@link CompactMap}.
 */
public class CompactMap_getConfig_25_SDTest {

    @Test
    public void testGetConfig() {
        // Create a default CompactMap instance
        CompactMap<String, String> map = new CompactMap<>();

        // Retrieve the configuration map
        Map<String, Object> config = map.getConfig();

        // The configuration map must not be null
        assertNotNull("Config map should not be null", config);

        // Verify that the expected configuration keys are present
        assertThat("Config should contain all expected keys",
                config.keySet(),
                Matchers.hasItems(
                        CompactMap.COMPACT_SIZE,
                        CompactMap.CASE_SENSITIVE,
                        CompactMap.ORDERING,
                        CompactMap.SINGLE_KEY,
                        CompactMap.MAP_TYPE));

        // Verify that each configuration entry has a non‑null value
        for (String key : new String[]{
                CompactMap.COMPACT_SIZE,
                CompactMap.CASE_SENSITIVE,
                CompactMap.ORDERING,
                CompactMap.SINGLE_KEY,
                CompactMap.MAP_TYPE}) {
            assertTrue("Config should contain key: " + key, config.containsKey(key));
            assertNotNull("Value for key '" + key + "' should not be null", config.get(key));
        }

        // Verify that the returned map is unmodifiable
        try {
            config.put("unexpectedKey", "unexpectedValue");
            fail("Config map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }

        // Also verify that removal is prohibited
        try {
            config.remove(CompactMap.COMPACT_SIZE);
            fail("Config map should be unmodifiable and throw UnsupportedOperationException on remove");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
