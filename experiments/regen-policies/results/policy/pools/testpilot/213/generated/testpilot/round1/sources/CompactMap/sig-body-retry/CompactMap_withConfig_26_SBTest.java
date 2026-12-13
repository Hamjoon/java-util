package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class CompactMap_withConfig_26_SBTest {

    @Test
    public void testWithConfig() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build an original CompactMap with known defaults
        // -----------------------------------------------------------------
        CompactMap<String, String> original = CompactMap.<String, String>builder()
                .compactSize(10)                     // default compact size
                .caseSensitive(false)               // case‑insensitive by default
                .insertionOrder()                   // preserve insertion order
                .singleValueKey("defaultKey")       // some default single‑value key
                .mapType(LinkedHashMap.class)        // underlying map type
                .build();

        // Populate the map – the order matters for later ordering checks
        original.put("b", "valueB");
        original.put("a", "valueA");

        // -----------------------------------------------------------------
        // 2. Prepare a configuration map that overrides several defaults
        // -----------------------------------------------------------------
        Map<String, Object> config = new HashMap<>();
        config.put(CompactMap.COMPACT_SIZE, 3);                     // new compact size
        config.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE);       // force case‑sensitivity
        config.put(CompactMap.ORDERING, CompactMap.SORTED);         // sorted ordering
        config.put(CompactMap.SINGLE_KEY, "id");                    // new single‑value key
        // TreeMap implements SortedMap, which is required for SORTED ordering
        config.put(CompactMap.MAP_TYPE, TreeMap.class);            // underlying map type

        // -----------------------------------------------------------------
        // 3. Invoke withConfig – this should produce a *new* CompactMap
        // -----------------------------------------------------------------
        CompactMap<String, String> result = original.withConfig(config);

        // -----------------------------------------------------------------
        // 4. Verify that the returned map is a different instance
        // -----------------------------------------------------------------
        assertNotSame("withConfig must return a new CompactMap instance", original, result);

        // -----------------------------------------------------------------
        // 5. Verify that the configuration values have been applied
        // -----------------------------------------------------------------
        // 5a. Compact size – not directly observable, but we can reach the
        //      private field via reflection to be certain the value was set.
        Field compactSizeField = CompactMap.class.getDeclaredField("compactSize");
        compactSizeField.setAccessible(true);
        int compactSize = (int) compactSizeField.get(result);
        assertEquals("compactSize should be taken from config", 3, compactSize);

        // 5b. Case sensitivity – the map should now be case‑sensitive.
        //      CompactMap exposes isCaseInsensitive(); we invert it.
        boolean caseInsensitive = (boolean) CompactMap.class
                .getMethod("isCaseInsensitive")
                .invoke(result);
        assertFalse("Map should be case‑sensitive after config", caseInsensitive);

        // 5c. Ordering – the map should now be sorted.
        String ordering = (String) CompactMap.class
                .getMethod("getOrdering")
                .invoke(result);
        assertEquals("Ordering should be SORTED after config", CompactMap.SORTED, ordering);

        // 5d. Single‑value key – also accessed via reflection (private field).
        Field singleKeyField = CompactMap.class.getDeclaredField("singleValueKey");
        singleKeyField.setAccessible(true);
        Object singleKey = singleKeyField.get(result);
        assertEquals("Single value key should be taken from config", "id", singleKey);

        // 5e. Underlying map type – also via reflection.
        Field mapField = CompactMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        Object underlyingMap = mapField.get(result);
        assertTrue("Underlying map should be a TreeMap as requested",
                underlyingMap instanceof TreeMap);

        // -----------------------------------------------------------------
        // 6. Behavioural checks that reflect the new configuration
        // -----------------------------------------------------------------
        // 6a. Sorted ordering – iteration over keys must be alphabetical.
        List<String> iteratedKeys = new ArrayList<>();
        for (String k : result.keySet()) {
            iteratedKeys.add(k);
        }
        assertEquals("Keys must be sorted alphabetically", Arrays.asList("a", "b"), iteratedKeys);

        // 6b. Case sensitivity – different case keys are distinct.
        result.put("A", "upper");
        assertEquals("Upper‑case key should be distinct from lower‑case key", "upper", result.get("A"));
        assertEquals("Lower‑case key should retain its original value", "valueA", result.get("a"));
    }
}
