package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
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

        // Wrap it with SealableNavigableMap
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(backingMap);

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

        // Seal the map (if supported) and ensure size remains unchanged
        try {
            map.seal();
        } catch (UnsupportedOperationException | NoSuchMethodError ignored) {
            // Some versions may not expose a seal() method; the test still validates size behavior.
        }
        assertEquals("Size after sealing should remain unchanged", 3, map.size());
    }
}
