package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableNavigableMap_put_36_STest {

    @Test
    public void testPut() {
        // Create an empty SealableNavigableMap with explicit generic arguments
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();

        // 1. First insertion – should return null and store the value
        Integer previous = map.put("a", 1);
        assertNull("First put should return null", previous);
        assertEquals("Map size should be 1 after first put", 1, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));

        // 2. Replace existing key – should return the old value and keep size unchanged
        previous = map.put("a", 2);
        assertEquals("Previous value should be 1", Integer.valueOf(1), previous);
        assertEquals("Map size should remain 1 after replace", 1, map.size());
        assertEquals(Integer.valueOf(2), map.get("a"));

        // 3. Add a second key – should return null and increase size
        previous = map.put("b", 3);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Map size should be 2 after adding second key", 2, map.size());
        assertThat(map.keySet(), Matchers.containsInAnyOrder("a", "b"));

        // 4. Seal the map and verify that further modifications are prohibited
        ((Sealable) map).seal(); // SealableNavigableMap implements Sealable
        try {
            map.put("c", 4);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – map is sealed
        }
    }
}
