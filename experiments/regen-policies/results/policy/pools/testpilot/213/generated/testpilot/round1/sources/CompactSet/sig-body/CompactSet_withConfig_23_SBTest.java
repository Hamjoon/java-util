package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactSet_withConfig_23_SBTest {

    @Test
    public void testWithConfig() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build an original CompactSet with a known configuration
        // --------------------------------------------------------------------
        CompactSet<String> original = CompactSet.<String>builder()
                .compactSize(5)               // original compact size
                .caseSensitive(false)        // original case‑sensitivity
                .build();

        original.add("alpha");
        original.add("beta");
        original.add("gamma");

        // --------------------------------------------------------------------
        // 2. Verify the original configuration via reflection
        // --------------------------------------------------------------------
        Map<String, Object> originalConfig = getConfigFromSet(original);
        assertEquals(Integer.valueOf(5), originalConfig.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, originalConfig.get(CompactMap.CASE_SENSITIVE));

        // --------------------------------------------------------------------
        // 3. Prepare a new configuration map that overrides only some values
        // --------------------------------------------------------------------
        Map<String, Object> newConfig = new HashMap<>();
        newConfig.put(CompactMap.COMPACT_SIZE, 10);          // override compact size
        newConfig.put(CompactMap.CASE_SENSITIVE, true);     // override case sensitivity
        // Do NOT provide an ordering key – we want the original ordering to stay

        // --------------------------------------------------------------------
        // 4. Call withConfig and obtain the new set
        // --------------------------------------------------------------------
        CompactSet<String> derived = original.withConfig(newConfig);

        // --------------------------------------------------------------------
        // 5. The derived set must contain the same elements as the original
        // --------------------------------------------------------------------
        assertEquals("Derived set should contain the same elements", original, derived);
        assertTrue("Derived set should be a CompactSet", derived instanceof CompactSet);

        // --------------------------------------------------------------------
        // 6. Verify that the derived set's configuration reflects the overrides
        // --------------------------------------------------------------------
        Map<String, Object> derivedConfig = getConfigFromSet(derived);
        assertEquals("compactSize should be overridden to 10", Integer.valueOf(10), derivedConfig.get(CompactMap.COMPACT_SIZE));
        assertEquals("caseSensitive should be overridden to true", Boolean.TRUE, derivedConfig.get(CompactMap.CASE_SENSITIVE));

        // --------------------------------------------------------------------
        // 7. Verify that a missing key (ordering) retains the original value
        // --------------------------------------------------------------------
        Object originalOrdering = originalConfig.get(CompactMap.ORDERING);
        Object derivedOrdering = derivedConfig.get(CompactMap.ORDERING);
        assertEquals("Ordering should be unchanged when not supplied in config", originalOrdering, derivedOrdering);
    }

    /**
     * Helper that extracts the internal configuration map from a CompactSet
     * using reflection.  The implementation of CompactSet stores a private
     * field named {@code map} of type {@link CompactMap}, which in turn
     * provides a {@code getConfig()} method returning the configuration.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getConfigFromSet(CompactSet<?> set) throws Exception {
        // Access the private 'map' field inside CompactSet
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        Object mapInstance = mapField.get(set);

        // Invoke the public getConfig() method on the CompactMap instance
        Method getConfigMethod = mapInstance.getClass().getMethod("getConfig");
        return (Map<String, Object>) getConfigMethod.invoke(mapInstance);
    }
}
