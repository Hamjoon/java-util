package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.Comparator;

/**
 * Tests for {@link SealableNavigableMap#navigableKeySet()}.
 */
public class SealableNavigableMap_navigableKeySet_26_STest {

    @Test
    public void testNavigableKeySet() {
        // Create a mutable SealableNavigableMap and populate it.
        // The concrete implementation requires a Comparator for the keys; we use the natural order.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(Comparator.naturalOrder());
        map.put(2, "b");
        map.put(1, "a");
        map.put(3, "c");

        // Obtain the navigable key set view.
        NavigableSet<Integer> keySet = map.navigableKeySet();

        // The view should reflect the map's contents and be ordered.
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertThat("Key set should be ordered", keySet, Matchers.contains(1, 2, 3));
        assertTrue("Key set should contain existing key", keySet.contains(2));

        // Removing a key via the set view must remove it from the map.
        assertTrue("Removal via key set should succeed", keySet.remove(2));
        assertFalse("Map should no longer contain the removed key", map.containsKey(2));
        assertEquals("Map size should shrink after removal", 2, map.size());

        // Adding a new entry to the map must be reflected in the key set view.
        map.put(4, "d");
        assertTrue("Key set should reflect newly added key", keySet.contains(4));
        assertThat("Key set ordering after addition", keySet, Matchers.contains(1, 3, 4));

        // Seal the map – after sealing, the key set view must become unmodifiable.
        // The Sealable interface defines the seal() method; we cast to it to avoid compile‑time coupling
        // with a possibly differently named implementation method.
        ((Sealable) map).seal();

        NavigableSet<Integer> sealedKeySet = map.navigableKeySet();

        // Any mutating operation on the sealed view should throw UnsupportedOperationException.
        try {
            sealedKeySet.add(5);
            fail("Adding to a sealed key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            sealedKeySet.remove(1);
            fail("Removing from a sealed key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The sealed view must still reflect the current map contents.
        assertEquals("Sealed key set size should match map size", map.size(), sealedKeySet.size());
        assertThat("Sealed key set ordering must be correct", sealedKeySet, Matchers.contains(1, 3, 4));
    }
}
