package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableMap#putAll(Map)}.
 */
public class SealableMap_putAll_14_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a SealableMap backed by a regular HashMap
        Map<String, Integer> backing = new HashMap<>();
        SealableMap<String, Integer> sealable = new SealableMap<>(backing);

        // Act: putAll a non‑empty map while the SealableMap is NOT sealed
        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("one", 1);
        toAdd.put("two", 2);
        sealable.putAll(toAdd);

        // Assert: the entries are present in the SealableMap (and thus in the backing map)
        assertEquals("Size after first putAll", 2, sealable.size());
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertTrue("Backing map should contain the same entries", backing.containsKey("one") && backing.containsKey("two"));

        // Act: seal the map and attempt another putAll
        sealable.seal();

        Map<String, Integer> more = new HashMap<>();
        more.put("three", 3);
        try {
            sealable.putAll(more);
            fail("Expected IllegalStateException when calling putAll on a sealed SealableMap");
        } catch (IllegalStateException e) {
            // Expected exception – verify that the map state has not changed
            assertEquals("Size should remain unchanged after failed putAll on sealed map", 2, sealable.size());
            assertNull("Key 'three' must not have been added", sealable.get("three"));
        }
    }
}
