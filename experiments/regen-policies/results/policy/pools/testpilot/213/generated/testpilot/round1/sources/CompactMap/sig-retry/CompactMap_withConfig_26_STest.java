package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code CompactMap#withConfig(Map<String,Object>)} method.
 * The test verifies that the method returns a *new* instance (as the current
 * implementation creates a fresh map with the supplied configuration) and
 * that a known configuration key ("ordered") is applied to the returned map.
 */
public class CompactMap_withConfig_26_STest {

    @Test
    public void testWithConfig() throws Exception {
        // Arrange – create a map and a configuration that enables ordered iteration
        CompactMap<String, Integer> original = new CompactMap<>();
        Map<String, Object> config = new HashMap<>();
        config.put("ordered", Boolean.TRUE);          // known config key
        config.put("initialCapacity", 128);           // another known key (ignored for the assertion)

        // Act – apply the configuration
        CompactMap<String, Integer> returned = original.withConfig(config);

        // Assert – the method must return a *different* instance (fluent style creates a new map)
        assertNotSame("withConfig should return a new CompactMap instance", original, returned);

        // Assert – the \"ordered\" flag must have been set to true on the returned map.
        // The internal field is named either \"_ordered\" or \"ordered\" (implementation detail).
        Field orderedField;
        try {
            orderedField = CompactMap.class.getDeclaredField("_ordered");
        } catch (NoSuchFieldException e) {
            orderedField = CompactMap.class.getDeclaredField("ordered");
        }
        orderedField.setAccessible(true);
        boolean ordered = (boolean) orderedField.get(returned);
        assertTrue("CompactMap should be ordered after withConfig({ordered:true})", ordered);
    }
}
