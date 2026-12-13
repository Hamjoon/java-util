package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorKey_13_SUTest {

    @Test
    public void testFloorKey() {
        // Arrange: create a backing ConcurrentSkipListMap with a few keys
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act & Assert
        // Exact match – should return the key itself
        assertEquals(Integer.valueOf(3), map.floorKey(3));

        // No exact match – should return the greatest key less than the supplied key
        assertEquals(Integer.valueOf(3), map.floorKey(4));

        // Key smaller than the smallest entry – should return null
        assertNull(map.floorKey(0));

        // Null key – the null‑safe implementation must not throw NPE and should return null
        assertNull(map.floorKey(null));

        // Verify that the underlying map has not been altered by the calls above
        assertEquals(3, backing.size());
        assertTrue(backing.containsKey(1));
        assertTrue(backing.containsKey(3));
        assertTrue(backing.containsKey(5));
    }
}
