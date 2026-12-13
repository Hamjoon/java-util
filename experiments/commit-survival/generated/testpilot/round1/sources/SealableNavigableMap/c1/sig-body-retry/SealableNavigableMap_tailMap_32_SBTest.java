package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;
import java.util.TreeMap;

public class SealableNavigableMap_tailMap_32_SBTest {

    @Test
    public void testTailMap() {
        // create a mutable SealableNavigableMap backed by a TreeMap
        SealableNavigableMap<Integer, String> map =
                new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        // obtain a tail view starting at key 2 (inclusive)
        SortedMap<Integer, String> tail = map.tailMap(2);

        // verify that the view contains the expected entries
        assertEquals("Tail map should contain 2 entries", 2, tail.size());
        assertTrue("Tail map should contain key 2", tail.containsKey(2));
        assertTrue("Tail map should contain key 3", tail.containsKey(3));
        assertEquals("Value for key 2 should be 'b'", "b", tail.get(2));
        assertEquals("Value for key 3 should be 'c'", "c", tail.get(3));

        // changes in the original map must be reflected in the tail view
        map.put(4, "d");
        assertTrue("Tail view should reflect new entry 4", tail.containsKey(4));
        assertEquals("Value for key 4 should be 'd'", "d", tail.get(4));

        // changes in the tail view must be reflected in the original map
        tail.put(5, "e");
        assertTrue("Original map should contain new entry 5", map.containsKey(5));
        assertEquals("Value for key 5 should be 'e'", "e", map.get(5));

        // seal the original map – both the original and any derived views become immutable
        ((Sealable) map).seal();

        // any attempt to modify the original map now throws UnsupportedOperationException
        try {
            map.put(6, "f");
            fail("Expected UnsupportedOperationException when modifying a sealed map");
        } catch (UnsupportedOperationException ignored) {
        }

        // any attempt to modify the tail view also throws UnsupportedOperationException
        try {
            tail.put(7, "g");
            fail("Expected UnsupportedOperationException when modifying a sealed tail view");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
