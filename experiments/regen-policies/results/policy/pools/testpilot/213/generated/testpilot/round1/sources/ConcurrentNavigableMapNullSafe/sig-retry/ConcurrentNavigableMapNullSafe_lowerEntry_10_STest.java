package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_STest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a simple NavigableMap with known ordering
        NavigableMap<Integer, String> baseMap = new TreeMap<>();
        baseMap.put(1, "one");
        baseMap.put(3, "three");
        baseMap.put(5, "five");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(baseMap);

        // Act & Assert: key that has a lower entry
        Map.Entry<Integer, String> entry = safeMap.lowerEntry(4);
        assertNotNull("lowerEntry(4) should return a non‑null entry", entry);
        assertEquals("The key of the lower entry should be 3", Integer.valueOf(3), entry.getKey());
        assertEquals("The value of the lower entry should be \"three\"", "three", entry.getValue());

        // Act & Assert: key smaller than any entry – should return null
        assertNull("lowerEntry(0) should return null when no lower key exists", safeMap.lowerEntry(0));

        // Act & Assert: null key – the contract of ConcurrentNavigableMapNullSafe is to be null‑safe,
        // so it should simply return null rather than throwing NPE
        assertNull("lowerEntry(null) should return null for a null key", safeMap.lowerEntry(null));
    }
}
