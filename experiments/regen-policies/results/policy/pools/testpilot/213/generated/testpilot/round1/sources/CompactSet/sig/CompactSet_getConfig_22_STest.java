package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CompactSet#getConfig()}.
 */
public class CompactSet_getConfig_22_STest {

    @Test
    public void testGetConfig() {
        // Create a CompactSet instance using the default constructor.
        CompactSet<String> set = new CompactSet<>();

        // Retrieve the configuration map.
        Map<String, Object> config1 = set.getConfig();

        // The configuration map must never be null.
        assertNotNull("Configuration map should not be null", config1);

        // The map returned on subsequent calls must be the same instance.
        Map<String, Object> config2 = set.getConfig();
        assertSame("Subsequent calls to getConfig() should return the same map instance", config1, config2);

        // The map should be mutable – adding a new entry must be reflected in later calls.
        int sizeBefore = config1.size();
        config1.put("unitTestKey", "unitTestValue");
        assertEquals("Map size should increase by one after adding an entry", sizeBefore + 1, config1.size());

        // Verify that the newly added entry is present via a fresh call to getConfig().
        Map<String, Object> config3 = set.getConfig();
        assertEquals("The value associated with the new key must be preserved", "unitTestValue", config3.get("unitTestKey"));
    }
}
