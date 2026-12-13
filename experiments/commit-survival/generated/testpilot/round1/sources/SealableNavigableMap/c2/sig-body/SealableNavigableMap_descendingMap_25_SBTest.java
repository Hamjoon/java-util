package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

public class SealableNavigableMap_descendingMap_25_SBTest {

    @Test
    public void testDescendingMap() {
        // Set up a base navigable map with a known ordering.
        TreeMap<Integer, String> base = new TreeMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");

        // Supplier that never reports the map as sealed (so mutating operations are allowed).
        Supplier<Boolean> notSealed = () -> false;

        // Wrap the base map with SealableNavigableMap.
        SealableNavigableMap<Integer, String> sealedMap = new SealableNavigableMap<>(base, notSealed);

        // Obtain the descending view.
        NavigableMap<Integer, String> descending = sealedMap.descendingMap();

        // The descending view should itself be a SealableNavigableMap.
        assertTrue("descendingMap() should return a SealableNavigableMap",
                descending instanceof SealableNavigableMap);

        // Verify that the ordering is reversed.
        assertEquals("First key of descending map should be the highest key", Integer.valueOf(3), descending.firstKey());
        assertEquals("Last key of descending map should be the lowest key", Integer.valueOf(1), descending.lastKey());

        // Verify iteration order matches descending order.
        assertArrayEquals("Key set should be in descending order",
                new Integer[]{3, 2, 1},
                descending.keySet().toArray(new Integer[0]));

        // Mutations on the descending map must affect the underlying base map (view semantics).
        descending.put(0, "z");
        assertTrue("Base map should contain the newly added key via descending view", base.containsKey(0));
        assertEquals("Value for newly added key should match", "z", base.get(0));

        // Removing via the descending view should also remove from the base map.
        descending.remove(3);
        assertFalse("Base map should no longer contain key 3 after removal via descending view", base.containsKey(3));
        assertFalse("Descending view should no longer contain key 3 after removal", descending.containsKey(3));
    }
}
