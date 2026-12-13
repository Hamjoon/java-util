package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.NavigableSet;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_navigableKeySet_26_SBTest {

    @Test
    public void testNavigableKeySet() {
        // -----------------------------------------------------------------
        // 1. Build a SealableNavigableMap backed by a TreeMap and populate it.
        // -----------------------------------------------------------------
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(2, "two");

        // Explicit type arguments are required for the constructor.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(backing);
        assertEquals(3, map.size());

        // -----------------------------------------------------------------
        // 2. Obtain the navigableKeySet view and verify its basic contract.
        // -----------------------------------------------------------------
        NavigableSet<Integer> keySet = map.navigableKeySet();

        // The set must reflect the map's keys in natural order.
        assertEquals(3, keySet.size());
        assertTrue(keySet.contains(1));
        assertTrue(keySet.contains(2));
        assertTrue(keySet.contains(3));
        assertEquals(Integer.valueOf(1), keySet.first());
        assertEquals(Integer.valueOf(3), keySet.last());

        // -----------------------------------------------------------------
        // 3. Mutate the set and verify the underlying map changes accordingly.
        // -----------------------------------------------------------------
        // Remove a key via the set.
        assertTrue(keySet.remove(2));
        assertFalse(keySet.contains(2));
        assertEquals(2, map.size());
        assertNull(map.get(2));

        // Add a new key via the set (the value will be null because the set
        // does not know what value to associate – this is the behaviour of
        // the underlying NavigableMap's keySet view).
        assertTrue(keySet.add(4));
        assertTrue(keySet.contains(4));
        assertEquals(3, map.size());
        assertNull(map.get(4)); // value is null because we only added the key

        // -----------------------------------------------------------------
        // 4. Seal the map and verify that further modifications on the set
        //    are prohibited.
        // -----------------------------------------------------------------
        map.seal(); // make the map (and its views) immutable

        // Adding a key after sealing must throw IllegalStateException.
        try {
            keySet.add(5);
            fail("Expected IllegalStateException when adding to a sealed key set");
        } catch (IllegalStateException ignored) {
            // expected
        }

        // Removing a key after sealing must also throw IllegalStateException.
        try {
            keySet.remove(1);
            fail("Expected IllegalStateException when removing from a sealed key set");
        } catch (IllegalStateException ignored) {
            // expected
        }

        // The set must still reflect the current contents of the map.
        assertEquals(3, keySet.size());
        assertTrue(keySet.contains(1));
        assertTrue(keySet.contains(3));
        assertTrue(keySet.contains(4));
    }
}
