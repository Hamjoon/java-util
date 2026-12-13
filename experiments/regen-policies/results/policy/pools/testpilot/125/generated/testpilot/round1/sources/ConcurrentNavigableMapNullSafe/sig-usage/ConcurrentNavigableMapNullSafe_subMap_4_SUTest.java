package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_subMap_4_SUTest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // Setup a base map with a known ordering (skip‑list provides natural order)
        // --------------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<>());

        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);
        map.put("E", 5);

        // --------------------------------------------------------------------
        // 1) Inclusive lower bound, exclusive upper bound
        //    subMap("B", true, "D", false)  →  [B, C]
        // --------------------------------------------------------------------
        Map<String, Integer> sub1 = map.subMap("B", true, "D", false);
        assertEquals("subMap size", 2, sub1.size());
        assertThat("keys present", sub1.keySet(), contains("B", "C"));
        assertEquals(Integer.valueOf(2), sub1.get("B"));
        assertEquals(Integer.valueOf(3), sub1.get("C"));
        assertNull("upper bound excluded", sub1.get("D"));

        // Mutating the view must affect the backing map
        sub1.remove("C");
        assertFalse("C removed from subMap", sub1.containsKey("C"));
        assertFalse("C removed from original map", map.containsKey("C"));
        assertEquals("original map size after removal", 4, map.size());

        // --------------------------------------------------------------------
        // 2) Exclusive lower bound, inclusive upper bound
        //    subMap("B", false, "D", true)  →  [C, D]
        // --------------------------------------------------------------------
        Map<String, Integer> sub2 = map.subMap("B", false, "D", true);
        assertEquals("subMap size", 2, sub2.size());
        assertThat("keys present", sub2.keySet(), contains("C", "D"));
        assertEquals(Integer.valueOf(4), sub2.get("D"));

        // Adding via the view must reflect in the original map
        sub2.put("C", 33);
        assertEquals(Integer.valueOf(33), map.get("C"));
        sub2.put("F", 6); // F is after D, should be rejected by the view
        // The view should throw IllegalArgumentException for out‑of‑range key
        try {
            sub2.put("F", 6);
            fail("Expected IllegalArgumentException when inserting out‑of‑range key");
        } catch (IllegalArgumentException ignored) {
        }

        // --------------------------------------------------------------------
        // 3) Illegal range: fromKey > toKey
        // --------------------------------------------------------------------
        try {
            map.subMap("D", true, "B", true);
            fail("Expected IllegalArgumentException for fromKey > toKey");
        } catch (IllegalArgumentException ignored) {
        }

        // --------------------------------------------------------------------
        // 4) Verify that the original map still contains all expected entries
        // --------------------------------------------------------------------
        assertEquals("final map size", 5, map.size());
        assertThat("final keys", map.keySet(), contains("A", "B", "C", "D", "E"));
        assertEquals(Integer.valueOf(33), map.get("C"));
    }
}
