package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_subMap_4_SUTest {

    @Test
    public void testSubMap() {
        // ------------------------------------------------------------
        // 1. Build a map with a known ordering
        // ------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);
        map.put("E", 5);

        // ------------------------------------------------------------
        // 2. Sub‑map with inclusive lower bound, exclusive upper bound
        //    Expected keys: B, C
        // ------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> subMap = map.subMap("B", true, "D", false);
        assertThat(subMap.keySet(), contains("B", "C"));
        assertEquals(Integer.valueOf(2), subMap.get("B"));
        assertEquals(Integer.valueOf(3), subMap.get("C"));
        assertEquals(2, subMap.size());

        // ------------------------------------------------------------
        // 3. Mutate the view and verify the backing map reflects the change
        // ------------------------------------------------------------
        subMap.put("C", 33);
        assertEquals(Integer.valueOf(33), map.get("C"));
        subMap.remove("B");
        assertFalse(map.containsKey("B"));
        assertEquals(1, subMap.size());

        // ------------------------------------------------------------
        // 4. Sub‑map with exclusive lower bound, inclusive upper bound
        //    Expected keys: C, D
        // ------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> subMap2 = map.subMap("B", false, "D", true);
        assertThat(subMap2.keySet(), contains("C", "D"));
        assertEquals(Integer.valueOf(33), subMap2.get("C"));
        assertEquals(Integer.valueOf(4), subMap2.get("D"));
        assertEquals(2, subMap2.size());

        // ------------------------------------------------------------
        // 5. Verify that the view is live – changes via the original map
        //    appear in the sub‑map
        // ------------------------------------------------------------
        map.put("C", 300);
        assertEquals(Integer.valueOf(300), subMap2.get("C"));
        map.remove("D");
        assertFalse(subMap2.containsKey("D"));
        assertEquals(1, subMap2.size());

        // ------------------------------------------------------------
        // 6. Illegal arguments – fromKey greater than toKey should throw
        // ------------------------------------------------------------
        try {
            map.subMap("E", true, "A", true);
            fail("Expected IllegalArgumentException when fromKey > toKey");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // ------------------------------------------------------------
        // 7. Null handling – the wrapper is “null‑safe”. Passing null as a
        //    bound should result in an IllegalArgumentException (the
        //    underlying NavigableMap throws IllegalArgumentException for a
        //    null bound because the range becomes inconsistent).
        // ------------------------------------------------------------
        try {
            map.subMap(null, true, "C", true);
            fail("Expected IllegalArgumentException for null fromKey");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }

        try {
            map.subMap("A", true, null, true);
            fail("Expected IllegalArgumentException for null toKey");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }
}
