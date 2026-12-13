package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link SealableNavigableMap}.
 * The test verifies that:
 * <ul>
 *   <li>Entries from the supplied map are added when the map is not sealed.</li>
 *   <li>An {@code IllegalStateException} (the exception thrown by {@code throwIfSealed()})
 *       is raised when attempting to {@code putAll} after the map has been sealed.</li>
 * </ul>
 */
public class SealableNavigableMap_putAll_38_SBTest {

    @Test
    public void testPutAll() {
        // Create a SealableNavigableMap and populate it via putAll while it is mutable.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();

        Map<String, Integer> firstBatch = new HashMap<>();
        firstBatch.put("alpha", 1);
        firstBatch.put("beta", 2);
        map.putAll(firstBatch);

        // Verify that the entries have been added.
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("beta"));
        assertEquals(2, map.size());

        // Seal the map – after this point any mutating operation should fail.
        map.seal();

        // Prepare a second batch of entries that we will try to add after sealing.
        Map<String, Integer> secondBatch = new HashMap<>();
        secondBatch.put("gamma", 3);

        // Attempting to putAll on a sealed map must throw IllegalStateException.
        try {
            map.putAll(secondBatch);
            fail("Expected IllegalStateException when calling putAll on a sealed SealableNavigableMap");
        } catch (IllegalStateException expected) {
            // Expected path – the map is sealed.
        }

        // Ensure that the second batch was not added.
        assertNull("Sealed map should not contain newly added key", map.get("gamma"));
        assertEquals("Map size must remain unchanged after failed putAll", 2, map.size());
    }
}
