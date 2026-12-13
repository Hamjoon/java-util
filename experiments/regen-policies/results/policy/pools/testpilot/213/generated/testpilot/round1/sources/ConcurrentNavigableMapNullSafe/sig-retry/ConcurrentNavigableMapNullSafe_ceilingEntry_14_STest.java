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
        // Set up a real concurrent navigable map with a known ordering.
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        underlying.put(1, "one");
        underlying.put(3, "three");
        underlying.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicit type arguments are required for the generic constructor.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // 1) Exact match – the entry for the key itself should be returned.
        Map.Entry<Integer, String> exact = safeMap.ceilingEntry(3);
        assertNotNull("Exact match should not be null", exact);
        assertThat(exact.getKey(), Matchers.is(3));
        assertThat(exact.getValue(), Matchers.is("three"));

        // 2) No exact match but a higher key exists – should return the next higher entry.
        Map.Entry<Integer, String> higher = safeMap.ceilingEntry(2);
        assertNotNull("Higher entry should not be null", higher);
        assertThat(higher.getKey(), Matchers.is(3));
        assertThat(higher.getValue(), Matchers.is("three"));

        // 3) Key greater than any entry – should return null.
        Map.Entry<Integer, String> none = safeMap.ceilingEntry(6);
        assertNull("No entry should be returned for a key beyond the map's range", none);

        // 4) Null key – the null‑safe wrapper must not throw NPE and should return null.
        Map.Entry<Integer, String> nullKey = safeMap.ceilingEntry(null);
        assertNull("Null key should safely return null", nullKey);
    }
}
