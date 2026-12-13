package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableMap;

public class ConcurrentNavigableMapNullSafe_higherKey_17_STest {

    @Test
    public void testHigherKey() {
        // Prepare an underlying map with a known ordering
        NavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");

        // Wrap it with the null‑safe implementation
        // Use explicit generic arguments because the diamond operator cannot infer them here
        ConcurrentNavigableMapNullSafe<Integer, String> nullSafe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // Normal cases
        assertEquals(Integer.valueOf(2), nullSafe.higherKey(1)); // key > 1 is 2
        assertEquals(Integer.valueOf(3), nullSafe.higherKey(2)); // key > 2 is 3
        assertNull(nullSafe.higherKey(3));                     // no key > 3

        // Key not present but within range
        assertEquals(Integer.valueOf(2), nullSafe.higherKey(1)); // already covered, but repeats intent
        assertEquals(Integer.valueOf(1), nullSafe.higherKey(0)); // smallest key > 0 is 1

        // Null handling – the null‑safe version should return null rather than throwing NPE
        assertNull(nullSafe.higherKey(null));
    }
}
