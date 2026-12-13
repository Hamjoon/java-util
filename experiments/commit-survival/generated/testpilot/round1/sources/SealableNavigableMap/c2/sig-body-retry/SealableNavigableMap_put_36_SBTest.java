package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.NavigableMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

/**
 * Tests the {@code put(K,V)} method of {@link SealableNavigableMap}.
 *
 * The test verifies:
 * <ul>
 *   <li>Normal insertion returns {@code null} for a new key.</li>
 *   <li>Inserting a value for an existing key returns the previous value.</li>
 *   <li>The map reflects the latest value after a replacement.</li>
 *   <li>After the map is sealed, any call to {@code put} throws {@link IllegalStateException}.</li>
 * </ul>
 */
public class SealableNavigableMap_put_36_SBTest {

    @Test
    public void testPut() throws Exception {
        // Arrange: create a SealableNavigableMap backed by a TreeMap
        NavigableMap<String, Integer> backing = new TreeMap<>();
        // Explicit generic arguments are required – the diamond operator cannot infer them here.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(backing);

        // Act & Assert: first insertion should return null (no previous value)
        Integer previous = map.put("alpha", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the inserted value", Integer.valueOf(1), map.get("alpha"));

        // Act & Assert: inserting a new value for the same key should return the old value
        previous = map.put("alpha", 2);
        assertEquals("Replacing an existing key should return the old value", Integer.valueOf(1), previous);
        assertEquals("Map should now contain the new value", Integer.valueOf(2), map.get("alpha"));

        // Seal the map. The `seal` method is package‑private/protected in the current implementation,
        // so we invoke it via reflection.
        Method sealMethod = map.getClass().getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(map);

        // After sealing, any attempt to modify the map must throw IllegalStateException.
        try {
            map.put("beta", 3);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message (if any) matches the implementation.
            // Some implementations use a generic message; we only assert that a message is present.
            assertNotNull("Exception message should not be null", e.getMessage());
        }
    }
}
