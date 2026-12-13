package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_4_SBTest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // 1. Build a backing ConcurrentSkipListMap with a known ordering.
        // --------------------------------------------------------------------
        ConcurrentSkipListMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);
        backing.put("d", 4);
        backing.put("e", 5);

        // Wrap it with the null‑safe decorator (no custom comparator needed).
        // Explicit generic type arguments are required because the diamond
        // operator cannot infer them when the comparator argument is null.
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing, (Comparator<String>) null);

        // --------------------------------------------------------------------
        // 2. Obtain a sub‑map with inclusive lower bound and exclusive upper bound.
        //    Expected keys: "b" and "c".
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> subMap =
                safeMap.subMap("b", true, "d", false);

        // Verify the returned view is also a ConcurrentNavigableMapNullSafe.
        assertTrue("subMap should be an instance of ConcurrentNavigableMapNullSafe",
                subMap instanceof ConcurrentNavigableMapNullSafe);

        // Verify content.
        assertEquals("Sub‑map should contain exactly 2 entries", 2, subMap.size());
        assertTrue("Sub‑map should contain key 'b'", subMap.containsKey("b"));
        assertTrue("Sub‑map should contain key 'c'", subMap.containsKey("c"));
        assertFalse("Sub‑map should not contain key 'd'", subMap.containsKey("d"));
        assertEquals(Integer.valueOf(2), subMap.get("b"));
        assertEquals(Integer.valueOf(3), subMap.get("c"));

        // --------------------------------------------------------------------
        // 3. Mutate the sub‑map and ensure the changes are reflected in the
        //    original safeMap (view semantics).
        // --------------------------------------------------------------------
        subMap.put("b", 20);               // update existing entry
        assertEquals("Update through sub‑map must affect original map",
                Integer.valueOf(20), safeMap.get("b"));

        subMap.remove("c");                // remove an entry
        assertFalse("Removal through sub‑map must affect original map",
                safeMap.containsKey("c"));
        assertEquals("Original map size must shrink accordingly", 4, safeMap.size());

        // --------------------------------------------------------------------
        // 4. Verify inclusivity flags work as documented.
        //    a) lower exclusive, upper inclusive → keys "c" and "d".
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> subMap2 =
                safeMap.subMap("b", false, "d", true);
        assertTrue(subMap2.containsKey("c"));
        assertTrue(subMap2.containsKey("d"));
        assertFalse(subMap2.containsKey("b"));
        assertEquals(Integer.valueOf(4), subMap2.get("d"));
    }
}
