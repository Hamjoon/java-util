package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherEntry_16_STest {

    @Test
    public void testHigherEntry() {
        // Set up a simple NavigableMap with a known ordering.
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(3, "three");
        backingMap.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicit type arguments are required for the constructor to avoid inference errors.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // 1) Normal case – request the entry higher than an existing key.
        Map.Entry<Integer, String> higher = safeMap.higherEntry(3);
        assertNotNull("higherEntry should return a non‑null entry for key 3", higher);
        assertThat("Key of the higher entry should be 5", higher.getKey(), Matchers.is(5));
        assertThat("Value of the higher entry should be \"five\"", higher.getValue(), Matchers.is("five"));

        // 2) Edge case – request the entry higher than the greatest key.
        assertNull("higherEntry should return null when there is no higher key",
                safeMap.higherEntry(5));

        // 3) Null‑key handling – the null‑safe wrapper should not throw NPE but return null.
        assertNull("higherEntry should return null for a null key", safeMap.higherEntry(null));
    }
}
