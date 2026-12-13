package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeMap;

public class SealableNavigableMap_navigableKeySet_26_STest {

    @Test
    public void testNavigableKeySet() {
        // Create a SealableNavigableMap backed by a TreeMap (natural ordering)
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new TreeMap<>());

        // Populate the map
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);

        // Obtain the navigable key set view
        NavigableSet<String> keySet = map.navigableKeySet();

        // Verify size and presence of keys
        assertEquals("Key set should contain three elements", 3, keySet.size());
        assertTrue("Key set should contain key 'b'", keySet.contains("b"));

        // Verify natural ordering of the keys
        assertEquals("First key should be 'a'", "a", keySet.first());
        assertEquals("Last key should be 'c'", "c", keySet.last());

        // Verify iterator order matches natural ordering
        assertArrayEquals("Iterator order should be a, b, c",
                new String[]{"a", "b", "c"},
                keySet.toArray(new String[0]));

        // Modifying the key set should affect the underlying map
        assertTrue("Removing 'b' via keySet should succeed", keySet.remove("b"));
        assertFalse("Map should no longer contain key 'b'", map.containsKey("b"));
        assertEquals("Map size should be reduced to 2", 2, map.size());

        // Seal the map – further modifications via the key set must be prohibited
        map.seal();

        // The view must still reflect the current contents
        assertTrue("Key set should still contain 'a' after sealing", keySet.contains("a"));
        assertTrue("Key set should still contain 'c' after sealing", keySet.contains("c"));
        assertEquals("Key set size should remain 2 after sealing", 2, keySet.size());

        // Attempting to modify the sealed key set must throw UnsupportedOperationException
        try {
            keySet.remove("a");
            fail("Expected UnsupportedOperationException when removing from a sealed key set");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            keySet.add("d");
            fail("Expected UnsupportedOperationException when adding to a sealed key set");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
