package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_6_SBTest {

    @Test
    public void testTailMap() {
        // -----------------------------------------------------------------
        // 1. Build a simple underlying map with natural ordering (no nulls)
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");

        // -----------------------------------------------------------------
        // 2. Wrap it with the null‑safe wrapper (no custom comparator)
        // -----------------------------------------------------------------
        // Explicit generic arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base, null);

        // -----------------------------------------------------------------
        // 3. Verify inclusive tailMap(2, true) contains 2,3,4
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> inclusive = safeMap.tailMap(2, true);
        assertThat(inclusive, instanceOf(ConcurrentNavigableMapNullSafe.class));
        assertEquals(3, inclusive.size());
        assertThat(inclusive.keySet(), contains(2, 3, 4));
        assertEquals("two", inclusive.get(2));
        assertEquals("three", inclusive.get(3));
        assertEquals("four", inclusive.get(4));

        // -----------------------------------------------------------------
        // 4. Verify exclusive tailMap(2, false) contains 3,4 only
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> exclusive = safeMap.tailMap(2, false);
        assertThat(exclusive, instanceOf(ConcurrentNavigableMapNullSafe.class));
        assertEquals(2, exclusive.size());
        assertThat(exclusive.keySet(), contains(3, 4));
        assertNull(exclusive.get(2)); // 2 should not be present
        assertEquals("three", exclusive.get(3));
        assertEquals("four", exclusive.get(4));

        // -----------------------------------------------------------------
        // 5. Mutate the returned map and ensure the underlying map sees the change
        // -----------------------------------------------------------------
        exclusive.put(5, "five");
        assertEquals("five", safeMap.get(5));
        assertTrue(safeMap.containsKey(5));
        assertTrue(base.containsKey(5));

        // -----------------------------------------------------------------
        // 6. Verify that a null key is accepted (null is masked internally)
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullTail = safeMap.tailMap(null, true);
        assertThat(nullTail, instanceOf(ConcurrentNavigableMapNullSafe.class));
        // The null‑key map should contain all existing entries plus the newly added 5
        assertEquals(5, nullTail.size());
        assertThat(nullTail.keySet(), containsInAnyOrder(1, 2, 3, 4, 5));

        // Adding a null key via the tail map should be reflected in the original map
        nullTail.put(null, "nullValue");
        assertEquals("nullValue", safeMap.get(null));
        // The underlying map never stores a real null key; it stores a placeholder.
        // Verify that the underlying map does NOT contain a literal null key.
        assertFalse(base.containsKey(null));
    }
}
