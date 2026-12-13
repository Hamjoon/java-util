package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.NavigableMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the {@code tailMap(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method is expected to delegate to {@code tailMap(K, true)} and therefore
 * return an inclusive view of the original map.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_SBUTest {

    @Test
    public void testTailMap() {
        // Create a map and populate it with a known ordering.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // Obtain the tail view starting at "B" (inclusive).
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("B");

        // The tail view must contain B, C and D.
        Set<String> expectedKeys = new HashSet<>();
        expectedKeys.add("B");
        expectedKeys.add("C");
        expectedKeys.add("D");
        assertEquals("Tail map should contain exactly three keys", expectedKeys, new HashSet<>(tail.keySet()));

        // Verify values are correctly reflected.
        assertEquals(Integer.valueOf(2), tail.get("B"));
        assertEquals(Integer.valueOf(3), tail.get("C"));
        assertEquals(Integer.valueOf(4), tail.get("D"));
        assertNull("Key before the fromKey must not be present in the tail view", tail.get("A"));

        // Changes in the tail view must affect the original map.
        tail.put("E", 5);
        assertTrue("Original map must contain the newly added entry via the tail view", map.containsKey("E"));
        assertEquals(Integer.valueOf(5), map.get("E"));

        // Removing an entry from the original map must be reflected in the tail view.
        map.remove("C");
        assertFalse("Tail view must reflect removal of a key from the original map", tail.containsKey("C"));
        assertEquals("Tail view size must shrink after removal", 3, tail.size());

        // Verify that the tail view is still a live view: removing via the view removes from the original.
        tail.remove("D");
        assertFalse("Original map must no longer contain a key removed via the tail view", map.containsKey("D"));
        assertFalse("Tail view must no longer contain the removed key", tail.containsKey("D"));

        // Edge case: requesting a tail map with a key that is greater than any existing key
        ConcurrentNavigableMap<String, Integer> emptyTail = map.tailMap("Z");
        assertTrue("Tail map for a key beyond the highest entry must be empty", emptyTail.isEmpty());

        // Null key handling – the underlying ConcurrentNavigableMap does not permit null keys,
        // so the wrapper should propagate the NullPointerException.
        try {
            map.tailMap(null);
            fail("Calling tailMap(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
