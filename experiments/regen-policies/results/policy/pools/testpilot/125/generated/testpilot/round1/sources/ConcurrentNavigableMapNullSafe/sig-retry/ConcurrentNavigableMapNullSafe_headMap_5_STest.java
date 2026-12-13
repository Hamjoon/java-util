package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_STest {

    @Test
    public void testHeadMap() {
        // Prepare a backing ConcurrentNavigableMap with known ordering.
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation.
        // Explicit generic type arguments are required for the constructor.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // ----- exclusive upper bound -----
        ConcurrentNavigableMap<Integer, String> exclusive = safeMap.headMap(2, false);
        // Should contain only the entry with key 1.
        assertEquals("Exclusive headMap should contain exactly one entry", 1, exclusive.size());
        assertTrue("Key 1 must be present", exclusive.containsKey(1));
        assertFalse("Key 2 must not be present", exclusive.containsKey(2));
        assertEquals("Value for key 1 must be correct", "one", exclusive.get(1));

        // ----- inclusive upper bound -----
        ConcurrentNavigableMap<Integer, String> inclusive = safeMap.headMap(2, true);
        // Should contain entries with keys 1 and 2.
        assertEquals("Inclusive headMap should contain exactly two entries", 2, inclusive.size());
        assertTrue("Key 1 must be present", inclusive.containsKey(1));
        assertTrue("Key 2 must be present", inclusive.containsKey(2));
        assertFalse("Key 3 must not be present", inclusive.containsKey(3));
        assertEquals("Value for key 2 must be correct", "two", inclusive.get(2));

        // Verify that the returned maps are still navigable and reflect changes in the original map.
        backing.put(0, "zero");
        assertTrue("Exclusive view should reflect new lower entry", exclusive.containsKey(0));
        assertEquals("New entry value must be correct", "zero", exclusive.get(0));
    }
}
