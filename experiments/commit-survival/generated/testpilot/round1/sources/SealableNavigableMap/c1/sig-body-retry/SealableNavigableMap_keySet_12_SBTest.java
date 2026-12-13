package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;
import java.util.NavigableMap;
import java.util.Set;
import java.util.function.BooleanSupplier;

public class SealableNavigableMap_keySet_12_SBTest {

    @Test
    public void testKeySet() {
        // ----- mutable map ----------------------------------------------------
        NavigableMap<Integer, String> mutableBase = new TreeMap<>();
        mutableBase.put(1, "one");
        mutableBase.put(2, "two");
        BooleanSupplier notSealed = () -> false;               // map is not sealed

        SealableNavigableMap<Integer, String> mutableMap =
                new SealableNavigableMap<Integer, String>(mutableBase, notSealed);

        // keySet should reflect the underlying map
        Set<Integer> mutableKeys = mutableMap.keySet();
        assertEquals("Initial key set size", 2, mutableKeys.size());
        assertTrue("Key set contains 1", mutableKeys.contains(1));
        assertTrue("Key set contains 2", mutableKeys.contains(2));
        assertThat(mutableKeys, org.hamcrest.Matchers.containsInAnyOrder(1, 2));

        // modifications through the keySet must affect the underlying map
        assertTrue("Removing existing key should succeed", mutableKeys.remove(1));
        assertFalse("Key 1 should no longer be present", mutableKeys.contains(1));
        assertFalse("Underlying map should no longer contain key 1", mutableMap.containsKey(1));
        assertEquals("Map size after removal", 1, mutableMap.size());

        // ----- sealed map ------------------------------------------------------
        NavigableMap<Integer, String> sealedBase = new TreeMap<>();
        sealedBase.put(10, "ten");
        sealedBase.put(20, "twenty");
        BooleanSupplier sealed = () -> true;                  // map is sealed

        SealableNavigableMap<Integer, String> sealedMap =
                new SealableNavigableMap<Integer, String>(sealedBase, sealed);

        Set<Integer> sealedKeys = sealedMap.keySet();
        assertEquals("Sealed key set size", 2, sealedKeys.size());
        assertThat(sealedKeys, org.hamcrest.Matchers.containsInAnyOrder(10, 20));

        // any mutating operation on the sealed key set must throw UnsupportedOperationException
        try {
            sealedKeys.remove(10);
            fail("Expected UnsupportedOperationException when removing from a sealed key set");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            sealedKeys.add(30);
            fail("Expected UnsupportedOperationException when adding to a sealed key set");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Ensure the sealed map remains unchanged
        assertTrue("Sealed map still contains key 10", sealedMap.containsKey(10));
        assertTrue("Sealed map still contains key 20", sealedMap.containsKey(20));
        assertEquals("Sealed map size unchanged", 2, sealedMap.size());
    }
}
