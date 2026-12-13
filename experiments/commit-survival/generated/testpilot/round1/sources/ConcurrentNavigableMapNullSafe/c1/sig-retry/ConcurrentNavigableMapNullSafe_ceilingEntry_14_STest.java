package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_STest {

    @Test
    public void testCeilingEntry() {
        // Create a thread‑safe navigable map and wrap it with the null‑safe wrapper.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<Integer, String>());

        // Populate the map with a few entries.
        safeMap.put(1, "one");
        safeMap.put(3, "three");
        safeMap.put(5, "five");

        // 1) Exact match – the ceiling of an existing key should be that entry.
        Map.Entry<Integer, String> exact = safeMap.ceilingEntry(3);
        assertNotNull("Exact match should not be null", exact);
        assertThat(exact.getKey(), Matchers.is(3));
        assertThat(exact.getValue(), Matchers.is("three"));

        // 2) Non‑existent key – the ceiling should be the next higher key.
        Map.Entry<Integer, String> higher = safeMap.ceilingEntry(2);
        assertNotNull("Higher key should not be null", higher);
        assertThat(higher.getKey(), Matchers.is(3));
        assertThat(higher.getValue(), Matchers.is("three"));

        // 3) Key greater than any entry – should return null.
        Map.Entry<Integer, String> beyond = safeMap.ceilingEntry(6);
        assertNull("Ceiling beyond the greatest key must be null", beyond);

        // 4) Null key – the null‑safe implementation must not throw NPE, but return null.
        Map.Entry<Integer, String> nullKey = safeMap.ceilingEntry(null);
        assertNull("Ceiling for null key must be null (null‑safe)", nullKey);
    }
}
