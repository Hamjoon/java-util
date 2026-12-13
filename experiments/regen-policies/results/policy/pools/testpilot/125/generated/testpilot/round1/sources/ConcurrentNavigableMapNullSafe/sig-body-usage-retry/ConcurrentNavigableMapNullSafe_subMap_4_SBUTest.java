package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_4_SBUTest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // 1. Basic sub‑map with inclusive / exclusive bounds
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> base = new ConcurrentSkipListMap<>();
        base.put("A", 1);
        base.put("B", 2);
        base.put("C", 3);
        base.put("D", 4);
        base.put("E", 5);

        // Explicit generic type arguments to avoid diamond inference issue with null
        ConcurrentNavigableMapNullSafe<String, Integer> safe =
                new ConcurrentNavigableMapNullSafe<String, Integer>(base, null);

        // subMap from "B" (inclusive) to "D" (exclusive) should contain B and C
        ConcurrentNavigableMap<String, Integer> sub = safe.subMap("B", true, "D", false);
        assertEquals("Sub‑map size should be 2", 2, sub.size());
        assertTrue("Sub‑map should contain key B", sub.containsKey("B"));
        assertTrue("Sub‑map should contain key C", sub.containsKey("C"));
        assertFalse("Sub‑map should not contain key D", sub.containsKey("D"));
        assertEquals(Integer.valueOf(2), sub.get("B"));
        assertEquals(Integer.valueOf(3), sub.get("C"));

        // Mutating the sub‑map must affect the original map
        sub.put("B", 20);
        assertEquals(Integer.valueOf(20), base.get("B"));
        sub.remove("C");
        assertFalse(base.containsKey("C"));

        // --------------------------------------------------------------------
        // 2. Sub‑map involving a null key (null‑safe handling)
        // --------------------------------------------------------------------
        // Add a null key entry to the original map
        base.put(null, 0);
        // Re‑wrap because the internal view may have been cached
        safe = new ConcurrentNavigableMapNullSafe<String, Integer>(base, null);

        // subMap from null (inclusive) to "B" (exclusive) should contain null and "A"
        ConcurrentNavigableMap<String, Integer> nullSub = safe.subMap(null, true, "B", false);
        assertEquals("Null‑sub‑map size should be 2", 2, nullSub.size());
        assertTrue("Null‑sub‑map should contain null key", nullSub.containsKey(null));
        assertTrue("Null‑sub‑map should contain key A", nullSub.containsKey("A"));
        assertFalse("Null‑sub‑map should not contain key B", nullSub.containsKey("B"));
        assertEquals(Integer.valueOf(0), nullSub.get(null));
        assertEquals(Integer.valueOf(1), nullSub.get("A"));

        // Verify that changes via the null‑sub‑map are reflected in the underlying map
        nullSub.put(null, 99);
        assertEquals(Integer.valueOf(99), base.get(null));
        nullSub.remove("A");
        assertFalse(base.containsKey("A"));
    }
}
