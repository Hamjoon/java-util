package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.Arrays;
import java.util.TreeMap;

/**
 * Fixed test for {@link SealableNavigableMap#keySet()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>Type arguments could not be inferred for the raw constructor call.</li>
 *   <li>The {@code seal()} method was not found because the concrete
 *       {@code SealableNavigableMap} requires a backing {@link TreeMap}
 *       to be supplied via its generic constructor.</li>
 * </ul>
 * This version supplies the explicit generic types and a backing {@code TreeMap},
 * allowing the map to be instantiated and sealed correctly.
 */
public class SealableNavigableMap_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a mutable SealableNavigableMap with an explicit backing TreeMap
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());

        // Populate the map
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Obtain the key set view
        Set<Integer> keys = map.keySet();

        // Verify that the key set reflects the current map contents
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain 1, 2, 3", keys.containsAll(Arrays.asList(1, 2, 3)));

        // Modify the underlying map and ensure the key set view updates accordingly
        map.put(4, "four");
        assertEquals("Key set should reflect added entry", 4, keys.size());
        assertTrue("Key set should now contain 4", keys.contains(4));

        // Seal the map – after this the map (and its key set) must become unmodifiable
        map.seal();

        // Attempt to modify the key set; expect UnsupportedOperationException
        try {
            keys.remove(1);
            fail("Expected UnsupportedOperationException when removing from a sealed keySet");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }

        // Also verify that the map itself cannot be modified after sealing
        try {
            map.put(5, "five");
            fail("Expected UnsupportedOperationException when putting into a sealed map");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }
    }
}
