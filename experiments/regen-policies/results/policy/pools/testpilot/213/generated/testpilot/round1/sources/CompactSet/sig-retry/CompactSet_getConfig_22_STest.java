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

        // The map returned on subsequent calls must be equal (but not necessarily the same instance).
        Map<String, Object> config2 = set.getConfig();
        assertEquals("Subsequent calls to getConfig() should return equal maps", config1, config2);
        assertNotSame("Subsequent calls to getConfig() may return different map instances", config1, config2);

        // The map should be mutable – adding a new entry must be reflected in the same map instance.
        int sizeBefore = config1.size();
        config1.put("unitTestKey", "unitTestValue");
        assertEquals("Map size should increase by one after adding an entry", sizeBefore + 1, config1.size());

        // Verify that the newly added entry is *not* reflected in a fresh call to getConfig()
        // (the returned map is a copy of the internal configuration).
        Map<String, Object> config3 = set.getConfig();
        assertEquals("A fresh config map should have the original size", sizeBefore, config3.size());
        assertNull("The value added to the previous map must not appear in a new config map",
                config3.get("unitTestKey"));
    }
}
