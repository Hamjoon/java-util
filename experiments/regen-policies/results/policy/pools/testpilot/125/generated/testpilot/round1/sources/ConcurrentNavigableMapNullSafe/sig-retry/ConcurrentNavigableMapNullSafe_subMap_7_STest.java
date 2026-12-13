package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, Object)}.
 * The test verifies normal range behavior as well as the null‑tolerant
 * semantics provided by the wrapper (null bounds are treated as unbounded).
 */
public class ConcurrentNavigableMapNullSafe_subMap_7_STest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // Setup a concrete ConcurrentNavigableMap and wrap it with the null‑safe
        // implementation.
        // --------------------------------------------------------------------
        ConcurrentSkipListMap<String, Integer> base = new ConcurrentSkipListMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        base.put("d", 4);

        // ConcurrentNavigableMapNullSafe is not a generic class, so we must use the raw type.
        ConcurrentNavigableMapNullSafe safe = new ConcurrentNavigableMapNullSafe(base);

        // --------------------------------------------------------------------
        // 1. Normal bounded sub‑map: from "b" (inclusive) to "d" (exclusive)
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub1 = safe.subMap("b", "d");
        assertEquals("subMap(b,d) should contain exactly two entries", 2, sub1.size());
        assertTrue("subMap(b,d) must contain key 'b'", sub1.containsKey("b"));
        assertTrue("subMap(b,d) must contain key 'c'", sub1.containsKey("c"));
        assertFalse("subMap(b,d) must NOT contain key 'd'", sub1.containsKey("d"));
        assertEquals(Integer.valueOf(2), sub1.get("b"));
        assertEquals(Integer.valueOf(3), sub1.get("c"));

        // --------------------------------------------------------------------
        // 2. Null lower bound – should behave as “from the beginning”
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub2 = safe.subMap(null, "c");
        assertEquals("subMap(null,c) should contain two entries", 2, sub2.size());
        assertTrue(sub2.containsKey("a"));
        assertTrue(sub2.containsKey("b"));
        assertFalse(sub2.containsKey("c"));
        assertEquals(Integer.valueOf(1), sub2.get("a"));
        assertEquals(Integer.valueOf(2), sub2.get("b"));

        // --------------------------------------------------------------------
        // 3. Null upper bound – should behave as “to the end”
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub3 = safe.subMap("c", null);
        assertEquals("subMap(c,null) should contain two entries", 2, sub3.size());
        assertTrue(sub3.containsKey("c"));
        assertTrue(sub3.containsKey("d"));
        assertFalse(sub3.containsKey("b"));
        assertEquals(Integer.valueOf(3), sub3.get("c"));
        assertEquals(Integer.valueOf(4), sub3.get("d"));

        // --------------------------------------------------------------------
        // 4. Both bounds null – should return a view of the whole map
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub4 = safe.subMap(null, null);
        assertEquals("subMap(null,null) should contain all entries", base.size(), sub4.size());
        for (Map.Entry<String, Integer> e : base.entrySet()) {
            assertTrue("subMap(null,null) must contain key " + e.getKey(), sub4.containsKey(e.getKey()));
            assertEquals(e.getValue(), sub4.get(e.getKey()));
        }

        // --------------------------------------------------------------------
        // Verify that modifications through the sub‑map are reflected in the
        // underlying map (the view contract of NavigableMap).
        // --------------------------------------------------------------------
        sub1.put("b", 20);
        assertEquals(Integer.valueOf(20), base.get("b"));
        sub2.remove("a");
        assertFalse(base.containsKey("a"));
    }
}
