package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_put_12_SBTest {

    @Test
    public void testPut() {
        // Create a fresh SealableMap (it should be un‑sealed by default)
        // SealableMap is not generic in this library version, so we use the raw type.
        SealableMap map = new SealableMap();

        // 1. Normal put operation – first insertion returns null
        Object firstResult = map.put("key1", 10);
        assertNull("First insertion should return null", firstResult);
        assertEquals("Value should be stored", Integer.valueOf(10), map.get("key1"));

        // 2. Overwrite existing key – should return the previous value
        Object secondResult = map.put("key1", 20);
        assertEquals("Overwrite should return previous value", Integer.valueOf(10), secondResult);
        assertEquals("New value should replace the old one", Integer.valueOf(20), map.get("key1"));

        // 3. Seal the map and verify that further puts are prohibited
        // The SealableMap class provides a public seal() method that makes the map immutable.
        map.seal();

        try {
            map.put("key2", 30);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
