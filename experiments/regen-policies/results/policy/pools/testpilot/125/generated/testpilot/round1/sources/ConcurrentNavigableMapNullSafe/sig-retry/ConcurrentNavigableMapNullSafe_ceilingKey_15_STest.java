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
        // Set up a simple ordered map.
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1. Exact match – the ceiling of an existing key is the key itself.
        assertEquals(Integer.valueOf(3), map.ceilingKey(3));

        // 2. No exact match – the smallest key greater than the supplied key is returned.
        assertEquals(Integer.valueOf(5), map.ceilingKey(4));

        // 3. Greater than any key – there is no ceiling, so null is returned.
        assertNull(map.ceilingKey(6));

        // 4. Null key – the implementation is null‑safe and should return null rather than throwing NPE.
        assertNull(map.ceilingKey(null));
    }
}
