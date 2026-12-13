package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_subMap_4_SBTest {

    @Test
    public void testSubMap() {
        // Create the underlying concurrent navigable map (does NOT allow null keys)
        ConcurrentNavigableMap<String, Integer> internal = new ConcurrentSkipListMap<>();

        // Wrap it with the null‑safe decorator, explicitly casting null to Integer to help type inference
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(internal, (Integer) null);

        // Populate the map, including a null key (the wrapper will mask it internally)
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain a sub‑map from null (inclusive) to "b" (exclusive)
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, true, "b", false);

        // The sub‑map should contain the null key and "a" only
        assertEquals("Sub‑map size should be 2", 2, sub.size());
        assertTrue("Sub‑map should contain null key", sub.containsKey(null));
        assertTrue("Sub‑map should contain key \"a\"", sub.containsKey("a"));
        assertFalse("Sub‑map should not contain key \"b\"", sub.containsKey("b"));
        assertEquals(Integer.valueOf(0), sub.get(null));
        assertEquals(Integer.valueOf(1), sub.get("a"));

        // Changing a value through the sub‑map must reflect in the original map
        sub.put("a", 10);
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(10), sub.get("a"));

        // Removing the null entry via the sub‑map must also remove it from the original map
        sub.remove(null);
        assertFalse("Original map should no longer contain null key", map.containsKey(null));
        assertFalse("Sub‑map should no longer contain null key", sub.containsKey(null));

        // Verify that the sub‑map is itself a null‑safe wrapper (its class name contains the decorator)
        assertThat(sub, instanceOf(ConcurrentNavigableMapNullSafe.class));
    }
}
