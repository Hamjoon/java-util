package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_4_SBUTest {

    @Test
    public void testSubMap() {
        // -----------------------------------------------------------------
        // 1. Build a simple underlying map and wrap it with the NullSafe view.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        internal.put("A", 1);
        internal.put("B", 2);
        internal.put("C", 3);
        internal.put("D", 4);
        internal.put("E", 5);

        // Explicitly specify the generic types (or cast the null) so the compiler can infer V.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(internal, (Integer) null);

        // -----------------------------------------------------------------
        // 2. Inclusive lower bound, exclusive upper bound.
        //    Expected keys: B, C
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> subInclusiveExclusive =
                map.subMap("B", true, "D", false);

        assertEquals("Sub‑map size should be 2 (B and C)", 2, subInclusiveExclusive.size());
        assertTrue("Sub‑map must contain key B", subInclusiveExclusive.containsKey("B"));
        assertTrue("Sub‑map must contain key C", subInclusiveExclusive.containsKey("C"));
        assertFalse("Sub‑map must not contain key D", subInclusiveExclusive.containsKey("D"));
        assertEquals(Integer.valueOf(2), subInclusiveExclusive.get("B"));
        assertEquals(Integer.valueOf(3), subInclusiveExclusive.get("C"));

        // -----------------------------------------------------------------
        // 3. Mutate the sub‑map and verify the change is reflected in the
        //    original map (view semantics).
        // -----------------------------------------------------------------
        subInclusiveExclusive.put("C", 30);
        assertEquals(Integer.valueOf(30), map.get("C"));
        assertEquals(Integer.valueOf(30), internal.get("C"));

        // -----------------------------------------------------------------
        // 4. Exclusive lower bound, inclusive upper bound.
        //    Expected keys: C, D, E
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> subExclusiveInclusive =
                map.subMap("B", false, "E", true);

        Set<String> expectedKeys = Set.of("C", "D", "E");
        assertEquals("Sub‑map size should be 3 (C, D, E)", 3, subExclusiveInclusive.size());
        assertEquals(expectedKeys, subExclusiveInclusive.keySet());

        // -----------------------------------------------------------------
        // 5. Verify that removing an entry via the sub‑map also removes it from
        //    the original map.
        // -----------------------------------------------------------------
        Integer removed = subExclusiveInclusive.remove("D");
        assertEquals(Integer.valueOf(4), removed);
        assertFalse("Original map must no longer contain key D", map.containsKey("D"));
        assertFalse("Underlying map must no longer contain key D", internal.containsKey("D"));
    }
}
