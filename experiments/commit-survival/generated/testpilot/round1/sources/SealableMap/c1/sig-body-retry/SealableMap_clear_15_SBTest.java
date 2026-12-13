package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableMap#clear()}.
 */
public class SealableMap_clear_15_SBTest {

    @Test
    public void testClear() {
        // ----- Normal (unsealed) behavior -----
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);

        // SealableMap does not provide a constructor that accepts a backing map,
        // so we create an empty instance and copy the entries.
        SealableMap<String, Integer> sealable = new SealableMap<>();
        sealable.putAll(backing);

        // Verify map is populated before clear
        assertEquals("Map should contain 2 entries before clear", 2, sealable.size());

        // Clear the map
        sealable.clear();

        // After clear the map must be empty and the backing map must also be empty
        assertEquals("Map should be empty after clear", 0, sealable.size());
        assertTrue("Backing map should be empty after clear", backing.isEmpty());

        // ----- Sealed behavior -----
        sealable.put("three", 3);
        // Seal the map – the SealableMap API provides a seal() method
        sealable.seal();

        // Attempting to clear a sealed map must throw IllegalStateException
        try {
            sealable.clear();
            fail("Expected IllegalStateException when clearing a sealed SealableMap");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message mentions sealing (optional)
            assertTrue("Exception message should mention sealing",
                    e.getMessage() == null || e.getMessage().toLowerCase().contains("sealed"));
        }

        // Ensure the map still contains the entry added before sealing
        assertEquals("Sealed map should still contain its entry after failed clear", 1, sealable.size());
        assertEquals("Value for key 'three' should remain unchanged", Integer.valueOf(3), sealable.get("three"));
    }
}
