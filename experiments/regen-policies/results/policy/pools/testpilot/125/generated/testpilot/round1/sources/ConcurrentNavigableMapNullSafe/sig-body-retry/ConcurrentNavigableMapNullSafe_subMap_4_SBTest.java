package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_4_SBTest {

    @Test
    public void testSubMap() {
        // Create a real ConcurrentNavigableMap (SkipList) and wrap it with the null‑safe wrapper.
        ConcurrentNavigableMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        // Explicitly cast the null key to String so the generic type can be inferred.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(internal, (String) null);

        // Populate the map – the wrapper allows a null key even though the underlying map does not.
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 1️⃣ Sub‑map from "a" (inclusive) to "c" (exclusive) → should contain "a" and "b".
        ConcurrentNavigableMap<String, Integer> sub1 = map.subMap("a", true, "c", false);
        assertThat(sub1, Matchers.instanceOf(ConcurrentNavigableMapNullSafe.class));
        assertEquals(2, sub1.size());
        assertTrue(sub1.containsKey("a"));
        assertTrue(sub1.containsKey("b"));
        assertFalse(sub1.containsKey("c"));

        // 2️⃣ Sub‑map with a null lower bound (inclusive) to "b" (inclusive) → should contain null, "a", "b".
        ConcurrentNavigableMap<String, Integer> sub2 = map.subMap(null, true, "b", true);
        assertThat(sub2, Matchers.instanceOf(ConcurrentNavigableMapNullSafe.class));
        assertEquals(3, sub2.size());
        assertTrue(sub2.containsKey(null));
        assertTrue(sub2.containsKey("a"));
        assertTrue(sub2.containsKey("b"));
        // The first key of this sub‑map should be the null key.
        assertNull(sub2.firstKey());

        // 3️⃣ Sub‑map from "a" (exclusive) to "c" (inclusive) → should contain "b" and "c".
        ConcurrentNavigableMap<String, Integer> sub3 = map.subMap("a", false, "c", true);
        assertThat(sub3, Matchers.instanceOf(ConcurrentNavigableMapNullSafe.class));
        assertEquals(2, sub3.size());
        assertFalse(sub3.containsKey("a"));
        assertTrue(sub3.containsKey("b"));
        assertTrue(sub3.containsKey("c"));
    }
}
