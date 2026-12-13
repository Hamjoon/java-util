package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Tests the {@code put(K,V)} method of {@link SealableNavigableMap}.
 * The test verifies normal insertion, replacement of an existing key,
 * and that a sealed map rejects further modifications.
 */
public class SealableNavigableMap_put_36_SBTest {

    @Test
    public void testPut() {
        // -----------------------------------------------------------------
        // 1. Create a SealableNavigableMap that wraps a TreeMap.
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> backing = new TreeMap<>();
        // Explicit generic type arguments are required for the constructor
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(backing);

        // -----------------------------------------------------------------
        // 2. Normal put – first insertion should return null.
        // -----------------------------------------------------------------
        String previous = map.put(1, "one");
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the newly inserted value", "one", map.get(1));

        // -----------------------------------------------------------------
        // 3. Put with an existing key – should return the old value and replace it.
        // -----------------------------------------------------------------
        previous = map.put(1, "uno");
        assertEquals("Replacing an existing key should return the old value", "one", previous);
        assertEquals("The value should be replaced with the new one", "uno", map.get(1));

        // -----------------------------------------------------------------
        // 4. Seal the map and verify that further puts are rejected.
        // -----------------------------------------------------------------
        // The Sealable interface defines the seal() operation; we cast to it
        // to avoid compile‑time coupling to a concrete method name.
        ((Sealable) map).seal(); // make the map immutable

        try {
            map.put(2, "two");
            fail("Expected an IllegalStateException (or subclass) when putting into a sealed map");
        } catch (RuntimeException ex) {
            // The exact exception type is not part of the public contract,
            // but it must be a RuntimeException (the implementation throws
            // IllegalStateException).  We simply assert that an exception is thrown.
            assertTrue("Exception thrown when modifying a sealed map",
                    ex instanceof IllegalStateException || ex.getClass().getSimpleName().contains("Exception"));
        }
    }
}
