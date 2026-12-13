package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_firstEntry_18_STest {

    @Test
    public void testFirstEntry() {
        // Create a backing ConcurrentNavigableMap (skip‑list based) and wrap it with the null‑safe wrapper.
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with out‑of‑order keys to verify ordering is handled by the underlying map.
        safeMap.put("b", 2);
        safeMap.put("a", 1);
        safeMap.put("c", 3);

        // Verify that firstEntry returns the entry with the smallest key ("a").
        Map.Entry<String, Integer> first = safeMap.firstEntry();
        assertNotNull("firstEntry should not be null when map has entries", first);
        assertThat(first.getKey(), Matchers.is("a"));
        assertThat(first.getValue(), Matchers.is(1));

        // Ensure that calling firstEntry does NOT remove the entry.
        assertTrue("Map should still contain the first key after firstEntry()", safeMap.containsKey("a"));
        assertEquals("Map size should remain unchanged after firstEntry()", 3, safeMap.size());

        // Clear the map and verify that firstEntry now returns null.
        safeMap.clear();
        assertNull("firstEntry should return null when the map is empty", safeMap.firstEntry());
    }
}
