package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingKey_15_STest {

    @Test
    public void testCeilingKey() {
        // Set up a backing map with a known ordering.
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Exact match – should return the same key.
        assertEquals(Integer.valueOf(3), map.ceilingKey(3));

        // Key between existing entries – should return the next higher key.
        assertEquals(Integer.valueOf(3), map.ceilingKey(2));

        // Key greater than any entry – should return null.
        assertNull(map.ceilingKey(6));

        // Null key – the null‑safe wrapper must not throw NPE and should return null.
        assertNull(map.ceilingKey(null));
    }
}
