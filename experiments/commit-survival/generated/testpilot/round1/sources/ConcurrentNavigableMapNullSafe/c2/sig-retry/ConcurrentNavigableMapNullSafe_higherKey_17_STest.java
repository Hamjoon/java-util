package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_STest {

    @Test
    public void testHigherKey() {
        // Set up a simple navigable map with a few entries.
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "a");
        backingMap.put(3, "b");
        backingMap.put(5, "c");

        // Wrap it with the null‑safe implementation.
        // The ConcurrentNavigableMapNullSafe class is not generic (or its type
        // parameters cannot be inferred), so we use a raw type here.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe safeMap = new ConcurrentNavigableMapNullSafe(backingMap);

        // 0 is less than the smallest key; the next higher key should be 1.
        assertEquals(Integer.valueOf(1), safeMap.higherKey(0));

        // 2 lies between 1 and 3; the next higher key should be 3.
        assertEquals(Integer.valueOf(3), safeMap.higherKey(2));

        // For an existing key the method must return the *next* higher key.
        assertEquals(Integer.valueOf(5), safeMap.higherKey(3));

        // The greatest key (5) has no higher key, so null is expected.
        assertNull(safeMap.higherKey(5));

        // The implementation is null‑safe; a null argument should simply return null
        // rather than throwing a NullPointerException.
        assertNull(safeMap.higherKey(null));
    }
}
