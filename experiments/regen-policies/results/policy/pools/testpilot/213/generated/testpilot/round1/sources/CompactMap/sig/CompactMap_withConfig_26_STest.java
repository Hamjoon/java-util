package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code CompactMap#withConfig(Map<String,Object>)} method.
 * The test verifies that the method returns the same instance (fluent API)
 * and that a known configuration key (\"ordered\") is applied to the map.
 */
public class CompactMap_withConfig_26_STest {

    @Test
    public void testWithConfig() throws Exception {
        // Arrange – create a map and a configuration that enables ordered iteration
        CompactMap<String, Integer> map = new CompactMap<>();
        Map<String, Object> config = new HashMap<>();
        config.put("ordered", Boolean.TRUE);          // known config key
        config.put("initialCapacity", 128);           // another known key (ignored for the assertion)

        // Act – apply the configuration
        CompactMap<String, Integer> returned = map.withConfig(config);

        // Assert – the method must return the same instance (fluent style)
        assertSame("withConfig should return the same CompactMap instance", map, returned);

        // Assert – the \"ordered\" flag must have been set to true.
        // The internal field is named either \"_ordered\" or \"ordered\" (implementation detail).
        Field orderedField;
        try {
            orderedField = CompactMap.class.getDeclaredField("_ordered");
        } catch (NoSuchFieldException e) {
            orderedField = CompactMap.class.getDeclaredField("ordered");
        }
        orderedField.setAccessible(true);
        boolean ordered = (boolean) orderedField.get(map);
        assertTrue("CompactMap should be ordered after withConfig({ordered:true})", ordered);
    }
}
