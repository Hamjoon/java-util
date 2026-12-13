package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;

/**
 * Tests for {@link SealableNavigableMap#headMap(Object)}.
 */
public class SealableNavigableMap_headMap_30_STest {

    @Test
    public void testHeadMap() {
        // Create a SealableNavigableMap and populate it with ordered keys.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        map.put(4, "d");

        // Obtain a headMap view up to (but not including) key 3.
        SortedMap<Integer, String> head = map.headMap(3);

        // The headMap should contain only the entries with keys 1 and 2.
        assertEquals("Head map should contain exactly two entries", 2, head.size());
        assertTrue("Head map should contain key 1", head.containsKey(1));
        assertTrue("Head map should contain key 2", head.containsKey(2));
        assertFalse("Head map should not contain key 3", head.containsKey(3));
        assertFalse("Head map should not contain key 4", head.containsKey(4));

        // Verify that the view reflects changes made to the backing map.
        map.put(0, "z"); // Insert a key that is less than the headMap's toKey.
        assertTrue("Head map should reflect newly added key 0", head.containsKey(0));
        assertEquals("Head map size should now be three", 3, head.size());

        // Verify that modifications through the headMap affect the original map.
        head.put(5, "e"); // 5 is greater than the toKey (3) – this should throw IllegalArgumentException.
        // The above line is expected to throw an exception because the view does not allow keys >= toKey.
        // If no exception is thrown, the test should fail.
        fail("Adding a key >= toKey should have thrown IllegalArgumentException");
    }
}
