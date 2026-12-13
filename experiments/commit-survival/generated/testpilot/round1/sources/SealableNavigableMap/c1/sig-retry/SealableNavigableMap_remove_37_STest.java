package com.cedarsoftware.util;

import org.junit.Test;

import java.util.TreeMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_remove_37_STest {

    @Test
    public void testRemove() {
        // ----- Normal mutable map behavior -----
        // The concrete implementation requires a backing NavigableMap (e.g., TreeMap)
        SealableNavigableMap<String, Integer> mutable = new SealableNavigableMap<>(new TreeMap<>());
        mutable.put("alpha", 1);
        mutable.put("beta", 2);
        mutable.put("gamma", 3);

        // remove an existing key
        Integer removedValue = mutable.remove("beta");
        assertEquals(Integer.valueOf(2), removedValue);
        assertFalse("Key 'beta' should no longer be present", mutable.containsKey("beta"));
        assertEquals("Map size should decrease after removal", 2, mutable.size());

        // remove a non‑existent key – should return null and leave map unchanged
        Integer missing = mutable.remove("delta");
        assertNull("Removing a missing key must return null", missing);
        assertEquals("Map size must stay the same after removing a missing key", 2, mutable.size());

        // ----- Sealed map behavior -----
        // Populate a fresh map and then obtain a sealed (read‑only) view via the static helper.
        SealableNavigableMap<String, Integer> source = new SealableNavigableMap<>(new TreeMap<>());
        source.put("one", 10);
        source.put("two", 20);

        // The library provides a static method that returns a sealed (unmodifiable) view.
        SealableNavigableMap<String, Integer> sealed = SealableNavigableMap.seal(source);

        try {
            sealed.remove("one");
            fail("Expected UnsupportedOperationException when removing from a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }

        // Ensure the sealed map still contains its original entries
        assertTrue("Sealed map must still contain key 'one'", sealed.containsKey("one"));
        assertEquals(Integer.valueOf(10), sealed.get("one"));
        assertEquals("Sealed map size must remain unchanged", 2, sealed.size());
    }
}
