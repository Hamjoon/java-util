package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#containsKey(Object)}.
 */
public class SealableNavigableMap_containsKey_5_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing TreeMap and wrap it with SealableNavigableMap
        NavigableMap<String, Integer> backing = new TreeMap<>();
        // Explicitly specify the generic type arguments for the constructor
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(backing);

        // Populate the map with a few entries
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Act & Assert: verify that existing keys are reported as present
        assertTrue("Map should contain key 'alpha'", map.containsKey("alpha"));
        assertTrue("Map should contain key 'beta'", map.containsKey("beta"));
        assertTrue("Map should contain key 'gamma'", map.containsKey("gamma"));

        // Act & Assert: verify that a non‑existent key is reported as absent
        assertFalse("Map should not contain key 'delta'", map.containsKey("delta"));

        // Act & Assert: verify that null is handled correctly (TreeMap does not allow null keys)
        // The contract of NavigableMap states that containsKey(null) should return false
        assertFalse("Map should not contain a null key", map.containsKey(null));
    }
}
