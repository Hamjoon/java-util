package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableMap#higherKey(Object)}.
 */
public class SealableNavigableMap_higherKey_22_STest {

    @Test
    public void testHigherKey() {
        // Create a mutable SealableNavigableMap and populate it.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Basic higherKey behavior on existing keys.
        assertEquals(Integer.valueOf(3), map.higherKey(1));
        assertEquals(Integer.valueOf(5), map.higherKey(3));

        // higherKey on a non‑existent key should return the next greater key.
        assertEquals(Integer.valueOf(3), map.higherKey(2));
        assertEquals(Integer.valueOf(1), map.higherKey(0));

        // When there is no greater key, higherKey must return null.
        assertNull(map.higherKey(5));
        assertNull(map.higherKey(6));

        // Seal the map and verify that higherKey still works (read‑only operations must remain functional).
        map.seal();
        assertEquals(Integer.valueOf(5), map.higherKey(3));
        assertNull(map.higherKey(5));

        // Verify that attempting to modify the sealed map throws the expected exception.
        try {
            map.put(7, "seven");
            fail("Expected IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException ignored) {
            // Expected path.
        }
    }
}
