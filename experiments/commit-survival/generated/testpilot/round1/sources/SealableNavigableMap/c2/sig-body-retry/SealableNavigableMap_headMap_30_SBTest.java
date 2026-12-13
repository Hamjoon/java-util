package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.SortedMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_headMap_30_SBTest {

    @Test
    @SuppressWarnings("unchecked") // SealableNavigableMap is a raw type in this library version
    public void testHeadMap() {
        // Arrange: create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Act: obtain a headMap view up to key 2 (exclusive)
        SortedMap<Integer, String> head = map.headMap(2);

        // Assert: the view contains only the entry with key 1
        assertEquals("Head map should contain exactly one entry", 1, head.size());
        assertTrue("Head map should contain key 1", head.containsKey(1));
        assertEquals("Value for key 1 should be 'one'", "one", head.get(1));
        assertFalse("Head map must not contain the toKey (2)", head.containsKey(2));
        assertFalse("Head map must not contain key 3", head.containsKey(3));

        // Mutate the original map after the view was created
        map.put(0, "zero");
        // The view should reflect the new entry because it is a live view
        assertTrue("Head map should reflect new entry with key 0", head.containsKey(0));
        assertEquals("Value for key 0 should be 'zero'", "zero", head.get(0));
        assertEquals("Head map size should now be 2", 2, head.size());

        // Mutate via the view and verify the original map sees the change
        head.put(-1, "minus one");
        assertTrue("Original map should contain entry added via head map", map.containsKey(-1));
        assertEquals("Original map should have correct value for -1", "minus one", map.get(-1));
        assertEquals("Original map size should be 5 after all insertions", 5, map.size());
    }
}
