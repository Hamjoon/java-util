package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_SBUTest {

    @Test
    public void testHeadMap() {
        // -----------------------------------------------------------------
        // 1. Build a backing map with a known ordering.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("A", 1);
        backing.put("B", 2);
        backing.put("C", 3);
        backing.put("D", 4);
        backing.put("E", 5);

        // Wrap it with the null‑safe view.
        // Explicit generic type arguments are required so the compiler can infer the
        // type of the second (null) argument.
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing, null);

        // -----------------------------------------------------------------
        // 2. headMap inclusive = true (should contain A, B, C)
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headInclusive = safeMap.headMap("C", true);
        assertEquals("Inclusive headMap should have 3 entries", 3, headInclusive.size());
        assertTrue("Inclusive headMap must contain key A", headInclusive.containsKey("A"));
        assertTrue("Inclusive headMap must contain key B", headInclusive.containsKey("B"));
        assertTrue("Inclusive headMap must contain key C", headInclusive.containsKey("C"));
        assertFalse("Inclusive headMap must not contain key D", headInclusive.containsKey("D"));

        // Verify that the returned map is also a null‑safe wrapper.
        assertTrue("Returned map should be an instance of ConcurrentNavigableMapNullSafe",
                headInclusive instanceof ConcurrentNavigableMapNullSafe);

        // -----------------------------------------------------------------
        // 3. headMap inclusive = false (should contain A, B)
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headExclusive = safeMap.headMap("C", false);
        assertEquals("Exclusive headMap should have 2 entries", 2, headExclusive.size());
        assertTrue("Exclusive headMap must contain key A", headExclusive.containsKey("A"));
        assertTrue("Exclusive headMap must contain key B", headExclusive.containsKey("B"));
        assertFalse("Exclusive headMap must not contain key C", headExclusive.containsKey("C"));

        // -----------------------------------------------------------------
        // 4. Mutability check – changes in the sub‑map reflect in the original.
        // -----------------------------------------------------------------
        headInclusive.put("B", 20); // modify an existing entry
        assertEquals("Modification through headMap must be visible in original map",
                Integer.valueOf(20), safeMap.get("B"));

        headExclusive.remove("A"); // remove via exclusive view
        assertFalse("Removal through headMap must be reflected in original map",
                safeMap.containsKey("A"));
        assertEquals("Original map size should now be 4 after removal", 4, safeMap.size());

        // -----------------------------------------------------------------
        // 5. Edge case – toKey beyond the highest key (should return whole map)
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headBeyond = safeMap.headMap("Z", true);
        assertEquals("headMap with toKey beyond max should contain all remaining entries",
                safeMap.size(), headBeyond.size());

        // -----------------------------------------------------------------
        // 6. Edge case – toKey lower than the lowest key (should be empty)
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headBefore = safeMap.headMap("A", false);
        assertTrue("headMap with toKey lower than first key should be empty", headBefore.isEmpty());
    }
}
