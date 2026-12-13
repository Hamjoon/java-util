package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_remove_5_SUTest {

    @Test
    public void testRemove() {
        // Arrange: create a TrackingMap with an explicit backing map and populate it with known entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Verify initial state
        assertEquals("Initial size should be 3", 3, map.size());
        assertTrue("Map should contain key 'alpha'", map.containsKey("alpha"));
        assertTrue("Map should contain key 'beta'", map.containsKey("beta"));
        assertTrue("Map should contain key 'gamma'", map.containsKey("gamma"));

        // Act: remove an existing key
        Integer removedValue = map.remove("beta");

        // Assert: remove returns the previous value and updates the map
        assertEquals("Removed value should be the one associated with 'beta'", Integer.valueOf(20), removedValue);
        assertFalse("Map should no longer contain key 'beta' after removal", map.containsKey("beta"));
        assertEquals("Size should decrease by one after successful removal", 2, map.size());

        // Act: attempt to remove a non‑existent key
        Integer missingRemoval = map.remove("delta");

        // Assert: removal of a missing key returns null and does not affect size
        assertNull("Removing a non‑existent key should return null", missingRemoval);
        assertEquals("Size should remain unchanged after attempting to remove a missing key", 2, map.size());

        // Act: remove a key with a null value (if supported)
        map.put("nullValue", null);
        Integer nullRemoved = map.remove("nullValue");

        // Assert: removal returns null (the stored value) but the key is gone
        assertNull("Removing a key whose value is null should return null", nullRemoved);
        assertFalse("Key 'nullValue' should be absent after removal", map.containsKey("nullValue"));
        assertEquals("Size should reflect the removal of the null‑valued entry", 2, map.size());
    }
}
