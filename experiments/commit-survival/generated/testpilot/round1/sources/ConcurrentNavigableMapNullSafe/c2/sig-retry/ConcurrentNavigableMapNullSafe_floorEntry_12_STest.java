package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Map.Entry;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorEntry_12_STest {

    @Test
    public void testFloorEntry() {
        // Arrange – a simple NavigableMap with a few entries
        NavigableMap<Integer, String> backingMap = new TreeMap<>();
        backingMap.put(1, "one");
        backingMap.put(3, "three");
        backingMap.put(5, "five");

        // Wrap the map with the null‑safe implementation
        // Explicit type arguments are required to avoid the type‑inference error.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Act & Assert – key that is present
        Entry<Integer, String> exact = safeMap.floorEntry(3);
        assertNotNull("Exact match should not be null", exact);
        assertEquals(Integer.valueOf(3), exact.getKey());
        assertEquals("three", exact.getValue());

        // Act & Assert – key that is not present but has a lower entry
        Entry<Integer, String> lower = safeMap.floorEntry(4);
        assertNotNull("Lower entry should not be null", lower);
        assertEquals(Integer.valueOf(3), lower.getKey());
        assertEquals("three", lower.getValue());

        // Act & Assert – key lower than any entry returns null
        assertNull("No entry should be returned for key < smallest key", safeMap.floorEntry(0));

        // Act & Assert – null key is handled safely (should return null, not throw)
        assertNull("Null key should be handled safely and return null", safeMap.floorEntry(null));
    }
}
