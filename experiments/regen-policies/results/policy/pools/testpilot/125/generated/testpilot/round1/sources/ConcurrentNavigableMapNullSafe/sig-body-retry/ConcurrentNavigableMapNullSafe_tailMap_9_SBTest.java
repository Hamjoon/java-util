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

        // Wrap it with the null‑safe implementation
        // Explicitly specify the generic arguments on the constructor to avoid diamond inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1) Verify normal tailMap behaviour (inclusive)
        ConcurrentNavigableMap<Integer, String> tail = safeMap.tailMap(2);
        assertEquals("Tail map should contain two entries (keys 2 and 3)", 2, tail.size());
        assertTrue("Tail map must contain key 2", tail.containsKey(2));
        assertTrue("Tail map must contain key 3", tail.containsKey(3));
        assertFalse("Tail map must not contain key 1", tail.containsKey(1));
        assertEquals("Value for key 2 must be 'two'", "two", tail.get(2));
        assertEquals("Value for key 3 must be 'three'", "three", tail.get(3));

        // 2) Verify that the view is live – changes to the tail affect the original map
        tail.put(4, "four");
        assertEquals("Original map must see the new entry added via tail view", "four", safeMap.get(4));
        assertTrue("Tail view must also contain the newly added key", tail.containsKey(4));

        // 3) Verify that passing a null key results in NPE (consistent with NavigableMap contract)
        try {
            safeMap.tailMap(null);
            fail("Calling tailMap(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
