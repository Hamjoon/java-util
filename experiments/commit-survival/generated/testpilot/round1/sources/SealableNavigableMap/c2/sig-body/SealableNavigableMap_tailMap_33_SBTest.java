package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * Tests for {@link SealableNavigableMap#tailMap(Object, boolean)}.
 */
public class SealableNavigableMap_tailMap_33_SBTest {

    @Test
    public void testTailMap() {
        // ----- arrange -------------------------------------------------------
        // underlying mutable map
        TreeMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");

        // a mutable flag that the sealedSupplier will read
        final boolean[] sealed = new boolean[]{false};
        Supplier<Boolean> sealedSupplier = () -> sealed[0];

        // SealableNavigableMap wrapping the base map
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, sealedSupplier);

        // ----- act -----------------------------------------------------------
        // request a tail view starting at key 2, inclusive
        NavigableMap<Integer, String> tail = map.tailMap(2, true);

        // ----- assert --------------------------------------------------------
        // the returned map should be a SealableNavigableMap (the wrapper)
        assertTrue("tailMap should be a SealableNavigableMap", tail instanceof SealableNavigableMap);

        // it must contain the expected keys
        assertEquals("tailMap size", 3, tail.size());
        assertTrue("tailMap should contain key 2", tail.containsKey(2));
        assertTrue("tailMap should contain key 3", tail.containsKey(3));
        assertTrue("tailMap should contain key 4", tail.containsKey(4));
        assertFalse("tailMap should not contain key 1", tail.containsKey(1));

        // values must be correct
        assertEquals("value for key 2", "two", tail.get(2));
        assertEquals("value for key 3", "three", tail.get(3));
        assertEquals("value for key 4", "four", tail.get(4));

        // modifications on the tail view must affect the underlying map
        String removed = tail.remove(3);
        assertEquals("removed value", "three", removed);
        assertFalse("base map should no longer contain key 3", base.containsKey(3));
        assertFalse("tail map should no longer contain key 3", tail.containsKey(3));

        // now seal the map and verify that further modifications are prohibited
        sealed[0] = true; // simulate sealing

        try {
            tail.put(5, "five");
            fail("Expected UnsupportedOperationException when modifying a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            tail.clear();
            fail("Expected UnsupportedOperationException when clearing a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
