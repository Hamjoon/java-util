package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherEntry_16_STest {

    @Test
    public void testHigherEntry() {
        // Prepare a simple NavigableMap with a few entries.
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicit type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // 1. Normal case – key has a higher entry.
        Map.Entry<Integer, String> higher = safeMap.higherEntry(2);
        assertNotNull("higherEntry(2) should not be null", higher);
        assertEquals("Higher key should be 5", Integer.valueOf(5), higher.getKey());
        assertEquals("Higher value should be \"five\"", "five", higher.getValue());

        // 2. Edge case – key is the greatest element, expect null.
        assertNull("higherEntry(5) should be null because 5 is the greatest key", safeMap.higherEntry(5));

        // 3. Null‑safety – passing null should return null rather than throwing NPE.
        assertNull("higherEntry(null) should be null (null‑safe behavior)", safeMap.higherEntry(null));
    }
}
