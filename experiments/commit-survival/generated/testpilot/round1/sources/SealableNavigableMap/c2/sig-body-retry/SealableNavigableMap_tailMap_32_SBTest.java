package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;

public class SealableNavigableMap_tailMap_32_SBTest {

    @Test
    public void testTailMap() {
        // Create a SealableNavigableMap and populate it with several entries
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(5, "five");

        // Obtain a tailMap view starting at key 2 (inclusive)
        SortedMap<Integer, String> tail = map.tailMap(2);

        // Verify that the view contains the expected keys and values
        assertEquals("Tail map should contain three entries", 3, tail.size());
        assertTrue("Tail map should contain key 2", tail.containsKey(2));
        assertTrue("Tail map should contain key 3", tail.containsKey(3));
        assertTrue("Tail map should contain key 5", tail.containsKey(5));
        assertEquals("two", tail.get(2));
        assertEquals("three", tail.get(3));
        assertEquals("five", tail.get(5));

        // Changes made through the view must be reflected in the original map
        tail.put(4, "four");
        assertEquals("four", map.get(4));
        assertTrue("Tail map should now contain key 4", tail.containsKey(4));
        assertEquals("Tail map size should increase to four", 4, tail.size());

        // Changes made directly to the original map must be reflected in the view
        map.put(6, "six");
        assertTrue("Tail map should contain newly added key 6", tail.containsKey(6));
        assertEquals("six", tail.get(6));
    }
}
