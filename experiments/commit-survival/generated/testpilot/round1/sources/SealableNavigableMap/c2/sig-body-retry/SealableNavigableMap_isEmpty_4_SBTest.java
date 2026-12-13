package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#isEmpty()}.
 */
public class SealableNavigableMap_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() {
        // Arrange: create an underlying NavigableMap and wrap it.
        TreeMap<String, Integer> backing = new TreeMap<>();
        // Explicitly specify the generic type arguments on the constructor to avoid
        // diamond‑operator inference issues with the SealableNavigableMap class.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(backing);

        // Act & Assert: a newly created map should be empty.
        assertTrue("Map should be empty when no entries have been added", map.isEmpty());

        // Act: add an entry.
        map.put("key", 42);

        // Assert: map is no longer empty.
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());
    }
}
