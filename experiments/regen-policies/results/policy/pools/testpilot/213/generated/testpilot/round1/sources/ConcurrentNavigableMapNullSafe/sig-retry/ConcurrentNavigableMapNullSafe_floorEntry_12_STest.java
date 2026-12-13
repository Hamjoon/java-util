package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorEntry_12_STest {

    @Test
    public void testFloorEntry() {
        // Arrange: create a backing map with a known ordering
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation
        // Explicit generic type arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act & Assert: key that is present – should return the exact entry
        Map.Entry<Integer, String> exact = safeMap.floorEntry(5);
        assertNotNull("Exact match should not be null", exact);
        assertEquals(Integer.valueOf(5), exact.getKey());
        assertEquals("five", exact.getValue());

        // Act & Assert: key that is not present but has a lower entry – should return the greatest lower key
        Map.Entry<Integer, String> lower = safeMap.floorEntry(4);
        assertNotNull("Lower match should not be null", lower);
        assertEquals(Integer.valueOf(3), lower.getKey());
        assertEquals("three", lower.getValue());

        // Act & Assert: key lower than any entry – should return null
        assertNull("No entry should be found for key below the smallest", safeMap.floorEntry(0));

        // Act & Assert: null key – null‑safe implementation must return null rather than throwing NPE
        assertNull("Null key should safely return null", safeMap.floorEntry(null));
    }
}
