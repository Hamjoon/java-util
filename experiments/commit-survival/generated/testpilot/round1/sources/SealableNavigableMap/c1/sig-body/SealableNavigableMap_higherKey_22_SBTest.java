package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#higherKey(Object)}.
 */
public class SealableNavigableMap_higherKey_22_SBTest {

    @Test
    public void testHigherKey() {
        // Set up a backing TreeMap with a known ordering.
        NavigableMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Create the sealable wrapper.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing);

        // Normal (existing key) – should return the next higher key.
        assertEquals(Integer.valueOf(3), map.higherKey(1));

        // Non‑existing key that falls between two entries – should still return the next higher key.
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        // Highest key – there is no higher key, so null is expected.
        assertNull(map.higherKey(5));

        // Key lower than any entry – should return the first key.
        assertEquals(Integer.valueOf(1), map.higherKey(0));

        // Verify that the method continues to work after the map is sealed (read‑only operation).
        map.seal();
        assertEquals(Integer.valueOf(3), map.higherKey(1));
        assertNull(map.higherKey(5));

        // Null key – TreeMap throws NullPointerException for natural ordering, so we expect the same.
        try {
            map.higherKey(null);
            fail("Expected NullPointerException when calling higherKey(null)");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
