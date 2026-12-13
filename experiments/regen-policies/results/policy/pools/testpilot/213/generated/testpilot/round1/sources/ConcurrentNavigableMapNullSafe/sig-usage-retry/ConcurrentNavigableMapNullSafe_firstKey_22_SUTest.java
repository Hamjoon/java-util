package com.cedarsoftware.util;

import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstKey_22_SUTest {

    @Test
    public void testFirstKey() {
        // Create an empty map and verify that firstKey() throws NoSuchElementException
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertThrows("firstKey() should throw NoSuchElementException for an empty map",
                NoSuchElementException.class, map::firstKey);

        // Populate the map with several keys in non‑sorted order.
        map.put("beta", 2);
        map.put("alpha", 1);
        map.put("gamma", 3);
        map.put("delta", 4);

        // The smallest key (lexicographically) is "alpha".
        assertEquals("firstKey() should return the smallest key", "alpha", map.firstKey());

        // Remove the smallest key and verify that the next smallest is returned.
        map.remove("alpha");
        assertEquals("firstKey() should now return the next smallest key", "beta", map.firstKey());

        // Clear the map again and confirm that NoSuchElementException is thrown.
        map.clear();
        assertThrows("firstKey() should throw NoSuchElementException after clearing the map",
                NoSuchElementException.class, map::firstKey);
    }
}
