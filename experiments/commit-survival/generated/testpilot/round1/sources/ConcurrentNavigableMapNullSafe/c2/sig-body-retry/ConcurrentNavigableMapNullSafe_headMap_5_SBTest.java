package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_headMap_5_SBTest {

    @Test
    public void testHeadMap() {
        // Set up an underlying ConcurrentNavigableMap with a natural ordering.
        ConcurrentNavigableMap<Integer, String> internal = new ConcurrentSkipListMap<>();
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");
        internal.put(4, "four");

        // Wrap it with the null‑safe implementation (no custom comparator needed for natural order).
        // Explicit type arguments are required to avoid the compiler’s type‑inference issue.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(internal, null);

        // ----- inclusive = true -----
        ConcurrentNavigableMap<Integer, String> headInclusive = safeMap.headMap(3, true);
        // Expected keys: 1, 2, 3
        assertEquals("Inclusive headMap should contain 3 entries", 3, headInclusive.size());
        assertTrue("Inclusive headMap should contain key 1", headInclusive.containsKey(1));
        assertTrue("Inclusive headMap should contain key 2", headInclusive.containsKey(2));
        assertTrue("Inclusive headMap should contain key 3", headInclusive.containsKey(3));
        assertFalse("Inclusive headMap should not contain key 4", headInclusive.containsKey(4));

        // Modifying the view should affect the original map.
        headInclusive.remove(2);
        assertFalse("After removal, safeMap should no longer contain key 2", safeMap.containsKey(2));
        assertEquals("After removal, safeMap size should be 3", 3, safeMap.size());

        // ----- inclusive = false -----
        // Re‑populate key 2 for the next part of the test.
        safeMap.put(2, "two");
        ConcurrentNavigableMap<Integer, String> headExclusive = safeMap.headMap(3, false);
        // Expected keys: 1, 2 (3 is excluded)
        assertEquals("Exclusive headMap should contain 2 entries", 2, headExclusive.size());
        assertTrue("Exclusive headMap should contain key 1", headExclusive.containsKey(1));
        assertTrue("Exclusive headMap should contain key 2", headExclusive.containsKey(2));
        assertFalse("Exclusive headMap should not contain key 3", headExclusive.containsKey(3));
        assertFalse("Exclusive headMap should not contain key 4", headExclusive.containsKey(4));

        // Verify that changes through the exclusive view are reflected back.
        // The view should reject a key beyond the toKey; the implementation throws
        // IllegalArgumentException, so we catch it and assert that the map remains unchanged.
        try {
            headExclusive.put(5, "five"); // 5 is greater than toKey, should be rejected.
        } catch (IllegalArgumentException ignored) {
            // Expected – the view does not allow out‑of‑range keys.
        }
        assertFalse("Putting a key beyond the toKey should not affect the view", headExclusive.containsKey(5));
        assertFalse("Original safeMap should also not contain the out‑of‑range key", safeMap.containsKey(5));
    }
}
