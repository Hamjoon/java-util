package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;
import java.util.NoSuchElementException;

public class SealableNavigableMap_subMap_28_SBTest {

    @Test
    public void testSubMap() {
        // Arrange: create a SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");

        // Act: obtain a subMap view from key 2 (inclusive) to key 4 (exclusive)
        SortedMap<Integer, String> sub = map.subMap(2, 4);

        // Assert: subMap contains exactly the expected entries
        assertEquals("SubMap should contain 2 entries", 2, sub.size());
        assertTrue("SubMap should contain key 2", sub.containsKey(2));
        assertTrue("SubMap should contain key 3", sub.containsKey(3));
        assertFalse("SubMap should not contain key 4", sub.containsKey(4));
        assertEquals("Value for key 2 should be 'two'", "two", sub.get(2));
        assertEquals("Value for key 3 should be 'three'", "three", sub.get(3));

        // Verify that the subMap is a live view of the original map
        // Changing a value through the subMap reflects in the original map
        sub.put(2, "TWO");
        assertEquals("Original map should reflect change made via subMap", "TWO", map.get(2));

        // Adding a key outside the subMap range to the original map does not affect the subMap
        map.put(5, "five");
        assertFalse("SubMap should not contain newly added out‑of‑range key 5", sub.containsKey(5));

        // Adding a key within the subMap range to the original map appears in the subMap
        map.put(3, "THREE");
        assertEquals("SubMap should see updated value for key 3", "THREE", sub.get(3));

        // Edge case: fromKey greater than toKey should throw IllegalArgumentException
        try {
            map.subMap(4, 2);
            fail("Expected IllegalArgumentException when fromKey > toKey");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Edge case: fromKey equal to toKey should produce an empty map
        SortedMap<Integer, String> empty = map.subMap(2, 2);
        assertTrue("SubMap with equal bounds should be empty", empty.isEmpty());
    }
}
