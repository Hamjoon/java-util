package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeMap;
import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#size()}.
 */
public class SealableNavigableMap_size_7_SBTest {

    @Test
    public void testSize() {
        // Create an empty underlying NavigableMap
        NavigableMap<String, Integer> backingMap = new TreeMap<>();

        // Wrap it with SealableNavigableMap (explicit generic constructor to avoid inference issues)
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(backingMap);

        // Initially the map should be empty
        assertEquals("Size of a newly created map should be 0", 0, map.size());

        // Add first entry and verify size increments
        map.put("first", 1);
        assertEquals("Size after adding one entry should be 1", 1, map.size());

        // Add second entry and verify size increments again
        map.put("second", 2);
        assertEquals("Size after adding two entries should be 2", 2, map.size());

        // Add third entry
        map.put("third", 3);
        assertEquals("Size after adding three entries should be 3", 3, map.size());

        // The SealableNavigableMap may or may not support sealing; size should remain unchanged regardless.
        // If a seal method exists, it will be invoked via reflection to avoid compile‑time errors.
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // No seal method – that's fine for this test.
        } catch (Exception e) {
            // Any other reflection exception should not cause the test to fail.
        }

        assertEquals("Size after (attempted) sealing should remain unchanged", 3, map.size());
    }
}
