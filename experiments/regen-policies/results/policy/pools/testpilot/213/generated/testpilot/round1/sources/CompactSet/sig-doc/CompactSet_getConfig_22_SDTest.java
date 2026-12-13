package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactSet#getConfig()} method.
 */
public class CompactSet_getConfig_22_SDTest {

    @Test
    public void testGetConfig() {
        // Create a CompactSet with default configuration
        CompactSet<String> set = new CompactSet<>();

        // Retrieve the configuration map
        Map<String, Object> config = set.getConfig();

        // The map must be non‑null and contain exactly the three expected keys
        assertNotNull("Config map should not be null", config);
        assertEquals("Config map should contain exactly three entries", 3, config.size());

        // Verify presence of each required key
        assertTrue("Config must contain COMPACT_SIZE key",
                config.containsKey(CompactMap.COMPACT_SIZE));
        assertTrue("Config must contain CASE_SENSITIVE key",
                config.containsKey(CompactMap.CASE_SENSITIVE));
        assertTrue("Config must contain ORDERING key",
                config.containsKey(CompactMap.ORDERING));

        // Verify the type of each value (the actual values are implementation‑specific)
        assertThat("COMPACT_SIZE should be an Integer",
                config.get(CompactMap.COMPACT_SIZE), instanceOf(Integer.class));
        assertThat("CASE_SENSITIVE should be a Boolean",
                config.get(CompactMap.CASE_SENSITIVE), instanceOf(Boolean.class));
        assertThat("ORDERING should be a String",
                config.get(CompactMap.ORDERING), instanceOf(String.class));

        // The returned map must be unmodifiable – any attempt to modify it should throw
        try {
            config.put("anyKey", "anyValue");
            fail("Config map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Also verify that removal is prohibited
        try {
            config.remove(CompactMap.COMPACT_SIZE);
            fail("Config map should be unmodifiable and throw UnsupportedOperationException on remove");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
