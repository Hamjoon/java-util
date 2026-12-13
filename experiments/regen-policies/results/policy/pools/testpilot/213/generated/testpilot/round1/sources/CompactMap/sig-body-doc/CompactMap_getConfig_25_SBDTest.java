package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactMap_getConfig_25_SBDTest {

    @Test
    public void testGetConfig() {
        // Create a CompactMap with default configuration
        CompactMap<String, Integer> map = new CompactMap<>();

        // Retrieve the configuration map
        Map<String, Object> config = map.getConfig();

        // -----------------------------------------------------------------
        // 1. Verify that the configuration map contains all expected keys
        // -----------------------------------------------------------------
        assertThat("Config map should contain COMPACT_SIZE key",
                config, hasKey(CompactMap.COMPACT_SIZE));
        assertThat("Config map should contain CASE_SENSITIVE key",
                config, hasKey(CompactMap.CASE_SENSITIVE));
        assertThat("Config map should contain ORDERING key",
                config, hasKey(CompactMap.ORDERING));
        assertThat("Config map should contain SINGLE_KEY key",
                config, hasKey(CompactMap.SINGLE_KEY));
        assertThat("Config map should contain MAP_TYPE key",
                config, hasKey(CompactMap.MAP_TYPE));

        // -----------------------------------------------------------------
        // 2. Verify the type and basic sanity of each value
        // -----------------------------------------------------------------
        // COMPACT_SIZE – should be an Integer (or Number) and > 0
        Object compactSize = config.get(CompactMap.COMPACT_SIZE);
        assertThat(compactSize, instanceOf(Number.class));
        assertTrue("COMPACT_SIZE should be positive", ((Number) compactSize).intValue() > 0);

        // CASE_SENSITIVE – should be a Boolean
        Object caseSensitive = config.get(CompactMap.CASE_SENSITIVE);
        assertThat(caseSensitive, instanceOf(Boolean.class));

        // ORDERING – should be a non‑null String (the ordering strategy name)
        Object ordering = config.get(CompactMap.ORDERING);
        assertThat(ordering, instanceOf(String.class));
        assertNotNull("ORDERING should not be null", ordering);

        // SINGLE_KEY – may be null (when not using single‑key optimisation)
        // we only check that the key exists; its value can be any Object
        config.get(CompactMap.SINGLE_KEY); // no assertion needed

        // MAP_TYPE – should be a Class object representing the backing map type
        Object mapType = config.get(CompactMap.MAP_TYPE);
        assertThat(mapType, instanceOf(Class.class));

        // -----------------------------------------------------------------
        // 3. Verify that the returned map is unmodifiable
        // -----------------------------------------------------------------
        try {
            config.put("newKey", "newValue");
            fail("Config map should be unmodifiable – expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Also verify that attempts to remove a key fail
        try {
            config.remove(CompactMap.COMPACT_SIZE);
            fail("Config map should be unmodifiable – expected UnsupportedOperationException on remove");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
