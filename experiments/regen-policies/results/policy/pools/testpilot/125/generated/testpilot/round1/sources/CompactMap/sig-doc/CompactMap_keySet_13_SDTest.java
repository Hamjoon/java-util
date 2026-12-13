package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactMap_keySet_13_SDTest {

    @Test
    public void testKeySet() {
        // create and populate the map
        CompactMap<Integer, String> map = new CompactMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // obtain the key set view
        Set<Integer> keys = map.keySet();

        // basic size / content checks
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList(1, 2, 3)));

        // removal via the set must affect the underlying map
        assertTrue(keys.remove(2));
        assertFalse(map.containsKey(2));
        assertEquals(2, keys.size());

        // the set must be unmodifiable for addition
        try {
            keys.add(4);
            fail("Expected UnsupportedOperationException when adding to keySet");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // iterator's remove must also affect the map
        Iterator<Integer> it = keys.iterator();
        assertTrue(it.hasNext());
        Integer firstKey = it.next();
        it.remove();                     // remove through iterator
        assertFalse(map.containsKey(firstKey));
        assertEquals(1, keys.size());

        // concurrent‑modification detection: modify map after iterator creation
        map.put(5, "five");
        Iterator<Integer> it2 = keys.iterator(); // iterator sees key 5
        map.remove(5);                           // structural change outside iterator
        try {
            it2.next();                           // should detect the change
            fail("Expected ConcurrentModificationException after concurrent modification");
        } catch (ConcurrentModificationException expected) {
            // ok
        }
    }
}
