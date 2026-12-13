package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_tailMap_9_SBTest {

    @Test
    public void testTailMap() {
        // Set up a backing map with a known ordering
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation.
        // ConcurrentNavigableMapNullSafe is not declared as a generic class in the
        // source we are testing, therefore we must use a raw‑type construction.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMap<Integer, String> safeMap =
                (ConcurrentNavigableMap<Integer, String>) new ConcurrentNavigableMapNullSafe(backing);

        // Obtain a tail map starting at key 2 (inclusive)
        ConcurrentNavigableMap<Integer, String> tail = safeMap.tailMap(2);

        // Verify that the view contains the expected entries
        assertEquals("Tail map should contain exactly two entries", 2, tail.size());
        assertTrue("Tail map should contain key 2", tail.containsKey(2));
        assertTrue("Tail map should contain key 3", tail.containsKey(3));
        assertFalse("Tail map should not contain key 1", tail.containsKey(1));
        assertEquals("Value for key 2 should be 'two'", "two", tail.get(2));
        assertEquals("Value for key 3 should be 'three'", "three", tail.get(3));

        // Modifications to the tail view must be reflected in the original map
        tail.put(4, "four");
        assertTrue("Original map should now contain key 4", safeMap.containsKey(4));
        assertEquals("Value for key 4 should be 'four'", "four", safeMap.get(4));

        // Verify that passing a null key throws NullPointerException (consistent with NavigableMap contract)
        try {
            safeMap.tailMap(null);
            fail("Calling tailMap(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
