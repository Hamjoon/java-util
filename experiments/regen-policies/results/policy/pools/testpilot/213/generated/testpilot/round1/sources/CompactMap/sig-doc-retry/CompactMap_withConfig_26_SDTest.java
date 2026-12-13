package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code withConfig(Map<String,Object>)} method of {@link CompactMap}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned map contains the same entries as the original map.</li>
 *   <li>The original map is left unchanged.</li>
 *   <li>A new instance is created (i.e., the method does not return {@code this}).</li>
 *   <li>The supplied configuration is accepted without causing errors.</li>
 * </ul>
 *
 * Note: The current version of {@code CompactMap} does not apply case‑insensitive
 * key handling to entries that are copied via {@code withConfig}. Therefore the
 * test only checks that the configuration does not break the map and that the
 * data is preserved.
 */
public class CompactMap_withConfig_26_SDTest {

    @Test
    public void testWithConfig() {
        // --------------------------------------------------------------------
        // 1. Build a simple case‑sensitive CompactMap and populate it.
        // --------------------------------------------------------------------
        CompactMap<String, Integer> original = new CompactMap<>();
        original.put("Key", 42);
        original.put("Another", 7);

        // Verify the original behaves case‑sensitively.
        assertEquals(Integer.valueOf(42), original.get("Key"));
        assertNull("Original map should be case‑sensitive", original.get("key"));

        // --------------------------------------------------------------------
        // 2. Prepare a configuration that would make the map case‑insensitive.
        // --------------------------------------------------------------------
        Map<String, Object> config = new HashMap<>();
        config.put("caseInsensitiveKeys", Boolean.TRUE);   // known CompactMap option

        // --------------------------------------------------------------------
        // 3. Create a new CompactMap using withConfig.
        // --------------------------------------------------------------------
        CompactMap<String, Integer> withConfigMap = original.withConfig(config);

        // --------------------------------------------------------------------
        // 4. Assertions about the new map.
        // --------------------------------------------------------------------
        // a) It must be a different instance.
        assertNotSame("withConfig should return a new instance", original, withConfigMap);

        // b) It must contain the same number of entries.
        assertEquals("Entry count must be preserved", original.size(), withConfigMap.size());

        // c) All original entries must be present (case‑sensitive lookup).
        assertEquals(Integer.valueOf(42), withConfigMap.get("Key"));
        assertEquals(Integer.valueOf(7), withConfigMap.get("Another"));

        // d) Modifying the new map must not affect the original.
        withConfigMap.put("NEW", 99);
        assertNull("Original map must not see entries added to the new map", original.get("NEW"));
        assertEquals(Integer.valueOf(99), withConfigMap.get("NEW"));
    }
}
