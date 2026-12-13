package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_STest {

    @Test
    public void testCeilingEntry() {
        // Set up a backing NavigableMap with a known ordering.
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1. Exact match – the key exists in the map.
        Map.Entry<Integer, String> exact = safeMap.ceilingEntry(3);
        assertNotNull("Exact match should not be null", exact);
        assertEquals(Integer.valueOf(3), exact.getKey());
        assertEquals("three", exact.getValue());

        // 2. No exact match – the smallest key greater than the supplied key is returned.
        Map.Entry<Integer, String> higher = safeMap.ceilingEntry(2);
        assertNotNull("Higher entry should not be null", higher);
        assertEquals(Integer.valueOf(3), higher.getKey());
        assertEquals("three", higher.getValue());

        // 3. Key greater than any entry – should return null.
        assertNull("Ceiling of a key beyond the highest entry must be null", safeMap.ceilingEntry(10));

        // 4. Null key – the null‑safe wrapper is expected to return null rather than throwing NPE.
        assertNull("Ceiling of a null key must be null", safeMap.ceilingEntry(null));

        // 5. Verify that changes to the underlying map are reflected.
        backing.put(4, "four");
        Map.Entry<Integer, String> afterUpdate = safeMap.ceilingEntry(4);
        assertNotNull(afterUpdate);
        assertEquals(Integer.valueOf(4), afterUpdate.getKey());
        assertEquals("four", afterUpdate.getValue());
    }
}
