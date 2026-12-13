package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#firstKey()}.
 */
public class SealableNavigableMap_firstKey_10_STest {

    @Test
    public void testFirstKey() {
        // Arrange: create a delegate TreeMap and wrap it with SealableNavigableMap
        TreeMap<Integer, String> delegate = new TreeMap<>();
        // Explicitly specify the generic types for the constructor to avoid inference issues
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(delegate);

        // Act: populate the map with out‑of‑order keys
        map.put(2, "b");
        map.put(1, "a");
        map.put(3, "c");

        // Assert: firstKey should return the smallest key (1)
        assertEquals(Integer.valueOf(1), map.firstKey());

        // Act: clear the map to make it empty
        map.clear();

        // Assert: firstKey on an empty map must throw NoSuchElementException
        try {
            map.firstKey();
            fail("Expected NoSuchElementException when calling firstKey() on an empty map");
        } catch (NoSuchElementException expected) {
            // expected exception – test passes
        }
    }
}
