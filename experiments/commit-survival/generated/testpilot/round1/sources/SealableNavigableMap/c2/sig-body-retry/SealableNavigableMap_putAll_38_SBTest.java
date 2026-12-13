package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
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
        // SealableNavigableMap does not provide a no‑arg constructor; it requires a Comparator.
        // Passing {@code null} uses the natural ordering of the keys.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(null);

        // Populate the map while it is mutable.
        Map<String, Integer> firstBatch = new HashMap<>();
        firstBatch.put("alpha", 1);
        firstBatch.put("beta", 2);
        map.putAll(firstBatch);

        // Verify that the entries have been added.
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("beta"));
        assertEquals(2, map.size());

        // Seal the map – after this point any mutating operation should fail.
        // The sealing operation is defined in the SealableMap interface.
        ((SealableMap) map).seal();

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
