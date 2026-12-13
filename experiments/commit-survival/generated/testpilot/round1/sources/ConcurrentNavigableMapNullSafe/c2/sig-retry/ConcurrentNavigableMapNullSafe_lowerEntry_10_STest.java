package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_STest {

    @Test
    public void testLowerEntry() {
        // Prepare a concrete ConcurrentNavigableMap with a known ordering.
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Wrap it with the null‑safe decorator.
        // Explicitly specify the generic type arguments to avoid diamond inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // 1. Normal case – key exists, lower entry should be the immediate predecessor.
        Map.Entry<Integer, String> lower = safeMap.lowerEntry(2);
        assertNotNull("lowerEntry(2) should not be null", lower);
        assertThat(lower.getKey(), Matchers.is(1));
        assertThat(lower.getValue(), Matchers.is("one"));

        // 2. Key is the smallest element – there is no lower entry.
        assertNull("lowerEntry(1) should be null because 1 is the smallest key", safeMap.lowerEntry(1));

        // 3. Key does not exist but falls between existing keys.
        // For a key greater than the highest existing key, lowerEntry should return the highest entry.
        lower = safeMap.lowerEntry(4);
        assertNotNull("lowerEntry(4) should return the highest entry (key 3)", lower);
        assertThat(lower.getKey(), Matchers.is(3));
        assertThat(lower.getValue(), Matchers.is("three"));

        // 4. Null key – the implementation is expected to be null‑safe and return null rather than NPE.
        assertNull("lowerEntry(null) should return null (null‑safe behavior)", safeMap.lowerEntry(null));
    }
}
