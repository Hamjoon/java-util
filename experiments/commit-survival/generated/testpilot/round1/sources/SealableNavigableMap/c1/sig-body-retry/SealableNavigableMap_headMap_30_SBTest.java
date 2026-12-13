package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;
import java.util.TreeMap;

public class SealableNavigableMap_headMap_30_SBTest {

    @Test
    public void testHeadMap() {
        // Arrange: create a SealableNavigableMap backed by a TreeMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");

        // Act: obtain a headMap view up to key 3 (exclusive)
        SortedMap<Integer, String> head = map.headMap(3);

        // Assert: the view contains only the entries with keys less than 3
        assertEquals("Head map should contain exactly 2 entries", 2, head.size());
        assertTrue("Head map should contain key 1", head.containsKey(1));
        assertTrue("Head map should contain key 2", head.containsKey(2));
        assertFalse("Head map should not contain key 3", head.containsKey(3));
        assertEquals("Value for key 1 should be 'one'", "one", head.get(1));
        assertEquals("Value for key 2 should be 'two'", "two", head.get(2));

        // Verify that the headMap is a live view: changes in the view affect the original map
        head.put(0, "zero");
        assertTrue("Original map should now contain key 0", map.containsKey(0));
        assertEquals("Original map should return 'zero' for key 0", "zero", map.get(0));
        assertEquals("Head map size should have increased to 3", 3, head.size());

        // Verify that changes in the original map are reflected in the headMap view
        map.put(2, "TWO");
        assertEquals("Head map should reflect updated value for key 2", "TWO", head.get(2));

        // Verify that attempting to put a key equal to the toKey (3) throws IllegalArgumentException
        try {
            head.put(3, "three");
            fail("Putting a key equal to the toKey should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behavior
        }
    }
}
