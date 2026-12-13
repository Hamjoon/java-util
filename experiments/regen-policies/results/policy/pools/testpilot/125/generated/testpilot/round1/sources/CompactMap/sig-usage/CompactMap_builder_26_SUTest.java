package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class CompactMap_builder_26_SUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Prepare a source map that will be used to initialise the CompactMap
        // -----------------------------------------------------------------
        Map<String, Object> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        source.put("Three", 3);

        // -----------------------------------------------------------------
        // 2. Build a CompactMap using the fluent Builder API.
        //    The configuration exercises most of the builder options:
        //      • caseSensitive(false)      – keys are compared ignoring case
        //      • sortedOrder()            – iteration order is sorted
        //      • compactSize(60)          – custom transition threshold
        //      • mapType(TreeMap.class)   – explicit backing map type
        //      • singleValueKey("uuid")   – a special optimisation key
        //      • sourceMap(source)        – initialise with the source map
        // -----------------------------------------------------------------
        CompactMap<String, Object> map = CompactMap.<String, Object>builder()
                .caseSensitive(false)
                .sortedOrder()
                .compactSize(60)
                .mapType(TreeMap.class)
                .singleValueKey("uuid")
                .sourceMap(source)
                .build();

        // -----------------------------------------------------------------
        // 3. Basic sanity checks – the map must not be null and must contain
        //    the entries from the source map.
        // -----------------------------------------------------------------
        assertNotNull("Builder should produce a non‑null CompactMap", map);
        assertEquals("Map should contain all entries from the source map", source.size(), map.size());
        assertEquals("Value for key \"One\" must be present", 1, map.get("One"));
        assertEquals("Value for key \"Two\" must be present", 2, map.get("Two"));
        assertEquals("Value for key \"Three\" must be present", 3, map.get("Three"));

        // -----------------------------------------------------------------
        // 4. Verify case‑insensitivity – a different case for the same key
        //    must resolve to the same entry.
        // -----------------------------------------------------------------
        assertEquals("Case‑insensitive lookup must succeed (lower case)", 1, map.get("one"));
        assertEquals("Case‑insensitive lookup must succeed (mixed case)", 2, map.get("tWo"));
        assertEquals("Case‑insensitive lookup must succeed (upper case)", 3, map.get("THREE"));

        // -----------------------------------------------------------------
        // 5. Verify that the map respects the requested backing type.
        //    The builder asked for a TreeMap, therefore the internal map
        //    (exposed via the protected method getBackingMap() in CompactMap)
        //    must be an instance of TreeMap.  Because the method is protected,
        //    we reach it via reflection.
        // -----------------------------------------------------------------
        try {
            java.lang.reflect.Method m = CompactMap.class.getDeclaredMethod("getBackingMap");
            m.setAccessible(true);
            Object backing = m.invoke(map);
            assertTrue("Backing map should be a TreeMap as requested", backing instanceof TreeMap);
        } catch (NoSuchMethodException e) {
            // If the implementation does not expose getBackingMap(), fall back to
            // checking the concrete class – CompactMap itself is a Map, so we can
            // safely test the class hierarchy.
            assertTrue("CompactMap should extend TreeMap when mapType(TreeMap.class) is used",
                    map.getClass().getSuperclass() == TreeMap.class);
        } catch (Exception e) {
            fail("Reflection on CompactMap failed: " + e);
        }

        // -----------------------------------------------------------------
        // 6. Verify sorted iteration order.  Because case‑sensitivity is
        //    disabled, the natural ordering used by TreeMap will be the
        //    case‑sensitive String ordering, but the builder also asked for
        //    sortedOrder(), so the keys must appear in the order defined by
        //    the backing TreeMap.
        // -----------------------------------------------------------------
        String[] expectedOrder = {"One", "Three", "Two"}; // natural String order
        int idx = 0;
        for (String key : map.keySet()) {
            assertEquals("Iteration order must be sorted", expectedOrder[idx++], key);
        }

        // -----------------------------------------------------------------
        // 7. Verify the single‑value optimisation key does not interfere with
        //    normal map operations.  Adding a value for the special key should
        //    behave like any other entry.
        // -----------------------------------------------------------------
        map.put("uuid", "special");
        assertEquals("Special single‑value key must be stored correctly", "special", map.get("UUID"));
        assertTrue("Map size must have increased by one after adding the special key",
                map.size() == source.size() + 1);
    }
}
