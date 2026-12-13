package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.NavigableMap;

/**
 * Tests the {@code navigableKeySet()} method of {@link SealableNavigableMap}.
 * The test verifies:
 * <ul>
 *   <li>The returned set reflects the current keys of the map.</li>
 *   <li>Mutations performed through the set affect the underlying map.</li>
 *   <li>After the map is sealed, any mutating operation on the set throws an exception.</li>
 * </ul>
 */
public class SealableNavigableMap_navigableKeySet_26_SBTest {

    @Test
    public void testNavigableKeySet() {
        // --------------------------------------------------------------------
        // 1. Build a mutable underlying map and wrap it with SealableNavigableMap
        // --------------------------------------------------------------------
        NavigableMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "one");
        backing.put(2, "two");

        // Explicit type arguments are required for the constructor
        SealableNavigableMap<Integer, String> sealableMap = new SealableNavigableMap<Integer, String>(backing);

        // --------------------------------------------------------------------
        // 2. Obtain the navigable key set and verify its initial contents
        // --------------------------------------------------------------------
        NavigableSet<Integer> keySet = sealableMap.navigableKeySet();
        assertEquals("Initial key set size", 2, keySet.size());
        assertTrue("Key set should contain 1", keySet.contains(1));
        assertTrue("Key set should contain 2", keySet.contains(2));
        assertArrayEquals("Key order must be natural", new Integer[]{1, 2}, keySet.toArray(new Integer[0]));

        // --------------------------------------------------------------------
        // 3. Mutate the underlying map and ensure the key set reflects the change
        // --------------------------------------------------------------------
        sealableMap.put(3, "three");
        assertTrue("Key set should reflect newly added key 3", keySet.contains(3));
        assertEquals("Key set size after map.put", 3, keySet.size());

        // --------------------------------------------------------------------
        // 4. Mutate the map via the key set and verify the map updates accordingly
        // --------------------------------------------------------------------
        assertTrue("Removing key 1 via keySet should succeed", keySet.remove(1));
        assertFalse("Map should no longer contain key 1", sealableMap.containsKey(1));
        assertEquals("Key set size after removal", 2, keySet.size());

        // --------------------------------------------------------------------
        // 5. Seal the map and confirm that any further mutating operation on the
        //    key set throws an exception (UnsupportedOperationException or IllegalStateException)
        // --------------------------------------------------------------------
        sealableMap.seal(); // make the map immutable

        // Adding a new key via the set must fail
        try {
            keySet.add(4);
            fail("Adding to a sealed key set should have thrown an exception");
        } catch (Exception e) {
            assertTrue("Expected UnsupportedOperationException or IllegalStateException when adding to sealed set",
                    e instanceof UnsupportedOperationException || e instanceof IllegalStateException);
        }

        // Removing a key via the set must also fail
        try {
            keySet.remove(2);
            fail("Removing from a sealed key set should have thrown an exception");
        } catch (Exception e) {
            assertTrue("Expected UnsupportedOperationException or IllegalStateException when removing from sealed set",
                    e instanceof UnsupportedOperationException || e instanceof IllegalStateException);
        }

        // The underlying map must remain unchanged after the failed attempts
        assertTrue("Map should still contain key 2 after failed removal", sealableMap.containsKey(2));
        assertFalse("Map should not contain key 4 after failed addition", sealableMap.containsKey(4));
    }
}
