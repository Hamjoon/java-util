package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.NavigableMap;

/**
 * Tests the {@code put(K,V)} method of {@link SealableNavigableMap}.
 *
 * The test verifies:
 * <ul>
 *   <li>Inserting a new key returns {@code null} and stores the value.</li>
 *   <li>Inserting a duplicate key returns the previous value and replaces it.</li>
 *   <li>After the map is sealed, any attempt to {@code put} throws {@link IllegalStateException}.</li>
 * </ul>
 */
public class SealableNavigableMap_put_36_STest {

    @Test
    public void testPut() {
        // Create an empty SealableNavigableMap
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();

        // 1. Put a new entry – should return null (no previous value)
        Integer previous = map.put("one", 1);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Map size should be 1 after first insertion", 1, map.size());
        assertEquals("Value associated with 'one' should be 1", Integer.valueOf(1), map.get("one"));

        // 2. Put another new entry
        previous = map.put("two", 2);
        assertNull("Putting another new key should return null", previous);
        assertEquals("Map size should be 2 after second insertion", 2, map.size());
        assertEquals("Value associated with 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // 3. Replace an existing key – should return the old value
        previous = map.put("one", 10);
        assertEquals("Replacing an existing key should return the old value", Integer.valueOf(1), previous);
        assertEquals("Map size must stay unchanged after replacement", 2, map.size());
        assertEquals("New value for 'one' should be 10", Integer.valueOf(10), map.get("one"));

        // 4. Seal the map and verify that further puts are prohibited
        ((Sealable) map).seal(); // seal via the Sealable interface

        try {
            map.put("three", 3);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
            assertTrue("Exception message should mention that the map is sealed",
                    e.getMessage() != null && e.getMessage().toLowerCase().contains("sealed"));
        }

        // Ensure the map content is unchanged after the failed put
        assertEquals("Map size must remain 2 after failed put on sealed map", 2, map.size());
        assertNull("Key 'three' must not be present", map.get("three"));
    }
}
