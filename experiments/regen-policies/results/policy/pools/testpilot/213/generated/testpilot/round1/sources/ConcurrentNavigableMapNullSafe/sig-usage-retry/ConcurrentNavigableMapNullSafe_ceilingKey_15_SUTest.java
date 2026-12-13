package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SUTest {

    @Test
    public void testCeilingKey() {
        // Set up a simple ordered map
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation
        // Explicit type arguments are required because the class does not support the diamond operator.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1. Key lower than the smallest entry → smallest key returned
        assertEquals(Integer.valueOf(1), map.ceilingKey(0));

        // 2. Key between two entries → next higher key returned
        assertEquals(Integer.valueOf(3), map.ceilingKey(2));

        // 3. Key exactly equal to an existing entry → that key returned
        assertEquals(Integer.valueOf(5), map.ceilingKey(5));

        // 4. Key greater than the greatest entry → null (no ceiling)
        assertNull(map.ceilingKey(6));

        // 5. Null key → null (null‑safe behavior)
        assertNull(map.ceilingKey(null));

        // 6. Verify that the method does not modify the map
        assertEquals(3, map.size());
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(3));
        assertTrue(map.containsKey(5));
    }
}
