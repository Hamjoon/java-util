package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_8_SBTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testHeadMap() {
        // Set up a backing map with a known ordering.
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(4, "four");

        // Wrap it with the null‑safe implementation.
        // ConcurrentNavigableMapNullSafe is not generic, so we use the raw type.
        ConcurrentNavigableMapNullSafe safeMap = new ConcurrentNavigableMapNullSafe(backing);

        // Obtain a headMap view up to (but not including) key 3.
        // The returned view is also raw, so we cast it to the expected generic type.
        ConcurrentNavigableMap<Integer, String> head =
                (ConcurrentNavigableMap<Integer, String>) safeMap.headMap(3);

        // Verify that the view contains exactly the expected entries.
        assertEquals("Head map should contain two entries", 2, head.size());
        assertTrue("Head map should contain key 1", head.containsKey(1));
        assertTrue("Head map should contain key 2", head.containsKey(2));
        assertFalse("Head map should not contain key 3", head.containsKey(3));

        // Changes made through the headMap view must be reflected in the original map.
        head.put(0, "zero");
        assertTrue("Original map should now contain key 0", safeMap.containsKey(0));
        assertEquals("zero", safeMap.get(0));

        // The implementation should reject a null toKey with a NullPointerException,
        // mirroring the behaviour of the underlying ConcurrentNavigableMap.
        try {
            safeMap.headMap(null);
            fail("Expected NullPointerException when calling headMap(null)");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
