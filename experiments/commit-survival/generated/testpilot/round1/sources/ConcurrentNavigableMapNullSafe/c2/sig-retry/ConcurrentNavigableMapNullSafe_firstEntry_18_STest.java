package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_firstEntry_18_STest {

    @Test
    public void testFirstEntry() {
        // ----- Scenario 1: non‑empty map -----
        NavigableMap<String, Integer> underlying = new ConcurrentSkipListMap<>();
        underlying.put("b", 2);
        underlying.put("a", 1);   // "a" is the smallest key
        underlying.put("c", 3);

        // Explicit generic type arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(underlying);

        Map.Entry<String, Integer> first = safeMap.firstEntry();

        assertNotNull("firstEntry() should not return null for a non‑empty map", first);
        assertEquals("The key of the first entry should be the smallest key", "a", first.getKey());
        assertEquals("The value of the first entry should match the underlying map",
                Integer.valueOf(1), first.getValue());

        // ----- Scenario 2: empty map -----
        NavigableMap<String, Integer> emptyUnderlying = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> emptySafeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(emptyUnderlying);

        assertNull("firstEntry() should return null for an empty map", emptySafeMap.firstEntry());

        // ----- Scenario 3: underlying map is null (null‑safe behavior) -----
        ConcurrentNavigableMapNullSafe<String, Integer> nullSafeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(null);
        assertNull("firstEntry() should return null when the underlying map is null",
                nullSafeMap.firstEntry());
    }
}
