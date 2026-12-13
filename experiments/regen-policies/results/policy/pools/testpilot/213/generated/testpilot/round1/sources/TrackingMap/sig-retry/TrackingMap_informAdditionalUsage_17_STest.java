package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class TrackingMap_informAdditionalUsage_17_STest {

    /**
     * Verifies that {@code TrackingMap#informAdditionalUsage(Collection)} correctly increments the
     * internal usage counters for the supplied keys. The test works with the public API when a
     * {@code getUsage(Object)} method is present; otherwise it falls back to reflective access of the
     * private usage map field (named {@code usageMap} in the current implementation). The test does
     * not depend on the exact internal field name – it searches for the first {@code Map} field that
     * holds {@code Integer} values.
     */
    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Arrange – create a TrackingMap and populate it with two entries.
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("a", 1);
        map.put("b", 2);

        // Pre‑condition: usage counters start at zero (or are absent).
        assertEquals(0, getUsageCount(map, "a"));
        assertEquals(0, getUsageCount(map, "b"));

        // Act – inform additional usage for a collection containing duplicate keys.
        Collection<String> keys = Arrays.asList("a", "b", "a");
        map.informAdditionalUsage(keys);

        // Assert – usage counters have been incremented appropriately.
        assertEquals(2, getUsageCount(map, "a"));
        assertEquals(1, getUsageCount(map, "b"));
    }

    /**
     * Retrieves the usage count for a given key from a {@code TrackingMap}. It first tries to call a
     * public (or protected) {@code getUsage(Object)} method. If such a method does not exist, it falls
     * back to reflective access of the internal usage map.
     *
     * @param map the TrackingMap instance
     * @param key the key whose usage count is required
     * @return the usage count (zero if the key has never been used)
     * @throws Exception if reflection fails
     */
    private int getUsageCount(TrackingMap<?, ?> map, Object key) throws Exception {
        // 1. Try a public/protected getUsage(Object) method.
        try {
            Method m = map.getClass().getMethod("getUsage", Object.class);
            Object result = m.invoke(map, key);
            return (result instanceof Number) ? ((Number) result).intValue() : 0;
        } catch (NoSuchMethodException ignored) {
            // continue to reflective field access
        }

        // 2. Look for a private Map field that stores Integer usage counts.
        for (Field f : map.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Object, Object> usageMap = (Map<Object, Object>) f.get(map);
                if (usageMap != null && usageMap.values().stream().allMatch(v -> v instanceof Integer)) {
                    Object count = usageMap.get(key);
                    return (count instanceof Number) ? ((Number) count).intValue() : 0;
                }
            }
        }

        // If we cannot determine the usage, assume zero (the safest fallback for the test).
        return 0;
    }
}
