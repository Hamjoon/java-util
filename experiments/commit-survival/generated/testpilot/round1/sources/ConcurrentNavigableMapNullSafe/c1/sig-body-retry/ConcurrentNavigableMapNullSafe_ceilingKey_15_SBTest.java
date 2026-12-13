package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SBTest {

    @Test
    public void testCeilingKey() {
        // Create a null‑safe navigable map backed by a ConcurrentSkipListMap.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with a null key and a couple of regular keys.
        map.put(null, 0);
        map.put("a", 1);
        map.put("c", 3);

        // 1. Exact match – the ceiling of an existing key is the key itself.
        assertEquals("a", map.ceilingKey("a"));

        // 2. Between two keys – the smallest key greater than the supplied key.
        assertEquals("c", map.ceilingKey("b"));

        // 3. Null key – when a null key is present, ceilingKey(null) must return null.
        assertNull(map.ceilingKey(null));

        // 4. Greater than any existing key – should return null (no ceiling exists).
        assertNull(map.ceilingKey("z"));
    }
}
