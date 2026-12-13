package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

public class CompactSet_getConfig_22_SBTest {

    @Test
    public void testGetConfig() {
        // Create a CompactSet with default configuration
        CompactSet<String> set = new CompactSet<>();

        // Retrieve the configuration map
        Map<String, Object> config = set.getConfig();

        // -----------------------------------------------------------------
        // 1. Verify that the map contains exactly the three Set‑relevant keys
        // -----------------------------------------------------------------
        assertThat("Config should contain the expected keys",
                config.keySet(),
                containsInAnyOrder(
                        CompactMap.COMPACT_SIZE,
                        CompactMap.CASE_SENSITIVE,
                        CompactMap.ORDERING));

        // --------------------------------------------------------------
        // 2. Verify that each key maps to a non‑null value (defaults exist)
        // --------------------------------------------------------------
        assertNotNull("COMPACT_SIZE value should be present", config.get(CompactMap.COMPACT_SIZE));
        assertNotNull("CASE_SENSITIVE value should be present", config.get(CompactMap.CASE_SENSITIVE));
        assertNotNull("ORDERING value should be present", config.get(CompactMap.ORDERING));

        // --------------------------------------------------------------
        // 3. Verify that the returned map is unmodifiable
        // --------------------------------------------------------------
        try {
            config.put("unexpected", "value");
            fail("Expected UnsupportedOperationException when attempting to modify the config map");
        } catch (UnsupportedOperationException ignored) {
            // Expected behaviour
        }
    }
}
