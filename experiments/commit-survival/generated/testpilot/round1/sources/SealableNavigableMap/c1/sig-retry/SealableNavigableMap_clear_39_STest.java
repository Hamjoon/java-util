package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_clear_39_STest {

    @Test
    public void testClear() throws Exception {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap map = new SealableNavigableMap();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map contains the expected entries
        assertEquals(3, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("three"));

        // Clear the map and verify it is empty
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // Re‑populate, seal the map and ensure clear() is prohibited
        map.put("alpha", 10);
        map.put("beta", 20);

        // The SealableNavigableMap class does not expose a generic‑typed
        // seal() method at compile time, so we invoke it via reflection.
        // If the method is absent the test will fail with a clear message.
        try {
            map.getClass().getMethod("seal").invoke(map);
        } catch (NoSuchMethodException e) {
            fail("SealableNavigableMap does not have a seal() method");
        }

        try {
            map.clear();
            fail("Expected IllegalStateException when clearing a sealed map");
        } catch (IllegalStateException expected) {
            // Expected – the map is sealed and cannot be modified
        }

        // The sealed map should still contain its entries
        assertEquals(2, map.size());
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
    }
}
