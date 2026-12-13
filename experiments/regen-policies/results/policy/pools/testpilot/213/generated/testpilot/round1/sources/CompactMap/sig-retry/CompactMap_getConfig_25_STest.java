package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CompactMap#getConfig()}.
 */
public class CompactMap_getConfig_25_STest {

    @Test
    public void testGetConfig() {
        // Create a new CompactMap instance
        CompactMap map = new CompactMap();

        // Retrieve the configuration map
        Map<String, Object> config = map.getConfig();

        // The config map should never be null
        assertNotNull("Config map should not be null", config);

        // The config map should not contain arbitrary keys initially
        assertFalse("Config map should not contain unknown key 'testKey' initially",
                config.containsKey("testKey"));

        // Adding an entry to the config map should be reflected on subsequent calls
        config.put("testKey", "testValue");
        Map<String, Object> configAgain = map.getConfig();
        assertEquals("Config map should retain added entries", "testValue", configAgain.get("testKey"));
        assertEquals("Config map size should reflect added entry", config.size(), configAgain.size());

        // Ensure that entries added to the CompactMap itself do NOT appear in the config map
        map.put("mapKey", "mapValue");
        assertFalse("Config map should not contain keys from the CompactMap itself",
                map.getConfig().containsKey("mapKey"));
    }
}
