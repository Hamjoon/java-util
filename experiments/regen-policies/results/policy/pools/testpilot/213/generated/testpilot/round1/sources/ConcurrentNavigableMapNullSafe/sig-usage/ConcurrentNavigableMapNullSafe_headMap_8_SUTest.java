package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object)}.
 * The test verifies both the normal exclusive‑head‑map semantics
 * and the null‑safety contract (a null key should yield an empty view
 * rather than throwing NPE).
 */
public class ConcurrentNavigableMapNullSafe_headMap_8_SUTest {

    @Test
    public void testHeadMap() {
        // -----------------------------------------------------------------
        // 1. Build a map with a few ordered keys.
        // -----------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // -----------------------------------------------------------------
        // 2. Normal usage – exclusive headMap up to "C".
        //    Expected: keys "A" and "B" only.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> head = map.headMap("C");
        assertThat(head.keySet(), Matchers.contains("A", "B"));
        assertEquals(2, head.size());
        assertTrue(head.containsKey("A"));
        assertTrue(head.containsKey("B"));
        assertFalse(head.containsKey("C"));
        assertFalse(head.containsKey("D"));

        // Mutating the view must affect the backing map.
        head.put("AA", 99);
        assertEquals(Integer.valueOf(99), map.get("AA"));
        assertTrue(map.containsKey("AA"));
        assertEquals(5, map.size());

        // -----------------------------------------------------------------
        // 3. Null‑key handling – the NullSafe implementation should return
        //    an empty view rather than throwing NPE.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> nullHead = map.headMap(null);
        assertNotNull(nullHead);
        assertTrue(nullHead.isEmpty());

        // Ensure that the original map is unchanged by the empty view.
        assertEquals(5, map.size());
        assertTrue(map.containsKey("A"));
        assertTrue(map.containsKey("B"));
        assertTrue(map.containsKey("C"));
        assertTrue(map.containsKey("D"));
        assertTrue(map.containsKey("AA"));
    }
}
