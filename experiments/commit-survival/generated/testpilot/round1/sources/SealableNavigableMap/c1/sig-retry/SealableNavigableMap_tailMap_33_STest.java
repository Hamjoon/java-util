package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.NavigableMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_tailMap_33_STest {

    @Test
    public void testTailMap() {
        // Create and populate a SealableNavigableMap
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        map.put(4, "d");

        // Inclusive tailMap from key 2 should contain 2,3,4
        NavigableMap<Integer, String> inclusiveTail = map.tailMap(2, true);
        assertNotNull(inclusiveTail);
        assertEquals(3, inclusiveTail.size());
        assertTrue(inclusiveTail.containsKey(2));
        assertTrue(inclusiveTail.containsKey(3));
        assertTrue(inclusiveTail.containsKey(4));
        assertEquals("b", inclusiveTail.get(2));
        assertEquals("c", inclusiveTail.get(3));
        assertEquals("d", inclusiveTail.get(4));

        // Exclusive tailMap from key 2 should contain 3,4 only
        NavigableMap<Integer, String> exclusiveTail = map.tailMap(2, false);
        assertNotNull(exclusiveTail);
        assertEquals(2, exclusiveTail.size());
        assertFalse(exclusiveTail.containsKey(2));
        assertTrue(exclusiveTail.containsKey(3));
        assertTrue(exclusiveTail.containsKey(4));

        // Verify that the view is live: removing a key from the tail map removes it from the original map
        exclusiveTail.remove(3);
        assertFalse(exclusiveTail.containsKey(3));
        assertFalse(map.containsKey(3));
        // After removal, the original map should still contain keys 1, 2 and 4
        assertEquals(3, map.size());
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(2));
        assertTrue(map.containsKey(4));

        // Adding a new entry via the inclusive tail map should reflect in the original map
        inclusiveTail.put(5, "e");
        assertTrue(map.containsKey(5));
        assertEquals("e", map.get(5));
        assertTrue(inclusiveTail.containsKey(5));
        // inclusiveTail now contains 2,4,5 (3 was removed earlier)
        assertEquals(3, inclusiveTail.size());
    }
}
