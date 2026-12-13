package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Fixed test for {@link SealableNavigableMap#pollFirstEntry()}.
 * <p>
 * The original test failed to compile because:
 * <ul>
 *   <li>The {@code SealableNavigableMap} class in this project is a raw (non‑generic) type,
 *       so the diamond operator and generic type arguments cannot be used.</li>
 *   <li>The {@code seal()} method is defined in the {@link Sealable} interface, not directly
 *       on the map class, so it must be invoked via a cast to {@code Sealable}.</li>
 * </ul>
 * This version uses the raw type and casts appropriately while preserving the original
 * test logic.
 */
public class SealableNavigableMap_pollFirstEntry_34_STest {

    @Test
    public void testPollFirstEntry() {
        // Create a mutable (unsealed) SealableNavigableMap and populate it.
        // The class is raw, so we use the raw constructor.
        SealableNavigableMap map = new SealableNavigableMap();
        map.put(2, "b");
        map.put(1, "a");
        map.put(3, "c");

        // pollFirstEntry should return the entry with the smallest key (1).
        @SuppressWarnings("unchecked")
        Map.Entry<Integer, String> first = (Map.Entry<Integer, String>) map.pollFirstEntry();
        assertNotNull("First entry should not be null", first);
        assertEquals("Key of first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("Value of first entry should be 'a'", "a", first.getValue());

        // The map should now contain the remaining two entries.
        assertEquals("Map size should be 2 after polling first entry", 2, map.size());
        assertEquals("New first key should be 2", Integer.valueOf(2), map.firstKey());

        // Seal the map – further structural modifications must be prohibited.
        // The seal() method is defined in the Sealable interface.
        ((Sealable) map).seal();

        // After sealing, pollFirstEntry must throw UnsupportedOperationException.
        try {
            map.pollFirstEntry();
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes.
        }
    }
}
