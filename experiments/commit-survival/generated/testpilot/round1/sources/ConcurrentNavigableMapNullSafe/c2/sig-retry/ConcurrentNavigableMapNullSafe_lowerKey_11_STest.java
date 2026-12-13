package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerKey_11_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testLowerKey() {
        // Set up a real concurrent navigable map with a few entries.
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Wrap it with the null‑safe implementation (the wrapper is not generic in this version).
        ConcurrentNavigableMapNullSafe map = new ConcurrentNavigableMapNullSafe(backingMap);

        // Normal case: key exists and has a lower key.
        assertThat((Integer) map.lowerKey(2), Matchers.equalTo(1));

        // Edge case: the smallest key has no lower key.
        assertNull(map.lowerKey(1));

        // Key not present but greater than existing keys – should return the greatest key less than it.
        assertThat((Integer) map.lowerKey(4), Matchers.equalTo(3));

        // Null key – the null‑safe wrapper should return null rather than throwing NPE.
        assertNull(map.lowerKey(null));
    }
}
