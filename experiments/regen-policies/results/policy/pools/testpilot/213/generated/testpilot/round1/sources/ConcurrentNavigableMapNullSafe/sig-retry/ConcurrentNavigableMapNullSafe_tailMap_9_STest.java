package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_tailMap_9_STest {

    @Test
    public void testTailMap() {
        // Set up a backing ConcurrentNavigableMap with known ordering
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation
        // Explicitly specify the generic types to avoid diamond inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Normal usage: request a tail map from key 2 (inclusive)
        ConcurrentNavigableMap<Integer, String> tail = safe.tailMap(2);

        // Verify that the view contains the expected keys and values
        assertEquals("Tail map should contain exactly two entries", 2, tail.size());
        assertTrue("Tail map should contain key 2", tail.containsKey(2));
        assertTrue("Tail map should contain key 3", tail.containsKey(3));
        assertFalse("Tail map should not contain key 1", tail.containsKey(1));
        assertEquals("Value for key 2 should be 'two'", "two", tail.get(2));
        assertEquals("Value for key 3 should be 'three'", "three", tail.get(3));

        // Mutations on the tail view must affect the underlying map
        tail.put(4, "four");
        assertTrue("Backing map should now contain key 4", backing.containsKey(4));
        assertEquals("Value for key 4 should be 'four' in safe map", "four", safe.get(4));

        // Verify that the safe wrapper still reports the new size correctly
        assertEquals("Safe map size should be 4 after insertion", 4, safe.size());

        // Edge case: passing a null key should result in a NullPointerException
        try {
            safe.tailMap(null);
            fail("Calling tailMap(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected path – do nothing
        }
    }
}
