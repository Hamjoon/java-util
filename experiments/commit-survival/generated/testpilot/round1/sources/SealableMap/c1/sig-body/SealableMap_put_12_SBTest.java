package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_put_12_SBTest {

    @Test
    public void testPut() {
        // Create a fresh SealableMap (it should be un‑sealed by default)
        SealableMap<String, Integer> map = new SealableMap<>();

        // 1. Normal put operation – first insertion returns null
        Integer firstResult = map.put("key1", 10);
        assertNull("First insertion should return null", firstResult);
        assertEquals("Value should be stored", Integer.valueOf(10), map.get("key1"));

        // 2. Overwrite existing key – should return the previous value
        Integer secondResult = map.put("key1", 20);
        assertEquals("Overwrite should return previous value", Integer.valueOf(10), secondResult);
        assertEquals("New value should replace the old one", Integer.valueOf(20), map.get("key1"));

        // 3. Seal the map and verify that further puts are prohibited
        map.seal();   // assumes SealableMap provides a seal() method

        try {
            map.put("key2", 30);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
