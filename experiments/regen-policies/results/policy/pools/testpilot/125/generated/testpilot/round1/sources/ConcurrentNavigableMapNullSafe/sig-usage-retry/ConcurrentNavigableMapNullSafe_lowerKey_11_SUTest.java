package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerKey_11_SUTest {

    @Test
    public void testLowerKey() {
        // Set up a backing map with a known ordering.
        NavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicit generic type arguments are required because the class does not support the diamond operator.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1. Exact match – the greatest key less than 3 is 1.
        assertEquals(Integer.valueOf(1), map.lowerKey(3));

        // 2. Non‑existent key – for 4 the greatest key less than 4 is 3.
        assertEquals(Integer.valueOf(3), map.lowerKey(4));

        // 3. Smallest key – there is no key less than 1.
        assertNull("lowerKey on the smallest key should return null", map.lowerKey(1));

        // 4. Key smaller than any entry – also returns null.
        assertNull("lowerKey on a key smaller than any map entry should return null", map.lowerKey(0));

        // 5. Null key – the implementation must be null‑safe and return null rather than throwing NPE.
        assertNull("lowerKey(null) should safely return null", map.lowerKey(null));

        // Verify that the map content has not been altered by the calls.
        assertEquals(3, map.size());
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(3));
        assertTrue(map.containsKey(5));
    }
}
