package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.SortedMap;

/**
 * Tests for {@link SealableNavigableMap#tailMap(Object)}.
 */
public class SealableNavigableMap_tailMap_32_STest {

    @Test
    public void testTailMap() {
        // --------------------------------------------------------------------
        // 1. Build a mutable SealableNavigableMap and populate it.
        // --------------------------------------------------------------------
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");

        // --------------------------------------------------------------------
        // 2. Obtain a tailMap view starting at key 2 (inclusive) and verify its
        //    contents are correct and that it is a live view of the original map.
        // --------------------------------------------------------------------
        SortedMap<Integer, String> tail = map.tailMap(2);
        assertEquals("Tail map should contain three entries", 3, tail.size());
        assertTrue("Tail map must contain key 2", tail.containsKey(2));
        assertTrue("Tail map must contain key 3", tail.containsKey(3));
        assertTrue("Tail map must contain key 4", tail.containsKey(4));
        assertEquals("Value for key 2 must be 'two'", "two", tail.get(2));

        // Modifying the tail map must affect the original map because it is a view.
        tail.put(5, "five");
        assertEquals("Original map must see the new entry added via tailMap", "five", map.get(5));
        assertTrue("Original map must contain the new key", map.containsKey(5));
        assertEquals("Original map size must have increased", 5, map.size());

        // --------------------------------------------------------------------
        // 3. Seal the original map. After sealing, any mutating operation on the
        //    tailMap view must throw UnsupportedOperationException.
        // --------------------------------------------------------------------
        // The SealableNavigableMap class provides a sealMap() method to make it immutable.
        map.sealMap();

        try {
            tail.put(6, "six");
            fail("Expected UnsupportedOperationException when modifying a sealed tailMap");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        try {
            tail.remove(2);
            fail("Expected UnsupportedOperationException when removing from a sealed tailMap");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
