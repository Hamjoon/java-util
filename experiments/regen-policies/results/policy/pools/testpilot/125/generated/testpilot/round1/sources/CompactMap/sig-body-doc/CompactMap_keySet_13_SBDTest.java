package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactMap_keySet_13_SBDTest {

    @Test
    public void testKeySet() {
        // --------------------------------------------------------------------
        // Basic view behaviour: size, contains, removal, clear
        // --------------------------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Set<String> keySet = map.keySet();

        // size reflects map size
        assertEquals(3, keySet.size());

        // contains works and is backed by the map
        assertTrue(keySet.contains("b"));
        assertFalse(keySet.contains("z"));

        // removal via the set removes from the map
        assertTrue(keySet.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, keySet.size());

        // removing a non‑existent key returns false and does not change size
        assertFalse(keySet.remove("non"));
        assertEquals(2, keySet.size());

        // clear via the set clears the map
        keySet.clear();
        assertTrue(map.isEmpty());
        assertTrue(keySet.isEmpty());

        // --------------------------------------------------------------------
        // Iterator behaviour and concurrent‑modification detection
        // --------------------------------------------------------------------
        map.put("x", 10);
        map.put("y", 20);
        keySet = map.keySet();

        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        String first = it.next();               // consume one element

        // modify the map after the iterator has been created
        map.put("z", 30);

        // the iterator must now throw ConcurrentModificationException
        try {
            it.next();
            fail("Expected ConcurrentModificationException after map modification");
        } catch (ConcurrentModificationException ignored) {
            // expected
        }

        // --------------------------------------------------------------------
        // Unsupported operations on the set view
        // --------------------------------------------------------------------
        try {
            keySet.add("newKey");
            fail("Expected UnsupportedOperationException when adding to keySet");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // --------------------------------------------------------------------
        // Bulk operations: removeAll and retainAll
        // --------------------------------------------------------------------
        map.put("a", 1);
        map.put("b", 2);
        keySet = map.keySet(); // now contains x, y, z, a, b

        Collection<String> toRemove = Arrays.asList("x", "a");
        assertTrue(keySet.removeAll(toRemove)); // should change the map
        assertFalse(map.containsKey("x"));
        assertFalse(map.containsKey("a"));
        assertEquals(3, keySet.size()); // y, z, b remain

        Collection<String> toRetain = Arrays.asList("y");
        assertTrue(keySet.retainAll(toRetain)); // should change the map
        assertTrue(map.containsKey("y"));
        assertFalse(map.containsKey("z"));
        assertFalse(map.containsKey("b"));
        assertEquals(1, keySet.size());
    }
}
