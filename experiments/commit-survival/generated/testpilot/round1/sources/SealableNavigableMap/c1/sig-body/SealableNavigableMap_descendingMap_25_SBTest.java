package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Iterator;

public class SealableNavigableMap_descendingMap_25_SBTest {

    @Test
    public void testDescendingMap() {
        // Set up a base TreeMap with a known order
        TreeMap<Integer, String> base = new TreeMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");

        // Create a SealableNavigableMap that is not sealed (sealedSupplier returns false)
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);

        // Obtain the descending view
        NavigableMap<Integer, String> desc = map.descendingMap();

        // The descending view should also be a SealableNavigableMap
        assertTrue(desc instanceof SealableNavigableMap);

        // Verify that the keys are in reverse order
        assertEquals(Integer.valueOf(3), desc.firstKey());
        assertEquals(Integer.valueOf(1), desc.lastKey());

        // Verify iteration order matches descending order
        Iterator<Integer> it = desc.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // Mutations through the descending map must affect the original map
        desc.remove(2);
        assertFalse(map.containsKey(2));
        assertFalse(desc.containsKey(2));

        // Adding via the descending map should add to the underlying map
        desc.put(4, "d");
        assertTrue(map.containsKey(4));
        assertEquals("d", map.get(4));

        // After adding, the descending view should reflect the new highest key
        assertEquals(Integer.valueOf(4), desc.firstKey());
    }
}
