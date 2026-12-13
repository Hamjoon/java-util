package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_STest {

    @Test
    public void testTailMap() {
        // -----------------------------------------------------------------
        // 1. Build a backing map with a known ordering.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(4, "four");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // -----------------------------------------------------------------
        // 2. Normal (non‑null) key – verify that the returned view contains
        //    all entries whose keys are greater than or equal to the supplied
        //    key, and that it is a live view of the original map.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> tail = safeMap.tailMap(2);
        assertEquals("Tail map should contain 3 entries (2,3,4)", 3, tail.size());
        assertTrue("Tail map must contain key 2", tail.containsKey(2));
        assertTrue("Tail map must contain key 3", tail.containsKey(3));
        assertTrue("Tail map must contain key 4", tail.containsKey(4));
        assertFalse("Tail map must not contain key 1", tail.containsKey(1));

        // Mutate the view and ensure the underlying map reflects the change.
        tail.remove(3);
        assertFalse("Key 3 should be removed from the underlying map", safeMap.containsKey(3));
        assertEquals("Underlying map size should now be 3", 3, safeMap.size());

        // -----------------------------------------------------------------
        // 3. Null key – the null‑safe contract states that a null argument
        //    should result in an empty map rather than throwing NPE.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullTail = safeMap.tailMap(null);
        assertNotNull("tailMap(null) must never return null", nullTail);
        assertTrue("tailMap(null) should be empty", nullTail.isEmpty());

        // Ensure that the original map is still intact after the null call.
        assertEquals("Original map size must remain unchanged", 3, safeMap.size());
        assertTrue("Original map must still contain key 1", safeMap.containsKey(1));
        assertTrue("Original map must still contain key 2", safeMap.containsKey(2));
        assertTrue("Original map must still contain key 4", safeMap.containsKey(4));
    }
}
